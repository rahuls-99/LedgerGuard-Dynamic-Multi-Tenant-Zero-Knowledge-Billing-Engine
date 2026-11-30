package com.ledgerguard.security.signing.api;

import com.ledgerguard.multitenancy.TenantContext;
import com.ledgerguard.security.signing.SecurityPolicyProperties;
import com.ledgerguard.security.signing.TenantKeyRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/security")
public class SecurityPolicyController {

    private final SecurityPolicyProperties properties;
    private final TenantKeyRepository keyRepository;

    public SecurityPolicyController(SecurityPolicyProperties properties,
                                    TenantKeyRepository keyRepository) {
        this.properties = properties;
        this.keyRepository = keyRepository;
    }

    @GetMapping("/policy")
    public ResponseEntity<Map<String, Object>> getPolicy() {
        boolean signedRequired = properties.isRequireSignedRequests();
        String tenantId = TenantContext.getTenantId();
        if (tenantId != null && !tenantId.isBlank()) {
            signedRequired = keyRepository.findRequireSignedRequests(tenantId.trim())
                    .orElse(properties.isRequireSignedRequests());
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("mode", properties.getMode());
        data.put("requireSignedRequests", signedRequired);
        data.put("maxClockSkewSeconds", properties.getMaxClockSkewSeconds());
        data.put("nonceTtlSeconds", properties.getNonceTtlSeconds());
        data.put("maxBodyBytes", properties.getMaxBodyBytes());
        data.put("maxActiveKeys", properties.getMaxActiveKeys());
        data.put("keyCacheSeconds", properties.getKeyCacheSeconds());
        data.put("serverTime", Instant.now().toString());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("data", data);
        response.put("success", true);
        return ResponseEntity.ok(response);
    }
}