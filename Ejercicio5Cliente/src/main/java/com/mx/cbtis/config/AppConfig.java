package com.mx.cbtis.config;

import java.time.Duration;

import org.slf4j.MDC;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AppConfig {

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
                .setConnectTimeout(Duration.ofSeconds(5))
                .setReadTimeout(Duration.ofSeconds(15))
                .additionalInterceptors((request, body, execution) -> {
                    String traceId = MDC.get(CorrelationIdFilter.TRACE_KEY);
                    if (traceId != null && !traceId.isBlank()) {
                        request.getHeaders().set(CorrelationIdFilter.CORRELATION_HEADER, traceId);
                    }
                    return execution.execute(request, body);
                })
                .build();
    }
}
