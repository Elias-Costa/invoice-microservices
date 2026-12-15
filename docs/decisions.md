# Registro de decisões — invoice-microservices

Registro corrente e cronológico das decisões tomadas durante o projeto: dúvidas surgidas na implementação, trade-offs, mudanças de escopo e desvios em relação aos documentos de especificação. É o **segundo nível da fonte da verdade** (abaixo apenas das instruções diretas do humano; acima de `requisitos.md` e `modelo-de-dados.md`, que devem ser atualizados para refletir as decisões aqui registradas).

## Como usar

| Regra | Detalhe |
|---|---|
| Quando registrar | Toda vez que o agente precisou perguntar algo não explícito nos documentos; toda mudança de escopo, tecnologia, contrato, schema ou regra de negócio; toda vez que o humano decidir contra a recomendação do agente (o "porquê" precisa sobreviver à sessão) |
| Quando **não** registrar | Escolhas triviais e reversíveis que seguem padrão já existente (nome de variável, ordem de métodos, posição de arquivo no pacote correto) — registro irrelevante degrada o log |
| Quem decide | O humano. O agente propõe opções e recomendação; nunca registra suposição como decisão |
| Imutabilidade | Entradas fechadas não são editadas. Para mudar, cria-se nova entrada com `Substitui: D-nnn`; a antiga recebe status `substituída` (única edição permitida) |
| Relação com ADRs | Decisões caras de reverter (tecnologia, schema, contrato, segurança, padrão arquitetural) são **promovidas** a ADR em `docs/adr/NNNN-titulo.md` (formato MADR); a entrada aponta para o ADR. A lista de ADRs previstos está em `requisitos.md` §14 |
| Numeração | `D-nnn` sequencial, nunca reutilizada |
| Status | `aberta` (pergunta feita ou proposta aplicada provisoriamente, aguardando o humano) · `aceita` · `substituída` · `revogada` |

## Formato de uma entrada

```markdown
### D-nnn — Título curto

- **Data**: AAAA-MM-DD
- **Status**: aberta | aceita | substituída | revogada
- **Decisor**: humano (proposta: agente) | humano | agente (trivial, informado)
- **Contexto**: o que exigiu a decisão, em 2–4 linhas; qual seção dos documentos era omissa ou contraditória
- **Opções consideradas**: 1) … 2) … 3) … (com o principal prós/contras de cada uma)
- **Decisão**: a opção escolhida e por quê
- **Consequências**: + benefícios / − custos e riscos aceitos
- **Y-statement**: No contexto de [situação], diante de [preocupação], decidimos [escolha] para [objetivo], aceitando [trade-off].
- **Documentos afetados**: requisitos.md §x (atualizado em …) · modelo-de-dados.md §y · docs/api/… · —
- **ADR**: — | ADR-nnn
- **Substitui**: — | D-nnn
```

## Índice

