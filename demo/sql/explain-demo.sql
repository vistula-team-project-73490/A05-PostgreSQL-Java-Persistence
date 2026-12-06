-- Demo 6: how an index changes the query plan.
-- Run:  docker compose exec db psql -U shop -d shop -f /sql/explain-demo.sql
-- Works on a copy of the orders table so the application data is untouched.

\timing on
DROP TABLE IF EXISTS orders_big;

-- 1. a bigger table: 500 000 orders for 50 000 customers
CREATE TABLE orders_big AS
SELECT g AS id, 1 + (g::bigint * 7919) % 50000 AS customer_id,
       TIMESTAMPTZ '2026-01-01' + (g % 300) * INTERVAL '1 day' AS created_at,
       (g % 1000) + 0.99 AS total
FROM generate_series(1, 500000) AS g;
ANALYZE orders_big;

-- 2. without an index: PostgreSQL must read the whole table (Seq Scan)
EXPLAIN (ANALYZE, BUFFERS)
SELECT id, total FROM orders_big WHERE customer_id = 4242;

-- 3. add a B-tree index on the filtered column
CREATE INDEX idx_orders_big_customer ON orders_big(customer_id);
ANALYZE orders_big;

-- 4. same query: now an Index / Bitmap Index Scan touches only the matching rows
EXPLAIN (ANALYZE, BUFFERS)
SELECT id, total FROM orders_big WHERE customer_id = 4242;

-- 5. composite index for "filter + sort": the ORDER BY needs no extra sort step
CREATE INDEX idx_orders_big_customer_date ON orders_big(customer_id, created_at DESC);
EXPLAIN ANALYZE
SELECT id, created_at FROM orders_big WHERE customer_id = 4242 ORDER BY created_at DESC LIMIT 5;

DROP TABLE orders_big;
