# Deployment

The default deployment target is a 2-core/2GB server. The Compose stack intentionally contains only nginx, one backend process, MySQL, and Redis. It does not include Nacos, MinIO, or a dedicated Spring Cloud gateway.

## Build Frontends

```bash
cd admin-web && npm install && npm run build
cd ../staff-web && npm install && npm run build
```

## Direct Development Modes

- Backend: set `SPRING_PROFILES_ACTIVE=dev` and run `mvn -pl hms-server -am spring-boot:run`
- Admin frontend: `cd admin-web && npm install && npm run dev`
- Staff frontend: `cd staff-web && npm install && npm run dev`

The frontend dev servers read `.env.development`, while production builds read `.env.production`.
For host-run backend development, use `localhost` for MySQL and Redis instead of the container-internal names `mysql` and `redis`.

## Start Stack

```bash
cp .env.example .env
docker compose -f deploy/docker-compose.yml up --build -d
```

## Environment

- `MYSQL_HOST` / `MYSQL_PORT`: backend database target. Keep `mysql:3306` in Docker and `localhost:3306` for direct local development.
- `JWT_SECRET`: at least 32 characters.
- `MYSQL_*`: database credentials.
- `REDIS_HOST` / `REDIS_PORT`: Redis target for direct local development or Docker.
- `HMS_FILE_STORAGE_PATH`: mounted upload/generated-file directory inside the backend container.
- `SPRING_PROFILES_ACTIVE`: use `prod` for the Docker stack and `dev` for direct local backend runs.
- `MYSQL_PUBLISHED_PORT` / `REDIS_PUBLISHED_PORT`: host ports exposed by the local Docker MySQL and Redis containers for direct backend development.

## Swagger

- Direct backend run: `http://localhost:8080/swagger-ui.html`
- Docker stack behind nginx: `http://localhost/swagger-ui.html`

## MySQL Access Denied

If direct backend startup fails with a MySQL `Access denied` error after changing `MYSQL_USER` or `MYSQL_PASSWORD`, check whether the `mysql-data` volume already existed. The MySQL container only applies those bootstrap variables on first initialization. Recreate the volume if you want the new credentials to take effect:

```bash
docker compose -f deploy/docker-compose.yml down -v
docker compose -f deploy/docker-compose.yml up -d mysql redis
```

## Startup Verification

1. Open `/admin` and log in as `manager` / `Manager@123`.
2. Open `/staff` and log in as `staff` / `Staff@123`.
3. Verify room CRUD from the admin console.
4. Change a room status in one browser and confirm the staff workbench updates over WebSocket.
5. Download room and staff import templates.
6. Upload a room import file with one invalid floor and verify row-level errors in the import job.
7. Export room data for floor 8 and confirm only scoped rooms are present.
8. Disable a staff account and verify login is rejected.
9. Review audit logs for login, account, permission, room, import, and export activity.