| ID | Data | Tema | Status | ADR |
|---|---|---|---|---|
| [D-001](#d-001--modelo-de-trabalho-humano--agente) | 2026-09-12 | Modelo de trabalho humano ↔ agente | aceita | — |
| [D-002](#d-002--decisões-da-entrevista-de-requisitos-que-divergiram-da-recomendação) | 2026-09-12 | Decisões da entrevista que divergiram da recomendação | aceita | ADR-006, 008, 013 |
| [D-003](#d-003--sem-funcionalidade-de-ia-no-produto) | 2026-09-12 | Sem funcionalidade de IA no produto | aceita | — |
| [D-004](#d-004--bloqueio-determinístico-de-operações-git-pelo-agente) | 2026-09-12 | Bloqueio determinístico de operações git pelo agente | aceita | — |
| [D-005](#d-005--identificador-de-tentativa-de-impressão-print_request_id-e-tabela-invoice_debits) | 2026-09-12 | `print_request_id` e tabela `invoice_debits` | aceita | ADR-009 |
| [D-006](#d-006--usuário-de-auditoria-armazena-preferred_username) | 2026-09-12 | Usuário de auditoria armazena `preferred_username` | aceita | — |
| [D-007](#d-007--repositório-público-contém-código-readme-e-documentação-de-arquitetura-especificação-e-config-do-agente-ficam-locais) | 2026-09-12 | Repositório público: código, README e docs de arquitetura; especificação e config do agente locais | revogada | — |
| [D-008](#d-008--versões-da-plataforma-spring-boot-41-java-21-groupid-develiascostainvoice) | 2026-09-13 | Versões da plataforma: Spring Boot 4.1, Java 21, `groupId` `dev.eliascosta.invoice` | aceita | ADR-001 |
| [D-009](#d-009--subclasse-genérica-invalidrequestexception-400-na-hierarquia-de-erros-do-common) | 2026-09-13 | Subclasse genérica `InvalidRequestException` (400) na hierarquia de erros do `common` | aceita | ADR-014 |
| [D-010](#d-010--origem-do-traceid-no-problemdetail-antes-do-tracing-distribuído) | 2026-09-13 | Origem do `traceId` no `ProblemDetail` antes do tracing distribuído | aceita | ADR-014 |
| [D-011](#d-011--erros-fora-do-catálogo-88-violação-de-integridade-e-erros-de-protocolo-http) | 2026-09-13 | Erros fora do catálogo §8.8: violação de integridade e erros de protocolo HTTP | aceita | ADR-014 |
| [D-012](#d-012--escopo-da-idempotency-key-rota-é-o-path-real-da-requisição-não-o-padrão-do-handler) | 2026-09-13 | Escopo da `Idempotency-Key`: rota é o path real da requisição, não o padrão do handler | aceita | ADR-009 |
| [D-013](#d-013--chave-de-idempotência-in_flight-órfã-permanece-409-até-expirar) | 2026-09-13 | Chave de idempotência `IN_FLIGHT` órfã permanece 409 até expirar | aceita | ADR-009 |
| [D-014](#d-014--resposta-replayada-pela-idempotência-é-o-mesmo-documento-json-não-os-mesmos-bytes) | 2026-09-13 | Resposta replayada pela idempotência é o mesmo documento JSON, não os mesmos bytes | aceita | ADR-009 |
| [D-015](#d-015--evento-da-outbox-é-abandonado-após-n-falhas-definitivas-de-publicação-coluna-failed_at) | 2026-09-13 | Evento da outbox é abandonado após N falhas definitivas de publicação (coluna `failed_at`) | aceita | ADR-007 |
| [D-016](#d-016--businessruleexception-em-listener-kafka-não-retentável-vai-direto-ao-dlt) | 2026-09-13 | `BusinessRuleException` em listener Kafka: não-retentável, vai direto ao DLT | aceita | ADR-006 |
| [D-017](#d-017--tópicos-kafka-criados-pelo-kafkaadmin-a-partir-de-invoicekafkatopics) | 2026-09-13 | Tópicos Kafka criados pelo `KafkaAdmin` a partir de `invoice.kafka.topics` | aceita | ADR-006 |
| [D-018](#d-018--bancos-e-kafka-publicam-portas-apenas-em-loopback-sem-perfil-dev-no-compose) | 2026-09-13 | Bancos e Kafka publicam portas apenas em loopback; sem perfil `dev` no Compose | aceita | — |
| [D-019](#d-019--imagem-apachekafka-native421-com-healthcheck-por-probe-apiversions-e-volume-inicializado-por-kafka-init) | 2026-09-13 | Imagem `apache/kafka-native:4.2.1` com healthcheck por probe `ApiVersions` e volume inicializado por `kafka-init` | aceita | ADR-001 |
| [D-020](#d-020--kafka-ui-ghcriokafbatkafka-uiv150-fork-mantido) | 2026-09-13 | Kafka UI: `ghcr.io/kafbat/kafka-ui:v1.5.0` (fork mantido) | aceita | ADR-001 |
| [D-021](#d-021--role-de-aplicação-não-superusuário-por-banco-criada-por-script-de-init-variáveis-postgres_) | 2026-09-13 | Role de aplicação não-superusuário por banco, criada por script de init; variáveis `POSTGRES_*` | aceita | ADR-004 |
| [D-022](#d-022--integração-local-do-codex-ao-fluxo-de-trabalho) | 2026-11-19 | Integração local do Codex ao fluxo de trabalho | aceita | — |
| [D-023](#d-023--uso-alternado-de-claude-code-e-codex) | 2026-11-19 | Uso alternado de Claude Code e Codex | aceita | — |
| [D-024](#d-024--shell-angular-antes-da-integração-com-o-gateway) | 2026-11-19 | Shell Angular antes da integração com o Gateway | aceita | ADR-001 |
| [D-025](#d-025--dependências-maven-do-stock-service-na-f1-06) | 2026-11-19 | Dependências Maven do `stock-service` na F1-06 | aceita | — |
| [D-026](#d-026--entrada-manual-em-produto-inativo) | 2026-11-19 | Entrada manual em produto inativo | aceita | — |
| [D-027](#d-027--limite-de-saldo-na-entrada-manual) | 2026-11-19 | Limite de saldo na entrada manual | aceita | — |
| [D-028](#d-028--mapstruct-e-testes-jpa-na-f1-08) | 2026-11-19 | MapStruct e testes JPA na F1-08 | aceita | — |
| [D-029](#d-029--encerramento-da-implementação-na-f1) | 2026-11-19 | Encerramento da implementação na F1 | aceita | — |
| [D-030](#d-030--starter-de-testes-mvc-do-estoque) | 2026-11-19 | Starter de testes MVC do Estoque | aceita | — |
| [D-031](#d-031--contrato-rest-de-produtos-na-f1-09) | 2026-11-19 | Contrato REST de produtos na F1-09 | aceita | — |
| [D-032](#d-032--auditoria-e-idempotência-http-de-produtos-na-f1) | 2026-11-19 | Auditoria e idempotência HTTP de produtos na F1 | aceita | — |
| [D-033](#d-033--alinhamento-dos-documentos-ao-contrato-de-produtos) | 2026-11-19 | Alinhamento dos documentos ao contrato de produtos | aceita | — |
| [D-034](#d-034--respostas-rest-de-movimentações-de-estoque) | 2026-11-19 | Respostas REST de movimentações de estoque | aceita | — |
| [D-035](#d-035--motivos-e-detalhes-da-rejeição-de-baixa-por-nota) | 2026-11-19 | Motivos e detalhes da rejeição de baixa por nota | aceita | — |
| [D-036](#d-036--nova-tentativa-para-nota-com-baixa-confirmada) | 2026-11-19 | Nova tentativa para nota com baixa confirmada | aceita | — |
| [D-037](#d-037--execução-local-do-estoque-no-compose) | 2026-11-19 | Execução local do Estoque no Compose | aceita | — |
| [D-038](#d-038--dependências-e-migrações-iniciais-do-faturamento) | 2026-11-19 | Dependências e migrações iniciais do Faturamento | aceita | — |
| [D-039](#d-039--histórico-e-dados-da-tentativa-de-impressão) | 2026-11-19 | Histórico e dados da tentativa de impressão | aceita | — |
| [D-040](#d-040--limite-dos-totais-de-item-e-de-nota) | 2026-11-19 | Limite dos totais de item e de nota | aceita | — |
| [D-041](#d-041--mapstruct-e-testes-jpa-no-faturamento) | 2026-11-19 | MapStruct e testes JPA no Faturamento | aceita | — |
| [D-042](#d-042--limites-do-filtro-por-período-das-notas) | 2026-11-19 | Limites do filtro por período das notas | aceita | — |
| [D-043](#d-043--starter-de-testes-mvc-do-faturamento) | 2026-11-19 | Starter de testes MVC do Faturamento | aceita | — |
| [D-044](#d-044--contrato-rest-e-auditoria-de-clientes-na-f1) | 2026-11-19 | Contrato REST e auditoria de clientes na F1 | aceita | — |
| [D-045](#d-045--busca-e-ordenação-da-lista-de-clientes) | 2026-11-19 | Busca e ordenação da lista de clientes | aceita | — |
| [D-046](#d-046--alinhamento-dos-documentos-ao-contrato-de-clientes) | 2026-11-19 | Alinhamento dos documentos ao contrato de clientes | aceita | — |
| [D-047](#d-047--dependências-da-integração-http-com-o-estoque) | 2026-11-19 | Dependências da integração HTTP com o Estoque | aceita | — |
| [D-048](#d-048--janela-do-circuito-do-estoque) | 2026-11-19 | Janela do circuito do Estoque | aceita | — |
| [D-049](#d-049--lotes-e-falhas-http-na-consulta-ao-estoque) | 2026-11-19 | Lotes e falhas HTTP na consulta ao Estoque | aceita | — |
| [D-050](#d-050--alinhamento-do-exemplo-de-resiliência-do-estoque) | 2026-11-19 | Alinhamento do exemplo de resiliência do Estoque | aceita | — |
| [D-051](#d-051--referências-inexistentes-na-api-de-notas) | 2026-11-19 | Referências inexistentes na API de notas | aceita | — |
| [D-052](#d-052--respostas-e-ordenação-da-api-de-notas) | 2026-11-19 | Respostas e ordenação da API de notas | aceita | — |
| [D-053](#d-053--edição-período-e-auditoria-da-api-de-notas) | 2026-11-19 | Edição, período e auditoria da API de notas | aceita | — |
| [D-054](#d-054--mensagem-de-rejeição-do-fechamento) | 2026-11-20 | Mensagem de rejeição do fechamento | aceita | — |
| [D-055](#d-055--resultado-de-baixa-para-nota-inexistente) | 2026-11-20 | Resultado de baixa para nota inexistente | aceita | — |
| [D-056](#d-056--execução-local-do-faturamento-no-compose) | 2026-11-20 | Execução local do Faturamento no Compose | aceita | — |
| [D-057](#d-057--sequência-de-notas-no-seed-do-faturamento) | 2026-11-20 | Sequência de notas no seed do Faturamento | aceita | — |
| [D-058](#d-058--dependências-e-execução-local-do-gateway) | 2026-11-20 | Dependências e execução local do Gateway | aceita | — |
| [D-059](#d-059--correlação-http-e-cors-no-gateway) | 2026-11-20 | Correlação HTTP e CORS no Gateway | aceita | — |
| [D-060](#d-060--origem-da-api-e-imagens-do-frontend) | 2026-11-20 | Origem da API e imagens do frontend | aceita | — |
| [D-061](#d-061--feedback-e-repetição-de-requisições-no-frontend) | 2026-11-20 | Feedback e repetição de requisições no frontend | aceita | — |
| [D-062](#d-062--rotas-lazy-antes-das-telas-de-domínio) | 2026-11-20 | Rotas lazy antes das telas de domínio | aceita | — |
| [D-063](#d-063--validação-do-código-no-cadastro-de-produtos) | 2026-11-20 | Validação do código no cadastro de produtos | aceita | — |
| [D-064](#d-064--confirmação-de-saída-dos-formulários-de-produto) | 2026-11-20 | Confirmação de saída dos formulários de produto | aceita | — |
| [D-065](#d-065--máscara-de-telefone-nos-dados-do-cliente) | 2026-11-20 | Máscara de telefone nos dados do cliente | aceita | — |
| [D-066](#d-066--execução-local-do-frontend-no-compose) | 2026-11-20 | Execução local do frontend no Compose | aceita | — |
| [D-067](#d-067--alinhamento-da-documentação-à-v010) | 2026-11-20 | Alinhamento da documentação à v0.1.0 | aceita | — |
| [D-068](#d-068--prints-e-requisitos-de-execução-no-readme) | 2026-11-21 | Prints e requisitos de execução no README | aceita | — |
| [D-069](#d-069--licença-mit-para-o-repositório) | 2026-11-21 | Licença MIT para o repositório | aceita | — |
| [D-070](#d-070--alinhamento-do-agentsmd-à-v010) | 2026-11-21 | Alinhamento do `AGENTS.md` à v0.1.0 | aceita | — |
| [D-071](#d-071--perfil-observability-fora-da-mitigação-do-r2) | 2026-11-21 | Perfil `observability` fora da mitigação do R2 | aceita | — |
| [D-072](#d-072--mysql-no-estoque) | 2026-12-12 | MySQL no Estoque | aceita | ADR-004 |
| [D-073](#d-073--versão-e-configuração-do-mysql) | 2026-12-12 | Versão e configuração do MySQL | aceita | ADR-004 |
| [D-074](#d-074--common-no-postgresql-e-no-mysql) | 2026-12-12 | `common` no PostgreSQL e no MySQL | aceita | ADR-004 |
| [D-075](#d-075--schema-do-estoque-no-mysql) | 2026-12-12 | Schema do Estoque no MySQL | aceita | ADR-004 |
| [D-076](#d-076--dependências-do-mysql) | 2026-12-12 | Dependências do MySQL | aceita | — |
| [D-077](#d-077--testes-de-integração-do-common-nos-dois-bancos) | 2026-12-12 | Testes de integração do `common` nos dois bancos | aceita | — |
| [D-078](#d-078--conferência-do-useaffectedrows-na-subida) | 2026-12-12 | Conferência do `useAffectedRows` na subida | aceita | — |
| [D-079](#d-079--numeração-das-migrações-do-estoque-no-mysql) | 2026-12-12 | Numeração das migrações do Estoque no MySQL | aceita | — |
| [D-080](#d-080--seed-do-estoque-fora-do-perfil-demo) | 2026-12-12 | Seed do Estoque fora do perfil `demo` | aceita | — |
| [D-081](#d-081--testes-do-seed-e-das-constraints-do-estoque-no-mysql) | 2026-12-12 | Testes do seed e das constraints do Estoque no MySQL | aceita | — |
| [D-082](#d-082--variáveis-das-credenciais-do-mysql) | 2026-12-12 | Variáveis das credenciais do MySQL | aceita | — |
| [D-083](#d-083--violação-de-check-nos-testes-do-estoque-no-mysql) | 2026-12-12 | Violação de `CHECK` nos testes do Estoque no MySQL | aceita | — |
| [D-084](#d-084--violação-de-unicidade-no-mysql-na-rede-de-segurança-da-d-011) | 2026-12-12 | Violação de unicidade no MySQL na rede de segurança da D-011 | aceita | ADR-014 |
| [D-085](#d-085--reconhecimento-da-violação-de-unicidade-nos-dois-bancos) | 2026-12-12 | Reconhecimento da violação de unicidade nos dois bancos | aceita | ADR-014 |
| [D-086](#d-086--teste-de-integração-da-rede-de-segurança-de-integridade) | 2026-12-12 | Teste de integração da rede de segurança de integridade | aceita | — |
| [D-087](#d-087--tag-v020-para-o-mysql-no-estoque) | 2026-12-12 | Tag `v0.2.0` para o MySQL no Estoque | aceita | — |
| [D-088](#d-088--senha-de-root-do-mysql) | 2026-12-12 | Senha de root do MySQL | aceita | ADR-004 |
| [D-089](#d-089--estoque-em-mysql-no-modelo-de-dados) | 2026-12-12 | Estoque em MySQL no modelo de dados | aceita | — |
| [D-090](#d-090--comentário-do-script-de-init-do-postgresql) | 2026-12-12 | Comentário do script de init do PostgreSQL | aceita | — |
| [D-091](#d-091--limite-de-taxa-com-redis-no-gateway) | 2026-12-15 | Limite de taxa com Redis no Gateway | aceita | ADR-021 |
| [D-092](#d-092--valores-e-contagem-do-limite-de-taxa) | 2026-12-15 | Valores e contagem do limite de taxa | aceita | ADR-021 |
| [D-093](#d-093--identificação-do-cliente-no-limite-de-taxa) | 2026-12-15 | Identificação do cliente no limite de taxa | aceita | ADR-021 |
| [D-094](#d-094--redis-fora-do-ar) | 2026-12-15 | Redis fora do ar | aceita | ADR-021 |
| [D-095](#d-095--resposta-429-do-gateway) | 2026-12-15 | Resposta `429` do Gateway | aceita | ADR-021 |
| [D-096](#d-096--dependências-e-contêiner-do-redis) | 2026-12-15 | Dependências e contêiner do Redis | aceita | ADR-021 |
| [D-097](#d-097--tag-v030-para-o-limite-de-taxa) | 2026-12-15 | Tag `v0.3.0` para o limite de taxa | aceita | — |
| [D-098](#d-098--cabeçalhos-do-limite-de-taxa) | 2026-12-15 | Cabeçalhos do limite de taxa | aceita | ADR-021 |
| [D-099](#d-099--teste-de-rotas-do-gateway-sem-redis) | 2026-12-15 | Teste de rotas do Gateway sem Redis | aceita | — |
| [D-100](#d-100--subida-do-gateway-sem-esperar-o-redis) | 2026-12-15 | Subida do Gateway sem esperar o Redis | aceita | — |
| [D-101](#d-101--trechos-do-requisitosmd-alinhados-à-v030) | 2026-12-15 | Trechos do `requisitos.md` alinhados à `v0.3.0` | aceita | — |
| [D-102](#d-102--limite-da-espera-pela-conexão-com-o-redis) | 2026-12-15 | Limite da espera pela conexão com o Redis | aceita | ADR-021 |
| [D-103](#d-103--ordem-de-criação-dos-eventos-na-outbox) | 2026-12-15 | Ordem de criação dos eventos na outbox | aceita | — |

---

## Decisões

### D-001 — Modelo de trabalho humano ↔ agente

- **Data**: 2026-09-12
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: o projeto será implementado por agente de IA (Claude Code) com revisão humana. Era preciso definir papéis, fonte da verdade, o que fazer diante de lacunas na especificação e como registrar decisões. A pesquisa de boas práticas está em `docs/guia-trabalho-com-agente.md`.
- **Opções consideradas**: 1) agente decide lacunas sozinho e relata — rápido, mas desvia do escopo e perde o "porquê"; 2) agente para e pergunta, registra e continua — mais interrupções, mas decisões rastreáveis; 3) tudo em ADRs formais — rigor alto, atrito alto para dúvidas pequenas; 4) somente um `decisions.md` — leve, mas perde o valor de portfólio dos ADRs.
- **Decisão**: (2) + híbrido de (3)/(4): o agente implementa; o humano revisa e é o único que faz commit. Fonte da verdade em ordem: instruções do humano → `decisions.md` → `requisitos.md`/`modelo-de-dados.md` → código. Lacuna não explícita → o agente pergunta (`AskUserQuestion`), registra aqui e continua. `decisions.md` é o registro corrente; decisões caras de reverter são promovidas a ADR. Instruções ao agente em `AGENTS.md` (formato aberto) importado por `CLAUDE.md`; convenções por área em `.claude/rules/`; arquivos de instrução em português.
- **Consequências**: + rastreabilidade de todo desvio; + o humano mantém controle do histórico git; + configuração portável para outros agentes via `AGENTS.md`. − mais pausas para perguntas; − disciplina de manter os documentos sincronizados.
- **Y-statement**: No contexto de um projeto implementado por agente com revisão humana, diante do risco de o agente inventar escopo e de o raciocínio se perder entre sessões, decidimos "parar, perguntar, registrar, continuar" com documentos como fonte da verdade, para manter fidelidade ao escopo e rastreabilidade, aceitando um ritmo de implementação mais pausado.
- **Documentos afetados**: `AGENTS.md`, `CLAUDE.md`, `.claude/rules/*`, `.claude/settings.json`, `docs/guia-trabalho-com-agente.md` (criados)
- **ADR**: —
- **Substitui**: —

### D-002 — Decisões da entrevista de requisitos que divergiram da recomendação

- **Data**: 2026-09-12
- **Status**: aceita
- **Decisor**: humano
- **Contexto**: `requisitos.md` nasceu de uma entrevista estruturada (≈40 decisões, todas refletidas no documento). Registram-se aqui apenas as que o humano tomou **contra a recomendação do agente**, para que o motivo não se perca e não sejam "corrigidas" por engano em sessões futuras.
- **Opções consideradas / Decisão**:
  1. **Locking otimista (`@Version`) para o saldo** em vez de `UPDATE … WHERE balance >= qty` (recomendado por ser mais simples e sem retry). Motivo: demonstrar domínio de JPA/ORM. Custo aceito: retry no consumidor em `OptimisticLockException`. → ADR-008.
  2. **Apache Kafka** em vez de RabbitMQ (recomendado pela leveza e DLQ nativa). Motivo: relevância em vagas e log durável/replay. Custo aceito: stack mais pesada no Compose, DLT manual. → ADR-006.
  3. **Keycloak (OIDC)** em vez de nenhuma autenticação (recomendado para reduzir atrito do avaliador). Motivo: demonstrar Spring Security/OAuth2 ponta a ponta. Custo aceito: +1 container, realm a manter. → ADR-013.
  4. **Client credentials** para Faturamento → Estoque em vez de propagar o token do usuário (recomendado pela simplicidade). Motivo: padrão máquina-a-máquina, permite chamadas fora de contexto de usuário (jobs). → ADR-013.
  5. **Cadastro completo de clientes** em vez de campo de texto na nota (recomendado para conter escopo). Motivo: nota fiscal realista e mais telas Angular. Custo aceito: mais um agregado e CRUD.
- **Consequências**: ver cada item; todas já incorporadas em `requisitos.md` e `modelo-de-dados.md`.
- **Y-statement**: No contexto de um portfólio, diante da tensão entre simplicidade e demonstração de competências, decidimos privilegiar tecnologias de maior visibilidade no mercado (Java, Kafka, Keycloak, JPA) para maximizar o sinal a recrutadores, aceitando uma stack mais pesada e mais código.
- **Documentos afetados**: `requisitos.md` (§8.1, §8.10, §8.11, §14) — já refletidos
- **ADR**: ADR-006, ADR-008, ADR-013 (a escrever na F2)
- **Substitui**: —

### D-003 — Sem funcionalidade de IA no produto

- **Data**: 2026-09-12
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: durante a entrevista de requisitos avaliou-se incluir uma funcionalidade baseada em LLM para ampliar o alcance do portfólio. O custo seria uma dependência externa (chave de API), variabilidade de comportamento em demonstrações e esforço deslocado do foco do projeto.
- **Opções consideradas**: 1) geração de descrição de produto no cadastro, via API de LLM com Spring AI (recomendada: escopo pequeno, visível, desligável sem chave); 2) assistente de criação de nota em linguagem natural com *tool use* consultando produtos (mais impressionante, mais complexo e propenso a erro); 3) resumo/insights de estoque baixo (opera sobre dados agregados); 4) nenhuma funcionalidade de IA.
- **Decisão**: (4). O projeto demonstra Angular, Java e arquitetura de microsserviços; IA fica registrada como evolução futura no README.
- **Consequências**: + escopo contido e reproduzível sem chaves externas; + nenhuma variabilidade não determinística nas demonstrações. − perde-se uma demonstração de integração com LLM (pode ser adicionada depois como feature isolada no `stock-service`).
- **Y-statement**: No contexto de um portfólio focado em Angular, Java e microsserviços, diante da tentação de ampliar o escopo com IA, decidimos não incluir funcionalidade de LLM para manter o foco e a reprodutibilidade, aceitando abrir mão desse sinal adicional.
- **Documentos afetados**: `requisitos.md` §2.7 (fora de escopo)
- **ADR**: —
- **Substitui**: —

### D-004 — Bloqueio determinístico de operações git pelo agente

- **Data**: 2026-09-12
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: somente o humano faz commit. A documentação do Claude Code é explícita: instruções em `CLAUDE.md` são conselhos; hooks e regras de permissão são garantias.
- **Opções consideradas**: 1) só instrução escrita; 2) bloquear apenas `commit/push/tag`, permitindo `add/checkout/stash`; 3) bloquear tudo que altera índice, histórico, branches, working tree ou remoto, permitindo leitura.
- **Decisão**: (3). Duas camadas: regras `permissions.deny` em `.claude/settings.json` (prefixos `Bash(git commit *)` etc., também para `PowerShell`) e hook `PreToolUse` (`.claude/hooks/block-git-write.sh`) com regex sobre cada segmento do comando, cobrindo formas como `git -C . push` que as regras de prefixo não pegam. `gh` de escrita (pr create/merge, release, api POST) também bloqueado. Permitidos: `status`, `diff`, `log`, `show`, `blame`, `branch --list`, `stash list`, `remote -v`, `config --get`. Documentos fonte da verdade e `docker-compose.yml` ficam sob regra `ask` (confirmação obrigatória).
- **Consequências**: + impossível o agente commitar por descuido ou por instrução mal interpretada; + revisão humana garantida antes de cada commit. − o humano precisa fazer staging e commit manualmente a cada entrega; − falsos positivos possíveis em comandos exóticos (o hook devolve o motivo e o agente informa).
- **Y-statement**: No contexto de um agente com acesso ao shell, diante do requisito de que apenas o humano altere o histórico git, decidimos bloquear deterministicamente todas as operações de escrita git/gh para garantir revisão humana em cada commit, aceitando o trabalho manual de staging e eventuais falsos positivos.
- **Documentos afetados**: `.claude/settings.json`, `.claude/hooks/block-git-write.sh`, `AGENTS.md` (Limites)
- **ADR**: —
- **Substitui**: —

### D-005 — Identificador de tentativa de impressão (`print_request_id`) e tabela `invoice_debits`

- **Data**: 2026-09-12
- **Status**: aceita (validada pelo humano em 2026-09-12)
- **Decisor**: humano (proposta: agente)
- **Contexto**: `requisitos.md` (RN-17, §6.7) dizia "uma nota só pode ter uma baixa confirmada", com deduplicação por `eventId` e constraint única em `stock_movements(reference_id)`. Ao modelar, dois problemas: (a) notas com vários itens geram várias movimentações com o mesmo `reference_id` — a constraint estava errada; (b) uma nota rejeitada por saldo volta a `OPEN`, é editada e reimpressa — "uma baixa por `invoiceId`" bloquearia a segunda tentativa; e o job de reconciliação (RF-PRT-06) republica o pedido com **novo** `eventId`, escapando da deduplicação por evento.
- **Opções consideradas**: 1) manter dedupe só por `eventId` e constraint por `(reference_id, product_id)` — não resolve (b) nem a republicação; 2) chave de negócio por tentativa: cada `POST /print` gera `printRequestId`, que viaja nos eventos; o Estoque registra o resultado por tentativa em `invoice_debits` (PK `print_request_id`) e reemite o resultado gravado se a mesma tentativa chegar de novo; índice único parcial garante no máximo uma baixa `CONFIRMED` por `invoice_id`; o Faturamento ignora resultados cujo `printRequestId` não seja o corrente; 3) reserva de estoque na criação da nota — muda o domínio (RN-09) e o escopo.
- **Decisão**: (2), aplicada em `modelo-de-dados.md` §4.4, §5.3 e em `requisitos.md` §6.7, RN-17, §8.5, §8.7. Constraint corrigida para `ux_stock_movements_invoice_product (reference_id, product_id) WHERE type = 'INVOICE_DEBIT'`.
- **Consequências**: + idempotência de negócio independente da entrega de mensagens; + reimpressão após rejeição funciona; + reconciliação segura. − uma tabela e um campo a mais; − os eventos carregam `printRequestId` (contrato AsyncAPI).
- **Y-statement**: No contexto da Saga de fechamento, diante de reentregas, republicações e reimpressões após rejeição, decidimos identificar cada tentativa de impressão com `printRequestId` e registrar seu resultado no Estoque, para garantir no máximo uma baixa confirmada por nota sem impedir novas tentativas, aceitando uma tabela e um campo adicionais nos contratos.
- **Documentos afetados**: `modelo-de-dados.md` §4.4, §5.3, Apêndice A · `requisitos.md` §6.7, RN-17, §8.5, §8.7 (já atualizados)
- **ADR**: ADR-009 (idempotência) deve incorporar esta decisão ao ser escrito
- **Substitui**: —

### D-006 — Usuário de auditoria armazena `preferred_username`

- **Data**: 2026-09-12
- **Status**: aceita (validada pelo humano em 2026-09-12; alternativas `sub` e "ambos" rejeitadas)
- **Decisor**: humano (proposta: agente)
- **Contexto**: colunas `created_by`/`updated_by`/`changed_by` precisam identificar o usuário. O JWT do Keycloak oferece `sub` (UUID estável, ilegível) e `preferred_username` (legível, pode mudar se o usuário for renomeado).
- **Opções consideradas**: 1) `preferred_username` — legível no histórico de movimentações e na timeline da nota sem consulta ao Keycloak; instável se renomeado; 2) `sub` — estável; exige resolver nome para exibir; 3) ambos — duas colunas por tabela.
- **Decisão**: (1), por legibilidade nas telas e no PDF; renomeação de usuário é evento raro e sem impacto funcional neste sistema. Já refletido em `modelo-de-dados.md` §2.5.
- **Consequências**: + exibição direta; − histórico mostra o nome antigo se o usuário for renomeado.
- **Y-statement**: No contexto da auditoria de operações, diante da escolha entre identificador estável e nome legível, decidimos armazenar `preferred_username` para exibir o autor sem chamadas ao Keycloak, aceitando inconsistência histórica em caso de renomeação.
- **Documentos afetados**: `modelo-de-dados.md` §2.5 (já reflete a proposta)
- **ADR**: —
- **Substitui**: —

### D-007 — Repositório público contém código, README e documentação de arquitetura; especificação e config do agente ficam locais

- **Data**: 2026-09-12
- **Status**: revogada em 2026-09-12 — `docs/` inteiro, `AGENTS.md` e `CLAUDE.md` passaram a ser versionados e públicos; apenas `.claude/` e `docs/escopo.pdf` permanecem fora do repositório (`.gitignore`, `requisitos.md` §8.3, RNF-DOC-01)
- **Decisor**: humano
- **Contexto**: o humano alterou o `.gitignore` para excluir `docs/`, `.claude/`, `AGENTS.md`, `CLAUDE.md` (e, por engano, o próprio `.gitignore`). `requisitos.md` §7.9 prevê ADRs, diagramas C4 e OpenAPI/AsyncAPI em `docs/` como entregáveis públicos — era preciso decidir o que o repositório público mostra.
- **Opções consideradas**: 1) versionar tudo, inclusive a config do agente e o registro de decisões — mostra o processo, mas expõe o desenvolvimento assistido; 2) versionar `docs/` inteiro e só a config do agente fora — especificação pública; 3) repositório público = código + README + documentação de arquitetura (`docs/adr/`, `docs/architecture/`, `docs/api/`); especificação (`requisitos.md`, `modelo-de-dados.md`), registro de decisões, guia de processo e toda a config do agente permanecem **locais**, ignorados arquivo a arquivo (não a pasta `docs/` inteira, para que os documentos de arquitetura sejam versionados quando forem criados).
- **Decisão**: (3). O `.gitignore` é versionado (removida a linha que o ignorava — sem ele, quem clonar o repositório não teria `target/`, `node_modules/` etc. ignorados). RNF-DOC-02 a 05 permanecem válidos; §8.3 de `requisitos.md` recebe nota de que os arquivos de especificação/processo não são versionados.
- **Consequências**: + o repositório se apresenta como trabalho autoral, com ADRs, C4 e contratos públicos; + os documentos de trabalho continuam sendo a fonte da verdade localmente. − quem avaliar não vê requisitos e modelo de dados completos (o README e os ADRs devem cobrir o essencial); − backup dos documentos locais é responsabilidade do humano (não estão no git).
- **Y-statement**: No contexto de um repositório público de portfólio, diante da escolha entre expor o processo de desenvolvimento assistido e apresentar apenas o resultado, decidimos versionar código, README e documentação de arquitetura, mantendo especificação e configuração do agente locais, para que o repositório seja lido como trabalho autoral, aceitando que os documentos de trabalho fiquem fora do controle de versão.
- **Documentos afetados**: `.gitignore` (atualizado) · `requisitos.md` §8.3 (nota aplicada em 2026-09-12 após confirmação) · `AGENTS.md` (Fluxo git — atualizado)
- **ADR**: —
- **Substitui**: —

### D-008 — Versões da plataforma: Spring Boot 4.1, Java 21, `groupId` `dev.eliascosta.invoice`

- **Data**: 2026-09-13
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: F1-01 (bootstrap do build) exige fixar as versões da plataforma (premissa P5 de `requisitos.md`: "última estável/LTS disponível compatível com as escolhas deste documento"). O documento (§1, §2.6 C1, §8.1, §14) dizia "Spring Boot 3.x", mas em 2026-09-13 o suporte OSS da linha 3.5 já havia terminado (2026-06-30; último patch 3.5.16). Linhas ativas: 4.0.8 (OSS até 2026-12-31) e 4.1.1 (lançada 2026-08-20, OSS até 2027-07-31); Spring Cloud 2025.1.3 (Oakwood) é compatível com Boot 4.0.x e 4.1.x. Também faltava definir o `groupId`/pacote base (`.claude/rules/backend-java.md` usa `dev.<autor>.invoice.<servico>` sem definir `<autor>`).
- **Opções consideradas**:
  1. **Spring Boot 4.1.1** — última estável, maior janela de suporte OSS, Spring Framework 7 / Jakarta EE 11 / Hibernate 7 / Jackson 3; custo: starters renomeados (`spring-boot-starter-webmvc`, `-flyway`, `-webmvc-test`…), `@MockitoBean` no lugar de `@MockBean`, menos exemplos na internet; exige atualizar §8.1, `AGENTS.md` e rules.
  2. Spring Boot 4.0.8 — mesma geração, mas OSS termina em 2026-12-31, forçando migração no meio da F2.
  3. Spring Boot 3.5.16 — mantém o documento como está e o ecossistema mais conhecido; custo: linha sem suporte OSS, sem correções de segurança — sinal ruim em portfólio.
  - Java: **21** (documentado em §8.1, RNF-RUN-02, plano F1-13; `JAVA_HOME` da máquina; LTS mais exigido em vagas) vs 25 (LTS mais recente; exigiria alterar documentos e imagens Docker, e avaliadores com JDK 21 não compilariam).
  - `groupId`: **`dev.eliascosta.invoice`** (convenção já escrita nas rules) vs `io.github.<usuário>.invoice` vs `br.com.eliascosta.invoice`.
- **Decisão**: (1) Spring Boot **4.1.1** com Spring Cloud **2025.1.3**; Java **21** (`maven.compiler.release=21`); Maven **3.9.16** via wrapper 3.3.4 (`only-script`); `groupId` **`dev.eliascosta.invoice`**, pacote base `dev.eliascosta.invoice.<servico>`. Demais versões de build fixadas no parent POM (Spotless 3.10.2 + google-java-format 1.36.1, JaCoCo 0.8.15, Surefire/Failsafe 3.6.0, MapStruct 1.6.3). Angular: major corrente (22) a fixar em F1-24; PostgreSQL 16, Kafka (KRaft) e Keycloak 26 permanecem como documentados, com tags de imagem fixadas em F1-05/F2-01. Detalhes em ADR-001.
- **Consequências**: + plataforma suportada durante toda a vida prevista do projeto (F1–F3); + demonstra domínio da geração atual do Spring; + `groupId` coerente com as rules. − `requisitos.md` (§1, §2.6 C1, §8.1, §14), `AGENTS.md` e `.claude/rules/backend-java.md` atualizados de "Spring Boot 3" para "Spring Boot 4"; − código e testes seguem as convenções do Boot 4 (starters modulares, `@MockitoBean`, Jackson 3 em `tools.jackson`), a observar nas tarefas seguintes.
- **Y-statement**: No contexto do bootstrap de um portfólio em 2026-09, diante do fim do suporte OSS do Spring Boot 3.5 e da premissa de fixar a última estável compatível, decidimos Spring Boot 4.1.1 + Java 21 + `dev.eliascosta.invoice` para maximizar suporte e sinal de atualidade, aceitando a atualização dos documentos e as diferenças de API da geração 4.
- **Documentos afetados**: `requisitos.md` §1 (tabela de capa), §2.6 C1, §8.1, §14 ADR-001 (atualizados em 2026-09-13 após confirmação) · `AGENTS.md` (descrição) · `.claude/rules/backend-java.md` (título) · `docs/adr/0001-versoes-da-plataforma.md` (criado)
- **ADR**: ADR-001
- **Substitui**: —

### D-009 — Subclasse genérica `InvalidRequestException` (400) na hierarquia de erros do `common`

- **Data**: 2026-09-13
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: F1-02 define a hierarquia `DomainException` + subclasses genéricas previstas na Entrega (`NotFoundException` 404, `ConflictException` 409, `InvalidStateException` 409, `BusinessRuleException` 422, `UpstreamUnavailableException` 503); o status HTTP é decidido pelo `@RestControllerAdvice` a partir da subclasse, e o domínio não conhece HTTP. O catálogo `requisitos.md` §8.8 tem dois erros **400** que nascem de regra de negócio, não de Bean Validation (`field-immutable` — tentativa de alterar `code`/`document`; `duplicate-invoice-item` — RN-08), e nenhuma subclasse prevista mapeia para 400.
- **Opções consideradas**: 1) sexta subclasse `InvalidRequestException` → 400 — catálogo coberto, status continua só no advice; custo: uma classe além da Entrega; 2) manter as cinco e tratar esses casos como `validation-error` via constraints customizadas — sem classe nova, mas os slugs `field-immutable`/`duplicate-invoice-item` deixariam de existir (revogar linhas do catálogo); 3) `DomainException` carrega o status HTTP (`int`) — qualquer serviço define qualquer status sem subclasse, mas conhecimento HTTP entra no domínio, contra a arquitetura hexagonal.
- **Decisão**: (1). Hierarquia fechada com seis subclasses genéricas; o mapa classe → status vive exclusivamente em `ProblemDetailExceptionHandler`. As exceções específicas dos serviços (`ProductCodeAlreadyExistsException`, `InvalidInvoiceStatusException`, …) estendem a subclasse genérica correspondente e informam o slug do catálogo; `field-immutable` (F1-09/F1-17) e `duplicate-invoice-item` (F1-19) estenderão `InvalidRequestException`.
- **Consequências**: + todas as linhas do catálogo §8.8 têm uma subclasse genérica correspondente; + domínio sem dependência de HTTP; − uma classe além da Entrega original de F1-02.
- **Y-statement**: No contexto do catálogo de erros RFC 9457, diante de erros 400 que não vêm de Bean Validation, decidimos adicionar `InvalidRequestException` à hierarquia genérica para manter o status HTTP fora do domínio, aceitando uma subclasse a mais.
- **Documentos afetados**: — (§8.8 já prevê os slugs) · plano F1-02 (Entrega ampliada, registrada no campo **Registro**)
- **ADR**: ADR-014 (a escrever na F2, deve incorporar esta decisão)
- **Substitui**: —

### D-010 — Origem do `traceId` no `ProblemDetail` antes do tracing distribuído

- **Data**: 2026-09-13
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: `requisitos.md` §8.8 e RNF-OBS-05 exigem `traceId` em todo `ProblemDetail` (RF-RES-01 CA2 o exibe na UI). Micrometer Tracing só entra em F2-08 e o gateway só passa a emitir `X-Trace-Id` em F1-22; F1-02 precisava definir de onde o advice obtém o valor nesta fase.
- **Opções consideradas**: 1) MDC `traceId` → header `X-Trace-Id` da requisição → omitir a propriedade — nunca inventa valor, F2-08 encaixa sem alterar o advice; 2) gerar um UUID por erro quando não houver — sempre presente, mas não correlaciona com log/trace nenhum (sinal falso); 3) omitir até F2-08 — mais simples, mas RF-RES-01 CA2 e RNF-OBS-05 sem base até a F2.
- **Decisão**: (1), via `TraceIdResolver` no módulo `common`: lê a chave `traceId` do MDC (que o Micrometer Tracing popula em F2-08), senão o header `X-Trace-Id` da requisição (F1-22), senão a propriedade `traceId` é omitida do `ProblemDetail`.
- **Consequências**: + F2-08 não altera o advice; + correlação via header já funciona a partir de F1-22; − até F1-22, respostas obtidas diretamente dos serviços (sem gateway) não trazem `traceId`.
- **Y-statement**: No contexto de um `ProblemDetail` que deve trazer `traceId` antes de existir tracing, diante do risco de inventar um valor sem correlação, decidimos resolver MDC → header → ausente para que a propriedade só apareça quando tiver significado, aceitando sua ausência temporária fora do gateway.
- **Documentos afetados**: —
- **ADR**: ADR-014
- **Substitui**: —

### D-011 — Erros fora do catálogo §8.8: violação de integridade e erros de protocolo HTTP

- **Data**: 2026-09-13
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a Entrega de F1-02 manda mapear `DataIntegrityViolationException` → 409/422, mas o catálogo §8.8 não tinha slug para violação de constraint de banco não tratada pela aplicação (é rede de segurança: unicidade deve ser detectada antes e virar a `ConflictException` específica — `product-code-already-exists`, `customer-document-already-exists`). Além disso, o `ResponseEntityExceptionHandler` do Spring já trata erros de protocolo HTTP (404 sem rota, 405, 406, 415) que também não estão no catálogo.
- **Opções consideradas** — integridade: 1) dois slugs novos discriminados por SQLState PostgreSQL (`unique-constraint-violation` 409 para `23505`; `data-integrity-violation` 422 para `23503`/`23514`/`23502` e demais); 2) um slug `data-integrity-violation` com dois status (contra a prática do RFC 9457); 3) sempre 409 sem inspecionar SQLState (violação de CHECK apareceria como conflito). Protocolo: a) manter o `ProblemDetail` padrão do Spring (`type` `about:blank`, permitido pelo RFC 9457) enriquecido com `traceId`/`timestamp`; b) slug genérico `http-error`; c) mapear tudo para `validation-error` (semântica incorreta para 405/415).
- **Decisão**: (1) + (a). Duas linhas adicionadas ao catálogo §8.8 (`unique-constraint-violation` 409, `data-integrity-violation` 422), com a observação de que são rede de segurança. Erros de protocolo mantêm o `ProblemDetail` do Spring com `about:blank`; erros 400 de **formato** tratados pelo `ResponseEntityExceptionHandler` (JSON ilegível, tipo de parâmetro errado, parâmetro obrigatório ausente) usam `validation-error`, como já previa a linha "Bean Validation / formato".
- **Consequências**: + todo erro de banco não previsto tem status coerente com a causa; + o catálogo continua sendo a lista dos erros de negócio; − duas linhas novas em §8.8; − 405/415 respondem `about:blank` (o frontend trata por status, RF-RES-01).
- **Y-statement**: No contexto de erros que escapam da aplicação (constraints de banco, protocolo HTTP), diante de um catálogo pensado para erros de negócio, decidimos discriminar violações de integridade por SQLState em dois slugs e manter o padrão do Spring para erros de protocolo, para dar status coerente sem inflar o catálogo, aceitando `about:blank` nesses casos raros.
- **Documentos afetados**: `requisitos.md` §8.8 (duas linhas adicionadas em 2026-09-13 após confirmação)
- **ADR**: ADR-014
- **Substitui**: —

### D-012 — Escopo da `Idempotency-Key`: rota é o path real da requisição, não o padrão do handler

- **Data**: 2026-09-13
- **Status**: aceita
- **Decisor**: agente (trivial, informado no plano de F1-03)
- **Contexto**: `modelo-de-dados.md` §6.3 define `idempotency_keys.route` como "método + rota (`POST /invoices`)" e o `request_hash` como hash **do corpo**. Para `POST /invoices/{id}/print` o corpo é vazio: se `route` fosse o padrão do handler (`POST /invoices/{id}/print`), a mesma chave reenviada para **outra** nota teria rota e hash iguais e receberia, como replay, a resposta da primeira nota.
- **Opções consideradas**: 1) `route` = método + path real da requisição (`POST /invoices/3fa8…/print`), hash só do corpo — path variables discriminam naturalmente; 2) `route` = padrão do handler e hash sobre path + corpo — contraria a definição de `request_hash` no modelo; 3) `route` = padrão e ignorar o problema — incorreto.
- **Decisão**: (1). `route` armazena `<MÉTODO> <requestURI sem query string>`; chave reutilizada em path diferente responde `422 idempotency-key-payload-mismatch`, como já previa §6.3 para "route diferente". O padrão de handler não é usado.
- **Consequências**: + correto para ações sem corpo (`/print`, `/cancel`, `/reactivate`); + nenhuma mudança de schema (`route varchar(200)` comporta o path com UUID). − reenvio da mesma chave para outro recurso é rejeitado com 422 em vez de executado — comportamento desejado.
- **Y-statement**: No contexto de ações `POST` sem corpo identificadas apenas pelo path, diante do risco de um replay devolver a resposta de outro recurso, decidimos escopar a chave pelo path real da requisição para que a idempotência seja por recurso, aceitando que a mesma chave nunca sirva para dois recursos.
- **Documentos afetados**: — (§6.3 já diz "método + rota"; o exemplo `POST /invoices` continua válido)
- **ADR**: ADR-009 (idempotência) deve incorporar esta decisão ao ser escrito
- **Substitui**: —

### D-013 — Chave de idempotência `IN_FLIGHT` órfã permanece 409 até expirar

- **Data**: 2026-09-13
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: RN-16 e `modelo-de-dados.md` §6.3 dizem "chave em processamento → 409". Se o serviço cair (ou for reiniciado) entre o `INSERT (IN_FLIGHT)` e a conclusão, a linha fica `IN_FLIGHT` sem ninguém para completá-la ou removê-la; os documentos não dizem o que acontece com reenvios dessa chave.
- **Opções consideradas**: 1) nenhum tratamento especial: a chave responde 409 até o TTL de 24 h; o cliente gera nova chave para nova tentativa (o frontend só reutiliza a chave em retries automáticos, §8.9); 2) timeout de in-flight configurável (ex.: 60 s) após o qual um novo claim retoma a chave e reexecuta — recupera de crash sem nova chave, mas arrisca execução dupla quando a original só está lenta (Estoque com timeout + retry + circuit breaker pode passar de 10 s).
- **Decisão**: (1). Chave órfã fica `IN_FLIGHT` até `expires_at`; o claim atômico só reaproveita linhas expiradas. Zero risco de execução dupla; comportamento idêntico ao descrito nos documentos.
- **Consequências**: + semântica simples e segura; + nenhum parâmetro novo. − após um crash, aquela chave específica fica inutilizável por até 24 h (o usuário recarrega o formulário e recebe nova chave).
- **Y-statement**: No contexto de uma chave `IN_FLIGHT` deixada por um crash, diante da escolha entre recuperação automática e segurança contra execução dupla, decidimos manter o 409 até a expiração para nunca executar duas vezes, aceitando que a chave fique presa até 24 h.
- **Documentos afetados**: —
- **ADR**: ADR-009 (idempotência) deve incorporar esta decisão ao ser escrito
- **Substitui**: —

### D-014 — Resposta replayada pela idempotência é o mesmo documento JSON, não os mesmos bytes

- **Data**: 2026-09-13
- **Status**: aceita
- **Decisor**: agente (trivial, informado no relatório de F1-03)
- **Contexto**: RN-16 diz "mesma chave + mesmo payload → mesma resposta". `modelo-de-dados.md` §6.3 armazena o corpo em `response_body jsonb`. O `jsonb` do PostgreSQL guarda o documento decomposto e o devolve renormalizado: espaços após `:` e `,`, chaves reordenadas (por tamanho, depois bytes) e duplicatas removidas. O IT de F1-03 mostrou que o replay de `{"id":"…","name":"…"}` volta como `{"id": "…", "name": "…"}` e que um `ProblemDetail` volta com as chaves em outra ordem.
- **Opções consideradas**: 1) aceitar igualdade **semântica**: o replay é o mesmo documento JSON (mesmos campos e valores), sem garantir bytes, ordem de chaves ou espaçamento; 2) trocar a coluna para `json` (preserva o texto) — altera o schema documentado e perde indexação/validação do `jsonb`; 3) guardar o corpo como string JSON escapada dentro do `jsonb` — preserva bytes, mas anula o propósito do tipo e dobra o escape.
- **Decisão**: (1). Nenhum cliente JSON depende de ordem de chaves ou espaçamento; testes comparam árvores JSON, não texto. Sem mudança de schema.
- **Consequências**: + schema e semântica do modelo mantidos; + testes robustos a formatação. − uma comparação byte a byte de replay (ex.: `diff` de `curl` em script de demonstração) precisa passar por `jq -S` ou equivalente.
- **Y-statement**: No contexto do replay de respostas armazenadas em `jsonb`, diante da renormalização feita pelo PostgreSQL, decidimos definir "mesma resposta" como igualdade de documento JSON para manter o schema documentado, aceitando que bytes, ordem de chaves e espaçamento possam diferir.
- **Documentos afetados**: — (RN-16 permanece válida com esta leitura)
- **ADR**: ADR-009 (idempotência) deve registrar esta nuance
- **Substitui**: —

### D-015 — Evento da outbox é abandonado após N falhas definitivas de publicação (coluna `failed_at`)

- **Data**: 2026-09-13
- **Status**: aceita
- **Decisor**: humano (contra a recomendação do agente na primeira opção; detalhamento proposto pelo agente)
- **Contexto**: F1-04 implementa o `OutboxPublisher` (RNF-ARC-05, §8.11). `modelo-de-dados.md` §6.1 prevê `attempts` e `last_error`, mas nenhum documento fixa limite de tentativas nem o que acontece com um evento cuja publicação falha repetidamente; o schema de A.3 não tinha estado terminal. Com o poller a 500 ms e o lote interrompido na primeira falha (para preservar a ordem por chave exigida em §8.7), uma linha que nunca publica bloquearia as seguintes indefinidamente; por outro lado, o cliente Kafka distingue erros transitórios (`RetriableException`, timeout de ack — broker fora, líder em eleição) de erros definitivos (`RecordTooLargeException`, `InvalidTopicException`, autorização), e abandonar eventos durante uma queda do broker anularia a garantia da outbox (RNF-RES-05).
- **Opções consideradas**: 1) retentar para sempre — sem mudança de schema, nenhum evento perdido, visibilidade por `attempts`/`last_error`/métrica (recomendação inicial do agente); custo: uma falha permanente bloqueia a fila até intervenção manual; 2) desistir após N falhas de qualquer natureza — simples, mas uma queda do Kafka de ≈ N × timeout descarta eventos; 3) desistir após N falhas **definitivas** (não-`RetriableException`, não-timeout), marcando a linha com coluna nova `failed_at`; falhas transitórias incrementam `attempts`/`last_error` mas nunca abandonam; 4) sem coluna, abandono implícito por `attempts >= max` — estado invisível e sensível a mudança de configuração.
- **Decisão**: (3). `outbox_events` ganha `failed_at timestamptz NULL` e `ck_outbox_events_terminal CHECK (published_at IS NULL OR failed_at IS NULL)`; o índice parcial passa a `WHERE published_at IS NULL AND failed_at IS NULL`. O poller só enxerga linhas com ambos nulos; após `invoice.outbox.publisher.max-attempts` (padrão **5**, simétrico a RNF-RES-02) falhas cuja última causa é definitiva, grava `failed_at` e segue para a próxima linha. Métricas: `outbox_pending_events` (ignora abandonados) e `outbox_failed_events`. Reprocessamento é manual: `UPDATE outbox_events SET failed_at = NULL, attempts = 0 WHERE id = …`. Linhas abandonadas não são removidas pelo job de limpeza (evidência para diagnóstico).
- **Consequências**: + a fila nunca fica presa por um evento impublicável; + indisponibilidade do broker continua sem perda; + estado explícito, consultável e observável. − uma coluna, uma constraint e um índice alterados em A.3 (F1-06/F1-14 usam a DDL atualizada); − classificação de erro depende da hierarquia do cliente Kafka (erro não classificado como `RetriableException` conta como definitivo); − reprocessar exige SQL manual (endpoint administrativo fica como evolução).
- **Y-statement**: No contexto do poller da outbox, diante de eventos que nunca poderão ser publicados versus quedas transitórias do broker, decidimos abandonar um evento apenas após N falhas definitivas, marcando-o em `failed_at`, para nunca travar a fila nem perder eventos numa indisponibilidade, aceitando uma coluna a mais e o reprocessamento manual.
- **Documentos afetados**: `modelo-de-dados.md` §6.1, §12, Apêndice A.3 · `requisitos.md` §8.11, RNF-OBS-03 (atualizados em 2026-09-13 após confirmação)
- **ADR**: ADR-007 (outbox com poller) deve incorporar esta decisão ao ser escrito
- **Substitui**: —

### D-016 — `BusinessRuleException` em listener Kafka: não-retentável, vai direto ao DLT

- **Data**: 2026-09-13
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: `requisitos.md` §8.11 diz que `BusinessRuleException` é marcada como *not retryable* no `DefaultErrorHandler` — no Spring Kafka isso significa pular o backoff e entregar imediatamente ao recoverer (DLT). RNF-RES-02 diz que "exceções de negócio não vão para DLT — geram evento `rejected`". As duas frases descrevem camadas diferentes: o consumidor (F1-11/F1-20) trata a regra de negócio e grava o evento `rejected` na outbox, então a exceção nunca deveria chegar ao error handler; faltava definir o que acontece se chegar.
- **Opções consideradas**: 1) `addNotRetryableExceptions(BusinessRuleException.class)` → uma tentativa → `<topic>.DLT` — leitura literal de §8.11, visibilidade em caso de bug; 2) recoverer customizado que só loga e confirma o offset — leitura literal de RNF-RES-02, mas um bug no consumidor perde o evento sem rastro além do log; 3) tratar como qualquer exceção (5 tentativas + DLT) — contraria §8.11 e desperdiça ≈ 15 s de backoff numa exceção determinística.
- **Decisão**: (1). Regra para os consumidores: capturar a regra de negócio dentro do use case e produzir `rejected`; `BusinessRuleException` que escapa é bug e aparece no DLT sem retentativas. RNF-RES-02 permanece válido nessa leitura.
- **Consequências**: + sem perda silenciosa; + sem backoff inútil. − o DLT pode receber eventos que, a rigor, deveriam ter virado `rejected` — sinal de bug a corrigir.
- **Y-statement**: No contexto do tratamento de erros dos consumidores, diante da ambiguidade entre "não-retentável" e "não vai para DLT", decidimos enviar exceções de negócio que escapem diretamente ao DLT para ter visibilidade de bugs, aceitando que o DLT sirva também como alarme de consumidor mal implementado.
- **Documentos afetados**: — (RNF-RES-02 e §8.11 permanecem válidos com esta leitura)
- **ADR**: ADR-006 (Kafka) deve registrar esta nuance
- **Substitui**: —

### D-017 — Tópicos Kafka criados pelo `KafkaAdmin` a partir de `invoice.kafka.topics`

- **Data**: 2026-09-13
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: `requisitos.md` §8.7 fixa 3 partições para `stock.debit-*` e 1 para `*.DLT`; sem criação explícita o broker auto-cria com 1 partição. A Entrega de F1-04 cita `KafkaAdmin` na configuração base, mas não dizia onde os tópicos são declarados.
- **Opções consideradas**: 1) lista em propriedades no `common` (`invoice.kafka.topics[].{name,partitions}` + `invoice.kafka.dead-letter.partitions`) convertida em bean `NewTopics`; cada serviço declara no `application.yml`; 2) beans `NewTopic` em cada serviço (F1-11/F1-20) — duplicação e sem teste em F1-04; 3) container de init no Compose — ITs e execução local sem os tópicos corretos.
- **Decisão**: (1). Para cada tópico listado o `KafkaAdmin` do Boot cria `<name>` com as partições indicadas e `<name>.DLT` com `dead-letter.partitions` (padrão 1); criação é idempotente (só cria o que falta), então ambos os serviços podem declarar a lista completa. Fator de replicação fica no padrão do broker (1 no Compose).
- **Consequências**: + declarativo e testado no IT do `common`; + F1-06/F1-14 só precisam de YAML. − mais uma propriedade a documentar; − `KafkaAdmin` com `fail-fast=false` (padrão) apenas avisa se o broker estiver fora na subida (RNF-RES-05) e cria os tópicos na próxima oportunidade.
- **Y-statement**: No contexto da criação dos tópicos com o número de partições do contrato, diante de auto-criação com 1 partição, decidimos declará-los por propriedade no `common` e deixar o `KafkaAdmin` criá-los para manter contrato e código no mesmo lugar, aceitando uma propriedade adicional.
- **Documentos afetados**: —
- **ADR**: ADR-006
- **Substitui**: —

### D-018 — Bancos e Kafka publicam portas apenas em loopback; sem perfil `dev` no Compose

- **Data**: 2026-09-13
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: `requisitos.md` §8.13 dizia que bancos e Kafka "não expõem portas por padrão exceto para desenvolvimento (`ports` sob perfil `dev`)". O Docker Compose não permite condicionar `ports` a um perfil (perfis selecionam serviços inteiros), e as tarefas F1-06/F1-09 precisam de acesso do host (`./mvnw spring-boot:run` com perfil `local`, clientes SQL, inspeção do Kafka). Era preciso escolher o mecanismo real.
- **Opções consideradas**: 1) um único `docker-compose.yml` publicando as portas ligadas a `127.0.0.1` (`127.0.0.1:5433`, `127.0.0.1:5434`, `127.0.0.1:9092`) — simples, um arquivo, nunca acessível fora da máquina; 2) arquivo base sem `ports` + `docker-compose.override.yml` versionado (carregado automaticamente) — idiomático, mas o padrão continua exposto e há um arquivo a mais; 3) `docker-compose.dev.yml` opt-in via `-f` ou `COMPOSE_FILE` no `.env` — cumpre a frase ao pé da letra, mas alonga os comandos ou depende do `.env`, menos óbvio para quem clona.
- **Decisão**: (1). A propriedade de segurança pretendida por §8.13 (não expor bancos e broker à rede) é obtida pelo *bind* em loopback; o Kafka ganha dois listeners (`INTERNAL://kafka:9092` na rede `internal`, `EXTERNAL://localhost:9092` publicado no host a partir da porta 9094 do container). §8.13 é reescrito para descrever isso.
- **Consequências**: + um arquivo, comportamento único para avaliador e desenvolvedor; + `spring-boot:run` e clientes SQL funcionam sem passos extras. − não existe forma "fechada" da stack (irrelevante: P1 diz que não há deploy público); − o texto de §8.13 muda.
- **Y-statement**: No contexto de uma stack local sem deploy público, diante da impossibilidade de condicionar `ports` a perfis do Compose, decidimos publicar as portas de bancos e Kafka apenas em `127.0.0.1` num único arquivo, para manter simplicidade e acesso de desenvolvimento, aceitando que a stack nunca rode "fechada".
- **Documentos afetados**: `requisitos.md` §8.13 (reescrito em 2026-09-13 após confirmação)
- **ADR**: —
- **Substitui**: —

### D-019 — Imagem `apache/kafka-native:4.2.1` com healthcheck por probe `ApiVersions` e volume inicializado por `kafka-init`

- **Data**: 2026-09-13
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: ADR-001 deixou a tag da imagem do Kafka para a infra (F1-05). Os ITs do `common` (F1-04) já usam `apache/kafka-native:4.2.1`. RNF-RES-06 exige `healthcheck` real (os serviços dependerão de `kafka` `healthy` para o `KafkaAdmin` criar os tópicos com as partições de §8.7 — D-017). Verificado empiricamente: a imagem nativa não traz os scripts CLI (`kafka-topics.sh`, `kafka-broker-api-versions.sh`), tem `bash`/`nc`/`wget`, fica `RUNNING` em < 1 s; um teste de porta (`nc -z`) dá falso positivo porque o broker abre o socket antes de habilitar o processamento de requisições; um probe de protocolo `ApiVersions` (api_key 18, v0) via `nc` só recebe resposta quando o broker está servindo. Também verificado: a imagem roda como `appuser` (uid 1000) e um volume nomeado montado em caminho inexistente na imagem nasce `root:root` → `Permission denied` ao formatar o storage.
- **Opções consideradas**: 1) `apache/kafka-native:4.2.1` — igual aos ITs, ~140 MB, ~150 MB de RAM, subida < 1 s; healthcheck por script `infra/kafka/healthcheck.sh` (probe `ApiVersions`); 2) `apache/kafka:4.2.1` (JVM) — CLI completa e healthcheck legível com `kafka-broker-api-versions.sh`; custo: ~400 MB de imagem, ~700 MB de RAM, 5–10 s de subida, cada probe sobe uma JVM. Para o volume: a) serviço `kafka-init` (mesma imagem, `user: "0:0"`, `chown 1000:1000`) com `depends_on: condition: service_completed_successfully`; b) rodar o broker como root — contraria o espírito de RNF-RUN-03; c) sem volume — perde mensagens em voo num `docker compose down` (exatamente o que outbox + persistência devem evitar).
- **Decisão**: (1) + (a). Healthcheck: `bash /healthcheck.sh` (montado de `infra/kafka/healthcheck.sh`, sem depender de bit de execução), intervalo 5 s. Dados em `KAFKA_LOG_DIRS=/var/lib/kafka/data` no volume `kafka-data`; `CLUSTER_ID` fixo para o `kafka-storage format` ser determinístico. Auto-criação de tópicos permanece no padrão do broker (habilitada), como pressupõem D-017 e o Registro de F1-04.
- **Consequências**: + mesma versão de broker em teste e execução; + subida quase instantânea (RNF-RUN-04); + healthcheck que reflete prontidão real. − inspeção de tópicos só pelo Kafka UI (perfil `tools`) ou por clientes externos; − um serviço auxiliar (`kafka-init`) e um script no repositório; − a imagem nativa é marcada como experimental pelo projeto Kafka (aceitável para ambiente local).
- **Y-statement**: No contexto da infra local, diante de uma imagem sem CLI mas muito mais leve e já usada nos testes, decidimos fixar `apache/kafka-native:4.2.1` com um probe de protocolo como healthcheck e um init de volume, para ter subida rápida e ordenação confiável de dependências, aceitando a ausência de ferramentas de linha de comando no container.
- **Documentos afetados**: `requisitos.md` §8.3 (árvore `infra/kafka/`, atualizada em 2026-09-13 após confirmação)
- **ADR**: ADR-001 (tag registrada aqui; o ADR permanece imutável)
- **Substitui**: —

### D-020 — Kafka UI: `ghcr.io/kafbat/kafka-ui:v1.5.0` (fork mantido)

- **Data**: 2026-09-13
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: §8.2 e RNF-RUN-01 preveem "Kafka UI" no perfil `tools` (8090) sem indicar a imagem. O projeto original `provectuslabs/kafka-ui` não recebe versões desde v0.7.2 (2024-04-10); o fork `kafbat/kafka-ui` é o mantido (v1.5.0 em 2026-04-20), com a mesma interface e as mesmas variáveis (`KAFKA_CLUSTERS_0_*`), e suporta Kafka 4.x/KRaft.
- **Opções consideradas**: 1) `ghcr.io/kafbat/kafka-ui:v1.5.0`; 2) `provectuslabs/kafka-ui:v0.7.2` — nome mais conhecido, no Docker Hub, sem manutenção e sem garantia com Kafka 4.x.
- **Decisão**: (1). Serviço `kafka-ui` no perfil `tools`, rede `internal`, `depends_on: kafka: service_healthy`, porta `127.0.0.1:8090:8080`.
- **Consequências**: + compatível com o broker escolhido; + segurança recebe correções. − imagem no GHCR (não no Docker Hub).
- **Y-statement**: No contexto de uma ferramenta opcional de inspeção, diante de um projeto abandonado e seu fork mantido, decidimos o fork para garantir compatibilidade com Kafka 4.x, aceitando o registro GHCR.
- **Documentos afetados**: —
- **ADR**: ADR-001 (tag registrada aqui)
- **Substitui**: —

### D-021 — Role de aplicação não-superusuário por banco, criada por script de init; variáveis `POSTGRES_*`

- **Data**: 2026-09-13
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a Entrega de F1-05 pede "scripts de init dos bancos (`CREATE DATABASE stock_db/billing_db` + usuários)" e `.env.example` com `POSTGRES_*` (§8.13, RNF-SEC-06), mas nenhum documento fixa nomes de usuários, quem é superusuário nem os nomes das variáveis — e esses nomes serão usados por `application.yml` (F1-06/F1-14) e pelos serviços no Compose (F1-13/F1-21).
- **Opções consideradas**: 1) superusuário `postgres` (`POSTGRES_PASSWORD`, só para administração e init) + roles de aplicação **não-superusuárias** `stock_user`/`billing_user`, owners de `stock_db`/`billing_db`, criadas por um único `infra/postgres/init-db.sh` parametrizado por `APP_DB_NAME/APP_DB_USER/APP_DB_PASSWORD` e montado nos dois containers; 2) usar `POSTGRES_USER`/`POSTGRES_DB` da imagem em cada container (a aplicação roda como superusuário; sem script) — menos peças, mas contraria a Entrega e o princípio de menor privilégio.
- **Decisão**: (1). Nomes dos bancos fixos (`stock_db`, `billing_db`, como no modelo de dados); variáveis: `POSTGRES_PASSWORD`, `POSTGRES_STOCK_USER`, `POSTGRES_STOCK_PASSWORD`, `POSTGRES_BILLING_USER`, `POSTGRES_BILLING_PASSWORD`, com valores de desenvolvimento em `.env.example` e os mesmos valores como default (`${VAR:-…}`) no `docker-compose.yml`, para que `docker compose up --build` funcione sem `.env` (RNF-RUN-01). `pg_trgm` é extensão *trusted* (PG ≥ 13), então o owner do banco executa `V1__extensions` sem ser superusuário — verificado na entrega. Migrações são executadas pelo mesmo usuário da aplicação (Flyway do serviço).
- **Consequências**: + aplicação com menor privilégio; + credenciais por serviço (C3: nenhum serviço acessa o banco do outro); + stack sobe sem passo manual. − um script no repositório; − o superusuário compartilha a senha entre os dois containers (aceitável localmente); − extensões não *trusted* (nenhuma prevista) exigiriam mudança no init.
- **Y-statement**: No contexto de dois bancos PostgreSQL em containers, diante da ausência de definição de usuários e variáveis, decidimos criar por script uma role de aplicação sem privilégios de superusuário por banco e padronizar `POSTGRES_*` com defaults no Compose, para menor privilégio e subida em um comando, aceitando um script e uma senha de superusuário compartilhada.
- **Documentos afetados**: `requisitos.md` §8.3 (árvore `infra/postgres/`, atualizada em 2026-09-13 após confirmação)
- **ADR**: ADR-004 (banco por serviço) pode registrar esta decisão ao ser escrito
- **Substitui**: —

### D-022 — Integração local do Codex ao fluxo de trabalho

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: o projeto já usa Claude Code com `AGENTS.md`, plano de implementação local e controle humano do Git (D-001 e D-004). O humano pediu uma configuração análoga para usar o Codex no mesmo repositório.
- **Opções consideradas**: 1) configuração específica local, como a do Claude Code, exige configuração em cada clone; 2) configuração específica versionada, disponível a cada clone.
- **Decisão**: (1). Abrir a tarefa F0-05 e manter a configuração em `.codex/` e `.agents/skills/`, ambas ignoradas pelo Git. Os agentes compartilham o plano, as instruções e o registro de decisões. O humano autorizou atualizar `requisitos.md` §8.3.
- **Consequências**: + os agentes acompanham o mesmo estado das tarefas e mantêm configurações próprias; − outro clone precisa receber a configuração local separadamente.
- **Y-statement**: No contexto do uso de dois agentes no mesmo repositório, diante do risco de duplicar regras e progresso, decidimos manter as configurações locais e compartilhar as instruções e o plano para facilitar a troca de agente, aceitando configurar cada clone.
- **Documentos afetados**: `AGENTS.md` · `guia-trabalho-com-agente.md` · `requisitos.md` §8.3 · `.gitignore`
- **ADR**: —
- **Substitui**: —

### D-023 — Uso alternado de Claude Code e Codex

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano
- **Contexto**: após a integração local do Codex (D-022), o humano esclareceu como os dois agentes serão usados no mesmo checkout.
- **Opções consideradas**: 1) uso alternado com passagem de contexto pelo plano; 2) trabalho simultâneo com coordenação de arquivos, como previa a primeira versão do guia.
- **Decisão**: (1). O humano usa um agente por vez no repositório. Se trocar de agente durante uma tarefa, o próximo retoma a partir do plano compartilhado e inspeciona as alterações existentes antes de editar.
- **Consequências**: + o plano precisa registrar a passagem de contexto entre sessões; − cada sessão de trabalho começa depois de encerrar a anterior.
- **Y-statement**: No contexto de um checkout compartilhado, diante da necessidade de trocar de agente entre sessões, decidimos usar Claude Code e Codex em sequência para preservar a continuidade da tarefa, aceitando concluir a sessão atual antes de iniciar a próxima.
- **Documentos afetados**: `AGENTS.md` · `guia-trabalho-com-agente.md` · plano local · skill local `$tarefa`
- **ADR**: —
- **Substitui**: —

### D-024 — Shell Angular antes da integração com o Gateway

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a F1-24 agrupava o shell Angular e a integração com o Gateway. O humano quer visualizar a interface mais cedo e aprovou antecipar o shell, com nome e tema definidos.
- **Opções consideradas**: 1) antecipar o shell e manter a integração na posição original do roteiro; 2) entregar toda a F1-24 após o Gateway.
- **Decisão**: (1). Executar F1-24A antes de F1-06 com o workspace e o shell estático da F1-24. Usar “Notas Fiscais” na barra superior, tema claro em azul-petróleo e cinzas neutros, Angular, CLI, Material e CDK em 22.3.0 com Vitest, ESLint e Prettier. A F1-24 passa a depender também da F1-24A e entrega a integração com o Gateway e os componentes compartilhados de API.
- **Consequências**: + o shell pode ser executado e revisado antes dos microsserviços; − os dados e fluxos de negócio chegam nas tarefas de integração e de cada tela.
- **Y-statement**: No contexto do MVP, diante da necessidade de visualizar a interface mais cedo, decidimos antecipar o shell Angular para permitir revisão visual antes do Gateway, aceitando entregar as conexões com a API em etapas posteriores.
- **Documentos afetados**: plano local de implementação (reordenado). `requisitos.md` §9, §11 e `modelo-de-dados.md` permanecem aplicáveis.
- **ADR**: ADR-001 (versão exata registrada aqui, conforme D-008)
- **Substitui**: —

### D-025 — Dependências Maven do `stock-service` na F1-06

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a F1-06 introduz as dependências do serviço para integrar `common`, expor Actuator, configurar `permitAll`, aplicar migrações PostgreSQL e verificar a arquitetura e a subida com o Maven Wrapper.
- **Opções consideradas**: 1) reutilizar o BOM do Spring Boot e centralizar a versão do ArchUnit no POM pai; 2) fixar as versões das dependências diretamente no POM do serviço.
- **Decisão**: usar `common`, `spring-boot-starter-actuator`, `spring-boot-starter-security`, `spring-boot-starter-flyway`, `org.flywaydb:flyway-database-postgresql` e `org.postgresql:postgresql` com escopo `runtime` para o driver. Usar as versões do BOM para as dependências externas gerenciadas. Nos testes, usar `spring-boot-starter-test`, `spring-boot-testcontainers` com `@ServiceConnection`, os módulos JUnit, PostgreSQL e Kafka do Testcontainers, e `com.tngtech.archunit:archunit` com escopo `test`. Gerenciar o ArchUnit em `dependencyManagement` do POM pai com `archunit.version=1.5.1`. Confirmar no relatório do Surefire que `StockArchitectureTest` foi executado. Na F2, trocar `spring-boot-starter-security` por `spring-boot-starter-oauth2-resource-server` para implementar RNF-SEC-02.
- **Consequências**: as versões do serviço seguem o BOM, os testes de arquitetura compartilham uma versão explícita do ArchUnit e o IT de subida usa as conexões fornecidas pelos containers. A F2 requer atualizar o POM e a configuração isolada de segurança.
- **Y-statement**: No contexto do bootstrap do Estoque, diante da necessidade de validar a arquitetura e a aplicação das migrações, decidimos reutilizar as dependências gerenciadas e centralizar a versão do ArchUnit para manter o build reproduzível, aceitando atualizar a dependência de segurança na F2.
- **Documentos afetados**: plano local de implementação (F1-06). `requisitos.md` §7.4, §8.4 e §8.10 permanecem aplicáveis.
- **ADR**: —
- **Substitui**: —

### D-026 — Entrada manual em produto inativo

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: RN-03 proíbe baixar o saldo de produtos inativos. RF-STK-01 prevê entradas e saídas manuais e deixa em aberto a situação de uma entrada em produto inativo.
- **Opções consideradas**: 1) permitir entrada manual com o produto inativo; 2) exigir reativação antes de qualquer entrada.
- **Decisão**: permitir `INBOUND` em produto inativo. A entrada mantém o estado de inativação e registra o novo saldo no histórico. `OUTBOUND` e `INVOICE_DEBIT` exigem produto ativo, conforme RN-03.
- **Consequências**: o usuário pode repor o saldo sem reativar o produto. O saldo fica disponível para baixa após a reativação.
- **Y-statement**: No contexto da reposição de estoque, diante de um produto inativo, decidimos permitir a entrada manual para registrar o saldo recebido, mantendo a restrição de baixa de RN-03.
- **Documentos afetados**: plano local de implementação (F1-07). RF-STK-01 e RN-03 permanecem aplicáveis.
- **ADR**: —
- **Substitui**: —

### D-027 — Limite de saldo na entrada manual

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: `modelo-de-dados.md` §2.3 e §4.2 adotam `integer` para o saldo. RF-STK-01 deixa em aberto como rejeitar uma entrada cujo saldo resultante exceda a capacidade desse tipo.
- **Opções consideradas**: 1) usar `validation-error` (400), já previsto no catálogo; 2) definir um erro de negócio específico (422).
- **Decisão**: rejeitar a entrada que elevaria o saldo acima de `2.147.483.647` com `validation-error`. O saldo permanece intacto e a operação não gera movimentação.
- **Consequências**: a operação informa que a quantidade ultrapassa o limite e preserva o saldo e o histórico. A F1-10 usa o mapeamento existente do `common` para 400.
- **Y-statement**: No contexto da entrada de estoque, diante do limite de `integer`, decidimos rejeitar a quantidade que exceda o saldo representável com `validation-error` para preservar a consistência do agregado e do histórico.
- **Documentos afetados**: plano local de implementação (F1-07). `modelo-de-dados.md` §2.3 e §4.2 e o catálogo de `requisitos.md` §8.8 permanecem aplicáveis.
- **ADR**: —
- **Substitui**: —

### D-028 — MapStruct e testes JPA na F1-08

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano
- **Contexto**: a F1-08 introduz os primeiros mapeamentos de persistência e os testes com `@DataJpaTest`. A partir do JDK 23, a descoberta de processadores no classpath exige configuração explícita para que eles sejam executados.
- **Opções consideradas**: 1) configurar o processador apenas no módulo de Estoque; 2) centralizar o caminho do processador e as opções de geração no plugin de compilação do POM pai.
- **Decisão**: declarar `org.mapstruct:mapstruct` no `stock-service` com a versão 1.6.3 gerenciada pelo POM pai. Configurar `org.mapstruct:mapstruct-processor` em `annotationProcessorPaths` do `maven-compiler-plugin` no POM pai, com versão explícita `${mapstruct.version}` e uso exclusivo como processador. Definir `-Amapstruct.defaultComponentModel=spring` e `-Amapstruct.unmappedTargetPolicy=ERROR` em `compilerArgs`. Usar `spring-boot-starter-data-jpa-test` em escopo `test` com a versão gerenciada pelo BOM. Incluir `org.mapstruct` na regra do `StockArchitectureTest` que protege o domínio de dependências de framework.
- **Consequências**: os módulos herdam o processamento explícito e as mesmas opções de geração. Os mapeadores gerados são componentes Spring e campos de destino esquecidos interrompem a compilação. ArchUnit verifica a independência do domínio em relação ao MapStruct.
- **Y-statement**: No contexto da persistência JPA, diante da necessidade de geração explícita e consistente dos mapeadores, decidimos configurar o processador no POM pai para reproduzir a compilação e detectar omissões nos mapeamentos, com as mesmas opções de geração para todos os módulos.
- **Documentos afetados**: plano local de implementação (F1-08).
- **ADR**: —
- **Substitui**: —

### D-029 — Encerramento da implementação na F1

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano
- **Contexto**: o plano de entrega em `requisitos.md` §11 previa três fases até a `v1.0.0`. A F1 já prevê uma demonstração ponta a ponta do fechamento de notas e da baixa de estoque, com cenários de concorrência, idempotência e recuperação após indisponibilidade do Estoque.
- **Opções consideradas**: 1) implementar F1, F2 e F3, ampliando as capacidades demonstradas e o esforço de implementação. 2) concluir a F1 e apresentar a `v0.1.0`, concentrando o esforço no fluxo principal e na demonstração local.
- **Decisão**: (2). Encerrar a implementação ao concluir a F1 e apresentar a `v0.1.0` como a entrega do portfólio. Para esse objetivo, o custo adicional de F2 e F3 supera o ganho esperado.
- **Consequências**: o encerramento acontece na F1, com a demonstração e o README previstos na F1-30. F2 e F3 ficam como evoluções possíveis fora do escopo da entrega. A `v0.1.0` é uma demonstração local sem autenticação e sem geração de PDF.
- **Y-statement**: no contexto de um projeto de portfólio, diante do custo de implementar as fases adicionais, decidimos encerrar a implementação na F1 e apresentar a `v0.1.0` para demonstrar o fluxo central de ponta a ponta, aceitando deixar as capacidades da F2 e da F3 para possíveis evoluções.
- **Documentos afetados**: plano local de implementação (§2, F1-30, §5 e §6) · `requisitos.md` §11 (alinhamento pendente de confirmação) · `README.md` (previsto na F1-30).
- **ADR**: —
- **Substitui**: —

### D-030 — Starter de testes MVC do Estoque

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a F1-09 exige testes `@WebMvcTest`. O `stock-service` já tem o starter base de testes, e o `common` declara o starter MVC no próprio escopo de teste.
- **Opções consideradas**: 1) usar o mesmo starter no Estoque para exercitar o slice MVC. 2) Revisar a estratégia de testes e usar somente o contexto completo.
- **Decisão**: declarar `spring-boot-starter-webmvc-test` no `stock-service`, com escopo `test` e versão gerenciada pelo BOM do Spring Boot.
- **Consequências**: os testes de contrato HTTP executam com um slice MVC. A dependência é usada durante o build de testes.
- **Y-statement**: No contexto dos testes da API de produtos, diante da necessidade de validar o contrato HTTP em um slice, decidimos usar o starter MVC de testes gerenciado pelo BOM para executar `@WebMvcTest`.
- **Documentos afetados**: plano local de implementação (F1-09).
- **ADR**: —
- **Substitui**: —

### D-031 — Contrato REST de produtos na F1-09

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: `requisitos.md` §8.6 define o prefixo público e a estrutura de paginação. RF-PRD-03 remete ao histórico, e a F1-10 entrega sua rota paginada. Os campos da resposta individual, a lista de campos ordenáveis e o tratamento de `balance` no `PUT` precisavam de definição.
- **Opções consideradas**: 1) preservar o prefixo do Estoque em todo o percurso, usar o endpoint específico para o histórico e explicitar o contrato de produto. 2) Reescrever o prefixo no gateway ou incorporar o histórico no detalhe.
- **Decisão**: expor `/api/stock/products` no `stock-service` e preservar o prefixo no Gateway. Usar `id`, `code`, `description`, `unitPrice`, `balance`, `active` e `version` nas respostas de produto. No lote, usar os seis campos do RF-PRD-06. Consultar o histórico em `GET /api/stock/products/{id}/movements`, da F1-10. Permitir ordenação por `code`, `description`, `unitPrice`, `balance` e `active`. O padrão é `code,asc` e uma ordenação inválida retorna `400`. Se o `PUT` receber `balance`, responder `400 field-immutable`.
- **Consequências**: o `Location` do cadastro pode usar o mesmo caminho acessível pelo serviço e pelo gateway. O cliente faz uma consulta paginada ao abrir o histórico. Alterações de saldo passam pelos casos de uso de movimentação.
- **Y-statement**: No contexto da integração do Estoque com seus consumidores, diante dos detalhes de contrato ainda em aberto, decidimos fixar a rota, os campos e os critérios de edição e ordenação, para que a API direta e a integração usem as mesmas convenções.
- **Documentos afetados**: plano local de implementação (F1-09 e F1-22) · `requisitos.md` §3.2 e §8.6 (detalhamento registrado nesta decisão).
- **ADR**: —
- **Substitui**: —

### D-032 — Auditoria e idempotência HTTP de produtos na F1

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a F1 roda sem autenticação (D-029). `modelo-de-dados.md` §2.5 define a auditoria com usuário autenticado e operações internas. Em `requisitos.md`, RN-16 usa uma formulação geral para POSTs, §8.6 marca só o cadastro entre as rotas de produtos da F1-09 e §8.9 cita UUID v4. O `common` valida o formato UUID.
- **Opções consideradas**: 1) seguir a tabela de §8.6 e reutilizar `anonymous` e a validação existente. 2) Exigir a chave também na reativação ou restringir as chaves a UUID v4.
- **Decisão**: usar `anonymous` na auditoria de operações HTTP de produtos da F1. Entre as rotas da F1-09, exigir `Idempotency-Key` no cadastro, aceitando UUID conforme a validação já implementada no `common`.
- **Consequências**: o cadastro reutiliza o tratamento de repetição do `common`. A reativação pode ser chamada sem a chave. Os registros de auditoria das chamadas ao MVP ficam identificados como anônimos.
- **Y-statement**: No contexto do Estoque sem autenticação, diante da diferença entre as regras gerais e a tabela de endpoints, decidimos adotar a regra explícita da tabela, o formato de chave já validado e uma identidade anônima, para integrar a API ao `common` na F1.
- **Documentos afetados**: plano local de implementação (F1-09) · `requisitos.md` RN-16 e §8.9 · `modelo-de-dados.md` §2.5 (alinhamento textual pendente de confirmação).
- **ADR**: —
- **Substitui**: —

### D-033 — Alinhamento dos documentos ao contrato de produtos

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: D-031 e D-032 definiram os detalhes da API de produtos aplicados na F1-09. Os documentos de referência ainda continham formulações anteriores sobre histórico, erros de edição, chaves idempotentes e autoria.
- **Opções consideradas**: 1) alinhar ambos os documentos. 2) Manter os detalhes no registro de decisões.
- **Decisão**: atualizar `requisitos.md` e `modelo-de-dados.md` para refletir D-031 e D-032.
- **Consequências**: os documentos passam a descrever a rota de histórico, os campos e a ordenação, os `POST` que exigem chave, o formato UUID e a autoria `anonymous` no Estoque da F1.
- **Y-statement**: No contexto da entrega da API de produtos, diante da diferença entre a especificação anterior e o contrato aprovado, decidimos alinhar os documentos de referência para que os consumidores tenham a mesma descrição aplicada pelo serviço.
- **Documentos afetados**: `requisitos.md` §3.2, RN-16, §8.6, §8.8 e §8.9 · `modelo-de-dados.md` §2.5 (atualizados em 2026-11-19).
- **ADR**: —
- **Substitui**: —

### D-034 — Respostas REST de movimentações de estoque

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: RF-STK-01 e RF-STK-02 definem as rotas, os status e os dados do histórico. A F1-10 precisava definir os campos JSON de cada item, o corpo do cadastro e a aplicação da autoria da F1 às movimentações manuais.
- **Opções consideradas**: 1) usar a mesma representação no cadastro e no histórico. 2) definir respostas diferentes para as duas operações.
- **Decisão**: o `POST` retorna `201` com o mesmo objeto usado em cada item do `GET` paginado. Os campos são `id`, `productId`, `type`, `quantity`, `balanceAfter`, `reason`, `referenceId`, `referenceNumber`, `createdBy` e `createdAt`. O `POST` omite o header `Location`. Na F1, as movimentações manuais registram `anonymous`.
- **Consequências**: a resposta da gravação fornece o saldo resultante e pode ser exibida junto com os itens do histórico. A referência de nota usa campos nulos nas movimentações manuais.
- **Y-statement**: No contexto das movimentações manuais e do histórico, diante da necessidade de exibir o saldo após cada operação, decidimos compartilhar a representação REST para devolver os mesmos dados nas duas rotas, aceitando omitir o `Location` enquanto a consulta estiver disponível pela coleção.
- **Documentos afetados**: `requisitos.md` §3.3 e §8.6 · `modelo-de-dados.md` §2.5 e §4.3 (detalhamento registrado nesta decisão) · plano local de implementação (F1-10).
- **ADR**: —
- **Substitui**: —

### D-035 — Motivos e detalhes da rejeição de baixa por nota

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: RF-STK-03, RN-13 e `requisitos.md` §8.7 descrevem a rejeição e seus detalhes. O evento tem um único `reason` e pode haver itens com falhas de tipos diferentes. Um produto inexistente também deixa dois campos sem valor conhecido.
- **Opções consideradas**: 1) usar uma ordem fixa de prioridade. 2) Usar o motivo do primeiro item com falha na ordem recebida. Ambas incluem todos os itens com falha nos detalhes.
- **Decisão**: usar `PRODUCT_NOT_FOUND` com prioridade sobre `PRODUCT_INACTIVE`, seguido de `INSUFFICIENT_STOCK`. Incluir todos os itens com falha em `details`. Para um produto inexistente, informar `productCode` e `available` como `null`.
- **Consequências**: o motivo geral é estável quando os mesmos itens são enviados em outra ordem. Os detalhes preservam a quantidade solicitada e os dados de estoque disponíveis para cada falha.
- **Y-statement**: no contexto da baixa atômica, diante de falhas simultâneas em uma nota, decidimos priorizar os motivos e registrar todos os itens com falha para oferecer um resultado determinístico e preservar os dados do diagnóstico.
- **Documentos afetados**: `requisitos.md` RF-STK-03, RN-13 e §8.7 · `modelo-de-dados.md` §4.4 (detalhamento registrado nesta decisão).
- **ADR**: —
- **Substitui**: —

### D-036 — Nova tentativa para nota com baixa confirmada

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: RN-17 e D-005 permitem uma única baixa confirmada por nota e definem a reemissão para o mesmo `printRequestId`. O contrato não define um motivo de rejeição para um identificador de tentativa inédito em uma nota que já teve baixa confirmada.
- **Opções consideradas**: 1) tratar o evento como inconsistência técnica e encaminhá-lo ao DLT pela política existente. 2) Ignorar a solicitação e marcar o evento como processado.
- **Decisão**: tratar uma nova tentativa para uma nota com baixa confirmada como inconsistência técnica. Reverter a transação e deixar o Kafka encaminhar o evento ao DLT pela política existente.
- **Consequências**: a baixa confirmada permanece registrada, e a inconsistência fica disponível para diagnóstico no DLT. A reemissão do resultado para o mesmo `printRequestId` continua aplicável.
- **Y-statement**: no contexto da idempotência da Saga, diante de uma nova tentativa para uma nota com baixa confirmada, decidimos usar a política técnica do Kafka para preservar a baixa existente e tornar o evento inconsistente visível.
- **Documentos afetados**: `requisitos.md` RN-17 e §6.7 · `modelo-de-dados.md` §4.4 (detalhamento registrado nesta decisão).
- **ADR**: —
- **Substitui**: —

### D-037 — Execução local do Estoque no Compose

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a F1-13 prevê acesso direto ao Estoque em `8081` antes da integração com o Gateway. A listagem padrão filtra produtos ativos (RF-PRD-02) e o seed inclui um produto inativo (`modelo-de-dados.md` §13.1).
- **Opções consideradas**: 1) publicar o serviço em loopback, aplicar os perfis da demonstração por padrão e verificar ativos e inativos com o filtro existente. 2) Revisar a configuração de acesso ao contêiner antes de implementar.
- **Decisão**: autorizar a alteração de `docker-compose.yml` para publicar o Estoque em `127.0.0.1:8081`, usar `docker,demo` como valor padrão de `SPRING_PROFILES_ACTIVE` e preservar o padrão de credenciais `POSTGRES_STOCK_*` da D-021. Verificar os 12 produtos com duas consultas, uma para os 11 ativos e outra com `active=false` para o inativo.
- **Consequências**: o serviço pode ser consultado pelo host durante a demonstração local sem autenticação. O Compose permite selecionar os perfis por variável de ambiente. A verificação cobre os dois estados do filtro da API.
- **Y-statement**: no contexto da demonstração em Docker, diante da necessidade de verificar o Estoque antes do Gateway, decidimos publicar o serviço em loopback e usar os perfis `docker,demo` por padrão para permitir que o avaliador consulte os dados de demonstração em uma subida local.
- **Documentos afetados**: plano local de implementação (F1-13) · `docker-compose.yml` · `.env.example`.
- **ADR**: —
- **Substitui**: —

### D-038 — Dependências e migrações iniciais do Faturamento

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a F1-14 aplica ao Faturamento a estrutura entregue para o Estoque na F1-06. A D-025 autorizou as dependências do Estoque. O modelo de dados define o DDL inicial do Faturamento em §10.2 e nos apêndices A.2 e A.3.
- **Opções consideradas**: 1) reutilizar as dependências da F1-06 com as versões gerenciadas pelo projeto e aplicar o DDL documentado. 2) definir um conjunto próprio de dependências para a inicialização do Faturamento, com configuração e verificação específicas.
- **Decisão**: autorizar `common`, os starters Actuator, Security e Flyway, `flyway-database-postgresql` e o driver PostgreSQL. Para os testes, autorizar o starter de testes do Spring Boot, `spring-boot-testcontainers`, os módulos JUnit Jupiter, PostgreSQL e Kafka do Testcontainers e o ArchUnit. Usar as versões gerenciadas pelo POM pai. Criar as migrações iniciais V1–V6 conforme os apêndices A.2 e A.3.
- **Consequências**: o Faturamento segue a base técnica da F1-06. O teste de subida usa PostgreSQL e Kafka reais em contêineres e valida os mapeamentos JPA compartilhados com o schema gerado pelo Flyway.
- **Y-statement**: no contexto da inicialização do Faturamento, diante da necessidade de verificar a arquitetura e aplicar o schema inicial, decidimos reutilizar a base de dependências já validada e o DDL documentado para manter o build reproduzível e os dois serviços consistentes.
- **Documentos afetados**: plano local de implementação (F1-14).
- **ADR**: —
- **Substitui**: —

### D-039 — Histórico e dados da tentativa de impressão

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a máquina de estados de `requisitos.md` §5 representa a edição como `OPEN → OPEN`. RF-INV-06 descreve o histórico de mudanças de status. O modelo §5.3 define o identificador da última tentativa de impressão e o instante em que o processamento começou.
- **Opções consideradas**: registrar ou omitir a edição no histórico, incluir ou omitir `OPEN` em `allowedTransitions` e limpar ou manter `processingStartedAt` quando o processamento terminar.
- **Decisão**: registrar a criação e as mudanças de status no histórico. Editar itens mantém `OPEN` e atualiza a auditoria da nota. `allowedTransitions` inclui `OPEN` como destino da edição. Ao confirmar ou rejeitar o fechamento, limpar `processingStartedAt` e manter o `printRequestId` da última tentativa.
- **Consequências**: os consumidores da API veem a edição entre as opções de uma nota aberta. O histórico guarda a evolução do status. O instante de início acompanha o processamento em curso e o identificador da tentativa permanece disponível após o resultado.
- **Y-statement**: no contexto da máquina de estados e da Saga, diante da edição em `OPEN` e do término do processamento, decidimos registrar mudanças de status, preservar as opções de edição e limpar o instante de início para refletir o estado atual da nota.
- **Documentos afetados**: `requisitos.md` §3.5 e §5 · `modelo-de-dados.md` §5.3 e §5.5 (detalhamento registrado nesta decisão) · plano local de implementação (F1-15).
- **ADR**: —
- **Substitui**: —

### D-040 — Limite dos totais de item e de nota

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: RN-19 determina o cálculo do total de cada item e da nota. `modelo-de-dados.md` §5.3 e §5.4 definem `numeric(15,2)` para ambos. Valores individualmente válidos podem exceder o limite após multiplicação ou soma.
- **Opções consideradas**: rejeitar no domínio com `validation-error` ou usar o mapeamento de falhas de integridade após a escrita no banco.
- **Decisão**: rejeitar no domínio um valor acima do limite representável com `validation-error` (400). Indicar `lineTotal` para o total de um item e `total` para o da nota. Se a falha ocorrer na substituição de itens, preservar os itens, o total e a auditoria anteriores.
- **Consequências**: a validação informa qual cálculo ultrapassou o limite antes de persistir alterações. O schema e a regra de arredondamento permanecem aplicáveis.
- **Y-statement**: no contexto do cálculo de totais, diante da possibilidade de exceder a capacidade de `numeric(15,2)`, decidimos validar cada resultado no domínio para informar o campo afetado ao usuário e preservar a nota.
- **Documentos afetados**: `requisitos.md` RN-19 e §8.8 · `modelo-de-dados.md` §5.3 e §5.4 (detalhamento registrado nesta decisão) · plano local de implementação (F1-15).
- **ADR**: —
- **Substitui**: —

### D-041 — MapStruct e testes JPA no Faturamento

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a F1-16 prevê mapeadores e testes com `@DataJpaTest`. A D-028 autorizou as dependências do Estoque e configurou o processador do MapStruct no POM pai.
- **Opções consideradas**: reutilizar a configuração da F1-08 no Faturamento ou definir uma configuração própria para o módulo.
- **Decisão**: declarar `org.mapstruct:mapstruct` e `org.springframework.boot:spring-boot-starter-data-jpa-test` no `billing-service`, com as versões já gerenciadas e o starter em escopo `test`. Herdar o processador e as opções do MapStruct do POM pai.
- **Consequências**: o Faturamento usa o mesmo padrão de mapeamento e de teste JPA do Estoque. A dependência do slice é usada durante os testes.
- **Y-statement**: no contexto da persistência do Faturamento, diante da necessidade de mapear os agregados e testar o schema do Flyway, decidimos reutilizar a configuração de mapeamento e de teste da F1-08 para manter os dois serviços consistentes.
- **Documentos afetados**: plano local de implementação (F1-16).
- **ADR**: —
- **Substitui**: —

### D-042 — Limites do filtro por período das notas

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: RF-INV-02 e `requisitos.md` §8.6 definem os filtros `from` e `to`, e `modelo-de-dados.md` §5.3 associa o período a `created_at`. A especificação não indicava como tratar os instantes exatamente nos limites do intervalo.
- **Opções consideradas**: incluir os dois limites ou incluir o limite inicial e excluir o final.
- **Decisão**: filtrar `createdAt` com `from` inclusivo e `to` exclusivo. Cada limite é opcional e pode ser usado independentemente.
- **Consequências**: períodos adjacentes podem compartilhar um limite sem duplicar as notas emitidas exatamente naquele instante.
- **Y-statement**: no contexto da listagem de notas por data de criação, diante da possibilidade de consultas por períodos adjacentes, decidimos incluir o início e excluir o fim para permitir combinar intervalos sem repetir registros no limite.
- **Documentos afetados**: `requisitos.md` RF-INV-02 e §8.6 · `modelo-de-dados.md` §5.3 (detalhamento registrado nesta decisão) · plano local de implementação (F1-16).
- **ADR**: —
- **Substitui**: —

### D-043 — Starter de testes MVC do Faturamento

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a F1-17 prevê testes `@WebMvcTest`. O Faturamento tem o starter base de testes. A D-030 já define o starter MVC para o Estoque.
- **Opções consideradas**: reutilizar o starter da F1-09 no Faturamento ou rever a estratégia de testes para usar o contexto completo.
- **Decisão**: declarar `spring-boot-starter-webmvc-test` no `billing-service`, em escopo `test` e com a versão gerenciada pelo BOM do Spring Boot.
- **Consequências**: o módulo pode testar o contrato HTTP com um slice MVC e usar MockMvc nos testes de integração.
- **Y-statement**: no contexto da API de clientes, diante da necessidade de testar seus status HTTP em um slice, decidimos usar o starter MVC já adotado pelo Estoque para manter a estratégia de testes consistente entre os serviços.
- **Documentos afetados**: plano local de implementação (F1-17).
- **ADR**: —
- **Substitui**: —

### D-044 — Contrato REST e auditoria de clientes na F1

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: RF-CUS-01 a RF-CUS-05 e `requisitos.md` §8.6 descrevem as rotas de clientes. A F1 roda sem autenticação (D-029). Os campos das respostas, o comportamento do `PUT`, a autoria HTTP e o resumo das notas recentes precisavam de definição.
- **Opções consideradas**: aplicar as convenções da API de produtos ao Faturamento e incluir um resumo limitado de notas no detalhe, ou especificar um formato próprio de rota e resposta.
- **Decisão**: expor `/api/billing/customers` no serviço com o prefixo preservado pelo Gateway. Usar `anonymous` na auditoria HTTP da F1. As respostas de cliente incluem `id`, `name`, `document`, `documentType`, `email`, `phone`, `active` e `version`. O `PUT` recebe nome, e-mail, telefone e versão, aceita `document` igual ao cadastrado e retorna `400 field-immutable` para alteração de documento ou envio de `active`. O detalhe inclui `recentInvoices` com até cinco notas de qualquer status, da mais recente à mais antiga por `createdAt`, cada uma com `id`, `number`, `status`, `total` e `createdAt`.
- **Consequências**: o consumidor recebe a versão atual e resumos suficientes para abrir as notas recentes. A inativação e a reativação usam as rotas dedicadas.
- **Y-statement**: no contexto da API de clientes da F1, diante das lacunas no contrato, decidimos manter as convenções de rota e auditoria da API de produtos e explicitar as respostas de cliente para viabilizar a integração com o Gateway e a UI.
- **Documentos afetados**: `requisitos.md` RF-CUS-03, RF-CUS-04 e §8.6 · `modelo-de-dados.md` §2.5 e §5.3 · plano local de implementação (F1-17 e F1-22).
- **ADR**: —
- **Substitui**: —

### D-045 — Busca e ordenação da lista de clientes

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: RF-CUS-02 remete aos padrões de busca de RF-PRD-02. `modelo-de-dados.md` §5.2 descreve a busca por documento como busca por prefixo. A lista de campos ordenáveis também precisava de definição.
- **Opções consideradas**: buscar o documento por qualquer trecho, seguindo o padrão da busca de produtos, ou pelo prefixo definido no modelo de dados.
- **Decisão**: buscar por trecho do nome sem distinção de maiúsculas e minúsculas ou por prefixo do documento. Usar `active=true` e `name,asc` por padrão. Permitir ordenar por `name`, `document` ou `active`.
- **Consequências**: o consumidor pode digitar o início do CPF ou CNPJ, ou parte do nome, e paginar os resultados por estado de ativação.
- **Y-statement**: no contexto da lista de clientes, diante de descrições diferentes para a busca, decidimos manter a busca por trecho no nome e adotar o prefixo no documento para aplicar a convenção registrada no modelo de dados.
- **Documentos afetados**: `requisitos.md` RF-CUS-02 e §8.6 · `modelo-de-dados.md` §5.2 · plano local de implementação (F1-17).
- **ADR**: —
- **Substitui**: —

### D-046 — Alinhamento dos documentos ao contrato de clientes

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: D-044 e D-045 definiram a busca, as respostas e a autoria HTTP na F1-17. Os documentos de referência descreviam esses pontos em termos gerais.
- **Opções consideradas**: alinhar os dois documentos ou manter os detalhes no registro de decisões.
- **Decisão**: atualizar `requisitos.md` e `modelo-de-dados.md` para refletir D-044 e D-045.
- **Consequências**: a documentação da API inclui a busca, os campos das respostas e o comportamento da edição. O modelo de dados identifica a autoria das chamadas HTTP de clientes na F1.
- **Y-statement**: no contexto da entrega da API de clientes, diante das lacunas dos documentos de referência, decidimos alinhá-los às decisões da F1-17 para documentar o contrato usado pelos consumidores.
- **Documentos afetados**: `requisitos.md` RF-CUS-02 a RF-CUS-04 e §8.6 · `modelo-de-dados.md` §2.5.
- **ADR**: —
- **Substitui**: —

### D-047 — Dependências da integração HTTP com o Estoque

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a F1-18 usa as anotações Resilience4j do §8.11 e expõe as métricas exigidas por RF-RES-03 CA4. O plano permite `MockRestServiceServer` ou WireMock para testar o cliente.
- **Opções consideradas**: testar respostas simuladas com `MockRestServiceServer` ou usar WireMock para enviar requisições HTTP reais a um servidor de testes e simular latência no transporte.
- **Decisão**: adicionar `resilience4j-spring-boot4` 2.4.0, `spring-boot-starter-aspectj` e `micrometer-registry-prometheus` ao `billing-service`, com as versões gerenciadas pelo BOM do Spring Boot para AspectJ e Prometheus. Usar `org.wiremock:wiremock-standalone` 3.13.2 em escopo `test`.
- **Consequências**: o Faturamento usa os aspectos e os indicadores do Resilience4j e publica métricas Prometheus. Os testes exercitam falhas e timeouts em uma conexão HTTP real.
- **Y-statement**: no contexto da integração com o Estoque, diante da necessidade de testar timeout e retentativas, decidimos usar WireMock para exercitar o transporte HTTP, aceitando uma dependência adicional de teste.
- **Documentos afetados**: plano local de implementação (F1-18).
- **ADR**: —
- **Substitui**: —

### D-048 — Janela do circuito do Estoque

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: RF-RES-03 CA2 e requisitos §6.5 descrevem cinco falhas em dez chamadas. O YAML de §8.11 configura `minimumNumberOfCalls: 5`, permitindo abrir o circuito antes de completar a primeira janela.
- **Opções consideradas**: avaliar o limiar a partir de cinco chamadas ou esperar dez consultas e contabilizar o resultado de cada consulta após o retry.
- **Decisão**: configurar `minimumNumberOfCalls: 10`. O `CircuitBreaker` envolve o `Retry` e registra um resultado por consulta HTTP em lote após as retentativas. O `TimeLimiter` se aplica a cada tentativa. Cinco falhas entre as últimas dez consultas abrem o circuito por 10 s. Em meio-aberto, são permitidas três consultas de teste.
- **Consequências**: o circuito avalia a taxa com uma janela completa e oferece recuperação automática. Uma indisponibilidade imediatamente após a partida pode consumir dez consultas completas antes de abrir o circuito.
- **Y-statement**: no contexto das consultas síncronas ao Estoque, diante da divergência sobre a primeira janela, decidimos avaliar o resultado de dez consultas completas para que as retentativas de uma mesma consulta contem uma vez, aceitando coletar dez resultados antes de abrir o circuito.
- **Documentos afetados**: `requisitos.md` §6.5 e §8.11 (detalhamento registrado nesta decisão) · plano local de implementação (F1-18).
- **ADR**: —
- **Substitui**: —

### D-049 — Lotes e falhas HTTP na consulta ao Estoque

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: RF-PRD-06 e requisitos §8.6 limitam `/products/batch` a 100 IDs por requisição e omitem os IDs inexistentes. A porta do Faturamento precisa consultar listas maiores e tratar respostas HTTP 4xx do Estoque.
- **Opções consideradas**: dividir as consultas em lotes e preservar a semântica de omissão ou impor o limite de 100 IDs ao chamador. Para 4xx, registrar falha no circuito ou devolver o erro de integração sem afetar a janela.
- **Decisão**: dividir consultas maiores em lotes de até 100 IDs e devolver os produtos encontrados. Mapear 4xx para `503 stock-service-unavailable`, sem retentativa e sem contabilizar a resposta no circuito. Permitir até duas retentativas para timeout, falhas de rede e 5xx, com backoff exponencial conforme §8.11.
- **Consequências**: a consulta pode realizar mais de uma requisição HTTP. Uma falha em qualquer lote encerra a consulta, e o chamador recebe um erro de integração.
- **Y-statement**: no contexto da validação de produtos de uma nota, diante do limite do endpoint e de possíveis respostas 4xx, decidimos repartir a consulta e excluir o 4xx do circuito para respeitar o contrato do Estoque e reservar retentativas para falhas transitórias.
- **Documentos afetados**: `requisitos.md` RF-PRD-06, RF-RES-03 e §8.11 (detalhamento registrado nesta decisão) · plano local de implementação (F1-18).
- **ADR**: —
- **Substitui**: —

### D-050 — Alinhamento do exemplo de resiliência do Estoque

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano
- **Contexto**: o exemplo do §8.11 ainda permitia avaliar a taxa de falhas após cinco chamadas e omitia parte da política de retentativas aprovada na F1-18.
- **Opções consideradas**: atualizar o exemplo do §8.11 ou manter o detalhamento no registro de decisões.
- **Decisão**: atualizar o bloco YAML do §8.11 conforme D-048 e D-049, incluindo o mínimo de dez consultas, a ordem dos aspectos, as exceções que admitem retentativa e a exclusão de respostas 4xx da janela do circuito.
- **Consequências**: o exemplo documenta os valores do `billing-service` e permite conferir a política aplicada na F1-18.
- **Y-statement**: no contexto da consulta síncrona ao Estoque, diante da diferença entre o exemplo e a configuração em uso, decidimos alinhar o bloco YAML para que a especificação reflita a política aprovada.
- **Documentos afetados**: `requisitos.md` §8.11 · plano local de implementação (F1-18).
- **ADR**: —
- **Substitui**: —

### D-051 — Referências inexistentes na API de notas

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: RF-INV-01 CA2–CA3 pede 422 ao validar um cliente ou produto inexistente. O catálogo de erros do §8.8 atribui 404 aos mesmos tipos em consultas por ID.
- **Opções consideradas**: manter 422 para referências da nota ou aplicar 404 também à validação dessas referências.
- **Decisão**: retornar 422 `customer-not-found` ou `product-not-found` na validação da nota, com `customerId` ou `productId` no `ProblemDetail`. A nota solicitada por ID, quando inexistente, retorna 404 `invoice-not-found`.
- **Consequências**: a API identifica o campo de referência que deve ser corrigido e permite distinguir a falha no formulário de uma nota ausente.
- **Y-statement**: no contexto da validação de uma nota, diante da diferença entre os critérios de aceite e o catálogo, decidimos aplicar 422 às referências inválidas para identificar os dados que o usuário deve corrigir.
- **Documentos afetados**: `requisitos.md` RF-INV-01 e §8.8 · plano local de implementação (F1-19).
- **ADR**: —
- **Substitui**: —

### D-052 — Respostas e ordenação da API de notas

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: RF-INV-01 a RF-INV-05 e `requisitos.md` §8.6 descrevem as operações, com lacunas nos campos das respostas, nas ações disponíveis e nos campos de ordenação da listagem.
- **Opções consideradas**: usar um resumo paginado e compartilhar o formato de detalhe entre a consulta e as escritas ou definir uma resposta específica para cada operação.
- **Decisão**: listar `id`, `number`, `status`, `customerId`, `customerName`, `total` e `createdAt`. Permitir ordenar por `number`, `status`, `customerName`, `total` e `createdAt`, com padrão `number,desc`. A consulta individual, a criação, a edição e o cancelamento retornam `id`, `number`, `status`, `customer {id, name, document}`, `items [{id, productId, productCode, productDescription, unitPrice, quantity, lineTotal, lineOrder}]`, `total`, `createdAt`, `closedAt`, `canceledAt`, `lastFailureReason`, `cancelReason`, `version` e `allowedActions`. Na F1-19, `allowedActions` contém `EDIT_ITEMS` e `CANCEL` para `OPEN` e fica vazio nos demais status. A F1-20 acrescenta `PRINT` quando a rota de impressão estiver disponível.
- **Consequências**: listagem e detalhe usam os snapshots gravados na nota. Os consumidores podem reaproveitar a versão recebida após uma edição e habilitar as ações que a API oferece.
- **Y-statement**: no contexto da API de notas, diante da necessidade de integrar a listagem e o detalhe ao frontend, decidimos compartilhar a resposta de detalhe nas operações individuais e limitar a listagem a um resumo paginado.
- **Documentos afetados**: `requisitos.md` RF-INV-02, RF-INV-03 e §8.6 · plano local de implementação (F1-19 e F1-20).
- **ADR**: —
- **Substitui**: —

### D-053 — Edição, período e auditoria da API de notas

- **Data**: 2026-11-19
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: RF-INV-04 protege o cliente da nota. O modelo §2.7 exige versão nos `PUT`, D-042 define os limites do período e D-044 registra a convenção de autoria HTTP usada em clientes na F1.
- **Opções consideradas**: rejeitar ou ignorar `customerId` na edição, retornar lista vazia ou erro para intervalo vazio e aplicar às notas a mesma autoria usada para clientes.
- **Decisão**: usar `anonymous` na auditoria HTTP das notas da F1. Aceitar `{items, version}` em `PUT /invoices/{id}/items` e rejeitar o envio de `customerId` com 400 `field-immutable`. Quando `from >= to`, devolver uma página vazia conforme os limites de D-042. Alinhar `requisitos.md` e `modelo-de-dados.md` às decisões D-051 a D-053.
- **Consequências**: a edição exige a versão lida pelo consumidor e informa explicitamente a tentativa de alterar o cliente. Um intervalo vazio usa o formato normal de paginação.
- **Y-statement**: no contexto da edição e da listagem de notas na F1, diante das lacunas na autoria e nos parâmetros, decidimos explicitar a imutabilidade do cliente, o controle de versão e a resposta de um período vazio para que o consumidor possa tratar esses casos.
- **Documentos afetados**: `requisitos.md` RF-INV-02, RF-INV-04 e §8.6–8.8 · `modelo-de-dados.md` §2.5, §2.7 e §5.3 · plano local de implementação (F1-19).
- **ADR**: —
- **Substitui**: —

### D-054 — Mensagem de rejeição do fechamento

- **Data**: 2026-11-20
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: RF-PRT-04 exige um motivo legível. D-035 define um motivo geral e detalhes por item, e `modelo-de-dados.md` §5.3 e §5.5 limita cada texto persistido a 500 caracteres.
- **Opções consideradas**: apresentar os detalhes que couberem no limite, mostrar apenas o primeiro item ou apresentar apenas o motivo geral e o total de itens afetados.
- **Decisão**: traduzir o motivo geral e listar, na ordem do evento, código ou UUID e quantidades dos itens. Omitir os itens finais que excederiam 500 caracteres e indicar quantos ficaram de fora. Usar o mesmo texto em `lastFailureReason` e no histórico.
- **Consequências**: os detalhes cabem nas colunas existentes e os eventos Kafka preservam a lista completa.
- **Y-statement**: no contexto de uma rejeição com vários itens, diante do limite de armazenamento, decidimos priorizar os detalhes na ordem do evento e indicar as omissões para manter a mensagem legível.
- **Documentos afetados**: `requisitos.md` RF-PRT-04 · `modelo-de-dados.md` §5.3 e §5.5 (detalhamento registrado nesta decisão).
- **ADR**: —
- **Substitui**: —

### D-055 — Resultado de baixa para nota inexistente

- **Data**: 2026-11-20
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: D-005 define quando uma tentativa de impressão está obsoleta. O plano F1-20 e `requisitos.md` §6.7 não dizem como tratar um resultado bem-formado cujo `invoiceId` não existe no Faturamento.
- **Opções consideradas**: reverter a transação e usar a política de DLT do Kafka ou ignorar o resultado com registro em `processed_events`.
- **Decisão**: tratar a referência inexistente como inconsistência técnica. Reverter a transação, inclusive a marca de deduplicação, e deixar a política Kafka encaminhar a mensagem ao DLT.
- **Consequências**: a mensagem fica disponível para diagnóstico com os dados originais após as retentativas da política existente.
- **Y-statement**: no contexto dos resultados da Saga, diante de uma referência a uma nota inexistente, decidimos usar a política de falhas do Kafka para tornar a inconsistência visível.
- **Documentos afetados**: `requisitos.md` §6.7 e §8.7 (detalhamento registrado nesta decisão).
- **ADR**: —
- **Substitui**: —

### D-056 — Execução local do Faturamento no Compose

- **Data**: 2026-11-20
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a F1-21 prevê executar o Faturamento no Compose, carregar os dados de `modelo-de-dados.md` §13.4–13.6 e verificar a API local antes da tarefa do Gateway. A D-037 definiu o padrão local do Estoque.
- **Opções consideradas**: 1) publicar o Faturamento em loopback, reutilizar os perfis do Estoque e adicionar o seed repetível. 2) manter o Compose e as migrações na configuração atual.
- **Decisão**: autorizar `docker-compose.yml` com o Faturamento em `127.0.0.1:8082`, os perfis Spring `docker,demo` por padrão, credenciais `POSTGRES_BILLING_*` conforme D-021 e URL interna `http://stock-service:8081`. Autorizar `R__seed_demo.sql` no perfil `demo`.
- **Consequências**: o Compose sobe o Faturamento com as dependências locais e a API permite consultar as cinco notas de demonstração pelo host.
- **Y-statement**: no contexto da demonstração anterior ao Gateway, decidimos publicar o Faturamento em loopback com dados de demonstração para permitir a verificação da API local.
- **Documentos afetados**: plano local de implementação (F1-21) · `docker-compose.yml`.
- **ADR**: —
- **Substitui**: —

### D-057 — Sequência de notas no seed do Faturamento

- **Data**: 2026-11-20
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: `modelo-de-dados.md` §13.5 e Apêndice A.4 preveem `setval('invoice_number_seq', 5)` para que a primeira nota após o seed seja a nº 6. Um ajuste incondicional pode fazer a sequência voltar ao reexecutar a migração repetível.
- **Opções consideradas**: 1) usar 5 como mínimo, manter a sequência se já estiver adiantada e falhar se uma nota alheia ao seed ocupar um número reservado. 2) aplicar `setval(..., 5)` em todas as execuções.
- **Decisão**: usar 5 como mínimo para a sequência e preservar numerações emitidas. Interromper o seed se um dos números de 1 a 5 estiver ocupado por uma nota diferente da prevista para aquele número.
- **Consequências**: a primeira nota de um banco recém-populado recebe o nº 6. Reexecutar o seed preserva o avanço da sequência. Um conflito com os números da demonstração precisa ser resolvido antes de ativar o perfil `demo` naquele banco.
- **Y-statement**: no contexto de um seed repetível com números fixos, decidimos limitar o ajuste da sequência a avanços e rejeitar conflitos nos números 1–5 para preservar as notas do banco.
- **Documentos afetados**: `modelo-de-dados.md` §13.5 e Apêndice A.4 · plano local de implementação (F1-21).
- **ADR**: —
- **Substitui**: —

### D-058 — Dependências e execução local do Gateway

- **Data**: 2026-11-20
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a F1-22 prevê roteamento, Actuator, testes com `WebTestClient` e execução local na porta 8080. O `pom.xml` do módulo ainda é o esqueleto do bootstrap.
- **Opções consideradas**: usar o Spring Cloud Gateway Server WebFlux com os BOMs existentes e servidores HTTP simulados pelo JDK, ou adicionar uma biblioteca de simulação para os testes de roteamento.
- **Decisão**: adicionar `spring-cloud-starter-gateway-server-webflux`, `spring-boot-starter-actuator` e `spring-boot-starter-test`, nas versões gerenciadas pelos BOMs. Usar servidores HTTP do JDK nos testes. Autorizar `docker-compose.yml` com o Gateway publicado em `127.0.0.1:8080`, conectado a `edge` e `internal`, e iniciado quando Estoque e Faturamento estiverem saudáveis.
- **Consequências**: o frontend pode usar a rede `edge` para chegar ao Gateway, e o Gateway encontra os serviços de domínio na rede `internal`. Os testes do módulo podem rodar com Java 21 sem Docker.
- **Y-statement**: no contexto do MVP local, decidimos usar as dependências gerenciadas pela plataforma e executar o Gateway nas duas redes do Compose para conectar o ponto de entrada aos serviços de domínio.
- **Documentos afetados**: plano local de implementação (F1-22) · `docker-compose.yml`.
- **ADR**: —
- **Substitui**: —

### D-059 — Correlação HTTP e CORS no Gateway

- **Data**: 2026-11-20
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: RNF-OBS-05 e D-010 exigem um identificador de correlação na resposta e no `ProblemDetail` dos serviços. RNF-SEC-05 exige que o Gateway restrinja CORS à origem do frontend.
- **Opções consideradas**: gerar o identificador no Gateway ou reaproveitar um valor enviado pelo cliente. Para CORS, autorizar os métodos e cabeçalhos da API ou aceitar qualquer método e cabeçalho para a origem local.
- **Decisão**: gerar um UUID por requisição no Gateway, substituir `X-Trace-Id` recebido e usar o mesmo valor no encaminhamento e na resposta. Aceitar CORS apenas de `http://localhost:4200`, para `GET`, `POST`, `PUT` e `DELETE`, com `Content-Type` e `Idempotency-Key`. Expor `Location` e `X-Trace-Id` ao navegador, sem credenciais.
- **Consequências**: os serviços usam o identificador do Gateway na resposta de erro. O frontend pode enviar a chave de idempotência, ler o endereço retornado pelas escritas e apresentar o identificador de erro.
- **Y-statement**: no contexto do acesso do frontend à API durante a F1, decidimos gerar a correlação no Gateway e restringir CORS à origem e aos recursos usados pelo navegador para manter um identificador único por requisição e permitir as operações previstas.
- **Documentos afetados**: plano local de implementação (F1-22), com detalhamento de RNF-SEC-05 e RNF-OBS-05.
- **ADR**: —
- **Substitui**: —

### D-060 — Origem da API e imagens do frontend

- **Data**: 2026-11-20
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a F1-24 prevê a configuração da API e o Nginx de produção local. O plano não fixa a origem da API durante o desenvolvimento nem as imagens base.
- **Opções consideradas**: encaminhar `/api` pela mesma origem em ambos os ambientes ou acessar o Gateway diretamente durante o desenvolvimento.
- **Decisão**: usar caminhos de API na mesma origem. O `ng serve` encaminha `/api` para `127.0.0.1:8080`, e o Nginx encaminha para `api-gateway:8080`. Usar `node:22-alpine` para o build e `nginx:stable-alpine` no runtime, com Nginx executando como usuário não-root na porta interna 80.
- **Consequências**: o client Angular usa os mesmos caminhos nos dois ambientes. Cada proxy preserva o prefixo da API e depende do Gateway no endereço correspondente.
- **Y-statement**: no contexto da integração com o Gateway, decidimos usar a mesma origem nos dois ambientes para compartilhar os caminhos da API, aceitando configurar um proxy em cada servidor.
- **Documentos afetados**: plano local de implementação (F1-24).
- **ADR**: —
- **Substitui**: —

### D-061 — Feedback e repetição de requisições no frontend

- **Data**: 2026-11-20
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: RF-RES-01 define as ações para erros HTTP. A F1 não inclui login, e o requisito não delimita quais escritas podem ser repetidas após um 503.
- **Opções consideradas**: permitir repetir qualquer requisição após um 503 ou limitar a ação a leituras, POSTs idempotentes e escritas autorizadas pela tela.
- **Decisão**: na F1, apresentar snackbar em caso de 401. Em 409, a ação “Recarregar” recarrega a página. Em 503, a ação “Tentar novamente” repete leituras e POSTs marcados, preservando a chave de idempotência. Outras escritas só são repetidas mediante autorização explícita da tela.
- **Consequências**: o login permanece na F2. A ação de recarregar aplica a navegação normal do navegador. Uma tela que permita repetir outra escrita precisa declarar essa escolha na requisição.
- **Y-statement**: no contexto do feedback do MVP, decidimos exigir ação explícita para repetir operações após um 503 e limitar as escritas elegíveis para reduzir o risco de duplicação.
- **Documentos afetados**: plano local de implementação (F1-24), com detalhamento de RF-RES-01.
- **ADR**: —
- **Substitui**: —

### D-062 — Rotas lazy antes das telas de domínio

- **Data**: 2026-11-20
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a F1-24 prepara as rotas de produtos, clientes e notas, cujas telas serão entregues nas tarefas seguintes.
- **Opções consideradas**: manter os itens de navegação desabilitados ou ativá-los com páginas provisórias.
- **Decisão**: declarar as três rotas lazy com página simples de indisponibilidade temporária. Manter os itens do menu desabilitados até a entrega das respectivas telas.
- **Consequências**: é possível verificar a navegação direta e o carregamento por rota enquanto o menu indica as telas disponíveis.
- **Y-statement**: no contexto da entrega incremental do frontend, decidimos preparar as rotas e habilitar a navegação do menu quando cada tela for entregue.
- **Documentos afetados**: plano local de implementação (F1-24 a F1-27).
- **ADR**: —
- **Substitui**: —

### D-063 — Validação do código no cadastro de produtos

- **Data**: 2026-11-20
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: RF-PRD-01 prevê validação síncrona no formulário e retorno de `409 product-code-already-exists` pela API. O §9.4 cita um validador assíncrono, e a API oferece apenas busca parcial com filtros separados de situação.
- **Opções consideradas**: validar localmente o formato e exibir a duplicidade após o cadastro ou consultar a busca de ativos e inativos enquanto o usuário digita.
- **Decisão**: validar o formato no formulário e exibir o `409 product-code-already-exists` no campo Código. A API verifica a unicidade na gravação.
- **Consequências**: a duplicidade é informada no envio do formulário, inclusive para códigos inativos. A verificação usa o contrato de cadastro existente.
- **Y-statement**: no contexto do cadastro, diante da busca parcial e da necessidade de verificar o código entre produtos de ambas as situações, decidimos usar a verificação de unicidade do cadastro para exibir uma mensagem no campo correto.
- **Documentos afetados**: requisitos RF-PRD-01 e §9.4 (detalhamento registrado nesta decisão) · plano local de implementação (F1-25).
- **ADR**: —
- **Substitui**: —

### D-064 — Confirmação de saída dos formulários de produto

- **Data**: 2026-11-20
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: requisitos §9.3 prevê confirmação de navegação para formulários com alterações pendentes. O plano mencionava explicitamente o guard na entrega das notas fiscais.
- **Opções consideradas**: aplicar a confirmação aos formulários de produto na F1-25 ou deixar a proteção para os formulários de nota na F1-27.
- **Decisão**: incluir confirmação ao sair do cadastro ou da edição de produto com alterações não salvas, usando `canDeactivate`.
- **Consequências**: o usuário pode permanecer no formulário ou descartar as alterações. Após uma gravação bem-sucedida, a navegação prossegue sem diálogo.
- **Y-statement**: no contexto dos formulários de produto, diante do risco de perder alterações na navegação, decidimos aplicar o guard na F1-25 para que o usuário possa confirmar o descarte.
- **Documentos afetados**: requisitos §9.3 (detalhamento registrado nesta decisão) · plano local de implementação (F1-25).
- **ADR**: —
- **Substitui**: —

### D-065 — Máscara de telefone nos dados do cliente

- **Data**: 2026-11-20
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: o modelo de dados §5.2 prevê máscara para o telefone do cliente na interface e armazenamento apenas dos dígitos com DDI e DDD. A F1-26 precisava definir o formato exibido no formulário e no detalhe.
- **Opções consideradas**: 1) máscara brasileira para números com DDI 55 e DDD, com formato internacional simples para os demais. 2) formato internacional simples para todos os números.
- **Decisão**: usar máscara brasileira para números com DDI 55 e DDD. Para os demais, exibir `+` seguido dos dígitos. A API continua recebendo até 20 dígitos.
- **Consequências**: o formulário aceita número de telefone formatado na interface e o detalhe usa a mesma apresentação. A API continua recebendo o telefone sem pontuação.
- **Y-statement**: no contexto da interface de clientes, decidimos formatar os números brasileiros com DDI e DDD para facilitar a leitura e exibir os demais em formato internacional simples, preservando o armazenamento dos dígitos.
- **Documentos afetados**: modelo de dados §5.2 (detalhamento registrado nesta decisão) · plano local de implementação (F1-26).
- **ADR**: —
- **Substitui**: —

### D-066 — Execução local do frontend no Compose

- **Data**: 2026-11-20
- **Status**: aceita
- **Decisor**: humano (proposta do agente)
- **Contexto**: a F1-29 integra ao Compose a imagem de produção do frontend preparada na F1-24. A aplicação serve a interface na porta 80 do contêiner e usa o proxy da D-060 para alcançar o Gateway.
- **Opções consideradas**: publicar a porta 4200 apenas em loopback, seguindo o padrão dos serviços locais, ou publicá-la em todas as interfaces para permitir acesso de outros dispositivos.
- **Decisão**: publicar `127.0.0.1:4200:80`, ligar o frontend à rede `edge` e iniciar o serviço quando o Gateway estiver saudável. Usar uma checagem HTTP da página servida pelo Nginx. Manter o proxy de `/api` na mesma origem (D-060) e a configuração de CORS do Gateway (D-059).
- **Consequências**: o navegador na máquina de desenvolvimento acessa a aplicação em `http://localhost:4200`, e o Compose verifica que o contêiner entrega a página inicial.
- **Y-statement**: no contexto da demonstração local da F1, decidimos publicar a interface em loopback e ordenar a subida pelo healthcheck do Gateway para disponibilizar a UI e a API com um único comando.
- **Documentos afetados**: `docker-compose.yml` · plano local de implementação (F1-29).
- **ADR**: —
- **Substitui**: —

### D-067 — Alinhamento da documentação à v0.1.0

- **Data**: 2026-11-20
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: na F1-30, o plano de entrega ainda apresentava F2 e F3 com tags previstas. O ambiente de execução mencionava chaos no perfil `demo`, e o roteiro do seed descrevia a geração de PDF. A D-029 define a F1 como entrega de portfólio e trata F2 e F3 como evoluções possíveis.
- **Opções consideradas**: 1) alinhar os dois documentos às decisões aceitas para manter a especificação coerente com a demonstração. 2) publicar o recorte da v0.1.0 apenas no README e preservar a redação anterior dos documentos.
- **Decisão**: o humano autorizou atualizar `requisitos.md` e `modelo-de-dados.md` conforme as decisões já aceitas para a v0.1.0.
- **Consequências**: os documentos passam a distinguir o ambiente executável da F1 e os recursos previstos para evoluções. O seed e o roteiro descrevem o fechamento e a baixa disponíveis nesta versão.
- **Y-statement**: no contexto do fechamento da F1, diante das diferenças entre a especificação e as decisões registradas, decidimos alinhar os documentos ao escopo da v0.1.0 para que descrevam a demonstração disponível e orientem as evoluções possíveis.
- **Documentos afetados**: `requisitos.md` · `modelo-de-dados.md` · plano local de implementação (F1-30).
- **ADR**: —
- **Substitui**: —

