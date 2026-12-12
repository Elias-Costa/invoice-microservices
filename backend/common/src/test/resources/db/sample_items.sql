-- Test-only table of DataIntegrityViolationIT (D-086), run by spring.sql.init before Hibernate validates
-- the mapping. The same DDL serves PostgreSQL 16 and MySQL 8.4: a secondary UNIQUE like a product code
-- (D-084), a CHECK and a NOT NULL, to provoke on the real database each violation that the shared error
-- handling must tell apart (D-011, D-085).
CREATE TABLE sample_items (
    id        BIGINT       NOT NULL,
    code      VARCHAR(30)  NOT NULL,
    quantity  INT          NOT NULL,
    CONSTRAINT pk_sample_items PRIMARY KEY (id),
    CONSTRAINT uk_sample_items_code UNIQUE (code),
    CONSTRAINT ck_sample_items_quantity CHECK (quantity >= 0)
);
