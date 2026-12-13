# ADR-004 — Banco por serviço

- **Status**: aceito
- **Data**: 2026-12-12
- **Decisores**: autor do projeto
- **Registro de origem**: [D-021](../decisions.md#d-021--role-de-aplicação-não-superusuário-por-banco-criada-por-script-de-init-variáveis-postgres_), [D-072](../decisions.md#d-072--mysql-no-estoque), [D-073](../decisions.md#d-073--versão-e-configuração-do-mysql), [D-074](../decisions.md#d-074--common-no-postgresql-e-no-mysql), [D-075](../decisions.md#d-075--schema-do-estoque-no-mysql) e [D-088](../decisions.md#d-088--senha-de-root-do-mysql)

## Contexto e problema

O sistema tem dois serviços de domínio. O Estoque (`stock-service`) cuida de produtos, movimentações e baixas por nota. O Faturamento (`billing-service`) cuida de clientes, notas e da Saga de fechamento. A restrição C3 e os requisitos RNF-ARC-01 e RNF-ARC-02 de [`requisitos.md`](../requisitos.md) determinam que cada serviço tenha o próprio banco e que nenhum serviço acesse o banco do outro. Os dados de um serviço que o outro precisa passam por REST (consultas) ou por eventos Kafka (mudanças de estado), e as referências cruzadas são lógicas: UUID e cópia dos dados no momento do uso ([`modelo-de-dados.md`](../modelo-de-dados.md) §2.1 e §7).

Na `v0.1.0`, os dois bancos eram PostgreSQL 16. Depois dela, o projeto passou a mostrar também o uso de MySQL. Não há necessidade de negócio por trás disso: o objetivo é demonstrar persistência poliglota num projeto que já tem testes de concorrência, idempotência e mensageria. Como cada serviço tem o próprio banco, trocar o banco de um deles não afeta o outro.

O módulo `common`, usado pelos dois serviços, guarda as três peças técnicas que dependem do banco: a idempotência HTTP (`idempotency_keys`), a deduplicação de eventos (`processed_events`) e a outbox (`outbox_events`). Cinco consultas dessas peças usam SQL nativo do PostgreSQL.

## Opções consideradas

### Isolamento dos dados

1. **Um banco por serviço**, cada um num contêiner próprio, com credenciais que só o seu serviço conhece.
2. Um único servidor com um schema por serviço: menos contêineres, mas o isolamento depende de permissões, e um serviço poderia ler o schema do outro por engano de configuração.
3. Um banco compartilhado: mais simples, mas contraria a C3 e acopla os ciclos de vida dos serviços.

### Banco de cada serviço

1. **MySQL 8.4 LTS no Estoque e PostgreSQL 16 no Faturamento.** O Estoque não depende de `SEQUENCE`, usa as três peças técnicas do `common` e tem o teste de concorrência da baixa.
2. MySQL no Faturamento: ele numera as notas com `invoice_number_seq`, recurso que o MySQL não tem, e o seed ajusta essa sequência.
3. PostgreSQL nos dois, como na `v0.1.0`: um banco só para manter, sem demonstrar persistência poliglota.

### Configuração do MySQL

1. **MySQL 8.4 LTS com ajustes que reproduzem o comportamento do PostgreSQL de que os testes e as regras dependem.**
2. MySQL 8.4 na configuração padrão, adaptando código e testes: os testes de concorrência passariam a conviver com os bloqueios de intervalo do `REPEATABLE READ`.
3. Uma versão Innovation (9.x), com suporte mais curto que a LTS.

## Decisão

Cada serviço tem o próprio banco num contêiner próprio: `mysql-stock` (MySQL 8.4, banco `stock_db`) para o Estoque e `postgres-billing` (PostgreSQL 16, banco `billing_db`) para o Faturamento. No host, as portas são publicadas só em loopback: `127.0.0.1:3307` e `127.0.0.1:5434`.

| Item | Estoque | Faturamento |
|---|---|---|
| Imagem | `mysql:8.4` | `postgres:16-alpine` |
| Usuário da aplicação | criado pela imagem (`MYSQL_USER`), com privilégios só em `stock_db` | role `billing_user`, owner de `billing_db`, criada por `infra/postgres/init-db.sh` |
| Conta de administração | `root` (`MYSQL_ROOT_PASSWORD`) | `postgres` (`POSTGRES_PASSWORD`) |
| Migrações | Flyway, `V1`–`V4` em MySQL; seed lido só no perfil `demo` | Flyway, `V1`–`V6` em PostgreSQL; seed repetível |
| Testes de integração | Testcontainers MySQL | Testcontainers PostgreSQL |

No MySQL, quatro ajustes preservam o comportamento de que os testes e as regras dependem:

| Ajuste | Onde | Por quê |
|---|---|---|
| Isolamento `READ COMMITTED` | `spring.datasource.hikari.transaction-isolation` | O padrão `REPEATABLE READ` aplica bloqueios de intervalo que o teste de concorrência da baixa não prevê |
| `useAffectedRows=true` | URL do Connector/J | O driver informa as linhas alteradas, e não as encontradas: um evento repetido não conta como gravado. O `common` recusa a subida sem o parâmetro |
| Collation `utf8mb4_0900_as_cs` | Definição de cada tabela | `=` e `UNIQUE` distinguem maiúsculas e acentos, como no PostgreSQL |
| `connectionTimeZone=UTC` | URL do Connector/J | Datas gravadas em UTC, com `hibernate.jdbc.time_zone: UTC` |

O `common` mantém uma versão de cada uma das cinco consultas nativas por banco: a reserva da chave de idempotência, o registro do evento processado e as três exclusões em lote. A versão é escolhida na autoconfiguração pelo banco da conexão, sem propriedade nova. As garantias são provadas pelos mesmos testes de integração, executados duas vezes no build, uma contra cada banco.

## Consequências

**Positivas**

- O isolamento é físico: cada serviço só conhece a URL e as credenciais do próprio banco.
- O projeto mostra os dois bancos convivendo, com a idempotência, a deduplicação, a outbox e a concorrência da baixa testadas em cada um.
- A escolha do banco é local ao serviço: o Estoque mudou para o MySQL sem alterar o Faturamento, a API ou as telas.

**Negativas / riscos aceitos**

- O `common` mantém duas versões de cinco consultas e roda os próprios testes de integração duas vezes; um terceiro banco exigiria outra versão.
- Parte do comportamento do Estoque depende de parâmetros na URL e no pool. Removê-los muda o comportamento: o `common` acusa na subida apenas a falta do `useAffectedRows`.
- No MySQL, a busca de produtos por código e descrição não tem índice, porque não existe equivalente ao índice trigrama do PostgreSQL. O volume da demonstração não sente a diferença.
- O histórico de migrações do Estoque recomeçou no MySQL. O DDL PostgreSQL do Estoque fica na tag `v0.1.0`.
- A stack local tem dois servidores de banco diferentes para atualizar e conhecer.
