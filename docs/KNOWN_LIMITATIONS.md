# LedgerGuard Known Limitations

**Last updated:** Day 21
**Owner:** Rachana

## 1. Purpose

This document records known project limitations and verification items. It complements the architecture, reliability and isolation audit documents.

## 2. Tenant isolation

**Documented limitation:** The current isolation design uses application-level tenant routing and separate tenant connection pools. Database-level access by a privileged database account may still span tenant databases.

**Verification status:** Documented in `ISOLATION_AUDIT.md`. The latest security assessment must be confirmed by the backend owner.

## 3. Redis availability

**Documented limitation:** The current design uses a single Redis node. Redis availability is therefore an infrastructure dependency for features that use Redis.

**Verification status:** Confirm current deployment topology with the backend owner.

## 4. Rate-limit state

**Documented limitation:** The isolation audit describes in-memory Bucket4j rate-limit buckets. In-memory state is not shared across application instances.

**Verification status:** Confirm the current rate-limiting implementation and deployment configuration with the backend owner.

## 5. Frontend verification

The frontend documentation describes the implementation inspected for Day 21. Cross-browser behaviour, responsive evidence and accessibility evidence must be supported by recorded test results before being described as fully verified.

## 6. Outstanding verification

- Confirm the latest tenant-isolation audit results.
- Confirm Redis deployment and availability arrangements.
- Confirm rate-limit behaviour when multiple application instances are used.
- Record current accessibility and responsive test evidence.
- Update this document when the relevant owners provide verified changes.

## 7. Related documentation

- [Frontend Architecture](ARCHITECTURE.md)
- [Frontend Decisions](DECISIONS.md)
- [Isolation Audit](ISOLATION_AUDIT.md)
- [Reliability](RELIABILITY)

## 8. Accuracy note

This document distinguishes previously documented design limitations from items requiring current verification. It does not replace backend security, deployment or performance assessments.
