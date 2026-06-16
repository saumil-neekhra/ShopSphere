package com.shopsphere.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import com.shopsphere.common.security.JwtHeaderFilter;

// It defines how authentication and authorization work across the entire application.

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, com.shopsphere.common.util.JwtUtil jwtUtil) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/signup/request", "/auth/signup/verify", "/auth/login", "/auth/refresh",
                                "/auth/forgotpassword/request", "/auth/forgotpassword/verify",
                                "/auth/v3/api-docs/**", "/auth/swagger-ui/**", "/auth/swagger-ui.html")
                        .permitAll()
                        .requestMatchers("/auth/admin/init").permitAll()
                        .requestMatchers("/auth/admin/create").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .addFilterBefore(new JwtHeaderFilter(jwtUtil), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
