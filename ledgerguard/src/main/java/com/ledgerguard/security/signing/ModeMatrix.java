// File: backend/src/main/java/com/ledgerguard/security/signing/ModeMatrix.java
package com.ledgerguard.security.signing;

public final class ModeMatrix {

    public enum GlobalMode { OFF, REPORT_ONLY, ENFORCED }
    public enum HeaderState { NONE, PARTIAL, COMPLETE }
    public enum VerificationState { VALID, INVALID }
    public enum Action { PASS, PASS_AND_LOG, REJECT }

    public record Decision(Action action, FailureReason reason) {
        public static Decision pass() { return new Decision(Action.PASS, null); }
        public static Decision passAndLog(FailureReason r) { return new Decision(Action.PASS_AND_LOG, r); }
        public static Decision reject(FailureReason r) { return new Decision(Action.REJECT, r); }
    }

    private ModeMatrix() {}

    public static Decision evaluate(
            GlobalMode mode,
            boolean orgRequiresSignature,
            HeaderState headerState,
            VerificationState verificationState,
            FailureReason failureReason
    ) {
        if (mode == GlobalMode.OFF) {
            return Decision.pass();
        }
        if (headerState == HeaderState.NONE && !orgRequiresSignature) {
            return Decision.pass();
        }
        if (headerState == HeaderState.NONE) {
            return mode == GlobalMode.ENFORCED
                    ? Decision.reject(FailureReason.HEADERS_MISSING)
                    : Decision.passAndLog(FailureReason.HEADERS_MISSING);
        }
        if (verificationState == VerificationState.VALID) {
            return Decision.pass();
        }
        FailureReason effectiveReason = failureReason != null ? failureReason : FailureReason.SIGNATURE_MISMATCH;
        if (mode == GlobalMode.ENFORCED && orgRequiresSignature) {
            return Decision.reject(effectiveReason);
        }
        return Decision.passAndLog(effectiveReason);
    }
}