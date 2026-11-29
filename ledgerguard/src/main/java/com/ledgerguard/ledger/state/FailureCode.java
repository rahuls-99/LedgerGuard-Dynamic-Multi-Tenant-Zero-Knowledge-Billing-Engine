package com.ledgerguard.ledger.state;
public enum FailureCode {
    INSUFFICIENT_FUNDS("Insufficient funds to complete the transaction."),
    CURRENCY_MISMATCH("Currency does not match the wallet currency."),
    WALLET_NOT_FOUND("Requested wallet was not found."),
    LIMIT_EXCEEDED("A spending limit was reached. Nothing was charged."),
    STUCK_PENDING_RECOVERED("Pending transaction timed out and was recovered."),
    TIMEOUT("Transaction timed out."),
    SYSTEM_ERROR("A system error occurred while processing the transaction."),
    INTERNAL_ERROR("Transaction could not be completed.");
    private final String userMessage;
    FailureCode(String userMessage) {
        this.userMessage = userMessage;
    }
    public String getUserMessage() {
        return userMessage;
    }
}