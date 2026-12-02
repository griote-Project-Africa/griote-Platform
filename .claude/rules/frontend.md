---
paths:
  - "frontend/**"
---

# Frontend conventions

- Every API call goes through `src/services/*.service.ts`, built on the axios instance of
  `src/lib/axios.ts`. Components never call `fetch` or `axios` directly
- The API base comes from `VITE_API_BASE_URL`; never hardcode a URL
- The access token lives in `localStorage` and is added by the axios interceptor; the refresh
  token is an HttpOnly cookie handled by the backend. Session state comes from `useAuth()`
- Tailwind only; no inline style unless the value is computed at runtime. Radix primitives live
  in `components/ui/`
- Props are typed with `interface XxxProps`
- Routes are declared in `src/routes/` (`PublicRoutes`, `UserRoutes`, `AdminRoutes`) and guarded
  by `auth/ProtectedRoute.tsx`; pages are PascalCase files under `pages/<area>/`
- Hooks are `useXxx` under `hooks/`; pure helpers go to `lib/` or `utils/`
- Text on screen is in French; identifiers, props and comments are in English
- Validate with `pnpm typecheck && pnpm lint && pnpm build`. A browser check against API
  fixtures proves the UI, not the integration with the live backend
- The frontend is migrated to the new API contract in a later step: until then, do not change
  what a service sends or reads without checking the matching backend route
