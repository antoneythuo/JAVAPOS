-- Sample products
INSERT INTO products (name, sku, price, created_at, updated_at) VALUES
('Laptop', 'LAP001', 999.99, NOW(), NOW()),
('Mouse', 'MOU001', 29.99, NOW(), NOW()),
('Keyboard', 'KEY001', 79.99, NOW(), NOW()),
('Monitor', 'MON001', 299.99, NOW(), NOW()),
('Headphones', 'HEA001', 89.99, NOW(), NOW())
ON CONFLICT (sku) DO NOTHING;

-- Initial inventory (assuming products exist)
INSERT INTO inventory_items (product_id, quantity, low_stock_threshold)
SELECT p.id, 50, 10 FROM products p WHERE p.sku = 'LAP001'
ON CONFLICT (product_id) DO NOTHING;

INSERT INTO inventory_items (product_id, quantity, low_stock_threshold)
SELECT p.id, 100, 20 FROM products p WHERE p.sku = 'MOU001'
ON CONFLICT (product_id) DO NOTHING;

INSERT INTO inventory_items (product_id, quantity, low_stock_threshold)
SELECT p.id, 75, 15 FROM products p WHERE p.sku = 'KEY001'
ON CONFLICT (product_id) DO NOTHING;

INSERT INTO inventory_items (product_id, quantity, low_stock_threshold)
SELECT p.id, 30, 5 FROM products p WHERE p.sku = 'MON001'
ON CONFLICT (product_id) DO NOTHING;

INSERT INTO inventory_items (product_id, quantity, low_stock_threshold)
SELECT p.id, 60, 12 FROM products p WHERE p.sku = 'HEA001'
ON CONFLICT (product_id) DO NOTHING; 