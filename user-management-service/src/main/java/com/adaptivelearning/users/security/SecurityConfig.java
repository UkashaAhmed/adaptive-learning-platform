package com.adaptivelearning.users.security;

import com.adaptivelearning.models.enums.UserRole;
import com.adaptivelearning.users.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

/**
 * Security configuration for the User Management Service
 * Implements role-based access control for parents, teachers, and admins
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {
    
    @Autowired
    private CustomUserDetailsService userDetailsService;
    
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // Enhanced security headers for privacy protection
            .headers(headers -> headers
                .frameOptions(frameOptions -> frameOptions.deny())
                .contentTypeOptions(contentTypeOptions -> {})
                .httpStrictTransportSecurity(hsts -> hsts
                    .maxAgeInSeconds(31536000)
                    .includeSubDomains(true))
                .referrerPolicy(referrer -> referrer.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)))
            
            .authorizeHttpRequests(authz -> authz
                // Public endpoints
                .requestMatchers("/actuator/health", "/api/auth/**").permitAll()
                
                // Privacy and consent endpoints
                .requestMatchers("/api/privacy/consent").hasAnyAuthority(
                    UserRole.PARENT.getAuthority(), 
                    UserRole.ADMIN.getAuthority())
                .requestMatchers("/api/privacy/consent/**").hasAnyAuthority(
                    UserRole.PARENT.getAuthority(), 
                    UserRole.TEACHER.getAuthority(), 
                    UserRole.ADMIN.getAuthority())
                .requestMatchers("/api/privacy/compliance/**").hasAnyAuthority(
                    UserRole.PARENT.getAuthority(), 
                    UserRole.TEACHER.getAuthority(), 
                    UserRole.ADMIN.getAuthority())
                .requestMatchers("/api/privacy/export/parental").hasAuthority(UserRole.PARENT.getAuthority())
                .requestMatchers("/api/privacy/export/anonymized").hasAnyAuthority(
                    UserRole.PARENT.getAuthority(), 
                    UserRole.TEACHER.getAuthority(), 
                    UserRole.ADMIN.getAuthority())
                .requestMatchers("/api/privacy/admin/**").hasAuthority(UserRole.ADMIN.getAuthority())
                
                // Parent access - can manage their own children's profiles
                .requestMatchers("/api/users/children").hasAnyAuthority(
                    UserRole.PARENT.getAuthority(), 
                    UserRole.TEACHER.getAuthority(), 
                    UserRole.ADMIN.getAuthority())
                
                // Sensory profile management - parents and teachers
                .requestMatchers("/api/users/children/*/sensory-profile").hasAnyAuthority(
                    UserRole.PARENT.getAuthority(), 
                    UserRole.TEACHER.getAuthority(), 
                    UserRole.ADMIN.getAuthority())
                
                // Admin-only endpoints
                .requestMatchers("/api/users/admin/**").hasAuthority(UserRole.ADMIN.getAuthority())
                
                // All other requests require authentication
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
            
        return http.build();
    }
}