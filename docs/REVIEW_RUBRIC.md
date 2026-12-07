# LedgerGuard — Review Rubric

**Last updated:** 7 December 2026
**Owner:** Rachana
**Audience:** Project reviewers and evaluators
**Status:** Draft — reviewer approval pending

## 1. Rating scale

| Rating | Meaning |
|---|---|
| Met | Requirement is implemented and supported by reviewable evidence |
| Partly met | Some implementation or evidence exists, but a gap remains |
| Not met | Requirement is not implemented or evidence is absent |
| Not verified | Available evidence is insufficient to decide |

Do not mark a requirement Met based only on a plan, draft document or verbal claim.

## 2. Review criteria

| Area | What to assess | Evidence expected |
|---|---|---|
| Architecture | Actual implementation versus proposed design | Architecture documentation and source |
| Authentication | Login, session validation and protected routes | Relevant tests and reproducible behavior |
| Authorization | Role restrictions and forbidden access | Role tests and API evidence |
| Tenant isolation | Cross-tenant data access prevention | Isolation audit and negative tests |
| Transactions | Atomicity, duplicate requests and recovery | Backend tests and transaction evidence |
| Request signing | Signature validation, timestamps and replay protection | Security tests and signed-request evidence |
| Analytics | Date ranges, UTC handling and chart correctness | API and chart verification evidence |
| Live updates | Event delivery, reconnect and recovery | E2E or integration evidence |
| Billing limits | Limit display and enforced behavior | API evidence and UI tests |
| Accessibility | Keyboard use, focus, labels and responsive controls | Automated and manual test results |
| Reliability | Failure handling and recovery behavior | Test reports and reproducible results |
| Documentation | Accuracy, navigation and limitations | Documentation review and link checks |

## 3. Evidence quality

Accept evidence only when it identifies the relevant build or commit, test environment, execution result and limitations. Screenshots should be from the actual reviewed release candidate and must not contain secrets or personal data.

## 4. Review decision

Record an individual rating and evidence reference for every criterion. List unresolved gaps with severity, owner and next action.

A project-wide acceptance decision requires reviewer agreement and resolution or explicit acceptance of release-blocking risks. This rubric does not itself grant release approval.

## 5. Reviewer notes

Record disagreements, missing evidence, follow-up questions and accepted limitations in the review log. Do not silently convert Not verified into Met.
