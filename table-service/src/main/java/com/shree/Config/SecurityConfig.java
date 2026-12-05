
package com.shree.Config;

import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth

                        // Table management: OWNER only
                        .requestMatchers("/api/tables/**")
                        .hasRole("ADMIN")

                        // Start session: CUSTOMER or OWNER
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/table-sessions/start/**")
                        .hasAnyRole("ADMIN", "CUSTOMER")

                        // Retrieve active session
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/table-sessions/active"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/table-sessions/active/**")
                        .hasAnyRole("ADMIN", "CUSTOMER")

                        // Close session: OWNER only
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/table-sessions/close/**")
                        .hasRole("ADMIN")

                        // All remaining requests require authentication
                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}
