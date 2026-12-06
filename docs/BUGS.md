# LedgerGuard Bug Triage

**Last updated:** Day 21
**Owner:** Rachana

## 1. Purpose

This document tracks reported issues, investigation findings and verification status. Entries marked provisional require confirmation from the responsible owner.

## 2. Triage summary

| ID | Area | Priority | Status |
|---|---|---|---|
| BUG-001 | Tenant isolation test logic | Provisional blocker | Needs backend investigation |
| BUG-002 | Isolation audit evidence | Medium | Missing evidence |
| BUG-003 | Failure injection behaviour | Medium | Needs verification |
| BUG-004 | Pending transaction recovery | Medium | Needs verification |
| BUG-005 | Wallet ID validation | Medium | Needs backend investigation |

These priorities and statuses are provisional, not confirmed release assessments.

## 3. Issue details

### BUG-001 - Tenant isolation test logic

**Priority:** Provisional blocker
**Status:** Needs backend investigation

The recorded audit indicates that one cross-tenant charge test accepted HTTP 404 or 201 as a passing outcome, and its result was not asserted separately.

**Required follow-up:** Review the test assertion and verify that a cross-tenant charge cannot modify another tenant's wallet or ledger.

### BUG-002 - Missing isolation audit evidence

**Priority:** Medium
**Status:** Evidence incomplete

The previous isolation report did not include cases 6 and 8.

**Required follow-up:** Obtain the missing test cases and results from the backend owner.

### BUG-003 - Failure injection result

**Priority:** Medium
**Status:** Needs verification

The previous investigation recorded an HTTP 200 SUCCESS response where a crash was expected for the AFTER_PENDING_INSERT failure-injection scenario.

**Required follow-up:** Confirm the failure-injection configuration and reproduce the result with the backend owner.

### BUG-004 - Pending transaction recovery

**Priority:** Medium
**Status:** Needs verification

The previous investigation recorded a retry returning HTTP 409, followed by HTTP 422 with ROLLED_BACK / STUCK_PENDING_RECOVERED. The recorded balance and ledger invariants were clean.

**Required follow-up:** Confirm the expected recovery and retry behaviour with backend tests.

### BUG-005 - Wallet ID length validation

**Priority:** Medium
**Status:** Needs backend investigation

The previous investigation identified missing maximum-length validation for the wallet ID and recorded a database truncation error.

**Required follow-up:** Confirm the request validation rules and add an appropriate length constraint if required.

## 4. Ownership

Backend implementation, database validation and isolation test corrections belong to the backend owner. This document records the findings for review; it does not claim those fixes have been completed.

## 5. Related documentation

- [Isolation Audit](ISOLATION_AUDIT.md)
- [API Contract](API_CONTRACT.md)
- [Reliability](RELIABILITY)

## 6. Accuracy note

The findings above are carried forward from an earlier investigation. Their current status must be confirmed before release or review sign-off.

## Day 25 — Responsive Testing Notes

**Date:** December 6, 2026
**Owner:** Rachana

### Confirmed automated result

- Chromium responsive suite: 67 passed, 0 failed.
- No horizontal overflow detected in the tested routes and viewport sizes.
- Dashboard visible interactive controls passed the 24×24 CSS-pixel minimum-size assertion.

### Outstanding verification — not confirmed defects

- Firefox and WebKit browser binaries unavailable; tests not run.
- Edge and physical iPhone Safari / Android Chrome testing not run.
- 44×44 mobile target review and 200% / 400% zoom checks pending.
- Modal/date-picker, reduced-motion, forced-colors and screen-reader checks pending.

These are verification gaps, not confirmed application defects. Existing BUG-001 through BUG-005 records remain unchanged.
