---
name: design-patterns
description: The architecture, SOLID rules and design patterns every Griote backend change must follow — module skeleton, ports and adapters, plain SQL persistence without ORM, no N+1 and performance rules, where each pattern applies, what to reuse from shared, and the checklist to run before committing. Use for every backend feature, fix or refactor, and whenever deciding where a class goes or whether a pattern is worth it.
---

# Architecture and design patterns

Non-negotiable: every module, feature and fix follows this file. A change that does not fit
it is redesigned, not merged. `ArchitectureTest` enforces the mechanical part in CI; the rest
is on the author and the reviewer.

## 1. Modules: one business capability each

| Module | Owns | Never owns |
| --- | --- | --- |
| `account` | Signing in: accounts, roles, passwords, refresh tokens, one-time email tokens | Profile, content, analytics |
| `member` | Public profile (bio, birth date, links, country, picture) of an account | Credentials |
| `taxonomy` | Categories and tags | — |
| `depot` | Depots (deposits of documents) with their documents, tags and review lifecycle | Articles, views of other content |
| `content` | Articles (review lifecycle) and announcements | Depots |
| `site` | The editable values of the public site and the picture library of the back office | The original texts and the list of keys (the web app's); article or announcement covers |
| `analytics` | Append-only analytics events and the dashboard aggregates, read through each module's statistics interface | Writes to another module's tables |
| `mail` | Email templates and delivery | Business decisions about who gets what |
| `storage` | Files (MinIO) | — |
| `shared` | Reusable building blocks (below) | Business rules of any module |

A new feature first answers: *which capability is this?* If the answer is "two of them", it is
two changes talking through a port or an event. If no module fits, propose a new one — never
stretch an existing module to hold an unrelated concept.

## 2. The skeleton (same in every module)

```
<module>/
  api/                  controllers: parse, call one use case, shape the response
  api/dto/              XxxRequest (validation, toCommand()), XxxResponse (static of(...))
  application/          use cases: XxxService interface + XxxServiceImpl, command records
  domain/model/         aggregates, value objects, enums, domain events — plain Java
  domain/port/          interfaces the module needs from outside: stores, gateways, clocks
  infra/persistence/    JdbcXxxStore (the adapter): plain SQL through JdbcClient, its row mappers
  infra/<technology>/   jwt/, smtp/, minio/, metrics/… one adapter per port
  infra/config/         @Configuration assembling application services, with their transactions
```

Dependency rule, checked by `ArchitectureTest`:

```
api ──▶ application ──▶ domain ◀── infra
```

- `domain` and `application` are plain Java: no `org.springframework`, `jakarta.persistence`,
  `jakarta.servlet`, `org.hibernate`, `io.micrometer`. Lombok, slf4j and pure libraries
  (libphonenumber) are allowed: they do no I/O and hold no framework state.
- `domain` imports nothing from `application`, `api` or `infra`.
- `infra` implements ports; it never holds a business rule.
- Another module is reached through its `application` interfaces (or a published event),
  never its `domain/port`, `infra` or entities. The types those interfaces expose — read
  models, commands, events, enums such as `AccountStatus` — are its published language and
  may be used; nothing else of its domain. `analytics` reads through query ports each
  module exposes for it.
- Spring annotations live in `api` and `infra` only. Application services are built in
  `infra/config` and wrapped by `TransactionalServices` (reads by name prefix
  `find/require/list/search/count` are read-only, everything else read-write).

## 3. SOLID, concretely

- **S** — one service per use-case family (`SignUpService`, `SignInService`,
  `PasswordResetService`), not one per table. Over ~150 lines or more than five collaborators:
  it does two jobs, split it.
- **O** — a new variant is a new class: a new email is a record + an `EmailTemplate`; a new
  reviewable content reuses the shared review lifecycle, not a copy of it.
- **L** — every implementation of a port honours its contract, test doubles included
  (`InMemoryAccountStore` copies like a database, so a forgotten `save` fails the test).
- **I** — narrow ports: other modules get `MemberDirectory`, not the whole profile service.
- **D** — services depend on ports, receive them by constructor, never `new` a collaborator,
  never field injection.

## 4. The patterns we use — and when

| Pattern | Use it for | Example |
| --- | --- | --- |
| **Ports & Adapters** | Anything that touches I/O: database, mail, files, tokens, metrics | `AccountStore` ← `JdbcAccountStore`; `PasswordHasher` ← `BCryptPasswordHasher` |
| **Repository (as a port)** | Loading and saving an aggregate | `AccountStore.save(account)` returns the stored copy; always save explicitly, there is no dirty checking |
| **Data Mapper** | SQL row ⇄ domain model, inside `infra/persistence` only | a `RowMapper` per aggregate in its `JdbcXxxStore` |
| **Aggregate** | A cluster changed together, one root, one store | `Depot` with its documents and review rules; reference other aggregates **by id** |
| **Value Object** | A concept with rules and no identity | `Slug`, `PasswordPolicy`, `PageQuery` — immutable records that validate in their constructor |
| **Command** | A use case with several inputs | `Registration`, `ProfileChanges`, `DepotDraft`; built by `Request.toCommand()` |
| **Strategy + Registry** | Several variants of one behaviour picked at runtime | `EmailTemplate<T>` in `EmailTemplates`; analytics events resolved by their kind |
| **Facade** | What another module may know about yours | `AccountDirectory` / `ProfileDirectory` |
| **Domain Event (Observer)** | A side effect owned by another module | `AccountRegistered` → member keeps the country; published through a port (`AccountEvents`), delivered by Spring in infra |
| **Decorator / Proxy** | Cross-cutting behaviour around a service | `TransactionalServices.wrap` adds the transaction without touching the service |
| **Query Object** | Combinable filters | a search record (`AccountSearch`) turned into a `WHERE` with named parameters in the adapter; never concatenate a value into SQL |
| **Template Method** | Same flow, varying steps | Review lifecycle: submit → approve or reject → archive, shared by depots and articles |
| **Factory method** | Construction with rules (defaults, normalisation) | `Account.register(email, hash)`; static `of(...)` on responses |
| **Builder** | Many optional fields | Lombok `@Builder` on models and fakes; never on a value object with invariants |
| **Anti-corruption layer** | Translating an outside model | `JwtAccessTokens` turns a `Jwt` into `AccessClaims`; the domain never sees `Jwt` |
| **Unit of Work** | One business action = one transaction | The transactional proxy; side effects after commit (`SmtpMailer`) |

Do **not** add a pattern for a single case: an interface with one implementation that will
never vary (ports are the exception: they exist for the dependency rule and for tests), a
factory for one constructor, a generic `BaseService<T>`, an abstract class "for later". Two
real variants first, then the abstraction.

## 5. Reuse before writing: shared

Before writing any of these, use or extend the one in `shared`:

- Paging: `PageQuery`, `Paged<T>` (domain) and `PageResponse.of(paged, mapper)` (api).
- Errors: `NotFoundException`, `BadRequestException`, `ConflictException`, `ForbiddenException`,
  `UnauthenticatedException` — they carry an `ErrorCode`; never an HTTP status.
- Review lifecycle (status, submit, approve, reject, archive), slugs, one-time tokens: one
  implementation each in `shared` or `account`. A second copy in a
  module is a review blocker.
- Uploaded files: the controller turns a `MultipartFile` into an `Upload` with `Uploads.of`
  (`storage/api`), the use case resolves or discards a cover with `CoverImages` (`storage/domain`).
  No servlet type below `api/`.

If two modules need the same thing and `shared` lacks it, move it to `shared` in its own
commit first, then use it.

## 6. Persistence: plain SQL, no ORM

There is **no ORM** anywhere: no `@Entity`, no Spring Data repository, no Hibernate (none of them
is on the classpath). Adapters write SQL by hand with Spring's `JdbcClient`.

- One adapter per port, `infra/persistence/JdbcXxxStore`, SQL in Java text blocks, every
  column named (never `SELECT *`), values always bound as named parameters.
- Mapping by hand: one `RowMapper` per model, next to the SQL that feeds it.
- Insert with `RETURNING id`; insert-or-update with `INSERT … ON CONFLICT … DO UPDATE`.
- Counters and toggles in one atomic statement (`UPDATE … SET view_count = view_count + 1`,
  `INSERT … ON CONFLICT DO NOTHING`), never read-modify-write in Java.
- Many rows: `batchUpdate`, or one `INSERT … SELECT` / `UPDATE … FROM`; never a loop of statements.

## 7. Performance: no N+1, ever

The rule: **the number of queries of a use case does not grow with the number of rows.**

- **No query inside a loop**, in a stream, or in a mapper. Lists that need related data load
  it in one more query for the whole page: `WHERE parent_id = ANY(:ids)` (or `IN (:ids)`),
  grouped in memory by id. A page of 50 comments with their authors is 2 queries, not 51.
- Prefer a `JOIN` when the related data is one row per row (author name, category label).
- Lists read what they show: a dedicated read model (record) with only those columns, not the
  full aggregate with its collections.
- Counts, sums and groupings are done by PostgreSQL (`count(*) FILTER (WHERE …)`,
  `GROUP BY`), never by loading rows into Java to count them.
- Pages: `LIMIT`/`OFFSET` plus `count(*) OVER ()` in the same query; keyset pagination
  (`WHERE (created_at, id) < (:at, :id)`) for feeds and tables that grow without bound.
- Every foreign key and every column used in a `WHERE`, `JOIN` or `ORDER BY` of a frequent
  query has an index, created in the same migration as the query that needs it. A new query
  on a large table is checked with `EXPLAIN ANALYZE` before merging.
- Transactions stay short: no network call (email, MinIO, HTTP) inside; side effects run
  after commit.
- No cache without a measurement that asks for it; when there is one, the port decides what is
  cached, not the caller.
- Persistence ITs assert the query count of list use cases when a regression is likely
  (a list with related data).

## 8. Database rules

- One table belongs to one module. Cross-module links are `xxx_id` columns with a foreign key;
  a module never joins another module's tables in its SQL.
- Same concept, same shape everywhere: `TIMESTAMPTZ` for every instant, `VARCHAR(255)` slugs,
  `VARCHAR(1000)` URLs, `status VARCHAR(20)` with a `CHECK`.
- Identify people by id, never by email.
- Generic over copied: `analytics_events` has `entity_type` + `entity_id` rather than one
  table per content kind.
- Schema changes only through a new Flyway migration (`db-migration` skill). Data moves keep
  ids stable so foreign keys survive.

## 9. Tests that prove the design

- `application`: unit tests with **fakes** for stores (`InMemoryXxxStore`, copying) and mocks
  for gateways; assert on what was stored, not on the object you passed in.
- `domain/model`: plain unit tests of the rules, no mocks.
- `infra/persistence`: `*IT` on PostgreSQL (`PostgresIT`) for every SQL statement of the adapter: mapping both ways, filters, paging, conflicts.
- `api`: `@WebMvcTest` slices for status codes, validation and security.
- `ArchitectureTest`: add the module to its lists once it follows the skeleton.

## 10. Checklist before every commit

1. Which module owns this? Is it in the right folder of the skeleton?
2. Does `domain`/`application` import anything from Spring, JPA, servlet, `infra` or `api`?
3. Is every change to an aggregate saved through its store?
4. Is anything here already in `shared` or another module? Reuse it.
5. Did I add an abstraction with a single case? Remove it.
6. Did I touch another module's tables, entities or repositories? Go through its interface.
7. Persistence in plain SQL, no ORM; no query in a loop; lists load related data in one
   query; aggregates computed by PostgreSQL; every filtered or joined column indexed.
8. Tests: application with fakes, IT for every SQL statement, `ArchitectureTest` green.
