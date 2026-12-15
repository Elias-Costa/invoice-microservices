# ADR-021 — Limite de taxa com Redis no Gateway

- **Status**: aceito
- **Data**: 2026-12-15
- **Decisores**: autor do projeto
- **Registro de origem**: [D-091](../decisions.md#d-091--limite-de-taxa-com-redis-no-gateway), [D-092](../decisions.md#d-092--valores-e-contagem-do-limite-de-taxa), [D-093](../decisions.md#d-093--identificação-do-cliente-no-limite-de-taxa), [D-094](../decisions.md#d-094--redis-fora-do-ar), [D-095](../decisions.md#d-095--resposta-429-do-gateway), [D-096](../decisions.md#d-096--dependências-e-contêiner-do-redis) e [D-098](../decisions.md#d-098--cabeçalhos-do-limite-de-taxa)

## Contexto e problema

O `api-gateway` é o único ponto de entrada da API (RNF-ARC-04). A API não tem login nesta entrega, e até a `v0.2.0` nada impedia um cliente de ocupar os serviços com requisições em excesso.

O projeto também passou a incluir um uso de Redis. Não há necessidade de negócio por trás disso, então a escolha do lugar importa: o Redis deve guardar um dado que combine com ele, sem enfraquecer as garantias que o sistema já tem.

## Opções consideradas

### Onde usar o Redis

1. **Limite de taxa no Gateway.** A contagem dura poucos segundos, muda a cada requisição e pode se perder sem dano. No Redis, ela vale para todas as instâncias do Gateway.
2. Cache de produtos no Faturamento: contraria a ADR-011, que não prevê réplica local de produtos. Com o Estoque fora do ar, um produto já desativado poderia entrar numa nota, em vez de a criação responder `503`.
3. Idempotência HTTP no Redis: hoje a chave é gravada na mesma transação do negócio. Com a chave no Redis, uma queda entre as duas gravações deixaria a chave sem a nota, ou a nota sem a chave.
4. Deduplicação de eventos no Redis: o mesmo problema, porque `processed_events` é confirmada junto com a baixa.

### Onde guardar a contagem

1. **No Redis**, compartilhada entre instâncias.
2. Na memória do Gateway: dispensa infraestrutura, mas cada instância teria a própria contagem, e o limite real cresceria com o número de instâncias.

### O que fazer sem o Redis

1. **Deixar passar.** A API fica sem limite durante a queda.
2. Recusar as requisições. Faz sentido quando o limite protege algo crítico, como tentativas de login. Aqui, trocaria um abuso possível por uma queda certa da API.

## Decisão

O Gateway usa o `RequestRateLimiter` do Spring Cloud Gateway com o `RedisRateLimiter`, declarado em `default-filters` para as duas rotas.

| Item | Escolha | Por quê |
|---|---|---|
| Algoritmo | Balde de fichas: 20 requisições por segundo, rajada de 40 | O limitador executa um script Lua dentro do Redis. Ler e gravar o saldo é um passo só, então requisições simultâneas não usam o mesmo saldo |
| Contagem | Por rota e por cliente | O excesso de um cliente no Estoque não afeta os outros clientes nem o acesso dele ao Faturamento |
| Cliente | Último endereço do `X-Forwarded-For` ou, sem o cabeçalho, o da conexão | O último endereço é escrito pelo Nginx do frontend. Os anteriores vêm do cliente e podem ser forjados |
| Acima do limite | `429` em `application/problem+json`, `type` `rate-limit-exceeded`, com `traceId` e `Retry-After: 1` | Mantém o padrão de erros da API (ADR-014). Sozinho, o limitador responde sem corpo |
| Sem o Redis | A requisição passa, com 200 ms para conectar e 200 ms por comando | O cliente Redis espera 60 s por padrão, o que prenderia cada requisição e anularia a escolha de deixar passar |
| Health do Gateway | Não inclui o Redis | Uma queda do Redis não pode tirar o Gateway do ar |
| Cabeçalhos | `X-RateLimit-*` em toda resposta das rotas | O cliente vê quanto resta; `X-RateLimit-Remaining: -1` mostra que o limite não foi aplicado |

As garantias são provadas pelo `RateLimitIT` com um Redis real: contagens separadas por cliente e por rota, endereço forjado ignorado, contagem dividida entre duas instâncias do Gateway e atendimento em menos de 1 s com o Redis parado. O `GatewayRoutingTest` roda sem Redis e prova que o Gateway sobe e encaminha requisições sem ele.

## Consequências

**Positivas**

- Um cliente não ocupa os serviços sozinho, e o limite não muda com o número de instâncias do Gateway.
- A queda do Redis não derruba a API.
- Os dados que exigem transação continuam nos bancos dos serviços.

**Negativas / riscos aceitos**

- Enquanto o Redis estiver fora do ar, não há limite, e cada requisição pode esperar até cerca de 200 ms a mais. O limitador registra um erro com a pilha de chamadas por requisição, o que aumenta o volume de log.
- Pessoas atrás do mesmo IP dividem o limite. Com login, a chave passaria a ser o usuário do token.
- Quem chama o Gateway direto, sem passar pelo Nginx, pode forjar o `X-Forwarded-For`. No Compose, a porta 8080 só é publicada em `127.0.0.1`.
- Na demonstração local, o Docker apresenta todos os clientes com o mesmo IP.
- Os valores do limite foram escolhidos com folga sobre o uso das telas, e não medidos sob carga.
- A stack ganha um contêiner para atualizar e conhecer.
