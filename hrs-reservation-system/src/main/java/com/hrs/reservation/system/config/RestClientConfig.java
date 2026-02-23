package com.hrs.reservation.system.config;

import com.hrs.common.correlation.CorrelationContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Value("${hotel-management.service.url}")
    private String hotelServiceUrl;

    @Value("${customer.service.url}")
    private String customerServiceUrl;

    @Bean
    @LoadBalanced
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }

    @Bean("hotelRestClient")
    public RestClient hotelRestClient(
            RestClient.Builder builder) {
        return builder
                .baseUrl(hotelServiceUrl)
                .requestInterceptor((request, body, execution) -> {
                    request.getHeaders().add(
                            CorrelationContext.CORRELATION_ID_HEADER,
                            CorrelationContext.getCorrelationId());
                    return execution.execute(request, body);
                })
                .build();
    }

    @Bean("customerRestClient")
    public RestClient customerRestClient(
            RestClient.Builder builder) {
        return builder
                .baseUrl(customerServiceUrl)
                .requestInterceptor((request, body, execution) -> {
                    request.getHeaders().add(
                            CorrelationContext.CORRELATION_ID_HEADER,
                            CorrelationContext.getCorrelationId());
                    return execution.execute(request, body);
                })
                .build();
    }
}