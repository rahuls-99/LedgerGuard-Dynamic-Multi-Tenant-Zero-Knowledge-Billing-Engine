# Day 26 Security Attack Test Report

| Attack ID | Description | Expected | Actual | Result | Trace ID | Evidence |
|---|---|---|---|---|---|---|
| T14 | Final canary leak and signature_events trace audit | Zero canary leaks; matching traceId in signature_events | AUDITED | PASS | audit-final | T14 |
| S13 | Non-GET endpoint inventory check: POST /api/real-auth/login | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.controller.RealAuthController#login(RealLoginRequest) |
| S13 | Non-GET endpoint inventory check: POST /api/ledger/charge | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.ledger.api.LedgerCommandController#charge(String, ChargeRequest) |
| S13 | Non-GET endpoint inventory check: PUT /api/billing/limits/{code} | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.limits.api.LimitsController#updateLimit(String, UpdateLimitRequest, Authentication) |
| S13 | Non-GET endpoint inventory check: POST /api/v1/ledger/post | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.ledger.api.WalletLedgerController#postTransaction(String, PostLedgerRequest) |
| S13 | Non-GET endpoint inventory check: DELETE /api/accounts/{id} | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.controller.AccountController#deleteAccount(Long, HttpServletRequest, String) |
| S13 | Non-GET endpoint inventory check: POST /api/v1/wallets | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.ledger.api.WalletLedgerController#createWallet(CreateWalletRequest) |
| S13 | Non-GET endpoint inventory check: POST /api/v2/ledger/journal-entries | Protected or explicitly allowlisted | UNPROTECTED | FAIL | none | com.ledgerguard.controller.DoubleEntryLedgerController#postJournalEntry(DoubleEntryRequest) |
| S10 | Raw socket CL + TE smuggling rejected | Non-2xx and non-500 | 401 | PASS | none | S10-CANARY-5fd4a767-99cb-4f20-8fd6-0e5048fb4fa0 |
| S02 | Tampered request body rejected | 403 SIGNATURE_INVALID | 401 | FAIL | 9710a67b | S02-CANARY-b7faa150-5846-4c14-bcaa-16465a044142 |
| T04 | Mass assignment fields rejected | 400 Bad Request | 401 | PASS | 3a762a5c | mass-assignment |
