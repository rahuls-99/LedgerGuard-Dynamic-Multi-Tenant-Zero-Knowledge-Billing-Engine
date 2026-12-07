# LedgerGuard Frontend Decisions

**Last updated:** Day 21
**Owner:** Rachana

## 1. Purpose

This document records frontend architecture and implementation decisions verified from the current source code. It does not replace the API contract or backend design documents.

## 2. Frontend technology

**Decision:** Use React with TypeScript and Vite.

**Evidence:** `frontend/package.json` and the frontend source files.

**Impact:** The frontend uses React components and TypeScript types to organize the application.

## 3. Client-side routing

**Decision:** Use React Router for application navigation.

**Evidence:** `frontend/src/App.tsx`.

**Impact:** Login, dashboard, ledger, analytics and forbidden pages have separate routes. Protected pages are grouped under `ProtectedRoute`.

## 4. Authentication state

**Decision:** Use React Context through `AuthProvider` to share authentication state.

**Evidence:** `frontend/src/context/AuthContext.tsx`.

**Impact:** Components can access the current user, token, login, logout, verification and role-checking functions through `useAuth()`.

## 5. Browser session storage

**Decision:** Use browser `localStorage` for the frontend JWT and saved user information.

**Evidence:** `frontend/src/services/storage.ts`.

**Impact:** The session can be restored from browser storage. Logout removes the stored token and user information.

## 6. Centralized API communication

**Decision:** Use a shared Axios client for frontend API requests.

**Evidence:** `frontend/src/services/api.ts`.

**Impact:** The API base URL and common request and response interceptors are configured centrally.

## 7. Lazy-loaded pages

**Decision:** Load Dashboard, Ledger and Analytics pages using React lazy loading.

**Evidence:** `frontend/src/App.tsx`.

**Impact:** These page modules are loaded when needed, with a Suspense loading message displayed while they load.

## 8. Error handling

**Decision:** Use an application-level ErrorBoundary and API response interceptors.

**Evidence:** `frontend/src/App.tsx` and `frontend/src/services/api.ts`.

**Impact:** Rendering errors and API authentication or connection errors have separate handling paths.

## 9. Related documentation

- [Frontend Architecture](ARCHITECTURE.md)
- [API Contract](API_CONTRACT.md)
- [Lock Design](LOCK_DESIGN.md)
- [Reliability](RELIABILITY)

## 10. Scope and accuracy

These entries describe decisions reflected in the inspected frontend implementation. They do not claim to be formally approved team-wide architecture decisions. Backend design decisions remain in their respective authoritative documents.
