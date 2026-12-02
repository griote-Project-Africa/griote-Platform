---
name: dev-setup
description: Start the Griote development environment (postgres, minio, backend, frontend) or work out why it will not start. Use when asked to run the project locally, or when a service refuses to come up.
---

# Running Griote locally

## Start order

1. **Dependencies** (from the repo root):
   ```
   docker compose -f docker-compose.dev.yml up -d
   ```
   No `.env` is needed: everything has a development default. Wait for `healthy`:
   ```
   docker compose -f docker-compose.dev.yml ps
   ```

2. **Backend** (from `backend/`):
   ```
   ./mvnw spring-boot:run
   ```
   Listens on 8080, `dev` profile. Containerised alternative:
   `docker compose -f docker-compose.dev.yml --profile app up -d --build`.

3. **Frontend** (from `frontend/`):
   ```
   pnpm install && pnpm dev
   ```
   Listens on 5173. `pnpm` only — never `npm`.

The frontend reads the API base from `VITE_API_BASE_URL` (`frontend/src/lib/axios.ts`); point it
at `http://localhost:8080/api` while the backend runs locally.

## Common failures

**`port is already allocated` (5432 / 9000 / 9001)**
Another project holds the port. Find it:
```
docker ps --filter "publish=5432" --filter "publish=9000"
```
Then start on different ports (the variables exist for this):
```
DB_PORT=5433 MINIO_PORT=9002 MINIO_CONSOLE_PORT=9003 docker compose -f docker-compose.dev.yml up -d
```
Pass the same `DB_PORT` / `MINIO_PORT` to the backend if it runs outside a container.

**A request fails with `column ... does not exist` / `relation ... does not exist`**
There is no ORM to validate the schema at startup: a SQL adapter changed without its
Flyway migration fails on the first query. Run `./mvnw verify` (the `*IT` suite catches
it) and add the migration → see the `db-migration` skill.

**The backend refuses to start: `No admin exists yet and ADMIN_PASSWORD is not set`**
An empty database needs a first admin (`ADMIN_EMAIL`, default `admin@griote.org`). Set
`ADMIN_PASSWORD` (the dev profile defaults it to `Admin2024!`; prod never does).

**`Flyway ... checksum mismatch`**
A migration that was already applied has been edited. Never "fix" it by editing the
file further: restore its original content and add a new migration. In development
only, you can start from scratch:
```
docker compose -f docker-compose.dev.yml down -v && docker compose -f docker-compose.dev.yml up -d
```
(`-v` drops the volumes, and therefore the local data — never in production.)

**Sign-in locally**
Seeded development accounts (`dev` profile): `user1@griote.org` and `user2@griote.org`, password
`Griote2024!`, plus the bootstrapped admin. Emails are not sent without SMTP settings: the dev
profile logs the verification link instead.

## Do not

- Do not run `docker-compose.prod.yml` locally: it expects the Traefik network, the
  Docker Hub images and a production `.env`.
- Do not recreate a `docker-compose.yml` under `backend/` or `frontend/`: one compose
  file per environment, at the root.
