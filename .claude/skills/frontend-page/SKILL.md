---
name: frontend-page
description: Create or change a page or component in the Griote frontend (React + Vite + Tailwind), following the routing, services layer and project conventions. Use for any new page, route or admin screen.
---

# Adding a page

## Where things go

- Public page → `src/pages/<area>/Xxx.tsx` (PascalCase); areas: `home`, `articles`, `depots`,
  `annonces`, `a-propos`, `auth`, `account`, `common`
- Admin page → `src/pages/admin/`, declared in `src/routes/AdminRoutes.tsx`
- Member page → declared in `src/routes/UserRoutes.tsx`; public ones in `PublicRoutes.tsx`
- Reusable component → `src/components/<area>/`
- Pure helper (no React) → `src/lib/` or `src/utils/`
- Hook → `src/hooks/useXxx.ts`
- Shared types → `src/types/`

Routes are guarded by `src/auth/ProtectedRoute.tsx`, which reads the session from `useAuth()`.

## Non-negotiable conventions

- **No `fetch` or `axios` call inside a component.** Every API call goes through
  `src/services/*.service.ts`, which use the shared axios instance of `src/lib/axios.ts` (it adds
  the bearer token and refreshes it on a 401). Add the method to the service with its exported
  TypeScript type, then call it from the page.
- **Never hardcode an API URL**: the base comes from `VITE_API_BASE_URL`.
- **Tailwind only**, no inline styles and no ad-hoc CSS.
- **Typed props**: `interface XxxProps { ... }`.
- **Displayed text in French**; identifiers, props and comments in English.
- Session state through `useAuth()`, never by reading `localStorage` directly in a page.

## SEO — public pages

Set the title and description of the page; the meta and Open Graph tags that every page shares
live in `index.html`. See the `seo-page` skill for what an indexable page still needs.

## Verify
```
cd frontend && pnpm typecheck && pnpm lint
```
`pnpm` only, never `npm` (the project lockfile is `pnpm-lock.yaml`).
