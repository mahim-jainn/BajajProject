USE catalog_db;
CREATE TABLE IF NOT EXISTS products (
  id BIGINT NOT NULL AUTO_INCREMENT,
  sku VARCHAR(50) NOT NULL,
  name VARCHAR(120) NOT NULL,
  category VARCHAR(80) NOT NULL,
  description VARCHAR(500),
  unit_price DECIMAL(12,2) NOT NULL,
  reorder_level INT NOT NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at DATETIME(6),
  PRIMARY KEY (id),
  CONSTRAINT uk_products_sku UNIQUE (sku),
  CONSTRAINT chk_products_unit_price CHECK (unit_price >= 0),
  CONSTRAINT chk_products_reorder_level CHECK (reorder_level >= 0),
  INDEX idx_products_name (name),
  INDEX idx_products_category (category)
);

USE inventory_db;
CREATE TABLE IF NOT EXISTS stock_balances (
  id BIGINT NOT NULL AUTO_INCREMENT,
  product_id BIGINT NOT NULL,
  quantity_on_hand INT NOT NULL DEFAULT 0,
  updated_at DATETIME(6),
  PRIMARY KEY (id),
  CONSTRAINT uk_stock_balances_product UNIQUE (product_id),
  CONSTRAINT chk_stock_balances_quantity CHECK (quantity_on_hand >= 0)
);
CREATE TABLE IF NOT EXISTS stock_movements (
  id BIGINT NOT NULL AUTO_INCREMENT,
  product_id BIGINT NOT NULL,
  movement_type VARCHAR(12) NOT NULL,
  quantity INT NOT NULL,
  reference VARCHAR(100),
  note VARCHAR(300),
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  INDEX idx_movements_product_created (product_id, created_at),
  CONSTRAINT chk_movements_quantity CHECK (quantity > 0),
  CONSTRAINT chk_movements_type CHECK (movement_type IN ('RECEIPT', 'ISSUE'))
);
