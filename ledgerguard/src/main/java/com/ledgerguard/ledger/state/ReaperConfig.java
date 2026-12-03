package com.ledgerguard.ledger.state;
import com.ledgerguard.entity.Tenant;
import com.ledgerguard.multitenancy.TenantContext;
import com.ledgerguard.repository.TenantRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;
import java.util.function.Supplier;
@Configuration
public class ReaperConfig {
    private static final Logger log = LoggerFactory.getLogger(ReaperConfig.class);
    @Bean
    public Supplier<List<String>> reaperTenantIdsSupplier(TenantRepository tenantRepository) {
        return () -> {
            String previousTenant = TenantContext.getTenantId();
            try {
                TenantContext.clear();
                return tenantRepository.findAll().stream()
                        .map(Tenant::getTenantId)
                        .filter(id -> id != null && !id.isBlank())
                        .toList();
            } catch (Exception ex) {
                log.warn("Failed to load tenant IDs for reaper from master repository: {}", ex.getMessage());
                return List.of();
            } finally {
                if (previousTenant != null) {
                    TenantContext.setTenantId(previousTenant);
                } else {
                    TenantContext.clear();
                }
            }
        };
    }
}