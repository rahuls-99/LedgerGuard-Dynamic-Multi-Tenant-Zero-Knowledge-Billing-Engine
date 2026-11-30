package com.ledgerguard.security.signing;

import com.ledgerguard.security.signing.dto.KeyListResponse;
import com.ledgerguard.security.signing.dto.KeySummaryResponse;
import com.ledgerguard.security.signing.dto.RegisterKeyRequest;
import com.ledgerguard.security.signing.dto.RevokeKeyRequest;
import com.ledgerguard.security.signing.dto.SecurityPolicyResponse;
import org.slf4j.MDC;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class TenantKeyService {

    private final TenantKeyRepository keyRepository;
    private final SecurityAuditRepository auditRepository;
    private final PublicKeyValidator keyValidator;
    private final SecurityPolicyProperties policyProperties;
    private final Clock clock;

    public TenantKeyService(
            TenantKeyRepository keyRepository,
            SecurityAuditRepository auditRepository,
            PublicKeyValidator keyValidator,
            SecurityPolicyProperties policyProperties,
            Clock clock
    ) {
        this.keyRepository = keyRepository;
        this.auditRepository = auditRepository;
        this.keyValidator = keyValidator;
        this.policyProperties = policyProperties;
        this.clock = clock;
    }

    @Transactional(transactionManager = "masterTransactionManager")
    public KeySummaryResponse registerKey(String orgId, String actorUserId, RegisterKeyRequest request) {
        Instant now = Instant.now(clock);
        String traceId = MDC.get("traceId");

        int lifetimeDays = request.lifetimeDays() == null
                ? policyProperties.defaultLifetimeDays()
                : request.lifetimeDays();

        if (lifetimeDays < 1 || lifetimeDays > policyProperties.maxLifetimeDays()) {
            auditRepository.recordDeniedInNewTx(
                    orgId, "KEY_REGISTER_REJECTED", actorUserId, null, "INVALID_LIFETIME_DAYS", traceId
            );
            throw new IllegalArgumentException("INVALID_LIFETIME_DAYS");
        }

        var validated = keyValidator.validate(request.publicKeyPem());
        if (!validated.valid()) {
            String fp = validated.value() == null ? null : validated.value().fingerprint();
            auditRepository.recordDeniedInNewTx(
                    orgId, "KEY_REGISTER_REJECTED", actorUserId, fp, validated.errorCode(), traceId
            );
            throw new SigningDomainException(validated.errorCode(), validated.message(), 400);
        }

        PublicKeyInfo keyInfo = validated.value();

        if (keyRepository.lockOrganizationAndReadSignedFlag(orgId).isEmpty()) {
            auditRepository.recordDeniedInNewTx(
                    orgId, "KEY_REGISTER_REJECTED", actorUserId, keyInfo.fingerprint(), "ORG_NOT_FOUND", traceId
            );
            throw new NoSuchElementException("ORG_NOT_FOUND");
        }

        int activeCount = keyRepository.countActiveUnexpiredKeys(orgId, now);
        if (activeCount >= policyProperties.maxActiveKeys()) {
            auditRepository.recordDeniedInNewTx(
                    orgId, "KEY_REGISTER_REJECTED", actorUserId, keyInfo.fingerprint(), "KEY_LIMIT_REACHED", traceId
            );
            throw new SigningDomainException("KEY_LIMIT_REACHED", "Active key limit reached", 409);
        }

        String keyId = "key_" + UlidGenerator.nextUlid(now);
        Instant expiresAt = now.plus(lifetimeDays, ChronoUnit.DAYS);

        try {
            keyRepository.insertKey(
                    keyId,
                    orgId,
                    request.label().trim(),
                    keyInfo.keySizeBits(),
                    keyInfo.spkiBytes(),
                    keyInfo.fingerprint(),
                    actorUserId,
                    now,
                    expiresAt
            );
        } catch (DuplicateKeyException ex) {
            auditRepository.recordDeniedInNewTx(
                    orgId, "KEY_REGISTER_REJECTED", actorUserId, keyInfo.fingerprint(), "KEY_ALREADY_REGISTERED", traceId
            );
            throw new SigningDomainException("KEY_ALREADY_REGISTERED", "Key fingerprint already registered", 409);
        }

        auditRepository.insertAudit(
                orgId, "KEY_REGISTERED", actorUserId, keyId, keyInfo.fingerprint(), "OK", null, traceId, now
        );

        return keyRepository.findKeyByIdAndOrg(keyId, orgId, now).orElseThrow();
    }

    @Transactional(transactionManager = "masterTransactionManager", readOnly = true)
    public KeyListResponse listKeys(String orgId) {
        Instant now = Instant.now(clock);
        List<KeySummaryResponse> keys = keyRepository.findKeysByOrg(orgId, now);
        int activeCount = (int) keys.stream().filter(k -> k.status() == KeyStatus.ACTIVE).count();
        return new KeyListResponse(keys, activeCount, policyProperties.maxActiveKeys());
    }

    @Transactional(transactionManager = "masterTransactionManager")
    public KeySummaryResponse revokeKey(String orgId, String keyId, String actorUserId, RevokeKeyRequest request) {
        Instant now = Instant.now(clock);
        String traceId = MDC.get("traceId");

        int updated = keyRepository.revokeActiveKey(
                keyId, orgId, actorUserId, request.reason(), request.note(), now
        );

        if (updated == 1) {
            KeySummaryResponse key = keyRepository.findKeyByIdAndOrg(keyId, orgId, now).orElseThrow();
            auditRepository.insertAudit(
                    orgId, "KEY_REVOKED", actorUserId, keyId, key.fingerprint(), "OK", request.reason().name(), traceId, now
            );
            return key;
        }

        var existingOpt = keyRepository.findKeyByIdAndOrg(keyId, orgId, now);
        if (existingOpt.isPresent() && existingOpt.get().status() == KeyStatus.REVOKED) {
            return existingOpt.get();
        }

        auditRepository.recordDeniedInNewTx(
                orgId, "KEY_REVOKE_REJECTED", actorUserId, null, "KEY_NOT_FOUND", traceId
        );
        throw new SigningDomainException("KEY_NOT_FOUND", "Key not found", 404);
    }

    @Transactional(transactionManager = "masterTransactionManager", readOnly = true)
    public SecurityPolicyResponse getPolicy(String orgId) {
        Instant now = Instant.now(clock);
        boolean requireSigned = keyRepository.findRequireSignedRequests(orgId).orElse(false);
        return new SecurityPolicyResponse(
                policyProperties.mode(),
                requireSigned,
                policyProperties.maxClockSkewSeconds(),
                policyProperties.nonceTtlSeconds(),
                policyProperties.maxBodyBytes(),
                policyProperties.maxActiveKeys(),
                policyProperties.keyCacheSeconds(),
                now
        );
    }

    public static class SigningDomainException extends RuntimeException {
        private final String code;
        private final int httpStatus;

        public SigningDomainException(String code, String message, int httpStatus) {
            super(message);
            this.code = code;
            this.httpStatus = httpStatus;
        }

        public String getCode() {
            return code;
        }

        public int getHttpStatus() {
            return httpStatus;
        }
    }
}