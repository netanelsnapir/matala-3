package com.example.demo.Config;

import com.example.demo.Service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Disable CSRF for API endpoints
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/", "/login.html", "/register.html").permitAll()
                .requestMatchers("/api/users", "/api/users/admin", "/api/users/with-roles").permitAll() // Allow registration
                .requestMatchers("/api/users/getUsers", "/api/users/*/roles", "/api/users/*/authorities").permitAll() // Allow user info endpoints
                .requestMatchers("/api/roles/**").permitAll() // Allow role management for demo
                .anyRequest().authenticated()
            )
            .userDetailsService(userDetailsService);

        return http.build();
    }
}