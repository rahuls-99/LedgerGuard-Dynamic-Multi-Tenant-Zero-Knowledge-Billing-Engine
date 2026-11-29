package com.ledgerguard.ledger.state;
import com.ledgerguard.ledger.entity.TransactionStatus;
import com.ledgerguard.ledger.posting.CurrencyMismatchException;
import com.ledgerguard.ledger.posting.InsufficientFundsException;
import com.ledgerguard.limits.LimitExceededException;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DeadlockLoserDataAccessException;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.stereotype.Component;
import java.sql.SQLTransientException;
import java.util.concurrent.TimeoutException;
@Component public class FailureClassifier {
public record ClassifiedFailure(FailureCode code, TransactionStatus status, boolean businessFailure, String storedFailureReason, String safeClientMessage) {}
public boolean isDeadlockOrLockWait(Exception ex) { Throwable curr = ex; while (curr != null) { if (curr instanceof DeadlockLoserDataAccessException || curr instanceof CannotAcquireLockException || curr instanceof SQLTransientException) return true; String msg = curr.getMessage(); if (msg != null) { String lower = msg.toLowerCase(); if (lower.contains("deadlock") || lower.contains("lock wait timeout")) return true; } curr = curr.getCause(); } return false; }
public ClassifiedFailure classify(Throwable ex) { Throwable curr = ex; while (curr != null) { if (curr instanceof InsufficientFundsException) return new ClassifiedFailure(FailureCode.INSUFFICIENT_FUNDS, TransactionStatus.FAILED, true, FailureCode.INSUFFICIENT_FUNDS.name(), FailureCode.INSUFFICIENT_FUNDS.getUserMessage()); if (curr instanceof CurrencyMismatchException) return new ClassifiedFailure(FailureCode.CURRENCY_MISMATCH, TransactionStatus.FAILED, true, FailureCode.CURRENCY_MISMATCH.name(), FailureCode.CURRENCY_MISMATCH.getUserMessage()); if (curr instanceof LimitExceededException lee) return new ClassifiedFailure(FailureCode.LIMIT_EXCEEDED, TransactionStatus.FAILED, true, "LIMIT_EXCEEDED:" + lee.getLimitCode(), FailureCode.LIMIT_EXCEEDED.getUserMessage()); if (curr instanceof QueryTimeoutException || curr instanceof TimeoutException) return new ClassifiedFailure(FailureCode.TIMEOUT, TransactionStatus.ROLLED_BACK, false, FailureCode.TIMEOUT.name(), FailureCode.TIMEOUT.getUserMessage()); curr = curr.getCause(); } return new ClassifiedFailure(FailureCode.SYSTEM_ERROR, TransactionStatus.ROLLED_BACK, false, FailureCode.SYSTEM_ERROR.name(), FailureCode.SYSTEM_ERROR.getUserMessage()); }
}