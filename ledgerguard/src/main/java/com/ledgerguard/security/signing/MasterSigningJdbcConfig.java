package com.ledgerguard.security.signing;
import jakarta.persistence.EntityManagerFactory;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
@Configuration
@EnableConfigurationProperties(SecurityPolicyProperties.class)
public class MasterSigningJdbcConfig {
    @Bean(name = "namedParameterJdbcTemplate")
    @Primary
    public NamedParameterJdbcTemplate namedParameterJdbcTemplate(
            @Qualifier("dataSource") DataSource dataSource
    ) {
        return new NamedParameterJdbcTemplate(dataSource);
    }
    @Bean(name = "masterNamedParameterJdbcTemplate")
    public NamedParameterJdbcTemplate masterNamedParameterJdbcTemplate(
            @Qualifier("masterDataSource") DataSource masterDataSource
    ) {
        return new NamedParameterJdbcTemplate(masterDataSource);
    }
    @Bean(name = "transactionManager")
    @Primary
    public PlatformTransactionManager transactionManager(
            EntityManagerFactory entityManagerFactory,
            @Qualifier("dataSource") DataSource dataSource
    ) {
        JpaTransactionManager txManager = new JpaTransactionManager(entityManagerFactory);
        txManager.setDataSource(dataSource);
        return txManager;
    }
    @Bean(name = "masterTransactionManager")
    public PlatformTransactionManager masterTransactionManager(
            @Qualifier("masterDataSource") DataSource masterDataSource
    ) {
        return new DataSourceTransactionManager(masterDataSource);
    }
}