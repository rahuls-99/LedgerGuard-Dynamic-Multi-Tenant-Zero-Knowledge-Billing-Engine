# LedgerGuard Documentation Index

**Last updated:** Day 21
**Owner:** Rachana

## Project documentation

| Document | Description |
|---|---|
| [Root README](../README.md) | Project introduction and setup |
| [Frontend Architecture](ARCHITECTURE.md) | Frontend routing, authentication, session storage and API communication |
| [Frontend Decisions](DECISIONS.md) | Verified frontend implementation decisions |
| [Known Limitations](KNOWN_LIMITATIONS.md) | Documented project limitations and pending verification |
| [Accessibility Report](ACCESSIBILITY_REPORT.md) | Frontend accessibility implementation and automated test evidence |
| [Bug Triage](BUGS.md) | Reported issues, priorities and verification status |
| [Week 3 Review](WEEK3_REVIEW.md) | Week 3 frontend review and pending verification |
| [Week 4 Decisions](WEEK4_DECISIONS.md) | Decisions and open items for Week 4 |
| [Week 3 Screenshot Evidence](screenshots/week3/INDEX.md) | Week 3 screenshot evidence index |
| [API Contract](API_CONTRACT.md) | Authentication, wallet and ledger API |
| [E2E Test Data and Reset Guide](E2E/) | Test tenants, seeded wallets and reset instructions |
| [Tenant Isolation Audit](ISOLATION_AUDIT.md) | Existing isolation audit and limitations |
| [Ledger Schema](LEDGER_SCHEMA.md) | Ledger tables and transaction lifecycle |
| [Lock Design](LOCK_DESIGN.md) | Redis lock design |
| [Reliability](RELIABILITY/) | Timeout, retry and recovery policies |
## API examples

|File|Description|
|-|-|
|[Analytics summary](contracts/analytics/summary.example.json)|Summary response example|
|[Analytics transactions trend](contracts/analytics/transactions-trend.example.json)|Trend response example|
|[Analytics usage](contracts/analytics/usage.example.json)|Usage response example|

## Supporting evidence

|File|Description|
|-|-|
|[Backend demo log](evidence/backend-demo.log)|Backend demonstration evidence|
|[Crash after debit](evidence/crash-AFTER_DEBIT-20261122-204633.txt)|AFTER_DEBIT crash evidence|
|[Crash after pending insert](evidence/crash-AFTER_PENDING_INSERT-20261122-203733.txt)|AFTER_PENDING_INSERT crash evidence|
|[Test summary](evidence/test-summary.txt)|Existing test summary|

## Documentation maintenance

Every project document must include a title, last updated date and owner.

Add new documents to this index. Keep each technical fact in its authoritative source document and link to it instead of duplicating values.

## Day 25 — Responsive and Cross-Browser Testing

**Owner:** Rachana
**Date:** December 6, 2026

- [Browser Support Policy](BROWSER_SUPPORT.md)
- [Cross-Browser Test Report](CROSS_BROWSER_REPORT.md)
- [Responsive and Mobile Checklist](RESPONSIVE_CHECKLIST.md)
- [Week 4 Testing Evidence](screenshots/week4/INDEX.md)

The Chromium responsive suite passed 67 of 67 tests. Firefox, WebKit, Edge and physical-device verification remain pending. See the individual reports for exact testing status.
