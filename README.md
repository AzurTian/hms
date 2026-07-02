# Hotel Management System

A resource-conscious hotel room management system built as a Spring Boot modular monolith plus two React frontends.

## Projects

- `hms-common`: shared response, exception, enum, and utility types.
- `hms-framework`: security, persistence, validation, auditing, Redis, WebSocket, and common configuration.
- `hms-auth`: login, logout, token issue, and current user APIs.
- `hms-system`: users, roles, menus, departments, permissions, and data scopes.
- `hms-hotel`: hotels, buildings, floors, room types, rooms, check-ins, and room operation history.
- `hms-file`: Excel templates, imports, exports, file records, and job tracking.
- `hms-notify`: room event publishing and authenticated WebSocket delivery.
- `hms-server`: single deployable Spring Boot application.
- `admin-web`: React, TypeScript, Umi Max, Ant Design, and ProComponents management console.
- `staff-web`: React, TypeScript, Vite staff room workbench.

## Local Development

Backend:

```bash
$env:SPRING_PROFILES_ACTIVE="dev"
mvn -pl hms-server -am spring-boot:run
```

Management console:

```bash
cd admin-web
npm install
npm run dev
```

Staff workbench:

```bash
cd staff-web
npm install
npm run dev
```

The explicit backend profiles are now:

- `dev`: direct local development against local MySQL/Redis.
- `test`: H2-backed automated tests.
- `prod`: environment-driven configuration for Docker and server deployment.

If you want local development to use the same service topology as production, start only MySQL and Redis first:

```bash
docker compose -f deploy/docker-compose.yml up -d mysql redis
```

When the backend runs on your host machine instead of inside Docker:

- use `SPRING_PROFILES_ACTIVE=dev`
- use `MYSQL_HOST=localhost` and `REDIS_HOST=localhost`
- do not reuse the container-only values `MYSQL_HOST=mysql` / `REDIS_HOST=redis`

You can load these values from `.env.dev.example`.

If MySQL reports `Access denied` after you changed credentials, remember that the `mysql-data` volume is persistent. The official MySQL image only creates `MYSQL_USER` / `MYSQL_PASSWORD` on first initialization. In that case either:

1. keep using the credentials already stored in the existing volume, or
2. recreate the MySQL volume:

```bash
docker compose -f deploy/docker-compose.yml down -v
docker compose -f deploy/docker-compose.yml up -d mysql redis
```

If backend startup fails with `Found non-empty schema(s) ... but no schema history table`, it means the database was created before Flyway was enabled. The backend now uses `baseline-on-migrate`, so restarting the server will let Flyway adopt the existing schema and create its history table.

## Default Accounts

Seed data creates:

- `admin` / `Admin@123`
- `manager` / `Manager@123`
- `staff` / `Staff@123`

Change these passwords before production use.

## Docker Compose

Copy `.env.example` to `.env`, update passwords and `JWT_SECRET`, then run:

```bash
docker compose -f deploy/docker-compose.yml up --build
```

Swagger/OpenAPI:

- `http://localhost:8080/swagger-ui.html` for direct backend runs
- `http://localhost/swagger-ui.html` when the nginx Docker stack is running

Routes:

- `/admin`: management console
- `/staff`: staff workbench
- `/api`: backend REST API
- `/ws`: backend WebSocket endpoint
