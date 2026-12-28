package com.example.inspectionmanagement.config;

import com.example.inspectionmanagement.security.JwtAuthenticationFilter;
import tools.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Map;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    @Value("${app.cors.allowed-origins:http://localhost:3000}")
    private String allowedOrigins;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        ObjectMapper mapper = new ObjectMapper();

        return http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(
                        corsConfigurationSource()))

                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())

                .headers(headers -> headers
                        .contentTypeOptions(options -> {})
                        .frameOptions(frame -> frame.deny())
                        .httpStrictTransportSecurity(hsts -> hsts
                                .includeSubDomains(true)
                                .maxAgeInSeconds(31536000)))

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .exceptionHandling(exceptions -> exceptions

                        .authenticationEntryPoint((request, response, ex) -> {
                            response.setStatus(
                                    HttpStatus.UNAUTHORIZED.value());
                            response.setContentType(
                                    MediaType.APPLICATION_JSON_VALUE);

                            mapper.writeValue(response.getOutputStream(),
                                    Map.of(
                                            "timestamp", LocalDateTime.now().toString(),
                                            "status", 401,
                                            "error", "Unauthorized",
                                            "message", "Authentication is required"
                                    ));
                        })

                        .accessDeniedHandler((request, response, ex) -> {
                            response.setStatus(
                                    HttpStatus.FORBIDDEN.value());
                            response.setContentType(
                                    MediaType.APPLICATION_JSON_VALUE);

                            mapper.writeValue(response.getOutputStream(),
                                    Map.of(
                                            "timestamp", LocalDateTime.now().toString(),
                                            "status", 403,
                                            "error", "Forbidden",
                                            "message", "You do not have permission to access this resource"
                                    ));
                        }))

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                HttpMethod.OPTIONS, "/**").permitAll()

                        .requestMatchers("/api/auth/login").permitAll()
                        .requestMatchers("/error").permitAll()

                        .requestMatchers("/api/audit-logs/**")
                        .hasRole("SYSTEM_ADMIN")

                        .requestMatchers("/api/users/me/password")
                        .authenticated()

                        .requestMatchers("/api/users/**")
                        .hasRole("SYSTEM_ADMIN")

                        .requestMatchers("/api/recurring-schedules/**")
                        .hasAnyRole("SYSTEM_ADMIN", "ORG_ADMIN", "MANAGER")

                        .requestMatchers("/api/reports/analytics/**")
                        .hasAnyRole("SYSTEM_ADMIN", "ORG_ADMIN", "MANAGER")

                        .requestMatchers("/api/system-settings/**")
                        .hasRole("SYSTEM_ADMIN")

                        .requestMatchers("/api/master-data/**")
                        .hasRole("SYSTEM_ADMIN")

                        .anyRequest().authenticated())

                .addFilterBefore(
                        jwtFilter,
                        UsernamePasswordAuthenticationFilter.class)

                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
                Arrays.stream(allowedOrigins.split(","))
                        .map(String::trim)
                        .filter(origin -> !origin.isBlank())
                        .toList());

        configuration.setAllowedMethods(
                Arrays.asList(
                        "GET", "POST", "PUT",
                        "PATCH", "DELETE", "OPTIONS"));

        configuration.setAllowedHeaders(
                Arrays.asList(
                        "Authorization",
                        "Content-Type",
                        "Accept"));

        configuration.setExposedHeaders(
                Arrays.asList("Authorization"));

        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }
}