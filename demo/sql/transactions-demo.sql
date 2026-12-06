-- Demo 3b: transactions and locking in two psql windows (run the steps by hand).
-- Window A and window B:  docker compose exec db psql -U shop -d shop

-- ---------- Atomicity: ROLLBACK undoes everything ----------
BEGIN;
UPDATE products SET stock = stock - 1 WHERE id = 1;
SELECT id, stock FROM products WHERE id = 1;   -- decreased inside the transaction
ROLLBACK;
SELECT id, stock FROM products WHERE id = 1;   -- back to the old value

-- ---------- Row locks: a second writer waits ----------
-- A: BEGIN; UPDATE products SET stock = stock - 1 WHERE id = 2;
-- B: BEGIN; UPDATE products SET stock = stock - 1 WHERE id = 2;   -- blocks, waits for A
-- A: COMMIT;                                                      -- B continues now
-- B: COMMIT;

-- ---------- MVCC: readers do not block writers ----------
-- A: BEGIN ISOLATION LEVEL REPEATABLE READ; SELECT price FROM products WHERE id = 3;
-- B: UPDATE products SET price = price + 1 WHERE id = 3;          -- not blocked
-- A: SELECT price FROM products WHERE id = 3;                     -- still the OLD price (snapshot)
-- A: COMMIT; SELECT price FROM products WHERE id = 3;             -- now the new price

-- ---------- Pessimistic lock: SELECT ... FOR UPDATE ----------
-- A: BEGIN; SELECT stock FROM products WHERE id = 4 FOR UPDATE;
-- B: BEGIN; SELECT stock FROM products WHERE id = 4 FOR UPDATE;   -- waits for A
-- A: COMMIT;  B: COMMIT;
