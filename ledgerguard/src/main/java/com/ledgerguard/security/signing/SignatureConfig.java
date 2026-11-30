package com.ledgerguard.security.signing;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
public class SignatureConfig {
    @Bean
    public FilterRegistrationBean<SignatureVerificationFilter> disableAutoServletRegistration(
            SignatureVerificationFilter filter
    ) {
        FilterRegistrationBean<SignatureVerificationFilter> bean = new FilterRegistrationBean<>(filter);
        bean.setEnabled(false);
        return bean;
    }
}