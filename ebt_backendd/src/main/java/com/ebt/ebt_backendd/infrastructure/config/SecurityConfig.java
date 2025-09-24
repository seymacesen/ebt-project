package com.ebt.ebt_backendd.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;


@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtFilter) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/swagger-ui.html", "/swagger-ui/**",
                                "/v3/api-docs/**", "/api-docs/**",
                                "/api/v1/auth/login", "/api/v1/auth/refresh"
                        ).permitAll()
                        .requestMatchers("/api/v1/auth/me", "/api/v1/auth/check/**", "/api/v1/auth/logout").authenticated()
                        .requestMatchers("/api/public/**").permitAll()
                        .requestMatchers("/api/companies/**").hasRole("CARRIER")
                        .requestMatchers("/api/locations/**").hasAnyRole("CARRIER", "SHIPPER")
                        .requestMatchers("/api/v1/capacity-requests/**").hasAnyRole("CARRIER", "SHIPPER")
                        .requestMatchers("/api/v1/allocation/**").hasRole("CARRIER")
                        .requestMatchers("/api/v1/invoices/generate/**", "/api/v1/invoices/generate-for-company/**").hasRole("CARRIER")
                        .requestMatchers("/api/v1/invoices/company/**", "/api/v1/invoices/pending-capacity-requests/**", "/api/v1/invoices/summary", "/api/v1/invoices/overdue", "/api/v1/invoices/status/**", "/api/v1/invoices/test-auth").hasAnyRole("CARRIER", "SHIPPER")
                        .requestMatchers("/api/v1/invoices/**").hasRole("CARRIER")
                        .requestMatchers("/api/v1/roles/**", "/api/v1/permissions/**").hasRole("CARRIER")
                        .requestMatchers("/api/v1/my/**").hasRole("SHIPPER")
                        .requestMatchers("/api/v1/reports/**").hasAnyRole("CARRIER","SHIPPER")
                        .requestMatchers("/api/v1/pdf-reports/**").hasAnyRole("CARRIER","SHIPPER")
                        .anyRequest().authenticated()
                )
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.addAllowedOriginPattern("*");
        configuration.addAllowedMethod("*");
        configuration.addAllowedHeader("*");
        configuration.setAllowCredentials(false);
        configuration.addExposedHeader("Authorization");
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

