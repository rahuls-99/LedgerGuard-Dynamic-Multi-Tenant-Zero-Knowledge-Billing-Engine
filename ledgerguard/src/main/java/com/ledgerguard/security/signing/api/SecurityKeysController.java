package com.ledgerguard.security.signing.api;

import com.ledgerguard.dto.AuthUserPrincipal;
import com.ledgerguard.multitenancy.TenantContext;
import com.ledgerguard.security.signing.TenantKeyService;
import com.ledgerguard.security.signing.dto.KeyListResponse;
import com.ledgerguard.security.signing.dto.KeySummaryResponse;
import com.ledgerguard.security.signing.dto.RegisterKeyRequest;
import com.ledgerguard.security.signing.dto.RevokeKeyRequest;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/security/keys")
public class SecurityKeysController {

    private final TenantKeyService keyService;

    public SecurityKeysController(TenantKeyService keyService) {
        this.keyService = keyService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity <Object> register(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @Valid @RequestBody RegisterKeyRequest request
    ) {
        String orgId = TenantContext.getTenantId();
        KeySummaryResponse created = keyService.registerKey(orgId, principal.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(Map.of("success", true, "data", created));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity <Object> list() {
        String orgId = TenantContext.getTenantId();
        KeyListResponse list = keyService.listKeys(orgId);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(Map.of("success", true, "data", list));
    }

    @PostMapping("/{keyId}/revoke")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity <Object> revoke(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @PathVariable String keyId,
            @Valid @RequestBody RevokeKeyRequest request
    ) {
        String orgId = TenantContext.getTenantId();
        KeySummaryResponse revoked = keyService.revokeKey(orgId, keyId, principal.getUserId(), request);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(Map.of("success", true, "data", revoked));
    }
}