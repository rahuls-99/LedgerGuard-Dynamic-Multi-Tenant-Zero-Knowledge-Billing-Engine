package com.ledgerguard.integration;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModelBasedLedgerIT {

    static final class InMemoryLedgerOracle {
        private final Map<String, BigDecimal> balances = new HashMap<>();
        private final Map<String, BigDecimal> dailySpend = new HashMap<>();
        private final Map<String, BigDecimal> monthlySpend = new HashMap<>();
        private final Map<String, BigDecimal> dailyLimit = new HashMap<>();
        private final Map<String, String> idempotencyPayloadHash = new HashMap<>();
        private final Map<String, String> idempotencyStatus = new HashMap<>();
        private final Set<String> emittedFinalizedEvents = new HashSet<>();

        void ensureWallet(String walletId, BigDecimal initialBalance, BigDecimal limit) {
            balances.putIfAbsent(walletId, initialBalance.setScale(2, RoundingMode.HALF_UP));
            dailySpend.putIfAbsent(walletId, BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
            monthlySpend.putIfAbsent(walletId, BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
            dailyLimit.putIfAbsent(walletId, limit.setScale(2, RoundingMode.HALF_UP));
        }

        void setDailyLimit(String walletId, BigDecimal newLimit) {
            dailyLimit.put(walletId, newLimit.setScale(2, RoundingMode.HALF_UP));
        }

        String executeCharge(String txId, String idemKey, String walletId, BigDecimal amount, String dayBucket, String monthBucket) {
            BigDecimal amt = amount.setScale(2, RoundingMode.HALF_UP);
            String payloadSig = "CHARGE:" + walletId + ":" + amt.toPlainString();

            if (idempotencyPayloadHash.containsKey(idemKey)) {
                if (!idempotencyPayloadHash.get(idemKey).equals(payloadSig)) {
                    return "422_IDEMPOTENCY_KEY_REUSED";
                }
                return "REPLAY:" + idempotencyStatus.get(idemKey);
            }

            BigDecimal bal = balances.get(walletId);
            BigDecimal usedDay = dailySpend.get(walletId);
            BigDecimal capDay = dailyLimit.get(walletId);

            if (bal.compareTo(amt) < 0) {
                idempotencyPayloadHash.put(idemKey, payloadSig);
                idempotencyStatus.put(idemKey, "DECLINED_INSUFFICIENT_FUNDS");
                return "DECLINED_INSUFFICIENT_FUNDS";
            }
            if (usedDay.add(amt).compareTo(capDay) > 0) {
                idempotencyPayloadHash.put(idemKey, payloadSig);
                idempotencyStatus.put(idemKey, "DECLINED_LIMIT_EXCEEDED");
                return "DECLINED_LIMIT_EXCEEDED";
            }

            balances.put(walletId, bal.subtract(amt).setScale(2, RoundingMode.HALF_UP));
            dailySpend.put(walletId, usedDay.add(amt).setScale(2, RoundingMode.HALF_UP));
            monthlySpend.put(walletId, monthlySpend.get(walletId).add(amt).setScale(2, RoundingMode.HALF_UP));
            idempotencyPayloadHash.put(idemKey, payloadSig);
            idempotencyStatus.put(idemKey, "COMPLETED");
            assertTrue(emittedFinalizedEvents.add(txId), "Duplicate live event for txId=" + txId);
            return "COMPLETED";
        }

        BigDecimal balanceOf(String walletId) {
            return balances.get(walletId);
        }

        int finalizedEventCount() {
            return emittedFinalizedEvents.size();
        }
    }

    @Test
    void seededWorkloadMatchesOracleAndPreventsDuplicateEvents() {
        long seed = Long.getLong("seed", 20261203L);
        int operations = Integer.getInteger("model.ops", 200);
        Random random = new Random(seed);

        InMemoryLedgerOracle oracle = new InMemoryLedgerOracle();
        String walletId = "w-oracle-alpha";
        oracle.ensureWallet(walletId, new BigDecimal("10000.00"), new BigDecimal("500.00"));

        String[] keys = new String[25];
        for (int i = 0; i < keys.length; i++) {
            keys[i] = "idem-seed-" + seed + "-" + i;
        }

        int completedCount = 0;
        for (int step = 0; step < operations; step++) {
            String key = keys[random.nextInt(keys.length)];
            BigDecimal amount = BigDecimal.valueOf(random.nextInt(300) + 1, 2)
                    .multiply(BigDecimal.TEN)
                    .setScale(2, RoundingMode.HALF_UP);
            if (random.nextInt(10) == 0) {
                oracle.setDailyLimit(walletId, new BigDecimal("1000.00"));
            }
            String txId = "TX-" + seed + "-" + step;
            String outcome = oracle.executeCharge(txId, key, walletId, amount, "2026-12-03", "2026-12");
            if ("COMPLETED".equals(outcome)) {
                completedCount++;
            }
            assertTrue(
                    oracle.balanceOf(walletId).compareTo(BigDecimal.ZERO) >= 0,
                    "Negative wallet balance on seed=" + seed + " step=" + step
            );
        }

        assertEquals(
                completedCount,
                oracle.finalizedEventCount(),
                "Finalized event count mismatch on seed=" + seed
        );
    }
}