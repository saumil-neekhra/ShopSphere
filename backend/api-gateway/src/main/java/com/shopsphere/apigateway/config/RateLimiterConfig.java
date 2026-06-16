package com.shopsphere.apigateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

@Configuration
public class RateLimiterConfig {

    @Bean
    public KeyResolver userKeyResolver() {
        return exchange -> {
            String userId = exchange.getRequest().getHeaders().getFirst("X-User-Id");
            if (userId != null) {
                return Mono.just(userId);
            }
            
            java.net.InetSocketAddress remoteAddress = exchange.getRequest().getRemoteAddress();
            String clientIp = (remoteAddress != null && remoteAddress.getAddress() != null) 
                    ? remoteAddress.getAddress().getHostAddress() 
                    : "anonymous";
                    
            return Mono.just(clientIp);
        };
    }
}
