-- MySQL has no partial indexes (D-075): the stored generated column confirmed_invoice_id holds the
-- invoice only on CONFIRMED rows, so its UNIQUE index allows at most one confirmed debit per invoice
-- and any number of rejected ones. The application never reads or writes it.
CREATE TABLE invoice_debits (
    print_request_id      BINARY(16)    NOT NULL,
    invoice_id            BINARY(16)    NOT NULL,
    invoice_number        BIGINT        NOT NULL,
    request_event_id      BINARY(16)    NOT NULL,
    outcome               VARCHAR(20)   NOT NULL,
    reason                VARCHAR(30),
    details               JSON,
    processed_at          DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    confirmed_invoice_id  BINARY(16)    GENERATED ALWAYS AS (IF(outcome = 'CONFIRMED', invoice_id, NULL)) STORED
        COMMENT 'invoice_id das baixas CONFIRMED; sustenta ux_invoice_debits_confirmed',
    CONSTRAINT pk_invoice_debits               PRIMARY KEY (print_request_id),
    CONSTRAINT uk_invoice_debits_request_event UNIQUE (request_event_id),
    CONSTRAINT ck_invoice_debits_outcome       CHECK (outcome IN ('CONFIRMED', 'REJECTED')),
    CONSTRAINT ck_invoice_debits_reason        CHECK ((outcome = 'REJECTED') = (reason IS NOT NULL)),
    CONSTRAINT ck_invoice_debits_reason_values CHECK (reason IS NULL OR reason IN ('INSUFFICIENT_STOCK', 'PRODUCT_INACTIVE', 'PRODUCT_NOT_FOUND')),
    UNIQUE INDEX ux_invoice_debits_confirmed (confirmed_invoice_id),
    INDEX ix_invoice_debits_invoice (invoice_id, processed_at DESC)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_as_cs
  COMMENT = 'Log da Saga: resultado de cada solicitação de baixa por nota fiscal';
