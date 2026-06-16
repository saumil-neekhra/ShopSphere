package com.shopsphere.apigateway.filter;

import com.shopsphere.common.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@RefreshScope // if property changes it will relod again when its need arises (lazy).
@Component
// Acts as API Gateway security filter to validate JWT before forwarding request
// to microservices.
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    @Autowired
    private JwtUtil jwtUtil;

    public AuthenticationFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {

            String path = exchange.getRequest().getURI().getPath();

            // Allow Auth routes and Swagger docs to pass without JWT validation
            if (path.startsWith("/auth/login") || path.startsWith("/auth/signup") || path.startsWith("/auth/refresh")
                    || path.startsWith("/auth/forgotpassword") || path.contains("/v3/api-docs")
                    || path.contains("/swagger-ui")) {
                return chain.filter(exchange);
            }

            String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (authHeader == null) {
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            if (authHeader.startsWith("Bearer ")) {
                authHeader = authHeader.substring(7);
            }

            try {
                if (!jwtUtil.isTokenValid(authHeader)) {
                    throw new RuntimeException("Invalid token");
                }

                // Add claims as headers for downstream services if needed
                Long userId = jwtUtil.extractUserId(authHeader);
                String username = jwtUtil.extractUsername(authHeader);
                String role = jwtUtil.extractRole(authHeader);

                return chain.filter(exchange.mutate().request(
                        exchange.getRequest().mutate()
                                .header("X-User-Id", String.valueOf(userId))
                                .header("X-Auth-User", username)
                                .header("X-Auth-Role", role)
                                .build())
                        .build());

            } catch (Exception e) {
                System.out.println("Invalid token error: " + e.getMessage());
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }
        };
    }

    public static class Config {
        // Placeholder config class required by AbstractGatewayFilterFactory.
    }
}
