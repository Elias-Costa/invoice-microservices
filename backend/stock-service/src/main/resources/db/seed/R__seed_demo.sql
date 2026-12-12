-- Demonstration data (modelo-de-dados.md §13.1–§13.3). Flyway reads this folder only in the demo
-- profile (D-075, D-080). Fixed ids keep the references to billing_db, and ON DUPLICATE KEY UPDATE
-- turns a re-run into a no-op. UUID_TO_BIN without the swap flag matches Hibernate's BINARY(16).
INSERT INTO products (id, code, description, unit_price, balance, active, created_by) VALUES
    (UUID_TO_BIN('a0000000-0000-4000-8000-000000000001'), 'PAR-M6-20',   'Parafuso sextavado M6 x 20 mm',          0.35,  500, TRUE,  'seed'),
    (UUID_TO_BIN('a0000000-0000-4000-8000-000000000002'), 'POR-M6',      'Porca sextavada M6',                     0.20,  480, TRUE,  'seed'),
    (UUID_TO_BIN('a0000000-0000-4000-8000-000000000003'), 'ARR-M6',      'Arruela lisa M6',                       0.10, 1000, TRUE,  'seed'),
    (UUID_TO_BIN('a0000000-0000-4000-8000-000000000004'), 'CHV-FEN-6',   'Chave de fenda 6 mm',                   12.90,   25, TRUE,  'seed'),
    (UUID_TO_BIN('a0000000-0000-4000-8000-000000000005'), 'CHV-PHI-2',   'Chave Phillips nº 2',                   13.50,   18, TRUE,  'seed'),
    (UUID_TO_BIN('a0000000-0000-4000-8000-000000000006'), 'MAR-500',     'Martelo unha 500 g',                    45.00,   10, TRUE,  'seed'),
    (UUID_TO_BIN('a0000000-0000-4000-8000-000000000007'), 'TRE-5M',      'Trena 5 m',                             22.00,    1, TRUE,  'seed'),
    (UUID_TO_BIN('a0000000-0000-4000-8000-000000000008'), 'FUR-IMP-650', 'Furadeira de impacto 650 W',           289.90,    3, TRUE,  'seed'),
    (UUID_TO_BIN('a0000000-0000-4000-8000-000000000009'), 'BRO-ACO-8',   'Broca aço rápido 8 mm',                 8.75,    0, TRUE,  'seed'),
    (UUID_TO_BIN('a0000000-0000-4000-8000-000000000010'), 'FIT-ISO-19',  'Fita isolante 19 mm x 10 m',             4.50,   60, TRUE,  'seed'),
    (UUID_TO_BIN('a0000000-0000-4000-8000-000000000011'), 'LIX-120',     'Lixa d''água grão 120',                  1.80,  200, TRUE,  'seed'),
    (UUID_TO_BIN('a0000000-0000-4000-8000-000000000012'), 'SER-MAN-22',  'Serrote manual 22" (descontinuado)',    35.00,    4, FALSE, 'seed')
ON DUPLICATE KEY UPDATE id = id;

