package com.ledgerguard.security.signing.dto;

import java.util.List;

public record KeyListResponse(
        List<KeySummaryResponse> keys,
        int activeCount,
        int maxActiveKeys
) {}