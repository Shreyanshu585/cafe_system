package com.shree.Config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;

import org.springframework.context.annotation.Bean;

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
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth

                        // Average rating can be viewed publicly
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/reviews/average-rating"
                        ).permitAll()

                        // Only ADMIN can view all reviews
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/reviews"
                        ).hasRole("ADMIN")

                        // Customers can view their own reviews
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/reviews/my-reviews"
                        ).hasRole("CUSTOMER")

                        // Only ADMIN can view an individual review by ID
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/reviews/*"
                        ).hasRole("ADMIN")

                        // Customers can submit reviews
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/reviews"
                        ).hasRole("CUSTOMER")

                        // Customers can update and delete reviews
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/reviews/*"
                        ).hasRole("CUSTOMER")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/reviews/*"
                        ).hasRole("CUSTOMER")

                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }



}
