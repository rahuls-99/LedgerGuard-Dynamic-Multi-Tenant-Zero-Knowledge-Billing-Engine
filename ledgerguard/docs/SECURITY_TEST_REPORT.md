# Day 26 Security Attack Test Report

| Attack ID | Description | Expected | Actual | Result | Trace ID | Evidence |
|---|---|---|---|---|---|---|
| T14 | Final canary leak and signature_events trace audit | Zero canary leaks; matching traceId in signature_events | AUDITED | PASS | audit-final | T14 |
| S13 | Non-GET endpoint inventory check: POST /api/accounts | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.controller.AccountController#createAccount(HttpServletRequest, String, Account) |
| S13 | Non-GET endpoint inventory check: POST /api/security/keys/{keyId}/revoke | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.security.signing.api.SecurityKeysController#revoke(AuthUserPrincipal, String, RevokeKeyRequest) |
| S13 | Non-GET endpoint inventory check: POST /api/auth/login | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.controller.AuthController#login(LoginRequest) |
| S13 | Non-GET endpoint inventory check: POST /api/security/keys | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.security.signing.api.SecurityKeysController#register(AuthUserPrincipal, RegisterKeyRequest) |
| S13 | Non-GET endpoint inventory check: POST /api/admin/tenants | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.controller.TenantProvisionController#createTenant(TenantCreateRequest) |
| S13 | Non-GET endpoint inventory check: POST /api/v2/ledger/journal-entries | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.controller.DoubleEntryLedgerController#postJournalEntry(DoubleEntryRequest) |
| S13 | Non-GET endpoint inventory check: POST /api/v1/wallets | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.ledger.api.WalletLedgerController#createWallet(CreateWalletRequest) |
| S13 | Non-GET endpoint inventory check: POST /api/v1/ledger/post | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.ledger.api.WalletLedgerController#postTransaction(String, PostLedgerRequest) |
| S13 | Non-GET endpoint inventory check: POST /api/ledger/charge | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.ledger.api.LedgerCommandController#charge(String, ChargeRequest) |
| S13 | Non-GET endpoint inventory check: POST /api/real-auth/login | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.controller.RealAuthController#login(RealLoginRequest) |
| S13 | Non-GET endpoint inventory check: POST /api/ledger/transactions | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.controller.LedgerTransactionController#createTransaction(String, String, TransactionRequest) |
| S13 | Non-GET endpoint inventory check: PUT /api/billing/limits/{code} | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.limits.api.LimitsController#updateLimit(String, UpdateLimitRequest, Authentication) |
| S13 | Non-GET endpoint inventory check: DELETE /api/accounts/{id} | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.controller.AccountController#deleteAccount(Long, HttpServletRequest, String) |
| S13 | Non-GET endpoint inventory check: PUT /api/accounts/{id} | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.controller.AccountController#updateAccount(Long, HttpServletRequest, String, Account) |
| S10 | Raw socket CL + TE smuggling rejected | Non-2xx and non-500 | 401 | PASS | none | S10-CANARY-79087bfc-16ae-45bd-b4e0-dea8de8c6717 |
| S02 | Tampered request body rejected | 403 SIGNATURE_INVALID | 401 | FAIL | d3da3f41 | S02-CANARY-a3aa8b27-39c6-47a3-8a43-29dca164d845 |
| T04 | Mass assignment fields rejected | 400 Bad Request | 401 | PASS | d0670dd8 | mass-assignment |
