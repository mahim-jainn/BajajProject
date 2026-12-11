# Project overview

## Problem and objectives

Stockroom helps a small warehouse track its product master, on-hand quantity, and changes over time. Objectives are to keep product details searchable, record receipts and issues, flag replenishment needs, and demonstrate an end-to-end Angular, REST, Java and MySQL workflow.

## Scope and actors

Warehouse administrators manage product details. Inventory operators inspect balances and record stock movements. The initial scope excludes authentication, multi-warehouse allocation, supplier purchasing, barcode scanning and external integrations.

## Requirements

Functional: product CRUD and search; stock balance retrieval; receipt and issue workflows; movement history; low-stock indicators. Non-functional: validation at both UI and API boundaries, service-owned schemas, persistent storage, useful HTTP errors, local reproducibility and no committed secrets.

## Assumptions and limitations

Products are identified across services by stable numeric IDs. Inventory validates IDs with a catalog REST call. Local development uses direct browser-to-service requests and permissive local CORS. No production authentication or deployment hardening is included.
