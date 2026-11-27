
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
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // CUSTOMER and ADMIN - View available products
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/products/available",
                                "/api/products/category/**"
                        ).hasAnyRole("CUSTOMER", "ADMIN", "MENU_SERVICE")

                        // ADMIN - View all products
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/products"
                        ).hasRole("ADMIN")

                        // CUSTOMER and ADMIN - View product by ID
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/products/*"
                        ).hasAnyRole("CUSTOMER", "ADMIN", "MENU_SERVICE")

                        // ADMIN - Create product
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/products"
                        ).hasRole("ADMIN")

                        // ADMIN - Update product
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/products/**"
                        ).hasRole("ADMIN")

                        // ADMIN - Delete product
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/products/**"
                        ).hasRole("ADMIN")

                        // All remaining endpoints require authentication
                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}
