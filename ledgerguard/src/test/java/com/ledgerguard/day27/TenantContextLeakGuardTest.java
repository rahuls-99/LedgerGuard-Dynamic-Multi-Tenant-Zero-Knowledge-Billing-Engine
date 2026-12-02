package com.ledgerguard.day27;

import static org.junit.jupiter.api.Assertions.assertNull;

import com.ledgerguard.multitenancy.TenantContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class TenantContextLeakGuardTest {

    @AfterEach
    void cleanUp() {
        TenantContext.clear();
    }

    @Test
    void tenantContextClear_resetsThreadLocalToNull() {
        TenantContext.setTenantId("alpha");
        TenantContext.clear();
        assertNull(TenantContext.getTenantId(), "TenantContext must be null after clear()");
    }
}