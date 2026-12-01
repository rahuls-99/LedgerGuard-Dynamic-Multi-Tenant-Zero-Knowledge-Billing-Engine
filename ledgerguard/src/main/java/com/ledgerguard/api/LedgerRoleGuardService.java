package com.ledgerguard.ledger.api;

import com.ledgerguard.ledger.entity.TransactionType;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class LedgerRoleGuardService {

    public void assertPostingAllowed(TransactionType type, Authentication auth) {
        if (type == TransactionType.TOPUP || type == TransactionType.REFUND) {
            boolean isAdmin = auth != null && auth.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .anyMatch(a -> a.equals("ROLE_ADMIN") || a.equals("ADMIN"));
            if (!isAdmin) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "ADMIN role is required for TOPUP and REFUND transactions"
                );
            }
        }
    }

    public void assertPageDepthWithinLimit(int page, int size, int maxProduct) {
        if (page < 0 || size <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_PAGINATION");
        }
        long product = (long) page * (long) size;
        if (product > maxProduct) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "PAGE_TOO_DEEP");
        }
    }
}