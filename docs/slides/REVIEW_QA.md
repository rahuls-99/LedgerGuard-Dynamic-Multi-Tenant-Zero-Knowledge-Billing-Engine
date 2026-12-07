# LedgerGuard — Reviewer Q&A

**Last updated:** 7 December 2026
**Owner:** Rachana
**Status:** Draft — answers require evidence during review

## 1. What problem does LedgerGuard solve?

LedgerGuard provides multi-tenant billing and wallet transaction workflows with transaction safety, auditability and analytics.

## 2. How is each organization's data separated?

The application uses tenant-aware routing and separate tenant connection pools. Database-level isolation and the latest security assessment still require confirmation. Do not describe application routing alone as proof of complete isolation.

## 3. How do you prevent duplicate transactions?

The ledger posting API uses an idempotency key. Reusing a key with a different payload is rejected according to the documented API contract. Demonstrate this with verified release-candidate evidence.

## 4. What happens if a transaction fails?

The transaction result should distinguish success, failure, rollback and an uncertain outcome. Do not retry an uncertain transaction blindly; first confirm its status.

## 5. How are API requests authenticated?

The application uses bearer-token authentication. Signed-request requirements and verification behavior must be demonstrated against the current release candidate.

## 6. Does the platform store client private keys?

The intended security design keeps client private keys on the client. Verify the actual implementation and evidence before making a stronger claim.

## 7. Why was the proposed technology stack changed?

The implementation differs from the original proposal. The final report documents the proposed-versus-implemented comparison. Explain only changes supported by that report and implementation evidence.

## 8. How do live updates work?

The implemented design uses server-sent events (SSE). Explain connection and recovery behavior only to the extent demonstrated by the current implementation.

## 9. Are performance targets achieved?

Do not claim targets are achieved without a reproducible benchmark report, environment details and measured results. Refer reviewers to the benchmark evidence when available.

## 10. Has accessibility been fully verified?

Automated checks and manual accessibility review are different. Manual checks and any outstanding cross-browser evidence must be reported honestly.

## 11. What are the current limitations?

Refer to `KNOWN_LIMITATIONS.md`. Important areas include tenant isolation assurance, Redis availability, multi-instance rate limiting and outstanding verification evidence.

## 12. Is the release candidate accepted?

Acceptance remains pending until the authorized reviewer records the decision and supporting evidence in `FINAL_REVIEW_NOTES.md`.

## Presenter rule

Never guess a result. If evidence is unavailable, say: "That is not yet verified; we have recorded it as a follow-up item."