### D-068 — Prints e requisitos de execução no README

- **Data**: 2026-11-21
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a revisão do README da v0.1.0 apontou que o documento não tinha nenhuma imagem do produto nem requisitos de execução. O risco R2 em `requisitos.md` §13 previa exatamente essas duas mitigações ("requisitos de memória (~6 GB); GIFs no README para quem não rodar"), mas o plano de entrega §11 lista "GIFs/screenshots" como item da F3, que a D-029 deixou fora do escopo. As duas leituras se contradiziam.
- **Opções consideradas**: 1) tratar prints e requisitos de execução como mitigação do R2, pertencente à entrega da F1, já que existem para quem não vai subir a stack. 2) manter a leitura literal do §11, deixando o README sem imagens por serem item de F3, e aceitar o R2 sem mitigação. 3) dispensar as duas coisas e registrar o R2 como risco aceito.
- **Decisão**: (1). Prints do produto e requisitos de execução entram no README da v0.1.0. A menção a "GIFs/screenshots" no §11 passa a valer apenas para o material de divulgação mais elaborado da F3, não para as imagens mínimas do README.
- **Consequências**: + o avaliador que não executa a stack passa a ver o produto e a saber o custo de rodá-lo. − a entrega da F1 ganha um item que o §11 associava à F3. Os requisitos de execução já foram escritos; a captura dos três prints e sua inclusão no README ficam pendentes, porque dependem da stack no ar e de arquivos de imagem que o agente não gera.
- **Y-statement**: no contexto do encerramento da v0.1.0, diante da contradição entre a mitigação do R2 e o recorte de fases do §11, decidimos incluir prints e requisitos de execução no README da F1 para que o projeto seja avaliável sem ser executado, aceitando ampliar levemente o escopo da entrega.
- **Documentos afetados**: `README.md` · `requisitos.md` §11 e §13 (alinhamento pendente de confirmação).
- **ADR**: —
- **Substitui**: —

