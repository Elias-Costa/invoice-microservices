-- MySQL has no partial indexes (D-075). ck_stock_movements_reference allows reference_id only on
-- INVOICE_DEBIT rows and a MySQL UNIQUE accepts many NULLs, so the full unique index still allows a
-- single invoice debit per invoice and product.
CREATE TABLE stock_movements (
    id                BINARY(16)    NOT NULL,
    product_id        BINARY(16)    NOT NULL,
    type              VARCHAR(20)   NOT NULL,
    quantity          INT           NOT NULL,
    balance_after     INT           NOT NULL,
    reason            VARCHAR(200),
    reference_id      BINARY(16),
    reference_number  BIGINT,
    created_by        VARCHAR(100)  NOT NULL,
    created_at        DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_stock_movements               PRIMARY KEY (id),
    CONSTRAINT fk_stock_movements_product       FOREIGN KEY (product_id) REFERENCES products (id),
    CONSTRAINT ck_stock_movements_type          CHECK (type IN ('INITIAL', 'INBOUND', 'OUTBOUND', 'INVOICE_DEBIT')),
    CONSTRAINT ck_stock_movements_quantity      CHECK ((type = 'INITIAL' AND quantity >= 0) OR (type <> 'INITIAL' AND quantity > 0)),
    CONSTRAINT ck_stock_movements_balance_after CHECK (balance_after >= 0),
    CONSTRAINT ck_stock_movements_reference     CHECK ((type = 'INVOICE_DEBIT') = (reference_id IS NOT NULL AND reference_number IS NOT NULL)),
    CONSTRAINT ck_stock_movements_reason        CHECK (type IN ('INITIAL', 'INVOICE_DEBIT') OR reason IS NOT NULL),
    INDEX ix_stock_movements_product_created (product_id, created_at DESC),
    UNIQUE INDEX ux_stock_movements_invoice_product (reference_id, product_id),
    INDEX ix_stock_movements_reference (reference_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_as_cs
  COMMENT = 'Histórico imutável (append-only) de alterações de saldo';
