# LedgerGuard - Dynamic Multi-Tenant Zero-Knowledge Billing Engine

Spring Boot (Java 17) multi-tenant billing and double-entry ledger backend with dynamic HikariCP routing, Flyway migrations, idempotency, transaction recovery, request signing, and analytics/SSE endpoints.

## Run Tests & Build
- cd ledgerguard
- .\mvnw.cmd test
- .\mvnw.cmd clean test-compile package -DskipTests

## Key Endpoints
- POST /api/real-auth/login
- GET /api/real-auth/me
- POST /api/v1/wallets
- GET /api/v1/wallets/{walletId}
- POST /api/v1/ledger/post
- GET /api/analytics/summary
- GET /api/live/events