### D-069 — Licença MIT para o repositório

- **Data**: 2026-11-21
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: o repositório é público e não tinha arquivo de licença, o que equivale a reservar todos os direitos e impede que outra pessoa clone o projeto para estudar. Nenhum documento do projeto tratava de licenciamento.
- **Opções consideradas**: 1) MIT, permissiva e curta, convenção dominante em repositórios de portfólio. 2) Apache-2.0, permissiva com concessão explícita de patentes e exigência de aviso de alterações, mais longa. 3) seguir sem licença, mantendo todos os direitos reservados.
- **Decisão**: (1). MIT, com titularidade do autor e ano de 2026.
- **Consequências**: + quem avalia pode clonar, executar e reaproveitar o código sem dúvida jurídica. − nenhuma cláusula de patentes, ao contrário da Apache-2.0; irrelevante para o propósito de portfólio.
- **Y-statement**: no contexto de um repositório público de portfólio, diante da ausência de licença explícita, decidimos adotar a MIT para liberar estudo e reaproveitamento do código, aceitando não ter cláusula de patentes.
- **Documentos afetados**: `LICENSE` (criado) · `README.md`.
- **ADR**: —
- **Substitui**: —

### D-070 — Alinhamento do AGENTS.md à v0.1.0

- **Data**: 2026-11-21
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: o `AGENTS.md` é versionado, público e citado pelo README como prova do processo de implementação, mas descrevia um repositório diferente do entregue: anunciava "repositório em fase de documentação", listava Keycloak na stack, documentava `npx playwright test` em `e2e/`, o perfil `observability` do Compose e os diretórios `infra/keycloak`, `infra/grafana`, `infra/prometheus`, `docs/architecture/` e `docs/api/` — nenhum deles existente. A D-067 já havia alinhado `requisitos.md` e `modelo-de-dados.md` à v0.1.0 e deixou o `AGENTS.md` de fora.
- **Opções consideradas**: 1) alinhar o `AGENTS.md` ao repositório entregue, como a D-067 fez com os documentos de especificação. 2) preservar a redação como registro do plano original das três fases.
- **Decisão**: (1). O `AGENTS.md` passa a descrever apenas comandos, diretórios e contratos existentes, e indica explicitamente o que pertence à F2 como evolução possível.
- **Consequências**: + um agente que entra no repositório não recebe comandos que falham nem procura diretórios ausentes, e quem lê o repositório não encontra um contrato que descreve outro projeto. − o plano original das fases deixa de aparecer no `AGENTS.md`; permanece em `requisitos.md` §11. Também foi registrado no arquivo que `.claude/rules/` não é versionado, já que a tabela de regras aponta para caminhos ausentes no repositório público.
- **Y-statement**: no contexto do encerramento da v0.1.0, diante de um `AGENTS.md` público que descrevia comandos e diretórios inexistentes, decidimos alinhá-lo ao repositório entregue para que sirva de contrato verificável, aceitando perder nele o registro do plano original das fases.
- **Documentos afetados**: `AGENTS.md`.
- **ADR**: —
- **Substitui**: —

