# Execution guide

## Docker Compose (recommended)

1. Install Docker Desktop and verify `docker --version` and `docker compose version`.
2. Copy `.env.example` to `.env` and set `MYSQL_ROOT_PASSWORD` to a local development password. Compose exposes its MySQL container on host port 3307 so it can coexist with a local MySQL listener on 3306; the backend containers connect on internal port 3306.
3. From the repository root, start MySQL and both Spring services with `docker compose up --build`.
4. Wait for MySQL health and service startup. Check `http://localhost:8081/actuator/health` and `http://localhost:8082/actuator/health`.
5. In another terminal run `cd frontend/angular-app`, `npm install`, `npm start`.
6. Open `http://localhost:4200`, add a product, then record a receipt and issue. Reload the page and verify current stock and movement history remain available.
7. Stop Angular with Ctrl+C. Stop containers with `docker compose down`. Database volume persists; `docker compose down -v` deletes local data.

Use only a disposable local password. Keep `.env` untracked; never use a local development password outside this environment.

## Manual services

Create schemas using `mysql -u root -p < database/init/01-databases.sql`. For each backend, set `DB_URL`, `DB_USER`, `DB_PASSWORD`, then run `mvnw.cmd spring-boot:run` on Windows or `./mvnw spring-boot:run` elsewhere. Catalog defaults to 8081. For inventory, also set `CATALOG_URL=http://localhost:8081`; it defaults to port 8082. Then run Angular as described above. Local URLs are configurable in `frontend/angular-app/src/environments/environment.ts`.

## Verification and shutdown

Confirm database availability, check both health URLs, create a catalog item, receive stock, issue a smaller amount, and reload to verify persistence. Verify that invalid negative quantities and over-issuing return a clear error. Stop local Spring processes with Ctrl+C and stop Angular with Ctrl+C. See `docs/test-cases/test-cases.md` for the manual test record template.
