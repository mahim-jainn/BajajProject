# Architecture

```mermaid
flowchart LR
  B[Browser / Angular :4200] -->|REST JSON| C[Catalog Service :8081]
  B -->|REST JSON| I[Inventory Service :8082]
  I -->|REST product lookup| C
  C -->|JPA| CD[(catalog_db)]
  I -->|JPA| ID[(inventory_db)]
```

The browser calls the two services directly for local development; a gateway is omitted to keep the system easy to run and the service boundaries visible. Catalog Service owns product metadata and CRUD. Inventory Service owns balances and an append-only movement ledger. It calls Catalog Service before accepting a movement, and stores the remote product ID without a cross-database foreign key. Each backend uses Controller → Service → Repository → MySQL layers and request/response DTOs. Errors use consistent HTTP statuses and a JSON error body. Dynamic service discovery is unnecessary for this fixed local topology.

## Request flow

Product creation flows Angular → Catalog Controller → Catalog Service → Product Repository → `catalog_db`. Receiving or issuing stock flows Angular → Inventory Controller → Inventory Service → Catalog REST lookup → Inventory Repository → `inventory_db`. The UI then reloads the balance and movement list from the API.
