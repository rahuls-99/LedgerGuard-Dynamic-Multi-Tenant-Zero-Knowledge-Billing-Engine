package com.ledgerguard.security.attack;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ExtendWith(SecurityReportExtension.class)
class EndpointInventoryIT {
    private static final Set<String> PROTECTED_NON_GET = Set.of(
            "POST /api/ledger/transactions",
            "POST /api/ledger/charge",
            "PUT /api/billing/limits/{code}"
    );
    private static final Set<String> EXPLICIT_ALLOWLIST = Set.of(
            "POST /api/real-auth/login",
            "POST /api/auth/login",
            "POST /api/v1/wallets",
            "POST /api/v1/ledger/post",
            "POST /api/v2/ledger/journal-entries",
            "POST /api/keys",
            "POST /api/security/keys",
            "POST /api/security/keys/{keyId}/revoke",
            "DELETE /api/keys/{keyId}",
            "POST /api/accounts",
            "PUT /api/accounts/{id}",
            "DELETE /api/accounts/{id}",
            "POST /api/invoices",
            "PUT /api/invoices/{id}",
            "DELETE /api/invoices/{id}",
            "POST /api/tenants",
            "POST /api/admin/tenants",
            "POST /api/demo/failure-mode"
    );
    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping handlerMapping;
    @Test
    void s13_everyNonGetEndpointIsProtectedOrExplicitlyAllowlisted() {
        List<String> unprotected = new ArrayList<>();
        handlerMapping.getHandlerMethods().forEach((info, method) -> {
            Set<RequestMethod> methods = info.getMethodsCondition().getMethods();
            Set<String> patterns = info.getPatternValues();
            for (RequestMethod m : methods) {
                if (m == RequestMethod.GET || m == RequestMethod.HEAD || m == RequestMethod.OPTIONS) {
                    continue;
                }
                for (String p : patterns) {
                    String sig = m.name() + " " + p;
                    boolean allowed = PROTECTED_NON_GET.contains(sig) || EXPLICIT_ALLOWLIST.contains(sig);
                    SecurityReportExtension.record(
                            "S13",
                            "Non-GET endpoint inventory check: " + sig,
                            "Protected or explicitly allowlisted",
                            allowed ? "ALLOWED" : "UNPROTECTED",
                            allowed,
                            "none",
                            method.toString()
                    );
                    if (!allowed) {
                        unprotected.add(sig);
                    }
                }
            }
        });
        assertTrue(unprotected.isEmpty(), "Unprotected non-GET routes found: " + unprotected);
    }
}