# LedgerGuard User Guide

**Last updated:** 7 December 2026  
**Owner:** Rachana  
**Status:** Draft — release-candidate verification pending  
**Audience:** Organization members and administrators

## 1. About this guide

This guide explains the main LedgerGuard wallet, transaction, analytics and security workflows.

The interface and role-specific permissions must be checked against the accepted release candidate before this guide is marked final. Screen descriptions are not screenshot evidence.

## 2. Getting started

1. Open the LedgerGuard application using the URL supplied by your organization.
2. Sign in with your organization-provided credentials.
3. If sign-in fails, check your credentials and organization access.
4. If the problem continues, contact your organization administrator.

Never share your password, private signing key or other credentials with another person.

## 3. Organizations and access

LedgerGuard separates organization data by tenant.

Use the organization account assigned to you. Do not assume that access to one organization grants access to another.

Administrator-only operations must be performed by an authorized administrator. Confirm the current role permissions in the release candidate and the authoritative role documentation.

## 4. Wallets and transactions

A wallet displays its currency and balance. A wallet statement can include ledger entries with a transaction ID, direction, amount, resulting balance and creation time.

The documented wallet endpoint is:

`GET /api/v1/wallets/{walletId}`

A wallet that cannot be found, including one outside the current tenant, can return `WALLET_NOT_FOUND`. Do not treat a missing wallet as proof that another organization's wallet does not exist.

### Transaction types

- **Charge:** Records a debit transaction.
- **Top-up:** Adds funds to a wallet.
- **Refund:** Records a refund transaction.

Confirm the transaction type, wallet and amount before submitting. Verify the current role restrictions in the accepted release candidate before performing top-ups or refunds.

### Transaction outcomes

Read the result displayed by the application before taking another action.

- **Successful:** Check the transaction ID and resulting balance.
- **Declined:** Read the displayed reason. Do not assume funds moved.
- **Rolled back:** Check the final transaction result and wallet statement before retrying.
- **Could not confirm:** Check the transaction history or ask an administrator to verify the result before retrying.

Do not submit a second transaction simply because the first response was delayed.

## 5. Duplicate request protection

LedgerGuard documents an `Idempotency-Key` for transaction posting.

When the same key is submitted with the same request payload, the original transaction result can be returned as a replay.

When the same key is reused with a different payload, the documented API response is `422 Unprocessable Entity` with error `IDEMPOTENCY_PAYLOAD_MISMATCH`.

This protection does not mean that users should intentionally submit duplicate transactions. If the result is uncertain, verify the transaction first.

## 6. Dashboard and live updates

Use the dashboard to review the wallet and transaction information made available to your account.

Live updates may reconnect or become temporarily unavailable. If displayed information appears stale, refresh the view and check the latest transaction history.

The exact dashboard indicators and notification behavior must be verified against the accepted release candidate.

## 7. Analytics

Use the analytics area to review available transaction and usage information.

Before relying on a displayed figure, check its date range, selected filters and reporting period. Confirm the current release's timezone and partial-period behavior before interpreting daily totals.

If a chart is unavailable, use an available table or transaction record as an alternative where provided.

## 8. Limits

A limit controls the permitted transaction or usage amount where enforcement is configured.

If a transaction is declined because a limit has been exceeded, read the displayed message and check the relevant usage information. Do not repeatedly retry the same transaction.

Confirm the current limit types, reset periods and administrator controls against the accepted release candidate.

## 9. API keys and signing

API credentials and signing features are intended for authorized users and integrations.

- Use the approved credential labels shown by the application.
- Do not share secret material.
- Never place private keys in screenshots, support messages, source control or public documents.
- Follow the organization's approved key registration, rotation and revocation procedures.

The exact key-management workflow must be confirmed against the current release and its security documentation.

## 10. Troubleshooting

| Problem | Recommended action |
|---|---|
| Cannot sign in | Check credentials and organization access; contact an administrator if the issue continues |
| Wallet not found | Confirm the wallet ID and the currently selected organization |
| Transaction declined | Read the displayed reason and check applicable limits or permissions |
| Transaction result is uncertain | Check transaction history before attempting another submission |
| Duplicate request error | Do not reuse the same idempotency key with a changed payload |
| Dashboard information appears stale | Refresh and check the latest available transaction records |
| Live updates are disconnected | Wait for reconnection or refresh the view |
| API key or signing problem | Follow the approved security procedure and contact an administrator |

When reporting a problem, include the time, affected workflow and transaction or trace identifier if one is displayed. Do not include passwords, private keys or secret credentials.

## 11. Frequently asked questions

### What should I do if I am unsure whether a transaction succeeded?

Check the transaction history and resulting wallet balance before retrying. If the result remains uncertain, contact an administrator.

### Why might a wallet not appear?

The wallet ID may be incorrect, or the wallet may not be available in the currently selected organization.

### Can I share my private signing key?

No. Private keys must remain private and must never be included in support requests or screenshots.

### What should I do after a limit-related decline?

Read the displayed reason and check the applicable usage information. Contact an administrator if you believe the limit or permission is incorrect.

## 12. Related documentation

- [Documentation Index](README.md)
- [API Contract](API_CONTRACT.md)
- [Architecture](ARCHITECTURE.md)
- [Design System](DESIGN_SYSTEM.md)
- [Component Guide](COMPONENT_GUIDE.md)
- [Known Limitations](KNOWN_LIMITATIONS.md)
- [UI Copy Deck](COPY_DECK.md)
- [Accessibility Report](ACCESSIBILITY_REPORT.md)

## 13. Verification note

This guide is a documentation draft. Before publication, verify the actual release-candidate screens, role permissions, transaction outcomes, analytics behavior, limits, notifications and key-management workflows.

Add screenshots only after they have been captured from the actual release candidate and passed the required redaction review.
