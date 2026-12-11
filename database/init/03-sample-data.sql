USE catalog_db;
INSERT INTO products (sku, name, category, description, unit_price, reorder_level, active)
SELECT 'TEA-001','Breakfast Tea','Grocery','Fictional 100-bag carton',4.50,10,TRUE
WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku='TEA-001');
INSERT INTO products (sku, name, category, description, unit_price, reorder_level, active)
SELECT 'MUG-002','Ceramic Mug','Housewares','Blue 350 ml mug',7.25,8,TRUE
WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku='MUG-002');
INSERT INTO products (sku, name, category, description, unit_price, reorder_level, active)
SELECT 'PEN-003','Ballpoint Pen','Stationery','Black ink, pack of 10',3.10,15,TRUE
WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku='PEN-003');
