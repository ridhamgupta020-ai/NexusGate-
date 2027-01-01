CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(160) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    category VARCHAR(80) NOT NULL,
    price NUMERIC(12,2) NOT NULL CHECK (price >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_products_name ON products (lower(name));
CREATE INDEX idx_products_category ON products (lower(category));
INSERT INTO products (name, description, category, price) VALUES
('Nexus Laptop Stand', 'Adjustable aluminum laptop stand', 'Accessories', 49.99),
('Nexus USB-C Hub', 'Seven-port USB-C connectivity hub', 'Accessories', 79.00),
('Nexus Mechanical Keyboard', 'Compact mechanical keyboard', 'Peripherals', 119.00);
