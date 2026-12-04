# Deployment and operations

## Production

| What | Address |
| --- | --- |
| Website | https://griote-project.lescracks.com |
| API | https://api-griote.lescracks.com/api |

## How a release happens

```mermaid
flowchart LR
  merge[Merge into main] --> build[Build the images] --> backup[Back up the database] --> start[Start backend, then frontend] --> obs[Start monitoring]
```

Pushing to `main` runs [`deploy.yml`](../.github/workflows/deploy.yml): it builds the missing
images (`brandoniscoding/backend-griote` and `brandoniscoding/frontend-griote`, tagged
`sha-<commit>`), backs the database up, then starts the stack of
[`docker-compose.prod.yml`](../docker-compose.prod.yml) behind Traefik.

Deploying creates no version. Versions, rollbacks and the branch model are described in
[CONTRIBUTING.md](../CONTRIBUTING.md).

## Server

- Docker with Compose, and a Traefik instance on the external network `traefik-public`.
- That network may be shared with other projects, so the services published on it keep the
  `griote-` prefix.
- Next to the compose file, a `.env` copied from [`.env.example`](../.env.example) holds every
  secret. Production has no default for them: the backend refuses to start without them.
- The first administrator is created from `ADMIN_EMAIL` and `ADMIN_PASSWORD` on the first start
  only. Change the password after signing in.

## GitHub secrets

| Secret | Used for |
| --- | --- |
| `VPS_HOST`, `VPS_USER`, `VPS_SSH_KEY`, `VPS_HOST_FINGERPRINT` | SSH access to the server |
| `DOCKER_USERNAME`, `DOCKER_TOKEN` | pushing and pulling the images |
| `DEPLOY_PATH` | deployment directory, when it is not `/root/griote` |
| `AUTOMATION_TOKEN` | opening the back-merge pull request after a hotfix |

The `Credentials check` workflow tests them every week.

## Backups

The `Backup` workflow runs every night and keeps seven copies of the database and of the file
storage on the server.

## Monitoring

Prometheus, Loki and Grafana run next to the application. Grafana and the storage console are not
public: they listen on the server's loopback (ports 13000 and 19001) and are reached through an SSH
tunnel. Metrics, alerts and queries are described in
[monitoring/README.md](../monitoring/README.md).
