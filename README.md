# LedgerGuard

LedgerGuard is a multi-tenant billing platform for managing customers, subscriptions, invoices, payments, and ledger transactions. It provides tenant-level data isolation and secure transaction processing.

## Project structure

- `frontend/` - React and TypeScript frontend.
- `ledgerguard/` - Java Spring Boot backend.
- `docs/` - Project documentation, API contracts, architecture, and evidence.
- `scripts/` - Project utility scripts.

## Prerequisites

- Node.js and npm
- Java 17
- MySQL
- Redis

Backend database and Redis configuration must be completed before starting the backend. Use local environment configuration for credentials. Never commit passwords, tokens, or secrets.

## Frontend setup

Install frontend dependencies:

```powershell
npm install --prefix .\frontend
```

Start the development server:

```powershell
npm run dev --prefix .\frontend
```

Build the frontend:

```powershell
npm run build --prefix .\frontend
```

Run frontend tests:

```powershell
npm run test:run --prefix .\frontend
```

Run frontend lint:

```powershell
npm run lint --prefix .\frontend
```

## Backend setup

The backend uses the Maven wrapper located in `ledgerguard/`.

Configure MySQL and Redis using the backend environment and application configuration before running the backend.

**Backend clean-clone startup and test commands are pending verification.**

## Documentation

See [Documentation Index](docs/README.md) for architecture, API contracts, design decisions, known limitations, accessibility information, and project evidence.

## Security

- Do not commit credentials, JWTs, or secret keys.
- Use environment variables or private local configuration for secrets.
- Follow the documented tenant and authorization requirements when accessing APIs.
