// File: backend/src/main/java/com/ledgerguard/limits/LimitsAdminService.java
package com.ledgerguard.limits;

import java.util.Objects;

import com.ledgerguard.limits.dto.LimitItem;
import com.ledgerguard.limits.dto.UpdateLimitRequest;
import com.ledgerguard.multitenancy.TenantContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.regex.Pattern;

@Service
public class LimitsAdminService {

    private static final Logger log = LoggerFactory.getLogger(LimitsAdminService.class);
    private static final Pattern SPEND_PATTERN = Pattern.compile("^\\d{1,13}(\\.\\d{1,2})?$");
    private static final Pattern RESOURCE_PATTERN = Pattern.compile("^\\d{1,13}(\\.\\d{1,4})?$");

    private final BillingLimitRepository limitRepo;
    private final LimitsQueryService queryService;

    public LimitsAdminService(BillingLimitRepository limitRepo, LimitsQueryService queryService) {
        this.limitRepo = limitRepo;
        this.queryService = queryService;
    }

    public static class ValidationErrorsException extends RuntimeException {
        private final List<String> errors;

        public ValidationErrorsException(List<String> errors) {
            super("Validation failed");
            this.errors = errors;
        }

        public List<String> getErrors() {
            return errors;
        }
    }

    @Transactional
    public LimitItem updateLimit(String code, UpdateLimitRequest request, String userId) {
        String tenantId = Objects.requireNonNull(TenantContext.getTenantId(), "Tenant ID is required");
        BillingLimitRepository.LimitRow existing = limitRepo.findByCode(code)
                .orElseThrow(() -> new NoSuchElementException("LIMIT_NOT_FOUND"));

        List<String> errors = new ArrayList<>();
        if (request == null || (request.limit() == null && request.enforced() == null)) {
            errors.add("At least one of 'limit' or 'enforced' must be provided");
        }

        BigDecimal parsedLimit = null;
        if (request != null && request.limit() != null) {
            Pattern p = "RESOURCE".equals(existing.kind()) ? RESOURCE_PATTERN : SPEND_PATTERN;
            if (!p.matcher(request.limit()).matches()) {
                errors.add("limit format is invalid");
            } else {
                parsedLimit = new BigDecimal(request.limit());
                if (parsedLimit.compareTo(BigDecimal.ZERO) <= 0) {
                    errors.add("limit must be greater than 0");
                }
            }
        }

        if (request != null && Boolean.TRUE.equals(request.enforced()) && "RESOURCE".equals(existing.kind())) {
            errors.add("enforced cannot be true for RESOURCE limits");
        }

        if (!errors.isEmpty()) {
            throw new ValidationErrorsException(errors);
        }

        int scale = "RESOURCE".equals(existing.kind()) ? 4 : 2;
        String oldVal = existing.limitValue().setScale(scale, RoundingMode.HALF_UP).toPlainString();

        limitRepo.updateLimit(code, parsedLimit, request.enforced(), userId);
        BillingLimitRepository.LimitRow updated = limitRepo.findByCode(code).orElseThrow();
        String newVal = updated.limitValue().setScale(scale, RoundingMode.HALF_UP).toPlainString();

        log.info("Billing limit updated tenant={} userId={} code={} oldValue={} newValue={}",
                tenantId, userId, code, oldVal, newVal);

        return queryService.toItemForSingle(updated);
    }
}
