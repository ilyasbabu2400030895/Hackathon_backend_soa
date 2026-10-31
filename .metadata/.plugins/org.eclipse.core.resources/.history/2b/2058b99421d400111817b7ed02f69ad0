
package com.buildasset.dispatch.config;

import com.buildasset.dispatch.security.JwtAuthenticationFilter;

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

                // CUSTOMER and ADMIN can create dispatches
                .requestMatchers(
                    HttpMethod.POST, "/api/dispatches"
                ).hasAnyRole("CUSTOMER", "ADMIN")

                // Only ADMIN can view all dispatches
                .requestMatchers(
                    HttpMethod.GET, "/api/dispatches"
                ).hasRole("ADMIN")

                // Individual dispatch - ownership checked in service
                .requestMatchers(
                    HttpMethod.GET, "/api/dispatches/*"
                ).hasAnyRole("CUSTOMER", "ADMIN")

                // Rental-specific dispatches
                .requestMatchers(
                    HttpMethod.GET, "/api/dispatches/rental/**"
                ).hasAnyRole("CUSTOMER", "ADMIN")

                // Contractor-specific dispatches
                .requestMatchers(
                    HttpMethod.GET, "/api/dispatches/contractor/**"
                ).hasAnyRole("CUSTOMER", "ADMIN")

                // Equipment-specific dispatches
                .requestMatchers(
                    HttpMethod.GET, "/api/dispatches/equipment/**"
                ).hasRole("ADMIN")

                // Only ADMIN can update status
                .requestMatchers(
                    HttpMethod.PUT, "/api/dispatches/**"
                ).hasRole("ADMIN")

                // Only ADMIN can delete
                .requestMatchers(
                    HttpMethod.DELETE, "/api/dispatches/**"
                ).hasRole("ADMIN")

                .anyRequest().denyAll()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
