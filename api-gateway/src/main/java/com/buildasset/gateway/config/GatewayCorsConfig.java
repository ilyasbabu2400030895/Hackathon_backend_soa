package com.buildasset.gateway.config;


import java.util.List;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class GatewayCorsConfig {

    @Bean
    public FilterRegistrationBean<CorsFilter> corsFilterRegistration() {

        CorsConfiguration configuration = new CorsConfiguration();

        // React frontend Vite server
        configuration.setAllowedOrigins(List.of(
                "http://localhost:1573",
                "http://127.0.0.1:1573"
        ));

        // Allow frontend HTTP methods
        configuration.setAllowedMethods(List.of(
                "GET",
                "POST",
                "PUT",
                "PATCH",
                "DELETE",
                "OPTIONS"
        ));

        // Allow Authorization and Content-Type headers
        configuration.setAllowedHeaders(List.of("*"));

        // Allow Authorization header to be exposed to frontend
        configuration.setExposedHeaders(List.of("Authorization"));

        configuration.setAllowCredentials(true);

        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        CorsFilter corsFilter = new CorsFilter(source);

        FilterRegistrationBean<CorsFilter> registration =
                new FilterRegistrationBean<>(corsFilter);

        // Run CORS before Spring Security
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);

        return registration;
    }
}

