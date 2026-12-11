# Database design

MySQL 8 contains two service-owned schemas created by `database/init/01-databases.sql`.

| Schema/table | Purpose | Key fields and constraints |
|---|---|---|
| `catalog_db.products` | Product master | `id` primary key, unique non-null `sku`, non-null `name`, `unit_price >= 0`, `reorder_level >= 0`, active flag |
| `inventory_db.stock_balances` | Current quantity by product | `id` primary key, unique `product_id`, non-negative quantity |
| `inventory_db.stock_movements` | Receipt and issue history | `id` primary key, product ID, type, positive quantity, timestamp |

`product_id` in inventory is a remote reference resolved through Catalog Service. The services do not share tables or define a cross-schema foreign key. The submitted SQL scripts create both schemas and all tables with primary keys, unique constraints, checks and indexes. JPA uses `ddl-auto=update` for local schema evolution. Fictional starter products are inserted by the Compose initialization script and by a catalog fallback initializer when the table is empty.

```mermaid
erDiagram
  PRODUCT ||--o| STOCK_BALANCE : tracked_by_remote_id
  PRODUCT ||--o{ STOCK_MOVEMENT : referenced_by_remote_id
  PRODUCT { bigint id PK string sku UK string name string category decimal unit_price int reorder_level }
  STOCK_BALANCE { bigint id PK bigint product_id UK int quantity_on_hand }
  STOCK_MOVEMENT { bigint id PK bigint product_id string movement_type int quantity datetime created_at }
```
