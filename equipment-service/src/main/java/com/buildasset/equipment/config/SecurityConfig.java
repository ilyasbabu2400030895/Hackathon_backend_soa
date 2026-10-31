
package com.buildasset.equipment.config;

import com.buildasset.equipment.security.JwtAuthenticationFilter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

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

                // Customers and admins can browse equipment
                .requestMatchers(
                    HttpMethod.GET, "/api/equipment"
                ).hasAnyRole("CUSTOMER", "ADMIN")

                .requestMatchers(
                    HttpMethod.GET, "/api/equipment/**"
                ).hasAnyRole("CUSTOMER", "ADMIN")

                // Only admins can create equipment
                .requestMatchers(
                    HttpMethod.POST, "/api/equipment"
                ).hasRole("ADMIN")

                // Only admins can update equipment
                .requestMatchers(
                    HttpMethod.PUT, "/api/equipment/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PATCH, "/api/equipment/**"
                ).hasRole("ADMIN")

                // Only admins can delete equipment
                .requestMatchers(
                    HttpMethod.DELETE, "/api/equipment/**"
                ).hasRole("ADMIN")

                // Deny unlisted methods and paths by default
                .anyRequest().denyAll()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