### D-071 — Perfil `observability` fora da mitigação do R2

- **Data**: 2026-11-21
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a mitigação do R2 em `requisitos.md` §13 oferecia "Perfis Compose (`observability`, `tools` opcionais)" como alívio para quem considera a stack pesada. O `docker-compose.yml` da v0.1.0 define apenas o perfil `tools`, com a Kafka UI; não existe perfil `observability`, porque Prometheus, Grafana e Zipkin pertencem à F2. A revisão do README localizou o resíduo, que a D-067 não havia alcançado.
- **Opções consideradas**: 1) remover a menção ao perfil inexistente, deixando a mitigação descrever o que o repositório realmente oferece. 2) manter o texto como registro do plano original das três fases, aceitando que o §13 ofereça um comando que falha.
- **Decisão**: (1). A mitigação passa a citar apenas o perfil `tools`.
- **Consequências**: + o §13 deixa de oferecer ao avaliador um perfil que o Compose recusaria. − o plano de ter observabilidade opcional deixa de aparecer no registro de riscos, permanecendo na descrição da F2 em §11. O texto do risco em si continua descrevendo a stack como "Kafka + Keycloak + observabilidade", o que vale para o projeto completo e não para a v0.1.0.
- **Y-statement**: no contexto do encerramento da v0.1.0, diante de uma mitigação que citava um perfil Compose inexistente, decidimos restringi-la ao perfil `tools` para que o §13 descreva o repositório entregue, aceitando perder ali o registro da observabilidade opcional.
- **Documentos afetados**: `requisitos.md` §13.
- **ADR**: —
- **Substitui**: —

