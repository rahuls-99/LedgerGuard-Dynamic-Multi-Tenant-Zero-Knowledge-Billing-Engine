# LedgerGuard Documentation Index

**Last updated:** 7 December 2026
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

The Chromium responsive suite passed 70 of 70 tests. Firefox, WebKit, Edge and physical-device verification remain pending. See the individual reports for exact testing status.

## Day 26 — Final UI Polish

**Owner:** Rachana
**Date:** December 7, 2026

- [UI Polish Rubric](UI_POLISH_RUBRIC.md)
- [UI Polish Report](UI_POLISH_REPORT.md)
- [Copy Deck](COPY_DECK.md)
- [Design System](DESIGN_SYSTEM.md)
- [Component State Matrix](COMPONENT_STATE_MATRIX.md)
- [Contrast Audit](CONTRAST_AUDIT.md)
- [Accessibility Report](ACCESSIBILITY_REPORT.md)
- [Token Audit Script](../frontend/scripts/token-audit.ps1)

The initial UI polish batch is committed. Automated lint, build and Vitest checks passed. Full token, component-state and manual accessibility verification remain in progress.

## Day27 — Final Documentation Deliverables

| Document | Owner | Audience | Status |
|---|---|---|---|
| [Component Guide](COMPONENT_GUIDE.md) | Rachana | Frontend developers and reviewers | Draft — source and release-candidate verification pending |
| [User Guide](USER_GUIDE.md) | Rachana | Organization members and administrators | Draft — release-candidate verification pending |
| [Final Project Report](FINAL_REPORT.md) | Rachana | Project reviewers and engineering team | Draft — final evidence and release acceptance pending |

## API Error Reference

- [API Error Codes](ERROR_CODES.md) — confirmed API error codes and frontend handling guidance.

## Final Release Candidate Evidence

- [Final Screenshot Index](screenshots/final/INDEX.md) — required desktop and mobile screenshots; capture and approval pending.

## Review Materials

- [Reviewer Guide](REVIEWER_GUIDE.md) — review order, evidence expectations and acceptance guidance.

- [Review Rubric](REVIEW_RUBRIC.md) — rating criteria and evidence requirements.

- [Review Logistics](REVIEW_LOGISTICS.md) — agenda, preparation responsibilities and review procedure.

- [Final Review Notes](FINAL_REVIEW_NOTES.md) — template for reviewer decisions, findings and follow-up actions.

- [Presentation Timekeeping Cards](slides/TIMEKEEPING_CARDS.md) — slide timing, demo reminders and presenter cues.

- [Reviewer Q&A](slides/REVIEW_QA.md) — evidence-based answers and guidance for unverified questions.

- [Final Review Presentation](slides/LedgerGuard_Final_Review_Presentation_DRAFT.pptx) — 15-slide project review presentation draft.

- [Review Handout](slides/LedgerGuard_Review_Handout_DRAFT.pdf) — one-page architecture, scorecard, limitations and reviewer references.
