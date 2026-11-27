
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

                        // Admin-only GET APIs
                        .requestMatchers(HttpMethod.GET, "/api/menu/admin/**")
                        .hasRole("ADMIN")

                        // Public GET APIs
                        .requestMatchers(HttpMethod.GET,
                                "/api/menu",
                                "/api/menu/**"
                        ).permitAll()

                        // Admin-only POST APIs
                        .requestMatchers(HttpMethod.POST, "/api/menu/**")
                        .hasRole("ADMIN")

                        // Admin-only PUT APIs
                        .requestMatchers(HttpMethod.PUT, "/api/menu/**")
                        .hasRole("ADMIN")

                        // Admin-only DELETE APIs
                        .requestMatchers(HttpMethod.DELETE, "/api/menu/**")
                        .hasRole("ADMIN")

                        .anyRequest().authenticated()
                )


                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}
