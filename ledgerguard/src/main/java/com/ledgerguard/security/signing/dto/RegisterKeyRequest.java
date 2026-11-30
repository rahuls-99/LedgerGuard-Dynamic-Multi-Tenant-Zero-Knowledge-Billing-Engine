package com.ledgerguard.security.signing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterKeyRequest(
        @NotBlank @Size(max = 64) String label,
        @NotBlank @Size(max = 4096) String publicKeyPem,
        Integer lifetimeDays
) {}