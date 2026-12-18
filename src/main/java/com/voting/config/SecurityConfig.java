
package com.voting.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

    // Password encryption
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Store authenticated security context in the HTTP session
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    // CORS configuration for a separately hosted frontend
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(List.of(
                "http://localhost:5500",
                "http://127.0.0.1:5500",
                "http://localhost:5501",
                "http://127.0.0.1:5501"
        ));

        config.setAllowedMethods(List.of(
                "GET", "POST", "PUT", "DELETE", "OPTIONS"
        ));

        config.setAllowedHeaders(List.of(
                "Content-Type",
                "X-XSRF-TOKEN"
        ));

        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }

    // Main Spring Security configuration
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SecurityContextRepository contextRepository) throws Exception {

        http
            // Enable CORS
            .cors(Customizer.withDefaults())

            // Keep CSRF protection enabled
            .csrf(csrf -> csrf
                .csrfTokenRepository(
                    CookieCsrfTokenRepository.withHttpOnlyFalse()
                )
                .csrfTokenRequestHandler(
                    new CsrfTokenRequestAttributeHandler()
                )
            )

            // Session-based authentication
            .securityContext(context -> context
                .securityContextRepository(contextRepository)
                .requireExplicitSave(true)
            )

            .sessionManagement(session -> session
                .sessionFixation(fixation -> fixation.changeSessionId())
            )

            // Authorization rules. Specific API matchers must precede public page access.
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // Public authentication endpoints
                .requestMatchers(HttpMethod.POST,
                    "/api/login", "/api/signup", "/api/admin/login", "/api/contact").permitAll()

                // Admin-only APIs (including voter registration approval/rejection)
                .requestMatchers("/api/admin/**", "/api/dashboard/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST,
                    "/api/candidate", "/api/candidate/**",
                    "/api/election/open", "/api/election/close", "/api/winner").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/candidate/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/candidate/**").hasRole("ADMIN")

                // Public read-only APIs
                .requestMatchers(HttpMethod.GET,
                    "/api/csrf", "/api/voter/validate/**", "/api/candidates",
                    "/api/candidate/**", "/api/election/status", "/api/results", "/api/winner").permitAll()

                // Voter-only APIs
                .requestMatchers(HttpMethod.POST, "/api/vote").hasRole("VOTER")
                .requestMatchers(HttpMethod.GET, "/api/vote/**").hasRole("VOTER")
                .requestMatchers(HttpMethod.POST, "/api/logout").hasAnyRole("VOTER", "ADMIN")
                .requestMatchers("/api/session").hasAnyRole("VOTER", "ADMIN")

                // No unlisted API endpoint is public by accident.
                .requestMatchers("/api/**").denyAll()

                // Frontend pages and static assets remain publicly viewable.
                .anyRequest().permitAll()
            );

        return http.build();
    }
}
