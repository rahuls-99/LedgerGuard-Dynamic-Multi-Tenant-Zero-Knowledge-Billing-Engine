package com.ledgerguard.ledger.api;
import com.ledgerguard.ledger.entity.LedgerTransaction;
import com.ledgerguard.ledger.entity.TransactionStatus;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
@Component
public class OutcomeMapper {
    public static final class PayloadMap extends LinkedHashMap<String, Object> {
    }
    public record MappedOutcome(
            HttpStatus httpStatus,
            PayloadMap body
    ) {
        public ResponseEntity<Map<String, Object>> response() {
            Map<String, Object> safeBody = body == null ? Map.of() : new LinkedHashMap<String, Object>(body);
            return ResponseEntity.status(httpStatus).body(safeBody);
        }
    }
    public MappedOutcome mapFailure(String transactionId, String failureReason) {
        String safeTxId = transactionId == null ? "" : transactionId;
        PayloadMap body = new PayloadMap();
        if (failureReason != null && failureReason.startsWith("LIMIT_EXCEEDED:")) {
            String limitCode = failureReason.substring("LIMIT_EXCEEDED:".length());
            PayloadMap data = new PayloadMap();
            data.put("transactionId", safeTxId);
            data.put("status", TransactionStatus.FAILED.name());
            data.put("limitCode", limitCode);
            body.put("code", "LIMIT_EXCEEDED");
            body.put("message", "A spending limit was reached. Nothing was charged.");
            body.put("data", data);
            return new MappedOutcome(HttpStatus.UNPROCESSABLE_CONTENT, body);
        }
        PayloadMap data = new PayloadMap();
        data.put("transactionId", safeTxId);
        data.put("status", TransactionStatus.FAILED.name());
        body.put("code", "TRANSACTION_FAILED");
        body.put("data", data);
        return new MappedOutcome(HttpStatus.UNPROCESSABLE_CONTENT, body);
    }
    public MappedOutcome replay(LedgerTransaction tx, BigDecimal amount) {
        String txId = tx != null && tx.getId() != null ? String.valueOf(tx.getId()) : "";
        TransactionStatus status = tx != null ? tx.getStatus() : null;
        String failureReason = tx != null ? tx.getFailureReason() : null;
        boolean isFailed = status == TransactionStatus.FAILED;
        if (isFailed && failureReason != null && failureReason.startsWith("LIMIT_EXCEEDED:")) {
            return mapFailure(txId, failureReason);
        }
        HttpStatus httpStatus = isFailed ? HttpStatus.UNPROCESSABLE_CONTENT : HttpStatus.OK;
        PayloadMap data = new PayloadMap();
        data.put("transactionId", txId);
        data.put("status", status != null ? status.name() : "UNKNOWN");
        if (amount != null) {
            data.put("amount", amount.toPlainString());
        }
        PayloadMap body = new PayloadMap();
        body.put("code", isFailed ? "TRANSACTION_FAILED" : "OK");
        body.put("data", data);
        return new MappedOutcome(httpStatus, body);
    }
}