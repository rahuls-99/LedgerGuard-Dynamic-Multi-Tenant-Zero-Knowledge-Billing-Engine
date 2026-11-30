package com.ledgerguard.security.signing.dto;

import com.ledgerguard.security.signing.RevokeReason;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RevokeKeyRequest(
        @NotNull RevokeReason reason,
        @Size(max = 200) String note
) {}