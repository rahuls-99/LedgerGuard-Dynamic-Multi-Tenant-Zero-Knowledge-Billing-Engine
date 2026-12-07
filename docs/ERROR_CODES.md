# LedgerGuard API Error Codes

**Last updated:** 7 December 2026  
**Owner:** Rachana  
**Status:** Partial reference — only codes confirmed in the current API contract are included  
**Audience:** Frontend developers, API integrators and reviewers

## 1. Purpose

This document summarizes error responses explicitly documented in `API_CONTRACT.md`. It is not a complete backend error catalogue.

## 2. Confirmed error codes

| HTTP status | Error code | Meaning | Recommended action |
|---|---|---|---|
| 422 Unprocessable Entity | `IDEMPOTENCY_PAYLOAD_MISMATCH` | An `Idempotency-Key` has already been used with a different request payload | Do not reuse that key for a changed request. Check the original transaction before submitting a new request with a new key |
| 404 Not Found | `WALLET_NOT_FOUND` | The requested wallet was not found or is unavailable in the current tenant | Verify the wallet ID and selected organization. Do not assume another tenant's wallet is accessible |

## 3. Related successful responses

These are HTTP responses, not error codes:

| HTTP status | Documented behavior |
|---|---|
| 200 OK | Transaction request completed successfully in the documented example |
| 200 OK | Same-key, same-payload request returns the original result with `X-Idempotent-Replay: true` |

## 4. Frontend handling guidance

- Explain errors in clear, calm language.
- Do not expose stack traces or internal implementation details to users.
- For an uncertain transaction result, check transaction history before retrying.
- Do not retry a changed payload using an idempotency key that was already used.
- Do not treat a wallet-not-found response as permission to access another tenant.

## 5. Coverage and accuracy

Only the two explicit error codes above are included. Other backend errors, authentication failures, authorization failures, validation errors and rate-limit responses must be added only after their exact status, code and meaning are confirmed in the authoritative API or backend error catalogue.

## 6. Related documentation

- [API Contract](API_CONTRACT.md)
- [User Guide](USER_GUIDE.md)
- [Frontend Architecture](ARCHITECTURE.md)
- [Known Limitations](KNOWN_LIMITATIONS.md)

