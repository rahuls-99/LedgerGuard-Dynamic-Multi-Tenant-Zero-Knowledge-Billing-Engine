package com.ledgerguard.security.signing;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import javax.sql.DataSource;
@Configuration
@EnableConfigurationProperties(SecurityPolicyProperties.class)
public class MasterSigningJdbcConfig {
    @Bean(name = "masterNamedParameterJdbcTemplate")
    public NamedParameterJdbcTemplate masterNamedParameterJdbcTemplate(
            @Qualifier("masterDataSource") DataSource masterDataSource
    ) {
        return new NamedParameterJdbcTemplate(masterDataSource);
    }
    @Bean(name = "transactionManager")
    @Primary
    public PlatformTransactionManager transactionManager(
            @Qualifier("dataSource") DataSource dataSource
    ) {
        return new DataSourceTransactionManager(dataSource);
    }
    @Bean(name = "masterTransactionManager")
    public PlatformTransactionManager masterTransactionManager(
            @Qualifier("masterDataSource") DataSource masterDataSource
    ) {
        return new DataSourceTransactionManager(masterDataSource);
    }
}