# Day 21 Week 3 Isolation Audit

| # | Attempt | Expected | Result |
|---|---|---|---|
| 1 | `orgA` token on `/analytics/summary`, `/usage`, `/transactions/trend`, `/limits` with `X-Org-Id: orgB`, `?orgId=orgB`, and body fields | Only `orgA` numbers, equal to `orgA` golden file | PASS / FAIL |
| 2 | `orgA` admin `PUT /api/billing/limits/DAILY_CHARGE_AMOUNT` | `orgA` row changes; `orgB` DB row unchanged | PASS / FAIL |
| 3 | Member `PUT`s a limit | `403`, nothing changes | PASS / FAIL |
| 4 | `GET /api/live/events` (`orgA`) while `orgB` traffic runs + spoofed headers | No `orgB` transaction ID in any frame | PASS / FAIL |
| 5 | Limit counters: `orgA` charges move only `orgA` `spend_counters` | `orgB` counters identical before & after | PASS / FAIL |
| 6 | Redis scan | Every key starts with `lg:orgA:`, `lg:orgB:`, or `lg:system:` (`lg:live:{tenant}`) | PASS / FAIL |
| 7 | ArchUnit test: no controller method has parameter/request field `orgId` or `tenantId` | PASS | PASS / FAIL |
| 8 | 50 parallel requests per tenant across all four analytics endpoints | Each response matches its own tenant's golden numbers | PASS / FAIL |