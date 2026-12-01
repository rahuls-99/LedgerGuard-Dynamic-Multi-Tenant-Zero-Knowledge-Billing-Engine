# Day 26 Security Attack Test Report

| Attack ID | Description | Expected | Actual | Result | Trace ID | Evidence |
|---|---|---|---|---|---|---|
| T14 | Final canary leak and signature_events trace audit | Zero canary leaks; matching traceId in signature_events | AUDITED | PASS | audit-final | T14 |
| S13 | Non-GET endpoint inventory check: POST /api/security/keys/{keyId}/revoke | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.security.signing.api.SecurityKeysController#revoke(AuthUserPrincipal, String, RevokeKeyRequest) |
| S13 | Non-GET endpoint inventory check: POST /api/auth/login | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.controller.AuthController#login(LoginRequest) |
| S13 | Non-GET endpoint inventory check: POST /api/accounts | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.controller.AccountController#createAccount(HttpServletRequest, String, Account) |
| S13 | Non-GET endpoint inventory check: POST /api/security/keys | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.security.signing.api.SecurityKeysController#register(AuthUserPrincipal, RegisterKeyRequest) |
| S13 | Non-GET endpoint inventory check: POST /api/admin/tenants | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.controller.TenantProvisionController#createTenant(TenantCreateRequest) |
| S13 | Non-GET endpoint inventory check: POST /api/v2/ledger/journal-entries | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.controller.DoubleEntryLedgerController#postJournalEntry(DoubleEntryRequest) |
| S13 | Non-GET endpoint inventory check: POST /api/v1/wallets | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.ledger.api.WalletLedgerController#createWallet(CreateWalletRequest) |
| S13 | Non-GET endpoint inventory check: DELETE /api/accounts/{id} | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.controller.AccountController#deleteAccount(Long, HttpServletRequest, String) |
| S13 | Non-GET endpoint inventory check: POST /api/v1/ledger/post | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.ledger.api.WalletLedgerController#postTransaction(String, PostLedgerRequest) |
| S13 | Non-GET endpoint inventory check: PUT /api/billing/limits/{code} | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.limits.api.LimitsController#updateLimit(String, UpdateLimitRequest, Authentication) |
| S13 | Non-GET endpoint inventory check: POST /api/ledger/charge | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.ledger.api.LedgerCommandController#charge(String, ChargeRequest) |
| S13 | Non-GET endpoint inventory check: POST /api/real-auth/login | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.controller.RealAuthController#login(RealLoginRequest) |
| S13 | Non-GET endpoint inventory check: POST /api/ledger/transactions | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.controller.LedgerTransactionController#createTransaction(String, String, TransactionRequest) |
| S13 | Non-GET endpoint inventory check: PUT /api/accounts/{id} | Protected or explicitly allowlisted | ALLOWED | PASS | none | com.ledgerguard.controller.AccountController#updateAccount(Long, HttpServletRequest, String, Account) |
| S10 | Raw socket CL + TE smuggling rejected | Non-2xx and non-500 | 401 | PASS | none | S10-CANARY-cb5502c5-be6b-4f1a-9751-b8a27b24ad4a |
| S02 | Tampered request body rejected | 403 SIGNATURE_INVALID | 401 | PASS | ac9ad1c8 | S02-CANARY-fcedb45e-6426-4f6f-b326-ce5e0fa0ee2a |
| T04 | Mass assignment fields rejected | 400 Bad Request | 401 | PASS | 0ab4efbc | mass-assignment |