### D-072 — MySQL no Estoque

- **Data**: 2026-12-12
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a D-029 encerrou a implementação na F1, com os dois serviços de domínio em PostgreSQL (C3, RNF-ARC-01). O objetivo agora é mostrar no portfólio persistência poliglota e o uso de MySQL num projeto que já tem testes de concorrência, idempotência e mensageria. Não há necessidade de negócio por trás da mudança. Como cada serviço tem o próprio banco, trocar o banco de um não afeta o outro. A ADR-004 ("Banco por serviço (PostgreSQL)"), prevista em `requisitos.md` §14, ainda não tem arquivo.
- **Opções consideradas**: 1) levar o Estoque para o MySQL e manter o Faturamento no PostgreSQL. O Estoque não depende de `SEQUENCE`, usa as três peças técnicas do `common` (idempotência HTTP, deduplicação de eventos e outbox) e tem o teste de concorrência da baixa (`ConcurrentDebitIT`). 2) levar o Faturamento, que numera as notas com `invoice_number_seq`, recurso que o MySQL não tem, e cujo seed ajusta essa sequência (D-057). 3) criar outro projeto, pequeno, com Spring Boot e MySQL: mais rápido, mas não mostra os dois bancos convivendo nem os testes de concorrência no MySQL.
- **Decisão**: (1), como exceção à D-029, executada na Fase 4 do plano local de implementação (F4-01 a F4-03). A ADR-004 é escrita em `docs/adr/0004-banco-por-servico.md` já com o MySQL no Estoque.
- **Consequências**: + o projeto passa a mostrar persistência poliglota, com o `common` provado nos dois bancos e o teste de concorrência da baixa rodando no MySQL. − a implementação reabre depois da `v0.1.0`; o `common` passa a manter SQL nativo para dois bancos (D-074); a busca de produtos perde o índice trigrama (D-075).
- **Y-statement**: no contexto de um projeto de portfólio com um banco por serviço, diante do objetivo de demonstrar MySQL ao lado do PostgreSQL, decidimos levar o Estoque para o MySQL e manter o Faturamento no PostgreSQL para mostrar persistência poliglota com o `common` e a concorrência testados nos dois bancos, aceitando reabrir a implementação como exceção à D-029.
- **Documentos afetados**: `requisitos.md` C3, RNF-ARC-01, §8.2, §8.13, §14 (ADR-004), pilha, diagrama, portas e testes · `modelo-de-dados.md` · `README.md` · `AGENTS.md` · `docs/adr/0004-banco-por-servico.md` (a criar) · plano local de implementação (§2 e Fase 4). Os documentos versionados são alinhados na F4-03.
- **ADR**: ADR-004
- **Substitui**: —

### D-073 — Versão e configuração do MySQL

- **Data**: 2026-12-12
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a D-072 leva o Estoque para o MySQL. Em quatro pontos, o comportamento padrão do MySQL difere do PostgreSQL de que os testes e as regras dependem: o isolamento das transações, a contagem de linhas que o driver informa, a sensibilidade a maiúsculas e acentos nas comparações e no `UNIQUE`, e o fuso horário. A D-021 cria por script, em cada banco PostgreSQL, um usuário de aplicação sem privilégios de administrador. A D-018 publica as portas dos bancos só em loopback. A ADR-001 fixa as versões da plataforma e está aceita.
- **Opções consideradas**: 1) MySQL 8.4 LTS com ajustes que reproduzem o comportamento do PostgreSQL de que o projeto depende. 2) MySQL 8.4 LTS na configuração padrão, adaptando testes e código às diferenças; os testes de concorrência passariam a conviver com os bloqueios de intervalo (gap locks) do `REPEATABLE READ`. 3) uma versão Innovation (9.x), com suporte mais curto que a LTS.
- **Decisão**: (1), com a imagem `mysql:8.4` no Compose e nos testes. O projeto precisa no mínimo da 8.0.19: `SKIP LOCKED` exige a 8.0.1, padrão por expressão a 8.0.13, `CHECK` aplicado a 8.0.16 e o alias `AS new` no `INSERT … ON DUPLICATE KEY UPDATE` a 8.0.19. Ajustes: isolamento `READ COMMITTED` no pool de conexões (`spring.datasource.hikari.transaction-isolation`), para valer no Compose e nos testes; `useAffectedRows=true` na URL do Connector/J, para o driver informar as linhas alteradas, e não as encontradas; collation `utf8mb4_0900_as_cs` nas tabelas, para que `=` e `UNIQUE` distingam maiúsculas e acentos como no PostgreSQL; `connectionTimeZone=UTC` na URL, mantendo `hibernate.jdbc.time_zone: UTC`. O usuário da aplicação é criado pela própria imagem (`MYSQL_DATABASE`, `MYSQL_USER` e `MYSQL_PASSWORD`), sem privilégios de administrador e sem script de init, com a mesma intenção da D-021. Como na D-021, as variáveis `MYSQL_*` têm valores de desenvolvimento no `.env.example` e os mesmos valores como default no `docker-compose.yml`. O serviço `mysql-stock` substitui o `postgres-stock` e publica a porta em `127.0.0.1:3307` (D-018), fora da 3306 para não colidir com um MySQL local, como as portas 5433 e 5434 do PostgreSQL.
- **Consequências**: + os testes de concorrência e de deduplicação mantêm a mesma semântica nos dois bancos: sem bloqueios de intervalo, sem evento repetido contado como linha alterada e sem comparação que iguale maiúsculas e minúsculas ou letras com e sem acento. − parte do comportamento do Estoque depende de parâmetros na URL e no pool; removê-los muda o comportamento sem impedir a subida. A busca de produtos continua ignorando maiúsculas porque o Hibernate aplica `lower()`. A ADR-001 não muda: está aceita, e o PostgreSQL 16 continua valendo para o Faturamento. A versão do MySQL fica registrada nesta entrada e na ADR-004.
- **Y-statement**: no contexto do Estoque em MySQL, diante das diferenças de comportamento padrão em relação ao PostgreSQL, decidimos usar o MySQL 8.4 LTS com isolamento `READ COMMITTED`, linhas alteradas no driver, collation sensível a maiúsculas e acentos e UTC para preservar a semântica de que os testes e as regras dependem, aceitando uma configuração que depende desses parâmetros.
- **Documentos afetados**: `requisitos.md` §8.13 e tabela de pilha · `docker-compose.yml` · `.env.example` · `README.md` e `AGENTS.md` (portas) · `docs/adr/0004-banco-por-servico.md` (a criar).
- **ADR**: ADR-004
- **Substitui**: —

### D-074 — `common` no PostgreSQL e no MySQL

- **Data**: 2026-12-12
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: o `common`, usado pelos dois serviços, tem SQL nativo do PostgreSQL em cinco consultas que o MySQL não aceita. A reserva da chave de idempotência (`IdempotencyKeyRepository.claim`) usa `INSERT … ON CONFLICT … DO UPDATE … WHERE`, que só reaproveita a chave expirada. O registro do evento processado (`ProcessedEventRepository.insertIfAbsent`) usa `ON CONFLICT DO NOTHING`. As três exclusões em lote (chaves expiradas, eventos processados e outbox publicada) são escritas como `DELETE … WHERE (…) IN (SELECT … LIMIT n)`, porque o PostgreSQL não aceita `DELETE … LIMIT`; o MySQL recusa tanto `LIMIT` em subconsulta com `IN` quanto subconsulta na tabela do próprio `DELETE`. A seleção do lote da outbox (`lockPendingBatch`, com `FOR UPDATE SKIP LOCKED`) funciona igual no MySQL 8. Pela D-072, o Faturamento continua no PostgreSQL e o Estoque passa ao MySQL.
- **Opções consideradas**: 1) uma versão de cada consulta por banco, escolhida na autoconfiguração pelo banco da conexão, sem propriedade nova. 2) a mesma separação, escolhida por propriedade explícita em cada serviço: mais uma configuração, que pode divergir do banco real. 3) consultas portáveis em JPQL, que perdem a atomicidade do `INSERT` com tratamento de conflito, da qual dependem a idempotência e a deduplicação (RN-16, RN-17).
- **Decisão**: (1). A reserva da chave usa `INSERT … AS new ON DUPLICATE KEY UPDATE`, com cada coluna `= IF(<expirou>, new.coluna, coluna)` e `expires_at` por último, porque o MySQL aplica as atribuições da esquerda para a direita. O MySQL devolve 1 (inseriu), 2 (atualizou) ou 0 (manteve), e a versão MySQL converte esse retorno para o 1 ou 0 que o `IdempotencyKeyStore` espera. O registro do evento usa `INSERT … ON DUPLICATE KEY UPDATE event_id = event_id`, e não `INSERT IGNORE`, que também rebaixaria outros erros a aviso. As exclusões usam `DELETE … WHERE … ORDER BY … LIMIT n`. `IdempotencyKeyStore`, `ProcessedEventGuard`, `OutboxPublisher` e os três cleaners não mudam. `IdempotencyIT` e `OutboxMessagingIT` rodam contra os dois bancos, com um DDL de teste das tabelas técnicas para MySQL ao lado do `db/technical_tables.sql`.
- **Consequências**: + os dois serviços seguem com as mesmas garantias de idempotência HTTP, deduplicação de eventos e outbox, provadas por teste nos dois bancos. − o `common` mantém duas versões de cinco consultas e dobra os próprios ITs; um terceiro banco exigiria outra versão. A forma de rodar os mesmos ITs nos dois bancos fica para a F4-01.
- **Y-statement**: no contexto de um `common` compartilhado por um serviço em PostgreSQL e outro em MySQL, diante de consultas nativas que não têm forma portável com a mesma atomicidade, decidimos manter uma versão de cada consulta por banco, escolhida pelo banco da conexão, para que o `common` sirva aos dois com as mesmas garantias, aceitando manter e testar as duas versões.
- **Documentos afetados**: `modelo-de-dados.md` §6.1–§6.3 (diferenças no MySQL) · `requisitos.md` (testes).
- **ADR**: ADR-004
- **Substitui**: —

### D-075 — Schema do Estoque no MySQL

