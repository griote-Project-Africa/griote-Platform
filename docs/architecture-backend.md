# Backend architecture

The API is a modular monolith written with Java 21 and Spring Boot 3, backed by PostgreSQL for
data and MinIO for files.

## Modules

One package per business capability, under `backend/src/main/java/com/grioteproject/platform/`.

| Module | Owns |
| --- | --- |
| `account` | sign-up, sign-in, roles, passwords, refresh tokens, one-time email links |
| `member` | public profiles, verified authors, contacting an author, user management |
| `taxonomy` | thematic domains (categories) and keywords (tags) |
| `depot` | thesis deposits, their documents, proofs, verification and review |
| `content` | blog articles, comments and reports, announcements, scheduled publication |
| `analytics` | append-only events and the dashboards of the back office |
| `mail` | email templates and delivery |
| `storage` | files in MinIO |
| `shared` | what several modules reuse: errors, paging, review lifecycle, security |

## Layers

Every module has the same shape:

```
<module>/
  api/            controllers, request and response records
  application/    use cases and commands
  domain/model/   business objects and rules, plain Java
  domain/port/    what the module needs from outside (stores, gateways)
  infra/          adapters: SQL, MinIO, SMTP, JWT, scheduled jobs, wiring
```

```mermaid
flowchart LR
  api --> application --> domain
  infra --> domain
```

- `domain` and `application` depend on no framework.
- A module reaches another one only through its `application` interfaces or a domain event.
- Modules never depend on each other in a cycle.

`ArchitectureTest` enforces these rules in CI. The full set, with the patterns used and the
checklist applied before each commit, is in
[`.claude/skills/design-patterns`](../.claude/skills/design-patterns/SKILL.md).

## Persistence

- Plain SQL through Spring's `JdbcClient`, one adapter per port. There is no ORM.
- Lists load their related data in one more query, never one per row.
- The schema changes only through Flyway migrations in `backend/src/main/resources/db/migration/`.
  A merged migration is never edited.
- One table belongs to one module.

## Review lifecycle

Theses and articles share one lifecycle.

```mermaid
stateDiagram-v2
  [*] --> DRAFT
  DRAFT --> PENDING: submit
  PENDING --> PUBLISHED: approve
  PENDING --> REJECTED: reject
  PENDING --> CHANGES_REQUESTED: ask to complete (theses)
  REJECTED --> PENDING: submit again
  CHANGES_REQUESTED --> PENDING: submit again
  PUBLISHED --> PENDING: changed by its author
  PUBLISHED --> ARCHIVED: archive
  ARCHIVED --> PUBLISHED: put back online
```

For a thesis, approval is only possible once the reviewer has ticked identity, enrolment and
authenticity against the proofs. Nobody can approve their own deposit.

## Security

- Sign-in with email and password. The access token is a signed JWT valid 15 minutes, sent as
  `Authorization: Bearer`. The refresh token is an opaque value, kept hashed in the database and
  sent in an `HttpOnly`, `SameSite=Strict` cookie.
- Sign-in is refused for a while after repeated failures.
- Roles: `USER` at sign-up, `AUTHOR` once a first thesis is accepted, `ADMIN` given by an admin.
- Open routes are listed in `shared/security/SecurityConfig`; admin methods are also annotated.

## Files and privacy

| Bucket | Holds | Read by |
| --- | --- | --- |
| public (`MINIO_BUCKET`) | covers and profile pictures | anyone, through `/api/files/{key}` |
| private (`MINIO_PRIVATE_BUCKET`) | full text of theses, proofs | the API only, after checking the caller |

The description of a thesis is public; downloading its full text requires a signed-in member.
Proofs are readable by their owner and by admins, and are erased 30 days after the decision.

## Background jobs

| Job | When | What |
| --- | --- | --- |
| Scheduled publication | every minute | puts online the articles and announcements whose date has come |
| Proof retention | every night | erases the proofs past their retention period |

Emails are sent after the transaction commits.

## Tests

- Use cases are tested with in-memory fakes of the stores.
- Domain rules have plain unit tests.
- Every SQL statement has an integration test on a real PostgreSQL (`*IT`, Testcontainers).
- Controllers are tested with `@WebMvcTest` for status codes, validation and access rules.
