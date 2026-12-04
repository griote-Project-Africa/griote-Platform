# API overview

The REST API answers under `/api`. In development, the complete and interactive description is at
http://localhost:3000/swagger-ui.html; it is disabled in production.

## Access

| Mark | Meaning |
| --- | --- |
| open | no account needed |
| member | a signed-in account |
| admin | an administrator |

Authenticated calls send `Authorization: Bearer <access token>`. The refresh token travels in a
cookie read only by `/api/auth`.

## Routes by area

| Area | Main routes | Access |
| --- | --- | --- |
| Authentication | `/auth/register`, `/auth/login`, `/auth/refresh`, `/auth/logout`, `/auth/verify-email`, `/auth/request-password-reset`, `/auth/reset-password` | open |
| My account | `/users/me`, `/users/me/profile-picture`, `/users/me/contact-preference`, `/users/me/change-password` | member |
| Theses | `GET /depots`, `GET /depots/{id}` | open |
| | create, update, submit; `/depots/{id}/documents`, `/depots/{id}/proofs` | member (owner) |
| | `/depots/{id}/documents/{documentId}/download` | member |
| | `approve`, `reject`, `request-changes`, `archive`, `unarchive` | admin |
| Authors | `GET /authors/{id}` | open |
| | `POST /authors/{id}/contact` | member |
| Blog | `GET /articles`, `GET /articles/{id}`, `GET /articles/{id}/comments` | open |
| | `POST /articles/{id}/comments`, `/comments/{id}/report` | member |
| | writing, review, `schedule`, reported comments | admin |
| Announcements | `GET /announcements`, `GET /announcements/{id}` | open |
| | writing, `publish`, `schedule`, `archive` | admin |
| Taxonomy | `GET /categories`, `GET /tags` | open |
| | create, update, delete | admin |
| Back office | `/users`, `/stats/…`, `/analytics/…` | admin |
| Files | `GET /files/{key}` (public images only) | open |

## Conventions

- Long lists are paged and return the page content with its totals.
- Errors share one body, with a code and a message in French.
- Uploads are `multipart/form-data`, 50 MB at most per request.
