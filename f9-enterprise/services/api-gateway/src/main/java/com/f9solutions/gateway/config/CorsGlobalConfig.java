package com.f9solutions.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Global CORS configuration for the Spring WebFlux-based API Gateway.
 *
 * <p>Allows the Angular development server and any Vercel-hosted deployment to
 * communicate with the gateway while still sending credentials (cookies /
 * Authorization headers).</p>
 */
@Configuration
public class CorsGlobalConfig {

    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration config = new CorsConfiguration();

        // Exact origins that may send credentialed requests
        config.setAllowedOriginPatterns(Arrays.asList(
                "http://localhost:4200",
                "https://*.vercel.app"
        ));

        // All standard HTTP methods
        config.setAllowedMethods(Arrays.asList(
                "GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS", "HEAD"
        ));

        // Allow every request header the client might send
        config.setAllowedHeaders(List.of("*"));

        // Expose headers the Angular app reads back (e.g. pagination meta)
        config.setExposedHeaders(Arrays.asList(
                "Authorization",
                "X-Total-Count",
                "X-User-Id",
                "X-User-Email",
                "X-User-Roles"
        ));

        // Required for Authorization header / cookies to be forwarded
        config.setAllowCredentials(true);

        // Browser may cache the preflight response for 1 hour
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsWebFilter(source);
    }
}