- **Data**: 2026-12-12
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: pela D-072, o Estoque passa ao MySQL. O schema dele (V1 a V5 e `R__seed_demo.sql`) usa recursos do PostgreSQL sem equivalente direto: a extensão `pg_trgm` e o índice GIN `ix_products_search_trgm`; os tipos `uuid`, `timestamptz`, `numeric`, `jsonb` e `text`; os padrões `now()` e `'{}'::jsonb`; `CHECK` com expressão regular (`~`); os índices parciais `ux_stock_movements_invoice_product`, `ix_stock_movements_reference`, `ux_invoice_debits_confirmed` e `ix_outbox_events_pending`; `COMMENT ON`; e, no seed, um bloco `DO $$ … $$` condicionado ao placeholder `${seed}`, com `ON CONFLICT DO NOTHING`, `interval` e `::jsonb`. O `ddl-auto=validate` confere os tipos das colunas contra as entidades.
- **Opções consideradas**: 1) o Estoque roda só no MySQL: migrações MySQL equivalentes às V1–V5, e as migrações PostgreSQL saem do código e ficam no histórico do Git. 2) manter migrações para os dois bancos em pastas separadas, com o Estoque capaz de subir em qualquer um: dobra os testes do Estoque sem ganho para o portfólio.
- **Decisão**: (1). Tipos `BINARY(16)`, `DATETIME(6)` gravando UTC, `DECIMAL`, `JSON` e `TEXT`, conferidos pelo `ddl-auto=validate`. Padrões `CURRENT_TIMESTAMP(6)` e `(JSON_OBJECT())`. `CHECK` com `REGEXP_LIKE(code, '…', 'c')`, sensível a maiúsculas. `ux_stock_movements_invoice_product` e `ix_stock_movements_reference` perdem a condição parcial e continuam, respectivamente, único e comum: o `CHECK` garante que `reference_id` só é preenchido na baixa por nota, e o `UNIQUE` do MySQL aceita vários `NULL`. `ux_invoice_debits_confirmed` vira uma coluna gerada `STORED` (`IF(outcome = 'CONFIRMED', invoice_id, NULL)`) com `UNIQUE`. `ix_outbox_events_pending` vira um índice composto em `published_at`, `failed_at` e `created_at`. Comentários na própria definição (`COMMENT '…'`). A busca por código e descrição continua com `lower(...) LIKE lower(...)`, sem índice; `FULLTEXT` foi descartado porque busca por palavra e mudaria o resultado. O seed fica numa pasta que o Flyway só lê no perfil `demo` (`spring.flyway.locations`), com `INSERT … ON DUPLICATE KEY UPDATE id = id`, `UUID_TO_BIN('…')` e `NOW(6) - INTERVAL 30 DAY`.
- **Consequências**: + o schema no MySQL mantém as mesmas regras de integridade: formato do código, uma única baixa confirmada por nota e uma única movimentação de baixa por nota e produto. − a busca de produtos fica sem índice, o que não pesa no volume da demonstração; a coluna gerada existe só para sustentar o `UNIQUE`; o histórico de migrações do Estoque recomeça num banco novo, e a regra de nunca editar migração revisada continua valendo dentro de cada histórico. O volume `postgres-stock-data` fica sem uso depois da F4-03, e apagá-lo cabe ao humano. A primeira migração precisa confirmar que o MySQL 8.4 aceita `REGEXP_LIKE` dentro de um `CHECK` e que o Hibernate 7 espera `BINARY(16)` e `DATETIME(6)` para `UUID` e `Instant`.
- **Y-statement**: no contexto do Estoque em MySQL, diante de um schema escrito com recursos próprios do PostgreSQL, decidimos reescrever as migrações para o MySQL, com coluna gerada no lugar do índice parcial da baixa confirmada e seed restrito ao perfil `demo`, para manter as mesmas regras de integridade, aceitando a busca de produtos sem índice e um histórico de migrações novo.
- **Documentos afetados**: `modelo-de-dados.md` (tabelas do Estoque, índices, seed e Apêndice A) · `requisitos.md` (testes) · plano local de implementação (F4-02).
- **ADR**: ADR-004
- **Substitui**: —

### D-076 — Dependências do MySQL

- **Data**: 2026-12-12
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: as D-072 a D-075 exigem o driver, o suporte do Flyway e o módulo do Testcontainers para MySQL. O Estoque usa hoje `org.postgresql:postgresql` e `flyway-database-postgresql` em `runtime` e `testcontainers-postgresql` em `test`; o `common` usa o driver e o Testcontainers do PostgreSQL só em teste. Trocar dependência exige decisão do humano (`AGENTS.md`).
- **Opções consideradas**: 1) usar as versões da gestão de dependências do Spring Boot 4.1.1, que inclui `mysql-connector-j`, `flyway-mysql` e, pelo Testcontainers 2.0.5, `testcontainers-mysql`. 2) fixar versões no `pom.xml` de cada módulo: mais um ponto de manutenção, sem necessidade.
- **Decisão**: (1). No Estoque, entram `com.mysql:mysql-connector-j` e `org.flywaydb:flyway-mysql` em `runtime` e `org.testcontainers:testcontainers-mysql` em `test`; saem `org.postgresql:postgresql`, `flyway-database-postgresql` e `testcontainers-postgresql`. No `common`, entram `mysql-connector-j` e `testcontainers-mysql` em `test`, ao lado das do PostgreSQL.
- **Consequências**: + as versões seguem a plataforma (ADR-001), sem número fixado nos módulos. − o `common` carrega em teste dois drivers e dois módulos do Testcontainers.
- **Y-statement**: no contexto da migração do Estoque para o MySQL, diante da necessidade de driver, suporte do Flyway e Testcontainers, decidimos usar os artefatos MySQL geridos pelo Spring Boot para manter as versões alinhadas à plataforma, aceitando dois drivers nos testes do `common`.
- **Documentos afetados**: `requisitos.md` (tabela de pilha) · plano local de implementação (F4-01 e F4-02).
- **ADR**: —
- **Substitui**: —

### D-077 — Testes de integração do `common` nos dois bancos

- **Data**: 2026-12-12
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a D-074 exige que `IdempotencyIT` e `OutboxMessagingIT` rodem contra PostgreSQL e MySQL. Os dois agrupam os casos em classes `@Nested`, e o Spring TestContext resolve a configuração de uma classe `@Nested` pela classe que a declara. Uma base abstrata com as `@Nested` não enxerga o contêiner declarado na subclasse, e um teste parametrizado não troca o contexto Spring, que é criado por classe.
- **Opções consideradas**: 1) rodar a suíte de integração do `common` duas vezes no Failsafe, com a propriedade `invoice.test.database` (`postgresql` ou `mysql`) escolhendo o contêiner e o DDL de teste; os ITs mantêm a estrutura atual. 2) uma base abstrata com os testes e uma subclasse por banco, o que obriga a tirar as `@Nested` e reindentar cerca de 1.000 linhas.
- **Decisão**: (1). O `pom.xml` do `common` declara duas execuções do Failsafe, uma por banco, com relatórios separados (`failsafe-reports/` para o PostgreSQL e `failsafe-reports/mysql/` para o MySQL). As duas gravam o mesmo resumo, que a Failsafe acumula entre as execuções da build, e o `verify` reprova a build se qualquer um dos bancos falhar. Sem a propriedade, os ITs usam o PostgreSQL; na IDE, o MySQL roda com `-Dinvoice.test.database=mysql`.
- **Consequências**: + o diff dos ITs fica pequeno, e a organização por `@Nested` continua. − o `pom.xml` do `common` ganha configuração própria do Failsafe; a IDE roda só o PostgreSQL quando a propriedade não é passada; o banco de cada execução aparece no diretório do relatório, e não no nome da classe.
- **Y-statement**: no contexto dos ITs do `common`, que precisam provar as consultas nos dois bancos, diante de classes `@Nested` que impedem a herança da configuração Spring, decidimos rodar a suíte duas vezes no Failsafe, escolhendo o banco por propriedade, para manter os testes como estão, aceitando configuração extra no `pom.xml` e o MySQL fora da execução padrão da IDE.
- **Documentos afetados**: plano local de implementação (F4-01).
- **ADR**: —
- **Substitui**: —

### D-078 — Conferência do `useAffectedRows` na subida

- **Data**: 2026-12-12
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: as versões MySQL de `claim` e `insertIfAbsent` (D-074) interpretam a contagem de linhas alteradas e dependem de `useAffectedRows=true` na URL do Connector/J (D-073). Sem o parâmetro, o driver conta as linhas encontradas: um evento repetido devolve 1 e é processado de novo (RN-17), e uma chave de idempotência ainda válida é reaproveitada (RN-16), sem nenhum erro.
- **Opções consideradas**: 1) ao detectar MySQL, a autoconfiguração lê a URL da conexão (`DatabaseMetaData.getURL()`) e recusa a subida sem `useAffectedRows=true`, com uma mensagem que aponta a D-073. 2) registrar o requisito só em Javadoc e nos ITs, sem checagem em execução.
- **Decisão**: (1).
- **Consequências**: + o erro de configuração aparece na subida, e não como requisição ou baixa repetida. − a checagem só enxerga o parâmetro na URL, que é onde a D-073 o coloca; passado por outro meio, a subida é recusada mesmo com o driver configurado corretamente.
- **Y-statement**: no contexto do `common` em MySQL, diante de consultas que dependem de um parâmetro do driver para não repetir efeitos, decidimos recusar a subida quando a URL não traz `useAffectedRows=true` para que a falta do parâmetro não passe despercebida, aceitando que a checagem só reconheça o parâmetro na URL.
- **Documentos afetados**: plano local de implementação (F4-01).
- **ADR**: —
- **Substitui**: —

### D-079 — Numeração das migrações do Estoque no MySQL

- **Data**: 2026-12-12
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: pela D-075, as migrações PostgreSQL do Estoque saem do código e o histórico recomeça no MySQL. A `V1__extensions.sql` só cria a extensão `pg_trgm`, que não tem equivalente no MySQL; as tabelas estão em `V2` a `V5`. A D-075 pede migrações "equivalentes às V1–V5", sem fixar a numeração.
- **Opções consideradas**: 1) renumerar de `V1` a `V4` (`V1__create_products.sql`, `V2__create_stock_movements.sql`, `V3__create_invoice_debits.sql` e `V4__create_technical_tables.sql`): o histórico novo começa em `V1`, e o Git mostra os arquivos PostgreSQL removidos e os MySQL criados. 2) manter `V2` a `V5` com os mesmos nomes: o Git mostra o diff PostgreSQL → MySQL em cada arquivo, mas a mudança parece edição de migração já revisada e a numeração começa com um buraco.
- **Decisão**: (1).
- **Consequências**: + o histórico novo é explícito, e a regra de nunca editar migração revisada não fica aparentemente violada. − a comparação entre o DDL PostgreSQL e o MySQL de cada tabela exige consultar o histórico do Git ou o Apêndice A do `modelo-de-dados.md`.
- **Y-statement**: no contexto do histórico de migrações que recomeça no MySQL, diante de uma `V1` sem equivalente, decidimos renumerar as migrações de `V1` a `V4` para que o histórico novo não pareça uma edição do antigo, aceitando perder o diff lado a lado no Git.
- **Documentos afetados**: `modelo-de-dados.md` §10.1 (na F4-03) · plano local de implementação (F4-02).
- **ADR**: —
- **Substitui**: —

### D-080 — Seed do Estoque fora do perfil `demo`

- **Data**: 2026-12-12
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: pela D-075, o seed do Estoque fica numa pasta que o Flyway só lê no perfil `demo`. No PostgreSQL, o `R__seed_demo.sql` estava sempre no classpath e só não inseria nada fora do perfil. Agora, num banco que já recebeu o seed, uma subida sem o perfil `demo` encontra no histórico uma migração repetível aplicada que não existe no classpath, e a validação do Flyway recusa a subida.
- **Opções consideradas**: 1) `spring.flyway.ignore-migration-patterns: "*:future,repeatable:missing"`, que mantém o padrão do Flyway (`*:future`) e ignora apenas repetíveis ausentes. 2) manter o padrão do Flyway e exigir o perfil `demo` (ou um volume novo) para um banco que já recebeu o seed.
- **Decisão**: (1), no `application.yml` do Estoque, válida para todos os perfis.
- **Consequências**: + o Estoque sobe com ou sem o perfil `demo` no mesmo banco. + migração versionada ausente continua recusando a subida. − um seed removido por engano não é acusado pelo Flyway.
- **Y-statement**: no contexto do seed lido só no perfil `demo`, diante da validação do Flyway que recusa uma repetível aplicada e ausente do classpath, decidimos ignorar apenas repetíveis ausentes para que o banco suba com ou sem o perfil, aceitando que a remoção do seed passe sem aviso.
- **Documentos afetados**: `modelo-de-dados.md` §10 e §13 (na F4-03) · plano local de implementação (F4-02).
- **ADR**: —
- **Substitui**: —

### D-081 — Testes do seed e das constraints do Estoque no MySQL

- **Data**: 2026-12-12
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a F4-02 leva os seis ITs do Estoque ao MySQL. Nenhum deles carrega o seed, que foi reescrito para o MySQL (D-075). Nenhum prova no banco as duas regras que a D-075 reescreveu: o `CHECK` do formato do código, agora com `REGEXP_LIKE`, e a baixa confirmada única por nota, agora uma coluna gerada com `UNIQUE`.
- **Opções consideradas**: 1) um IT do seed com os perfis `test` e `demo`, que confere os dados de `modelo-de-dados.md` §13.1–§13.3 e reexecuta o script para provar a idempotência. 2) casos no `StockPersistenceIT` para as duas regras reescritas. 3) nenhum teste novo, deixando o seed para a verificação da F4-03 no Compose.
- **Decisão**: (1) e (2). O `StockDemoSeedIT` confere os 12 produtos, as 14 movimentações e a baixa da NF 1. O `StockPersistenceIT` prova que o `CHECK` recusa um código fora do formato e que a coluna gerada aceita uma única baixa `CONFIRMED` por nota, mas várias `REJECTED`.
- **Consequências**: + o seed e as regras reescritas ficam provados no MySQL, antes da F4-03. − mais um contexto Spring com contêineres na suíte de integração do Estoque.
- **Y-statement**: no contexto do schema e do seed reescritos para o MySQL, diante de regras que nenhum teste exercitava no banco, decidimos testar o seed no perfil `demo` e as duas constraints reescritas para provar a equivalência com o PostgreSQL, aceitando uma suíte de integração mais longa.
- **Documentos afetados**: plano local de implementação (F4-02).
- **ADR**: —
- **Substitui**: —

### D-082 — Variáveis das credenciais do MySQL

- **Data**: 2026-12-12
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: o `application.yml` do Estoque lê usuário e senha de `POSTGRES_STOCK_USER` e `POSTGRES_STOCK_PASSWORD`, no padrão da D-021. A D-073 fala em variáveis `MYSQL_*` sem fixar os nomes.
- **Opções consideradas**: 1) `MYSQL_STOCK_USER` e `MYSQL_STOCK_PASSWORD`, no padrão `<BANCO>_<SERVIÇO>_*` da D-021; o Compose repassa os valores ao contêiner como `MYSQL_USER` e `MYSQL_PASSWORD`. 2) os nomes da própria imagem (`MYSQL_USER` e `MYSQL_PASSWORD`), sem tradução no Compose, mas sem indicar o serviço.
- **Decisão**: (1), com os defaults `stock_user` e `stock_pass` no `application.yml`.
- **Consequências**: + os nomes seguem o padrão dos bancos PostgreSQL e indicam o serviço. − o Compose traduz os nomes para os da imagem (F4-03).
- **Y-statement**: no contexto das credenciais do Estoque no MySQL, diante de nomes de variáveis não fixados pela D-073, decidimos `MYSQL_STOCK_USER` e `MYSQL_STOCK_PASSWORD` para seguir o padrão da D-021, aceitando traduzi-los no Compose.
- **Documentos afetados**: `docker-compose.yml` e `.env.example` (na F4-03) · plano local de implementação (F4-02).
- **ADR**: —
- **Substitui**: —

### D-083 — Violação de `CHECK` nos testes do Estoque no MySQL

- **Data**: 2026-12-12
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: no MySQL, `rejectsNegativeBalanceAtTheDatabase` (existente) e `rejectsALowerCaseCodeAtTheDatabase` (D-081) violam um `CHECK` pelo `JdbcTemplate` e esperam `DataIntegrityViolationException`. O MySQL informa a violação de `CHECK` com o código 3819 e o SQLState genérico `HY000`, que a tabela de códigos do Spring JDBC 7.0.9 não classifica: o `JdbcTemplate` devolve `UncategorizedSQLException`. A aplicação não grava pelo `JdbcTemplate`, e sim pelo Hibernate 7.4.5, que converte o 3819 em `ConstraintViolationException` do tipo `CHECK`, traduzida pelo Spring em `DataIntegrityViolationException`.
- **Opções consideradas**: 1) executar o comando pelo `EntityManager` (`createNativeQuery`) e afirmar a `ConstraintViolationException` do Hibernate, com o tipo `CHECK` e o nome da constraint, como o teste do índice único do mesmo IT já faz. 2) mapear o 3819 num `sql-error-codes.xml` em `src/test/resources`, mantendo o `JdbcTemplate`: o ajuste existiria só nos testes e copiaria o bloco MySQL inteiro do Spring. 3) o mesmo mapeamento em `src/main/resources`, valendo em produção: arquivo de configuração novo para um caminho que a aplicação não usa.
- **Decisão**: (1).
- **Consequências**: + os testes exercitam o caminho de gravação da aplicação, e o assert fica mais preciso, com o tipo e o nome da constraint. − os dois testes passam a afirmar a exceção do Hibernate, e não a do Spring; a tradução do Hibernate para o Spring continua coberta pelos testes que gravam pelos adaptadores.
- **Y-statement**: no contexto dos testes de `CHECK` do Estoque no MySQL, diante de um código de erro que o Spring JDBC não classifica, decidimos violar o `CHECK` pelo Hibernate, que é o caminho da aplicação, para manter a prova no banco sem configuração nova, aceitando afirmar a exceção do Hibernate.
- **Documentos afetados**: plano local de implementação (F4-02).
- **ADR**: —
- **Substitui**: —

### D-084 — Violação de unicidade no MySQL na rede de segurança da D-011

- **Data**: 2026-12-12
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a D-011 discrimina as violações de integridade não tratadas pela aplicação: `409 unique-constraint-violation` para unicidade e `422 data-integrity-violation` para as demais. O `ProblemDetailExceptionHandler` do `common` reconhece a unicidade por `DuplicateKeyException` ou pelo SQLState `23505`, do PostgreSQL. No MySQL, uma violação de `UNIQUE` gravada pelo JPA chega como `DataIntegrityViolationException` com SQLState `23000`, e a resposta é `422 data-integrity-violation`. O caso aparece, por exemplo, em dois cadastros simultâneos do mesmo código de produto. A F4-02 encontrou a divergência, que está fora do escopo dela (o `common` foi tratado na F4-01).
- **Opções consideradas**: 1) uma tarefa nova no plano, depois da F4-02 e antes da F4-03, para o `common` reconhecer a unicidade também no MySQL, com teste nos dois bancos. 2) corrigir dentro da F4-02, misturando `common` e Estoque no mesmo commit. 3) só registrar a pendência, sem tarefa.
- **Decisão**: (1). A F4-02 mantém o escopo aprovado. A forma de reconhecer a unicidade no MySQL é decidida na tarefa nova.
- **Consequências**: + cada commit continua focado, e a divergência tem tarefa e prazo antes do fechamento da Fase 4. − até a tarefa nova, o Estoque no MySQL responde `422` onde o PostgreSQL responde `409` nesse caso raro.
- **Y-statement**: no contexto da rede de segurança de integridade do `common`, diante de uma violação de unicidade que o MySQL informa com outro SQLState, decidimos tratar a divergência numa tarefa própria antes da F4-03 para manter a F4-02 focada, aceitando a resposta `422` no intervalo.
- **Documentos afetados**: plano local de implementação (F4-02 e tarefa nova).
- **ADR**: ADR-014 (erros) deve registrar esta nuance
- **Substitui**: —

### D-085 — Reconhecimento da violação de unicidade nos dois bancos

- **Data**: 2026-12-12
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a D-084 criou a F4-02A para o `common` reconhecer a violação de unicidade também no MySQL. O `ProblemDetailExceptionHandler` reconhece a unicidade por `DuplicateKeyException` ou pelo SQLState `23505` da causa raiz. No MySQL, uma gravação pelo JPA chega como `DataIntegrityViolationException` com SQLState `23000` e código `1062`, porque o Spring ORM 7.0.9 traduz a `ConstraintViolationException` do Hibernate sem distinguir o tipo da restrição. O MySQL usa o mesmo `23000` para NOT NULL (`1048`) e chave estrangeira (`1451` e `1452`), então o SQLState sozinho não basta.
- **Opções consideradas**: 1) entregar a causa raiz ao `SQLStateSQLExceptionTranslator` do Spring JDBC e tratar como unicidade o que ele traduz em `DuplicateKeyException`: `23505`, ou `23000` com um código de chave duplicada de fabricante, como o `1062` do MySQL. 2) procurar na cadeia de causas a `ConstraintViolationException` do Hibernate com o tipo `UNIQUE`, que o dialeto classifica nos dois bancos; o handler web passaria a depender da API do Hibernate. 3) escrever no handler a condição `23000` com `1062`, ao lado do `23505`: o critério mais explícito, mas com um código de fabricante no `common`, e um terceiro banco exigiria outro.
- **Decisão**: (1). `DuplicateKeyException` continua reconhecida. O `spring-jdbc` já está no classpath do `common` pelo starter de JPA, sem dependência nova. As duas linhas da rede de segurança no `requisitos.md` §8.8 passam a citar os códigos do MySQL na própria F4-02A.
- **Consequências**: + `409 unique-constraint-violation` e `422 data-integrity-violation` valem igualmente nos dois bancos, mantendo o critério da D-011 pela causa raiz; + o handler não depende do ORM, e nenhum código de fabricante fica escrito no `common`. − a lista de códigos de chave duplicada é a do Spring; um banco fora dela responderia `422` à unicidade.
- **Y-statement**: no contexto da rede de segurança de integridade do `common`, diante de um MySQL que informa a unicidade com o SQLState genérico `23000`, decidimos classificar a causa raiz pelo tradutor de SQLState do Spring JDBC para reconhecer a unicidade nos dois bancos sem código de fabricante no `common`, aceitando depender da lista de códigos do Spring.
- **Documentos afetados**: `requisitos.md` §8.8 (duas linhas, atualizadas em 2026-12-12 após confirmação) · plano local de implementação (F4-02A).
- **ADR**: ADR-014 (erros) deve registrar esta nuance
- **Substitui**: —

### D-086 — Teste de integração da rede de segurança de integridade

- **Data**: 2026-12-12
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a F4-02A pede um teste no `common` que rode nas duas execuções do Failsafe (D-077). Os ITs existentes usam as tabelas técnicas, cuja única unicidade é a chave primária, enquanto o caso da D-084 é um `UNIQUE` secundário, como o código de produto.
- **Opções consideradas**: 1) um `DataIntegrityViolationIT` com uma aplicação de teste em pacote próprio e uma tabela `sample_items` (`UNIQUE` no código, `CHECK` na quantidade e `NOT NULL`), criada por um script SQL que serve aos dois bancos (`spring.sql.init`) e gravada pelo Spring Data. 2) o mesmo IT com `INSERT` nativo nas tabelas técnicas: chave primária repetida para o `409`, `NOT NULL` e `CHECK` para o `422`; nenhum DDL novo, mas a unicidade provada seria a da chave primária, em tabelas de outra responsabilidade.
- **Decisão**: (1). O script roda antes de o Hibernate validar o mapeamento. O IT grava de duas formas, com `flush` explícito no repositório e no `commit` da transação, porque as duas chegam ao handler por traduções diferentes do Spring. Ele prova o `409` para o código repetido e o `422` para o `NOT NULL`, que no MySQL tem o mesmo SQLState `23000` da unicidade, e para o `CHECK`.
- **Consequências**: + o cenário da D-084 fica provado no banco, sem mudar o `TestDatabase` nem o DDL de referência das tabelas técnicas. − a suíte de integração do `common` ganha um contexto Spring com contêiner em cada execução, e uma tabela que existe só no teste.
- **Y-statement**: no contexto do teste da rede de segurança de integridade nos dois bancos, diante de tabelas técnicas sem `UNIQUE` secundário, decidimos criar uma tabela própria do teste por um script comum aos dois bancos para reproduzir o código repetido da D-084, aceitando mais um contexto Spring na suíte de integração.
- **Documentos afetados**: plano local de implementação (F4-02A).
- **ADR**: —
- **Substitui**: —

### D-087 — Tag `v0.2.0` para o MySQL no Estoque

- **Data**: 2026-12-12
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a F4-03 fecha a mudança do Estoque para o MySQL (D-072) e precisava definir a tag da entrega. A `v0.1.0` marca a F1, com os dois serviços no PostgreSQL. O plano local de implementação reservava a `v0.2.0` para o fechamento da F2, que a D-029 deixou como evolução possível. Os documentos versionados chamam de "v0.1.0" a pilha em execução, que agora inclui o MySQL.
- **Opções consideradas**: 1) `v0.2.0`, versão minor: a mudança é de infraestrutura, e a API, as telas e os fluxos continuam iguais. 2) `v0.1.1`, que preserva a reserva da F2, mas é uma versão patch, e trocar o banco de um serviço não é correção. 3) nenhuma tag nova: a `main` avança sem marco, e a `v0.1.0` passa a divergir dela.
- **Decisão**: (1). As frases que descrevem a pilha em execução passam a citar a `v0.2.0`, e as que descrevem o escopo da F1 mantêm a `v0.1.0`. O `requisitos.md` §11 ganha uma nota sobre a `v0.2.0`. No plano local, a F2-15 passa a reservar a `v0.3.0`. O humano cria a tag depois do commit da F4-03.
- **Consequências**: + quem baixa a `v0.1.0` encontra os dois serviços no PostgreSQL, e quem baixa a `v0.2.0` encontra o Estoque no MySQL; cada frase dos documentos diz a que versão se refere. − os documentos passam a citar duas versões, e a numeração reservada para a F2 muda no plano local.
- **Y-statement**: no contexto do fechamento do MySQL no Estoque, diante de uma tag `v0.1.0` que descreve outra pilha, decidimos marcar a entrega como `v0.2.0` para que cada versão publicada corresponda aos seus bancos, aceitando renumerar a reserva da F2.
- **Documentos afetados**: `requisitos.md` (cabeçalho, §1.2, §2, §8.2 e §11) · `modelo-de-dados.md` §1.2 · `README.md` · plano local de implementação (F4-03 e F2-15).
- **ADR**: —
- **Substitui**: —

