package com.shopsphere.common.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import com.shopsphere.common.util.JwtUtil;

/**
 * Filter to extract user information from headers set by the API Gateway.
 */
public class JwtHeaderFilter extends OncePerRequestFilter {

    private static final String HEADER_USER_EMAIL = "X-Auth-User";
    private static final String HEADER_USER_ROLE = "X-Auth-Role";

    private static final Logger logger = LoggerFactory.getLogger(JwtHeaderFilter.class);

    private final JwtUtil jwtUtil;

    public JwtHeaderFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String email = request.getHeader(HEADER_USER_EMAIL);
        String role = request.getHeader(HEADER_USER_ROLE);

        if (email == null && request.getHeader("Authorization") != null
                && request.getHeader("Authorization").startsWith("Bearer ")) {
            String token = request.getHeader("Authorization").substring(7);
            try {
                if (jwtUtil.isTokenValid(token)) {
                    email = jwtUtil.extractUsername(token);
                    role = jwtUtil.extractRole(token);
                }
            } catch (Exception e) {
                // Invalid token, do nothing and let Security Context remain empty
                logger.warn("JWT token validation failed: {}", e.getMessage());
            }
        }

        if (email != null && role != null) {
            // Role usually comes from Gateway as "ADMIN" or "CUSTOMER"
            // Spring Security expects "ROLE_ADMIN" or "ROLE_CUSTOMER"
            String authority = role.startsWith("ROLE_") ? role : "ROLE_" + role;

            // SimpleGrantedAuthority → represents a role
            List<SimpleGrantedAuthority> authorities = Collections.singletonList(new SimpleGrantedAuthority(authority));

            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(email, null,
                    authorities);

            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }
}
