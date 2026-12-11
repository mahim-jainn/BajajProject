# Stockroom Inventory Management

Stockroom is an enterprise-style inventory application for maintaining a product catalog, monitoring on-hand quantities, recording receipts and issues, and spotting items that need replenishment.

## Business problem and objectives

Small warehouse teams need one reliable view of what they stock and a traceable record of each quantity change. Stockroom provides a browser workflow backed by Spring Boot services and persistent MySQL schemas.

## Features and users

- Warehouse administrator: add, edit, search and deactivate products.
- Inventory operator: view stock, receive or issue units, and review movement history.
- Low stock monitoring against each product's reorder level.
- Frontend and backend validation with useful error responses.

## Technology and architecture

Java 17, Spring Boot 3, Spring Web, Spring Data JPA, Bean Validation, Maven, Angular, TypeScript, MySQL 8, Docker Compose.

Angular calls the Catalog Service (port 8081) for product metadata and the Inventory Service (port 8082) for stock balances and movements. Inventory Service validates product references by REST call to Catalog Service. Each service owns its schema; there are no cross-service table joins. See [architecture](docs/architecture/architecture.md).

## Prerequisites

Docker Desktop with Compose is the recommended path. For a manual run, install JDK 17+, Maven 3.9+, Node.js 20.19+ and npm, Angular CLI 21, and MySQL 8. Set local database credentials through environment variables. The defaults in Compose are for local development only.

## Run with Docker Compose

From the repository root, copy `.env.example` to `.env` and set a local MySQL password, then run:

```sh
docker compose up --build
```

Then open the Angular app after starting it in a second terminal:

```sh
cd frontend/angular-app
npm install
npm start
```

Open http://localhost:4200. API health endpoints are http://localhost:8081/actuator/health and http://localhost:8082/actuator/health. Stop services with `Ctrl+C` and `docker compose down`; use `docker compose down -v` only when you want to remove local database data.

## Manual setup

1. Start MySQL and execute `database/init/01-databases.sql` (or `database/schema.sql`).
2. In separate terminals, run `mvn spring-boot:run` in `backend/catalog-service` and `backend/inventory-service`. Set `DB_URL`, `DB_USER`, `DB_PASSWORD`, and `CATALOG_URL` as described in [execution guide](docs/execution-guide.md).
3. Start Angular with `npm install` and `npm start` in `frontend/angular-app`.

Install Maven 3.9+ for the manual backend path and use `mvn spring-boot:run` or `mvn test` from each service folder. Backend unit tests cover product creation and duplicate-SKU rejection; the manual scenarios cover the end-to-end UI/API/database workflow.

## API and tests

API examples, validation rules and error statuses are in [API documentation](docs/api/api-documentation.md). The Postman collection is in `postman/stockroom.postman_collection.json`. Manual scenarios and evidence fields are listed in [test cases](docs/test-cases/test-cases.md). Record actual results and evidence after running the scenarios.

## Database, screenshots and limitations

The service-owned schemas are `catalog_db` and `inventory_db`; fictional starter products load on first catalog startup. See [database notes](docs/database/database.md). Screenshots can be captured from the running app and stored in `docs/screenshots/`. Authentication, role-based authorization, supplier purchase orders, automated restock ordering and production deployment are outside the current scope.

## Troubleshooting

- If port 3306, 8081, 8082 or 4200 is occupied, stop the conflicting process or change the documented local port settings.
- If a service starts before MySQL is ready, retry after the MySQL health check passes.
- Check `docker compose logs -f catalog-service inventory-service` for backend errors.
- Browser requests originate from localhost:4200; CORS is configured for local Angular development.

## Acknowledgements and participant details

Original project implementation based on the supplied submission guidelines. Participant name, GitHub repository URL, demo URL and submission date should be completed by the submitter. No real customer data or credentials are included.