### D-088 — Senha de root do MySQL

- **Data**: 2026-12-12
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a imagem `mysql:8.4` só inicializa com uma destas variáveis: `MYSQL_ROOT_PASSWORD`, `MYSQL_ALLOW_EMPTY_PASSWORD` ou `MYSQL_RANDOM_ROOT_PASSWORD`. A D-073 define o usuário da aplicação pelas variáveis da imagem, e a D-082 fixa os nomes `MYSQL_STOCK_USER` e `MYSQL_STOCK_PASSWORD`. Nenhuma das duas trata da conta `root`.
- **Opções consideradas**: 1) `MYSQL_ROOT_PASSWORD`, com o valor de desenvolvimento `root` no `.env.example` e o mesmo default no `docker-compose.yml`, como o `POSTGRES_PASSWORD` da D-021. 2) `MYSQL_RANDOM_ROOT_PASSWORD=yes`: a imagem gera a senha e a imprime no log da primeira subida, sem variável nova, mas administrar o banco exige ler o log.
- **Decisão**: (1). A conta `root` serve só à administração. A aplicação e as migrações usam o usuário `stock_user`, sem privilégios de administrador (D-073).
- **Consequências**: + o banco pode ser administrado pelo host em `127.0.0.1:3307`, como os bancos PostgreSQL; + a stack continua subindo sem `.env`. − a senha de `root` é um valor fixo de desenvolvimento, aceitável porque a porta só é publicada em loopback (D-018).
- **Y-statement**: no contexto do contêiner `mysql-stock`, diante de uma imagem que exige definir a conta `root`, decidimos usar `MYSQL_ROOT_PASSWORD` com valor de desenvolvimento e default no Compose para seguir o padrão da D-021, aceitando uma senha fixa publicada só em loopback.
- **Documentos afetados**: `docker-compose.yml` · `.env.example` · `docs/adr/0004-banco-por-servico.md`.
- **ADR**: ADR-004
- **Substitui**: —

### D-089 — Estoque em MySQL no modelo de dados

- **Data**: 2026-12-12
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: o `modelo-de-dados.md` é a fonte da verdade das migrações e descreve o `stock_db` em PostgreSQL: tipos, padrões, índices parciais e trigrama, migrações `V1`–`V5`, seed e Apêndice A. Depois da F4-02, o Estoque roda só no MySQL (D-075 e D-079). As D-074, D-075, D-079 e D-080 deixaram para a F4-03 a atualização do documento, sem definir o formato.
- **Opções consideradas**: 1) descrever o MySQL no lugar do PostgreSQL em todas as seções do Estoque, nas tabelas técnicas e no Apêndice A, deixando o DDL PostgreSQL do Estoque no histórico do Git. 2) manter o texto PostgreSQL, marcado como válido até a `v0.1.0`, e acrescentar uma seção e um apêndice com o DDL MySQL e as diferenças. Essa opção mostra os dois bancos lado a lado, mas deixa o §4 em desacordo com o código.
- **Decisão**: (1). Mudam: o §1 (SGBD e escopo), o §2.3 (tipos MySQL ao lado dos PostgreSQL), o §4 (tipos, padrões e índices do `stock_db`), o §6 (diferenças das tabelas técnicas no MySQL, D-074), o §10.1 (`V1`–`V4` e pasta `db/seed`, D-079 e D-080), o §11 (busca sem índice), o §13 (seed só no perfil `demo`) e os Apêndices A.1, A.3 e A.4.
- **Consequências**: + o documento descreve o que roda e continua sendo a referência das migrações dos dois serviços. − o DDL PostgreSQL do Estoque só pode ser consultado na tag `v0.1.0` ou no histórico do Git.
- **Y-statement**: no contexto da fonte da verdade das migrações, diante do Estoque que passou a rodar só no MySQL, decidimos reescrever as seções do `stock_db` para o MySQL para que o documento continue correspondendo ao código, aceitando deixar o DDL PostgreSQL do Estoque no histórico.
- **Documentos afetados**: `modelo-de-dados.md`.
- **ADR**: —
- **Substitui**: —

### D-090 — Comentário do script de init do PostgreSQL

- **Data**: 2026-12-12
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: o comentário de `infra/postgres/init-db.sh` diz que o script serve aos dois contêineres (`postgres-stock` e `postgres-billing`). Depois da F4-03, só o `postgres-billing` o usa. O arquivo está fora da Entrega da F4-03.
- **Opções consideradas**: 1) ajustar só o comentário na F4-03, sem mudar o script. 2) manter a Entrega exata e deixar o comentário desatualizado.
- **Decisão**: (1).
- **Consequências**: + nenhum arquivo do repositório cita o contêiner removido. − a F4-03 altera um arquivo além dos listados na Entrega.
- **Y-statement**: no contexto da remoção do `postgres-stock`, diante de um comentário que o cita, decidimos corrigi-lo na mesma tarefa para manter a infra coerente, aceitando ampliar a Entrega em um comentário.
- **Documentos afetados**: `infra/postgres/init-db.sh` · plano local de implementação (F4-03).
- **ADR**: —
- **Substitui**: —

### D-091 — Limite de taxa com Redis no Gateway

- **Data**: 2026-12-15
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a API não tem login (D-029) nem limite de requisições. O projeto passa a incluir um uso de Redis com justificativa técnica, sem necessidade de negócio por trás. A D-029 encerrou a implementação na F1, com a D-072 como única exceção até aqui.
- **Opções consideradas**: 1) limite de taxa no `api-gateway`, com a contagem no Redis: um contador que pode se perder sem dano e que vale para todas as instâncias do Gateway. 2) cache de produtos no Faturamento: contraria a ADR-011, que não prevê réplica local de produtos, e um produto desativado poderia entrar numa nota enquanto o Estoque está fora do ar. 3) idempotência HTTP ou deduplicação de eventos no Redis: hoje a chave e o evento são gravados na mesma transação do negócio, e no Redis uma queda entre as duas gravações deixaria uma sem a outra.
- **Decisão**: (1). É uma nova exceção à D-029, restrita ao Gateway. As opções 2 e 3 ficam descartadas.
- **Consequências**: + a API ganha proteção contra excesso de requisições por cliente, com contagem compartilhada entre instâncias. − a stack local ganha um contêiner e o Gateway passa a depender de uma infraestrutura externa, com o comportamento em caso de falha definido na D-094.
- **Y-statement**: no contexto de uma API sem login nem limite, diante do interesse em mostrar Redis com uso justificado, decidimos limitar a taxa no Gateway com a contagem no Redis para proteger os serviços sem mover dados transacionais, aceitando mais um contêiner na stack.
- **Documentos afetados**: `requisitos.md` §7.3, §7.4, §8.1, §8.2, §8.8, §8.13, §11 e §14 (F5-01 e F5-02) · `docs/adr/0021-limite-de-taxa-com-redis.md` (F5-01) · plano local de implementação (Fase 5).
- **ADR**: ADR-021
- **Substitui**: —

### D-092 — Valores e contagem do limite de taxa

- **Data**: 2026-12-15
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a D-091 define o limite no Gateway, mas não o algoritmo nem os valores. O acompanhamento da impressão faz uma consulta a cada 1,5 s por até 30 s, e as telas fazem poucas requisições por ação.
- **Opções consideradas**: 1) `RequestRateLimiter` do Spring Cloud Gateway com `RedisRateLimiter`: balde de fichas num script Lua executado dentro do Redis, sem código de contagem no projeto. 2) filtro próprio, com controle total do algoritmo e mais código para manter e testar.
- **Decisão**: (1), com 20 requisições por segundo (`replenishRate`) e rajada de 40 (`burstCapacity`), contadas por rota e por cliente. O filtro é declarado em `default-filters` e vale para as duas rotas. Estoque e Faturamento têm contagens separadas.
- **Consequências**: + ler e gravar o saldo acontece num passo só, então requisições simultâneas não usam o mesmo saldo. − os valores foram escolhidos com folga sobre o uso das telas e não medidos sob carga.
- **Y-statement**: no contexto do limite no Gateway, diante da escolha entre um filtro pronto e um próprio, decidimos usar o `RequestRateLimiter` com 20 por segundo e rajada de 40 para ter uma contagem atômica sem código próprio, aceitando valores escolhidos sem medição.
- **Documentos afetados**: `requisitos.md` §7.4 (F5-01).
- **ADR**: ADR-021
- **Substitui**: —

### D-093 — Identificação do cliente no limite de taxa

- **Data**: 2026-12-15
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: sem login, o Gateway só distingue clientes pelo endereço de rede. Atrás do Nginx do frontend, o endereço da conexão é sempre o do Nginx. O Nginx acrescenta o endereço de quem chamou ao fim do `X-Forwarded-For` e preserva os valores que o cliente enviou.
- **Opções consideradas**: 1) o último endereço do `X-Forwarded-For`, escrito pelo Nginx, ou o endereço da conexão quando o cabeçalho não existe. 2) o primeiro endereço do cabeçalho: vem do cliente e pode ser trocado a cada requisição para fugir do limite. 3) só o endereço da conexão: todos os usuários do frontend dividiriam uma contagem.
- **Decisão**: (1), com `XForwardedRemoteAddressResolver.maxTrustedIndex(1)`.
- **Consequências**: + um endereço forjado no começo do cabeçalho não muda a contagem. − pessoas atrás do mesmo IP dividem o limite; com o login da F2, a chave passaria a ser o usuário do token. − quem chama o Gateway direto na porta 8080 pode forjar o cabeçalho; no Compose, ela só é publicada em `127.0.0.1` (D-018). − na demonstração local, o Docker apresenta todos os clientes com o mesmo IP.
- **Y-statement**: no contexto de uma API sem login atrás do Nginx, diante de um cabeçalho que o cliente pode forjar, decidimos usar só o endereço escrito pelo Nginx para que o limite não seja contornado, aceitando que clientes com o mesmo IP dividam a contagem.
- **Documentos afetados**: `requisitos.md` §7.4 (F5-01).
- **ADR**: ADR-021
- **Substitui**: —

### D-094 — Redis fora do ar

- **Data**: 2026-12-15
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: com a D-091, toda requisição à API consulta o Redis. Se ele cair, o `RedisRateLimiter` registra o erro e deixa a requisição passar, mas só depois do tempo de espera do cliente Redis, que é longo por padrão. O indicador do Redis no Actuator deixaria o Gateway `unhealthy` no Compose.
- **Opções consideradas**: 1) deixar passar sem limite, com tempos curtos e o Redis fora do health do Gateway. 2) recusar as requisições enquanto o Redis estiver fora: protege do abuso, mas uma falha no contador derruba a API inteira.
- **Decisão**: (1), com 200 ms para conectar e 200 ms por comando, e `management.health.redis.enabled: false`.
- **Consequências**: + uma queda do Redis não tira a API do ar. − durante a queda não há limite, cada requisição pode esperar até cerca de 200 ms a mais, e o Gateway registra um erro por requisição.
- **Y-statement**: no contexto de um limitador que depende do Redis, diante da queda dele, decidimos atender sem limite e responder rápido para manter a API no ar, aceitando ficar sem proteção contra excesso durante a queda.
- **Documentos afetados**: `requisitos.md` §7.3 (F5-01) e §8.13 (F5-02).
- **ADR**: ADR-021
- **Substitui**: —

### D-095 — Resposta `429` do Gateway

- **Data**: 2026-12-15
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: o catálogo de erros de `requisitos.md` §8.8 não prevê `429`, e o limitador responde com esse status sem corpo. RNF-OBS-05 pede o `traceId` no `ProblemDetail`.
- **Opções consideradas**: 1) `application/problem+json` no formato do §8.8, com um `type` novo. 2) manter o `429` sem corpo, sem código próprio, fora do padrão de erros do projeto.
- **Decisão**: (1). `type` `urn:problem-type:rate-limit-exceeded`, com os campos do §8.8, o `traceId` do `TraceIdFilter` e o cabeçalho `Retry-After: 1`. O filtro usa `throwOnLimit: true`, e um tratador no Gateway converte a exceção.
- **Consequências**: + o cliente trata o `429` como os outros erros da API e sabe quando tentar de novo. − o Gateway passa a produzir um `ProblemDetail` próprio, porque o tratador do `common` é da pilha Servlet e não serve ao WebFlux.
- **Y-statement**: no contexto do catálogo de erros da API, diante de um `429` sem corpo, decidimos responder no formato do projeto para manter um só padrão de erro, aceitando um tratador próprio no Gateway.
- **Documentos afetados**: `requisitos.md` §8.8 (F5-01).
- **ADR**: ADR-021
- **Substitui**: —

### D-096 — Dependências e contêiner do Redis

- **Data**: 2026-12-15
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: o Gateway não tem cliente Redis nem Testcontainers, e o Compose não tem Redis. O `RedisRateLimiter` exige o cliente reativo.
- **Opções consideradas**: para a imagem, 1) `redis` 8 em alpine, com versão fixa. 2) Valkey, substituto com licença BSD, menos conhecido. Para o teste, 1) `GenericContainer` com a imagem do Compose. 2) um módulo do Testcontainers próprio para Redis, que seria uma biblioteca nova.
- **Decisão**: (1) nos dois casos. `spring-boot-starter-data-redis-reactive` na versão do Spring Boot; em teste, `spring-boot-testcontainers` e `testcontainers-junit-jupiter`, já usados pelos serviços. No Compose, `redis:8.12.2-alpine` na rede `internal`, publicado em `127.0.0.1:6380`, sem volume. O `RateLimitIT` usa a mesma imagem.
- **Consequências**: + o teste roda na versão de Redis da stack, e nenhuma versão nova entra no POM. − recriar o contêiner zera as contagens, sem dano. − a versão da imagem precisa ser atualizada em dois lugares, no Compose e no teste.
- **Y-statement**: no contexto da inclusão do Redis, diante das opções de imagem e de teste, decidimos usar o Redis 8 com versão fixa e os módulos de teste já presentes para não acrescentar bibliotecas, aceitando repetir a versão da imagem no teste.
- **Documentos afetados**: `backend/api-gateway/pom.xml` (F5-01) · `docker-compose.yml` e `requisitos.md` §8.2 e §8.13 (F5-02).
- **ADR**: ADR-021
- **Substitui**: —

### D-097 — Tag `v0.3.0` para o limite de taxa

- **Data**: 2026-12-15
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a Fase 5 acrescenta o limite de taxa à pilha da `v0.2.0`. A D-087 reservou a `v0.3.0` para o fechamento da F2, que continua como evolução possível (D-029).
- **Opções consideradas**: 1) `v0.3.0`, versão minor: a API ganha uma resposta nova. 2) nenhuma tag nova: a `main` passa a divergir da `v0.2.0` sem marco.
- **Decisão**: (1). No plano local, a F2-15 passa a reservar a `v0.4.0`. O humano cria a tag depois do commit da F5-02.
- **Consequências**: + a versão publicada corresponde à pilha que ela descreve. − a numeração reservada para a F2 muda de novo no plano local.
- **Y-statement**: no contexto do fechamento da Fase 5, diante de uma pilha diferente da `v0.2.0`, decidimos marcar a entrega como `v0.3.0` para que a tag corresponda ao que roda, aceitando renumerar a reserva da F2.
- **Documentos afetados**: `requisitos.md` (cabeçalho, §8.2 e §11) e `README.md` (F5-02) · plano local de implementação (F5-02 e F2-15).
- **ADR**: —
- **Substitui**: —

### D-098 — Cabeçalhos do limite de taxa

- **Data**: 2026-12-15
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: o `RedisRateLimiter` acrescenta quatro cabeçalhos a toda resposta das rotas: `X-RateLimit-Remaining`, `X-RateLimit-Replenish-Rate`, `X-RateLimit-Burst-Capacity` e `X-RateLimit-Requested-Tokens`. Eles mudam o contrato REST, e as D-091 a D-097 não tratam deles.
- **Opções consideradas**: 1) manter e documentar: o cliente vê quanto resta e, sem o Redis, `X-RateLimit-Remaining` vale `-1`. 2) desligar com `include-headers: false`: contrato menor, mas a passagem livre da D-094 só poderia ser provada pela ausência de `429`.
- **Decisão**: (1). Os cabeçalhos não entram na lista exposta pelo CORS (D-059), porque o frontend não os lê.
- **Consequências**: + o teste e o roteiro de demonstração conferem pelo `-1` que a requisição passou sem limite. − a resposta revela a configuração do limite e se o Redis está fora do ar.
- **Y-statement**: no contexto das respostas do Gateway, diante de cabeçalhos que o limitador acrescenta sozinho, decidimos mantê-los e documentá-los para que o cliente e os testes vejam o estado do limite, aceitando revelar essa configuração.
- **Documentos afetados**: `requisitos.md` §8.8 (F5-01).
- **ADR**: ADR-021
- **Substitui**: —

### D-099 — Teste de rotas do Gateway sem Redis

- **Data**: 2026-12-15
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: o `GatewayRoutingTest` roda sem Docker (D-058). Com o limitador em `default-filters`, toda rota passa a consultar o Redis.
- **Opções consideradas**: 1) apontar o Redis do teste para uma porta sem servidor: a configuração testada é a de produção, e a D-094 deixa as requisições passarem. 2) criar uma propriedade que liga ou desliga o filtro: teste mais rápido e log limpo, com uma configuração que só existiria para o teste.
- **Decisão**: (1).
- **Consequências**: + o teste também prova que o Gateway sobe e encaminha requisições sem Redis. − cada requisição do teste pode esperar até cerca de 200 ms e registra um erro no log.
- **Y-statement**: no contexto de um teste de rotas sem Docker, diante de um filtro que consulta o Redis, decidimos usar uma porta sem servidor para testar a configuração de produção, aceitando erros esperados no log do teste.
- **Documentos afetados**: plano local de implementação (F5-01).
- **ADR**: —
- **Substitui**: —

### D-100 — Subida do Gateway sem esperar o Redis

- **Data**: 2026-12-15
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a F5-02 inclui o Redis no Compose. O RNF-RES-06 pede `depends_on` com `service_healthy` para ordenar a subida, e o RNF-RES-05 pede que os serviços iniciem com a infraestrutura temporariamente indisponível. A D-094 define que o Gateway atende sem limite quando o Redis está fora do ar.
- **Opções consideradas**: 1) não declarar o Redis no `depends_on` do `api-gateway`: um Redis parado não impede a API de subir. 2) esperar o Redis ficar `healthy`: o limite vale desde a primeira requisição, mas um Redis com problema impede a subida do Gateway e do frontend.
- **Decisão**: (1). O serviço `redis` tem healthcheck, e o `docker compose up --wait` espera por ele como pelos outros.
- **Consequências**: + a regra da D-094 vale também na subida. − nos primeiros instantes, o Gateway pode atender sem limite.
- **Y-statement**: no contexto da ordem de subida da stack, diante de um Redis de que o Gateway não depende para atender, decidimos não declarar a espera no Compose para que uma falha dele não impeça a API de subir, aceitando uma janela curta sem limite.
- **Documentos afetados**: `docker-compose.yml` e `requisitos.md` §8.13 (F5-02).
- **ADR**: —
- **Substitui**: —

### D-101 — Trechos do `requisitos.md` alinhados à `v0.3.0`

- **Data**: 2026-12-15
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a Entrega da F5-02 cita o §8.2, o §8.13, o §11 e o §14 do `requisitos.md`, e a D-097 acrescenta o cabeçalho. Outros quatro trechos ficariam em desacordo com o código: o RF-RES-01, que não prevê o `429`; o diagrama do §2.3, sem o Redis; e o §1.2 e o §2, que descrevem a `v0.2.0`.
- **Opções consideradas**: 1) ampliar a Entrega com os quatro trechos. 2) manter a Entrega exata e corrigir o documento em outra tarefa.
- **Decisão**: (1). Em `429`, a interface mostra um snackbar que pede para aguardar, sem repetir a requisição sozinha.
- **Consequências**: + o documento continua descrevendo o que roda. − a F5-02 altera mais trechos do que a Entrega original.
- **Y-statement**: no contexto do fechamento da Fase 5, diante de trechos que a Entrega não listava, decidimos atualizá-los na mesma tarefa para manter o `requisitos.md` coerente com o código, aceitando uma tarefa um pouco maior.
- **Documentos afetados**: `requisitos.md` §1.2, §2, §2.3 e §3.7 · plano local de implementação (F5-02).
- **ADR**: —
- **Substitui**: —

### D-102 — Limite da espera pela conexão com o Redis

- **Data**: 2026-12-15
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: a verificação da F5-02 mostrou que os tempos da D-094 não bastam enquanto o Gateway não tem conexão com o Redis. A fábrica de conexões do Lettuce abre a primeira conexão de forma síncrona, uma chamada por vez, nas threads que atendem HTTP. Com o contêiner do Redis parado, o nome `redis` deixa de existir na rede do Compose, e descobrir isso levou cerca de 4 s por tentativa. Num Gateway reiniciado nessa situação, cada requisição levou cerca de 4 s, uma rajada de 120 ficou presa por mais de 60 s e o contêiner ficou `unhealthy`. Se o Redis cai depois de conectado, isso não acontece: a resposta leva cerca de 0,25 s.
- **Opções consideradas**: 1) limitar a espera no código do Gateway: a consulta ao Redis roda fora das threads HTTP e falha depois de um prazo total. 2) fazer o Gateway esperar o Redis para subir, no lugar da D-100: não cobre um Gateway reiniciado sozinho, e um Redis com problema impede a API de subir. 3) registrar como limite conhecido: a D-094 deixaria de valer nesse caso.
- **Decisão**: (1), com a classe `TimeLimitedRedisTemplate` no lugar do `ReactiveStringRedisTemplate` do Spring Boot. O prazo é a soma dos dois tempos da D-094, 400 ms, sem propriedade nova. O `RedisRateLimiter` continua o mesmo e trata o prazo vencido como qualquer falha do Redis. O `RateLimitIT` ganha um teste com um servidor que aceita a conexão e nunca responde.
- **Consequências**: + sem o Redis, o Gateway responde rápido também quando nunca chegou a se conectar, e o limite volta sozinho quando o Redis volta. − o Gateway tem mais uma classe própria, que depende de o `RedisRateLimiter` usar esse template. − a primeira requisição depois da subida pode passar sem limite, se a conexão demorar mais que o prazo.
- **Y-statement**: no contexto de um Gateway que sobe com o Redis parado, diante de uma conexão síncrona que trava as threads HTTP, decidimos limitar a espera total no código para cumprir a D-094 em qualquer ordem de subida, aceitando uma classe própria no Gateway.
- **Documentos afetados**: plano local de implementação (F5-02).
- **ADR**: ADR-021
- **Substitui**: —

### D-103 — Ordem de criação dos eventos na outbox

- **Data**: 2026-12-15
- **Status**: aceita
- **Decisor**: humano (proposta: agente)
- **Contexto**: no `./mvnw verify` da F5-02, o teste `OutboxMessagingIT.preservesOrderPerKey` falhou com eventos da mesma chave publicados fora de ordem, e voltou a falhar em 5 de 7 repetições. O código do `common` era o da `v0.2.0`. O poller publica em ordem de `created_at` e desempata pelo `id`, que é aleatório. O `created_at` vinha direto do relógio do Java, que no Windows avança em saltos medidos de 1 a 16 ms: eventos gravados no mesmo salto empatavam. No Linux, onde o Compose roda, o relógio é fino e o empate é improvável.
- **Opções consideradas**: 1) o `OutboxWriter` garantir um `created_at` sempre crescente dentro de cada processo, somando 1 µs ao último valor quando o relógio não avança. 2) uma coluna de sequência em `outbox_events`, que também ordenaria eventos de instâncias diferentes, com migração nos dois serviços. 3) deixar o defeito registrado como pendência, com o build falhando às vezes no Windows.
- **Decisão**: (1). O schema, o contrato dos eventos e a consulta do poller não mudam. O microssegundo é a precisão da coluna nos dois bancos. A correção é a tarefa F5-02A, com commit próprio.
- **Consequências**: + eventos gravados pelo mesmo processo são publicados na ordem em que foram gravados, também quando o relógio da máquina volta. − duas instâncias do mesmo serviço ainda podem gravar o mesmo `created_at`; a entrega atual roda uma instância de cada. − se o relógio adiantar e for corrigido, os eventos seguintes ficam com horário adiantado até o relógio alcançá-los.
- **Y-statement**: no contexto da publicação ordenada pela outbox, diante de um relógio que repete valores, decidimos tornar o `created_at` crescente no `OutboxWriter` para manter a ordem por chave sem mudar o schema, aceitando não ordenar eventos de instâncias diferentes.
- **Documentos afetados**: `README.md` (contagem de testes) · plano local de implementação (F5-02A).
- **ADR**: —
- **Substitui**: —
