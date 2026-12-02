---
paths:
  - "docker-compose*.yml"
  - ".env.example"
  - ".github/**"
  - "frontend/nginx.conf"
  - "**/Dockerfile"
  - "monitoring/**"
  - "docker/**"
---

# Infrastructure conventions

- One compose file per environment, at the root: never create one under `backend/` or
  `frontend/`
- Never rename `docker-compose.prod.yml`: `deploy.yml` copies and runs it by name. Its backend
  and frontend images take their tag from `IMAGE_TAG`
- A new environment variable goes into `.env.example` and `docker-compose.prod.yml` in the same
  commit. A secret never gets a default value in production configuration
- Pin image versions; `latest` makes a restart change what runs
- CI (`.github/workflows/ci.yml`) gates every PR; `deploy.yml` ships every push to `main` with
  images tagged `sha-<commit>`, and a rollback is a manual run of it with an earlier commit or
  tag. Versions are tagged by hand with `tag-version.yml`, never by a deployment
- A new indexable public page follows the `seo-page` skill
- Production is checked read-only with the `release-verifier` subagent; server details stay out
  of the repository (`.claude/release-verifier.local.md`, not committed)
