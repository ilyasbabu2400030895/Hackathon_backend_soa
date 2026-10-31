
package com.buildasset.rental.config;

import com.buildasset.rental.security.JwtAuthenticationFilter;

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

                // Customers and admins can create rentals
                .requestMatchers(
                    HttpMethod.POST, "/api/rentals"
                ).hasAnyRole("CUSTOMER", "ADMIN")

                // Only admins can view all rentals
                .requestMatchers(
                    HttpMethod.GET, "/api/rentals"
                ).hasRole("ADMIN")

                // Customers and admins can access rental by ID
                .requestMatchers(
                    HttpMethod.GET, "/api/rentals/*"
                ).hasAnyRole("CUSTOMER", "ADMIN")

                // Contractor-specific rentals
                .requestMatchers(
                    HttpMethod.GET, "/api/rentals/contractor/**"
                ).hasAnyRole("CUSTOMER", "ADMIN")

                // Equipment-specific rentals
                .requestMatchers(
                    HttpMethod.GET, "/api/rentals/equipment/**"
                ).hasRole("ADMIN")

                // Only admins can update rental status
                .requestMatchers(
                    HttpMethod.PUT, "/api/rentals/**"
                ).hasRole("ADMIN")

                // Only admins can delete rentals
                .requestMatchers(
                    HttpMethod.DELETE, "/api/rentals/**"
                ).hasRole("ADMIN")

                // Deny all other requests
                .anyRequest().denyAll()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
