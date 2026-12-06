-- V2: deterministic sample data (same result on every fresh database)

INSERT INTO customers (name, email, city)
SELECT (ARRAY['Anna','Piotr','Kasia','Tomasz','Ola','Marek','Ewa','Jan','Zofia','Adam'])[1 + (i % 10)]
       || ' ' ||
       (ARRAY['Nowak','Kowalski','Wisniewska','Wojcik','Kaminska','Lewandowski','Zielinska'])[1 + (i % 7)],
       'customer' || i || '@example.com',
       (ARRAY['Warsaw','Krakow','Gdansk','Wroclaw','Poznan','Lodz'])[1 + ((i / 2) % 6)]
FROM generate_series(1, 30) AS i;

INSERT INTO products (sku, name, category, price, stock)
SELECT upper(left(cat, 3)) || '-' || lpad(i::text, 4, '0'),
       initcap(cat) || ' item ' || i,
       cat,
       CASE cat WHEN 'laptops'  THEN 2500 + (i * 137) % 4000
                WHEN 'books'    THEN 20 + (i * 13) % 70
                WHEN 'clothing' THEN 30 + (i * 29) % 270
                ELSE                 25 + (i * 11) % 65 END,
       500
FROM generate_series(1, 24) AS i,
     LATERAL (SELECT (ARRAY['books','laptops','clothing','coffee'])[1 + (i % 4)] AS cat) c;

INSERT INTO orders (customer_id, created_at, status)
SELECT 1 + (i * 7) % 30,
       TIMESTAMPTZ '2026-01-01 10:00:00+01' + (i * 37) * INTERVAL '1 hour',
       (ARRAY['NEW','PAID','SHIPPED','PAID'])[1 + (i % 4)]
FROM generate_series(1, 300) AS i;

-- 1 to 3 lines per order, price copied from the product (price at the time of purchase)
INSERT INTO order_items (order_id, product_id, quantity, unit_price)
SELECT o.id, p.id, 1 + (o.id + n) % 3, p.price
FROM orders o
CROSS JOIN generate_series(0, 2) AS n
JOIN products p ON p.id = 1 + (o.id * 5 + n * 7) % 24
WHERE n <= o.id % 3;

UPDATE orders o
SET total = s.total
FROM (SELECT order_id, SUM(quantity * unit_price) AS total FROM order_items GROUP BY order_id) s
WHERE s.order_id = o.id;