INSERT INTO stock_movements (id, product_id, type, quantity, balance_after, created_by, created_at) VALUES
    (UUID_TO_BIN('f0000000-0000-4000-8000-000000000001'), UUID_TO_BIN('a0000000-0000-4000-8000-000000000001'), 'INITIAL',  600,  600, 'seed', NOW(6) - INTERVAL 30 DAY),
    (UUID_TO_BIN('f0000000-0000-4000-8000-000000000002'), UUID_TO_BIN('a0000000-0000-4000-8000-000000000002'), 'INITIAL',  580,  580, 'seed', NOW(6) - INTERVAL 30 DAY),
    (UUID_TO_BIN('f0000000-0000-4000-8000-000000000003'), UUID_TO_BIN('a0000000-0000-4000-8000-000000000003'), 'INITIAL', 1000, 1000, 'seed', NOW(6) - INTERVAL 30 DAY),
    (UUID_TO_BIN('f0000000-0000-4000-8000-000000000004'), UUID_TO_BIN('a0000000-0000-4000-8000-000000000004'), 'INITIAL',   25,   25, 'seed', NOW(6) - INTERVAL 30 DAY),
    (UUID_TO_BIN('f0000000-0000-4000-8000-000000000005'), UUID_TO_BIN('a0000000-0000-4000-8000-000000000005'), 'INITIAL',   18,   18, 'seed', NOW(6) - INTERVAL 30 DAY),
    (UUID_TO_BIN('f0000000-0000-4000-8000-000000000006'), UUID_TO_BIN('a0000000-0000-4000-8000-000000000006'), 'INITIAL',   10,   10, 'seed', NOW(6) - INTERVAL 30 DAY),
    (UUID_TO_BIN('f0000000-0000-4000-8000-000000000007'), UUID_TO_BIN('a0000000-0000-4000-8000-000000000007'), 'INITIAL',    1,    1, 'seed', NOW(6) - INTERVAL 30 DAY),
    (UUID_TO_BIN('f0000000-0000-4000-8000-000000000008'), UUID_TO_BIN('a0000000-0000-4000-8000-000000000008'), 'INITIAL',    3,    3, 'seed', NOW(6) - INTERVAL 30 DAY),
    (UUID_TO_BIN('f0000000-0000-4000-8000-000000000009'), UUID_TO_BIN('a0000000-0000-4000-8000-000000000009'), 'INITIAL',    0,    0, 'seed', NOW(6) - INTERVAL 30 DAY),
    (UUID_TO_BIN('f0000000-0000-4000-8000-000000000010'), UUID_TO_BIN('a0000000-0000-4000-8000-000000000010'), 'INITIAL',   60,   60, 'seed', NOW(6) - INTERVAL 30 DAY),
    (UUID_TO_BIN('f0000000-0000-4000-8000-000000000011'), UUID_TO_BIN('a0000000-0000-4000-8000-000000000011'), 'INITIAL',  200,  200, 'seed', NOW(6) - INTERVAL 30 DAY),
    (UUID_TO_BIN('f0000000-0000-4000-8000-000000000012'), UUID_TO_BIN('a0000000-0000-4000-8000-000000000012'), 'INITIAL',    4,    4, 'seed', NOW(6) - INTERVAL 30 DAY)
ON DUPLICATE KEY UPDATE id = id;

INSERT INTO stock_movements (id, product_id, type, quantity, balance_after, reference_id, reference_number, created_by, created_at) VALUES
    (UUID_TO_BIN('f0000000-0000-4000-8000-000000000013'), UUID_TO_BIN('a0000000-0000-4000-8000-000000000001'), 'INVOICE_DEBIT', 100, 500, UUID_TO_BIN('b0000000-0000-4000-8000-000000000001'), 1, 'admin', NOW(6) - INTERVAL 7 DAY),
    (UUID_TO_BIN('f0000000-0000-4000-8000-000000000014'), UUID_TO_BIN('a0000000-0000-4000-8000-000000000002'), 'INVOICE_DEBIT', 100, 480, UUID_TO_BIN('b0000000-0000-4000-8000-000000000001'), 1, 'admin', NOW(6) - INTERVAL 7 DAY)
ON DUPLICATE KEY UPDATE id = id;

INSERT INTO invoice_debits (print_request_id, invoice_id, invoice_number, request_event_id, outcome, details, processed_at) VALUES
    (UUID_TO_BIN('d0000000-0000-4000-8000-000000000001'), UUID_TO_BIN('b0000000-0000-4000-8000-000000000001'), 1,
     UUID_TO_BIN('e0000000-0000-4000-8000-000000000001'), 'CONFIRMED',
     '[{"productId":"a0000000-0000-4000-8000-000000000001","quantity":100,"balanceAfter":500},
       {"productId":"a0000000-0000-4000-8000-000000000002","quantity":100,"balanceAfter":480}]',
     NOW(6) - INTERVAL 7 DAY)
ON DUPLICATE KEY UPDATE print_request_id = print_request_id;
