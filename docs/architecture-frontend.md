# Frontend architecture

A single-page application in React 18 and TypeScript, built with Vite and styled with Tailwind
CSS 4. The interface is in French.

## Libraries

| Need | Library |
| --- | --- |
| Routing | React Router |
| Server data | TanStack Query, axios |
| Accessible primitives | Radix UI |
| Forms | React Hook Form |
| Rich text editor | Tiptap |
| Animation | Motion, GSAP, Lenis |
| Charts | Recharts |
| Icons | Iconoir |
| Notifications | Sonner |

## Layout of `frontend/src/`

| Folder | Content |
| --- | --- |
| `routes/` | the three route trees: public, member, admin |
| `pages/` | one folder per area |
| `components/` | `ui/` holds the base components, the other folders are grouped by area |
| `services/` | every call to the API |
| `auth/` | session context, `useAuth()`, `ProtectedRoute` |
| `lib/`, `utils/` | helpers without React |
| `hooks/` | shared hooks |
| `styles/`, `assets/` | theme, photos, portraits |
| `types/` | shared types |

## Spaces

| Space | Addresses | Who |
| --- | --- | --- |
| Public | `/`, `/depots`, `/articles`, `/annonces`, `/a-propos` | everyone |
| Sign-in | `/connexion`, `/inscription`, `/verify-email` | visitors |
| Member | `/mon-compte`, `/mon-compte/depot-creation` | members and verified authors |
| Back office | `/admin/…` | admins only |

Admins only run the platform: after signing in they go to the back office and have no member
space. On a phone, the navigation behaves like an app, with a bar at the bottom of the screen.

## Talking to the API

```mermaid
flowchart LR
  page[Page or component] --> service[services/*.service.ts] --> axios[lib/axios.ts] --> api[(API)]
```

- A component never calls `fetch` or `axios` itself.
- The API address comes from `VITE_API_BASE_URL`.
- The shared axios instance adds the access token and, on a `401`, asks for a new one with the
  refresh cookie before replaying the request.
- Session state is read through `useAuth()`.

## Conventions

- Tailwind only; inline styles are reserved for values computed at runtime.
- Props are typed with `interface XxxProps`.
- Text on screen is in French; code and comments are in English.
- Each public page sets its title and description with `usePageMeta`.

## Reviewing the interface without the backend

With `VITE_MOCK_API=1` in `frontend/.env.development.local` (not committed), the Vite server
answers `/api` from memory (`frontend/dev/mockApi.ts`). Set `VITE_API_BASE_URL=/api` in the same
file. This proves the interface, not the integration with the real API.

## Photos

The photos come from Wikimedia Commons under Creative Commons licences. Their credits are in
`src/lib/photoCredits.ts` and shown on the About page; see
[`src/assets/photos/README.md`](../frontend/src/assets/photos/README.md).

## Build and delivery

`pnpm build` type-checks and builds the app. The Docker image serves it with nginx, which also
forwards `/api/` to the backend.
