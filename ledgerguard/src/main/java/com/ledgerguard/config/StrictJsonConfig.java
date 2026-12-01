package com.ledgerguard.config;
import com.fasterxml.jackson.core.StreamReadConstraints;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
@Configuration
public class StrictJsonConfig {
    @Bean
    public BeanPostProcessor jacksonStreamConstraintsPostProcessor() {
        StreamReadConstraints constraints = StreamReadConstraints.builder()
                .maxNestingDepth(64)
                .maxNumberLength(100)
                .maxStringLength(65536)
                .build();
        return new BeanPostProcessor() {
            @Override
            public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
                if (bean instanceof MappingJackson2HttpMessageConverter converter) {
                    converter.getObjectMapper().getFactory().setStreamReadConstraints(constraints);
                }
                return bean;
            }
        };
    }
}