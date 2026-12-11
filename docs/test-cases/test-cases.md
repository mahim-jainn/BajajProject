# Test cases

Record actual result, pass/fail and evidence (such as screenshot, API response or log) when running these scenarios. Tests should use fictional data.

| ID | Scenario | Preconditions and steps | Expected result | Actual / status / evidence |
|---|---|---|---|---|
| TC-01 | Create product | Services running; submit unique SKU and valid fields in UI | Product appears in catalog and remains after refresh | To be executed |
| TC-02 | Reject duplicate SKU | Create a product, then submit same SKU | UI shows useful conflict message; existing product unchanged | To be executed |
| TC-03 | Receive stock | Select product; submit receipt quantity 12 | Balance increases by 12 and receipt appears in history | To be executed |
| TC-04 | Issue stock | With sufficient balance, submit issue quantity 3 | Balance decreases by 3 and issue appears in history | To be executed |
| TC-05 | Reject over-issue | Submit issue greater than on-hand quantity | Request rejected; balance unchanged; error shown | To be executed |
| TC-06 | Validate product form | Omit required name/SKU or enter negative price | Frontend and API validation prevent save | To be executed |
| TC-07 | Low stock filter | Set quantity at or below reorder level | Item is identified as low stock | To be executed |
| TC-08 | Restart persistence | Restart services/database without deleting volume | Catalog and balances are retained | To be executed |
