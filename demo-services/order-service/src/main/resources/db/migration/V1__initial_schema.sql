CREATE TABLE orders (
 id BIGSERIAL PRIMARY KEY, customer_id BIGINT NOT NULL, status VARCHAR(24) NOT NULL,
 total NUMERIC(12,2) NOT NULL CHECK (total >= 0), note VARCHAR(1000) NOT NULL DEFAULT '',
 created_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now());
CREATE INDEX idx_orders_customer_created ON orders (customer_id, created_at DESC);
CREATE INDEX idx_orders_status ON orders (status);
INSERT INTO orders (customer_id,status,total,note) VALUES (1,'PLACED',49.99,'Local demo order'),(2,'SHIPPED',79.00,'Local demo order');
