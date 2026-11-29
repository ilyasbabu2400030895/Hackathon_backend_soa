
package com.buildasset.reviewfeedbackservice.config;

import com.buildasset.reviewfeedbackservice.security.JwtAuthenticationFilter;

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
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

                // Public: view feedback for an equipment
                .requestMatchers(
                        HttpMethod.GET,
                        "/api/feedback/equipment/**")
                    .permitAll()

                // Only customers can submit feedback
                .requestMatchers(
                        HttpMethod.POST,
                        "/api/feedback",
                        "/api/feedback/")
                    .hasRole("CUSTOMER")

                // Customers can view their own feedback
                .requestMatchers(
                        HttpMethod.GET,
                        "/api/feedback/me")
                    .hasRole("CUSTOMER")

                // All other feedback operations require login
                .requestMatchers("/api/feedback/**")
                    .authenticated()

                .anyRequest().authenticated()
            )

            .addFilterBefore(
                    jwtAuthenticationFilter,
                    UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
