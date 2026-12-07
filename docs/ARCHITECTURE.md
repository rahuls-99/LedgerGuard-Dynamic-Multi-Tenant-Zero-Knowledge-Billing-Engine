# LedgerGuard Frontend Architecture

**Last updated:** Day 21
**Owner:** Rachana

## 1. Overview

The LedgerGuard frontend is built with React and TypeScript. It provides login, dashboard, ledger and analytics pages. React Router manages navigation, while shared context manages authentication state.

## 2. Frontend project structure

The main source folders are:

| Folder | Responsibility |
|---|---|
| `api/` | API-related modules |
| `assets/` | Static assets |
| `components/` | Reusable UI components |
| `context/` | Shared application state |
| `hooks/` | Reusable React hooks |
| `pages/` | Application pages |
| `services/` | API and browser storage services |
| `test/` | Test setup and utilities |
| `types/` | TypeScript type definitions |
| `utils/` | Helper functions |

## 3. Application routing

The application uses `BrowserRouter`, `Routes` and `Route` from React Router.

| Route | Purpose | Access |
|---|---|---|
| `/login` | Login page | Public |
| `/forbidden` | Access-denied page | Public |
| `/dashboard` | Dashboard page | Protected |
| `/ledger` | Ledger page | Protected |
| `/analytics` | Analytics page | Protected |
| `/` | Redirects to dashboard | Redirect |
| Unknown route | Redirects to dashboard | Redirect |

Dashboard, Ledger and Analytics pages are loaded lazily using React `lazy()` and `Suspense`.

## 4. Application providers and error handling

The application is wrapped in these layers:

- `BrowserRouter` manages client-side navigation.
- `AuthProvider` provides authentication state and functions.
- `ErrorBoundary` handles rendering errors.
- `Suspense` displays a loading message while lazy-loaded pages are loading.

## 5. Authentication architecture

Authentication is managed by `AuthContext.tsx`.

The context provides:

- `login()` to authenticate a user.
- `verifyUser()` to validate the current session with the backend.
- `logout()` to clear the session.
- `hasRole()` to check a user's role.
- `isAuthenticated` to expose authentication status.

`ProtectedRoute.tsx` verifies the user before displaying protected pages. Users without a valid session are redirected to `/login`. A user who does not satisfy a specified required role is redirected to `/forbidden`.

## 6. Session storage

The frontend uses browser `localStorage` through `services/storage.ts`.

- `getToken()` retrieves the saved JWT.
- `getUser()` retrieves the saved user information.
- `setSession()` stores the JWT and user information.
- `clearSession()` removes both values.

The authentication context also handles token expiration and synchronizes logout when the token is removed in another browser tab.

## 7. Backend API communication

The frontend uses Axios through `services/api.ts`.

The API base URL is configured using the `VITE_API_URL` environment variable.

The shared API client:

- Adds the JWT as a Bearer token when one is available.
- Clears the session and redirects to login after a non-login request returns HTTP 401.
- Logs an access-denied message for HTTP 403 responses.
- Logs a connection error when no server response is received.

The authentication service in `services/authService.ts` provides:

| Operation | Endpoint |
|---|---|
| Login | `POST /real-auth/login` |
| Fetch current user profile | `GET /real-auth/me` |

## 8. Important source files

| File | Responsibility |
|---|---|
| `src/App.tsx` | Application routing and top-level providers |
| `src/context/AuthContext.tsx` | Authentication state and session lifecycle |
| `src/components/ProtectedRoute.tsx` | Protected route verification |
| `src/services/api.ts` | Shared Axios client and interceptors |
| `src/services/authService.ts` | Authentication API requests |
| `src/services/storage.ts` | Browser session storage |

## 9. Documentation accuracy

This document describes frontend behaviour verified from the source files listed above. Backend implementation details, deployment architecture and performance measurements must be documented from their respective authoritative sources.
