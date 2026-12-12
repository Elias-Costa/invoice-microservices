-- MySQL 8.4 (D-072, D-075). The utf8mb4_0900_as_cs collation makes = and UNIQUE tell case and
-- accents apart (D-073), and the 'c' flag keeps REGEXP_LIKE case-sensitive.
CREATE TABLE products (
    id           BINARY(16)     NOT NULL,
    code         VARCHAR(30)    NOT NULL COMMENT 'Código de negócio, único, maiúsculas, imutável',
    description  VARCHAR(200)   NOT NULL,
    unit_price   DECIMAL(15,2)  NOT NULL,
    balance      INT            NOT NULL DEFAULT 0 COMMENT 'Saldo atual; alterado somente via stock_movements',
    active       BOOLEAN        NOT NULL DEFAULT TRUE,
    version      BIGINT         NOT NULL DEFAULT 0 COMMENT 'Locking otimista (JPA @Version)',
    created_by   VARCHAR(100)   NOT NULL,
    created_at   DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_by   VARCHAR(100),
    updated_at   DATETIME(6),
    CONSTRAINT pk_products             PRIMARY KEY (id),
    CONSTRAINT uk_products_code        UNIQUE (code),
    CONSTRAINT ck_products_code_format CHECK (REGEXP_LIKE(code, '^[A-Z0-9][A-Z0-9._-]{0,29}$', 'c')),
    CONSTRAINT ck_products_unit_price  CHECK (unit_price >= 0),
    CONSTRAINT ck_products_balance     CHECK (balance >= 0),
    INDEX ix_products_active_code (active, code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_as_cs
  COMMENT = 'Produtos cadastrados no estoque (agregado Product)';
