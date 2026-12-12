-- Test-only MySQL copy of the technical tables DDL, counterpart of technical_tables.sql (D-073, D-074,
-- D-075). It lets the common module validate its JPA mappings (ddl-auto=validate) and run its native
-- statements on MySQL 8.4. Differences from PostgreSQL: BINARY(16) for uuid, DATETIME(6) holding UTC
-- for timestamptz, JSON for jsonb, a composite index instead of the partial ix_outbox_events_pending,
-- comments in the table definition and the utf8mb4_0900_as_cs collation, so that = and UNIQUE tell
-- case and accents apart as they do on PostgreSQL.
CREATE TABLE outbox_events (
    id              BINARY(16)    NOT NULL,
    aggregate_type  VARCHAR(50)   NOT NULL,
    aggregate_id    BINARY(16)    NOT NULL,
    event_type      VARCHAR(100)  NOT NULL,
    topic           VARCHAR(100)  NOT NULL,
    partition_key   VARCHAR(100)  NOT NULL,
    payload         JSON          NOT NULL,
    headers         JSON          NOT NULL DEFAULT (JSON_OBJECT()),
    attempts        INT           NOT NULL DEFAULT 0,
    last_error      TEXT,
    created_at      DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    published_at    DATETIME(6),
    failed_at       DATETIME(6),
    CONSTRAINT pk_outbox_events PRIMARY KEY (id),
    CONSTRAINT ck_outbox_events_terminal CHECK (published_at IS NULL OR failed_at IS NULL),
    INDEX ix_outbox_events_pending   (published_at, failed_at, created_at),
    INDEX ix_outbox_events_aggregate (aggregate_type, aggregate_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_as_cs
  COMMENT = 'Outbox transacional: eventos a publicar no Kafka (published_at IS NULL AND failed_at IS NULL = pendente; failed_at = abandonado após falhas definitivas)';

CREATE TABLE processed_events (
    event_id        BINARY(16)    NOT NULL,
    consumer_group  VARCHAR(100)  NOT NULL,
    event_type      VARCHAR(100)  NOT NULL,
    processed_at    DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_processed_events PRIMARY KEY (event_id, consumer_group),
    INDEX ix_processed_events_processed_at (processed_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_as_cs
  COMMENT = 'Deduplicação de eventos consumidos (idempotência de mensageria)';

CREATE TABLE idempotency_keys (
    idempotency_key   BINARY(16)    NOT NULL,
    user_id           VARCHAR(100)  NOT NULL,
    route             VARCHAR(200)  NOT NULL,
    request_hash      VARCHAR(64)   NOT NULL,
    state             VARCHAR(20)   NOT NULL,
    response_status   INT,
    response_body     JSON,
    response_headers  JSON,
    created_at        DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    expires_at        DATETIME(6)   NOT NULL,
    CONSTRAINT pk_idempotency_keys           PRIMARY KEY (idempotency_key, user_id),
    CONSTRAINT ck_idempotency_keys_state     CHECK (state IN ('IN_FLIGHT', 'COMPLETED')),
    CONSTRAINT ck_idempotency_keys_completed CHECK (state <> 'COMPLETED' OR response_status IS NOT NULL),
    INDEX ix_idempotency_keys_expires (expires_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_as_cs
  COMMENT = 'Idempotência HTTP: respostas armazenadas por Idempotency-Key e usuário (TTL 24 h)';
