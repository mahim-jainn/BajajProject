# API documentation

JSON APIs are served on ports 8081 (catalog) and 8082 (inventory). Validation failures return 400, unknown IDs return 404, duplicate SKU returns 409, and unexpected errors return a JSON error response.

## Catalog Service

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/products?search=bolt&category=Hardware` | List/filter active products |
| GET | `/api/products/{id}` | Get one product |
| POST | `/api/products` | Create product |
| PUT | `/api/products/{id}` | Update product |
| DELETE | `/api/products/{id}` | Deactivate product |
| GET | `/actuator/health` | Health status |

Example: `{"sku":"BOLT-M8","name":"M8 Bolt","category":"Hardware","description":"Steel fastener","unitPrice":0.25,"reorderLevel":30}`. SKU is required and unique; name is required; price and reorder level must be non-negative.

## Inventory Service

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/inventory` | List balances with low-stock indicator |
| GET | `/api/inventory/{productId}` | Read one balance |
| GET | `/api/inventory/{productId}/movements` | Movement history |
| POST | `/api/inventory/{productId}/movements` | Receive or issue stock |
| GET | `/actuator/health` | Health status |

Example: `{"type":"RECEIPT","quantity":20,"reference":"PO-1001","note":"Initial delivery"}`. `type` must be `RECEIPT` or `ISSUE`; quantity must be positive. An issue larger than available stock is rejected with 400. Unknown product IDs return 404 after catalog lookup.
