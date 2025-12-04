package com.example.springwebfluxdemo.common;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.ReactiveAdapterRegistry;
import org.springframework.http.codec.ServerCodecConfigurer;
import org.springframework.web.reactive.accept.RequestedContentTypeResolver;

/**
 * Web configuration
 * Registers global response advice
 */
@Configuration
public class WebConfig {

    @Bean
    public GlobalResponseAdvice globalResponseAdvice(ServerCodecConfigurer configurer,
                                                      RequestedContentTypeResolver resolver,
                                                      ReactiveAdapterRegistry registry) {
        return new GlobalResponseAdvice(configurer.getWriters(), resolver, registry);
    }
}
