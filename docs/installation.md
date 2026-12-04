# Installation

How to run Griote Project on your machine.

## Requirements

| Tool | Version |
| --- | --- |
| Git | any recent one |
| Docker with Compose | any recent one |
| JDK | 21 |
| Node.js | 22 |
| pnpm | 10 (`corepack enable pnpm`) |

No configuration file is needed: every variable has a development default.

## Get the code

```bash
git clone git@github.com:griote-Project-Africa/griote-Platform.git
cd griote-Platform
git config core.hooksPath .githooks   # checks commit messages
```

## Start it

1. PostgreSQL, MinIO and Mailpit:

   ```bash
   docker compose -f docker-compose.dev.yml up -d
   ```

2. The API, from `backend/`. The web app calls it on port 3000:

   ```bash
   cd backend
   SERVER_PORT=3000 ./mvnw spring-boot:run
   ```

3. The web app, from `frontend/`:

   ```bash
   cd frontend
   pnpm install
   pnpm dev
   ```

| What | Where |
| --- | --- |
| Web app | http://localhost:5173 |
| API | http://localhost:3000/api |
| API documentation (development only) | http://localhost:3000/swagger-ui.html |
| Emails sent by the platform | http://localhost:8025 |
| MinIO console | http://localhost:9001 (`minioadmin` / `minioadmin`) |

To run the API in a container instead:

```bash
docker compose -f docker-compose.dev.yml --profile app up -d --build
```

## Development accounts

The `dev` profile creates them on an empty database. They do not exist in production.

| Role | Email | Password |
| --- | --- | --- |
| Administrator | `admin@griote.org` | `Admin2024!` |
| Member | `user1@griote.com` | `Griote2024!` |
| Member | `user2@griote.com` | `Griote2024!` |

## Configuration

Defaults live in `docker-compose.dev.yml` and `backend/src/main/resources/application.yaml`. The
variables you are most likely to override:

| Variable | Default | Used for |
| --- | --- | --- |
| `SERVER_PORT` | `8080` | port of the API |
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` | `localhost`, `5432`, `griote` ×3 | PostgreSQL |
| `MINIO_HOST`, `MINIO_PORT` | `localhost`, `9000` | file storage |
| `MAIL_HOST`, `MAIL_PORT` | `localhost`, `1025` | outgoing email |
| `FRONTEND_URL` | `http://localhost:5173` | links written into emails |
| `CORS_ORIGINS` | `http://localhost:5173` | origins allowed to call the API |
| `VITE_API_BASE_URL` | `http://localhost:3000/api` | API address, in `frontend/.env.development` |

Production variables are described in [`.env.example`](../.env.example) and in
[Deployment](deployment.md).

## Checks

| Where | Command | What it runs |
| --- | --- | --- |
| `backend/` | `./mvnw test` | unit tests and web slices, no Docker |
| `backend/` | `./mvnw verify` | also the integration tests on PostgreSQL through Testcontainers |
| `frontend/` | `pnpm typecheck && pnpm lint` | types and lint |
| `frontend/` | `pnpm build` | production build |

## When something does not start

| Symptom | Likely cause |
| --- | --- |
| The web app shows no data | the API runs on 8080: start it with `SERVER_PORT=3000` |
| `Connection refused` to the database | the containers of step 1 are not up: `docker compose -f docker-compose.dev.yml ps` |
| A port is already used | override `DB_PORT`, `MINIO_PORT`, `MAIL_PORT` or `SERVER_PORT` |
| Flyway `checksum mismatch` | an applied migration was edited; restore it and add a new one |
