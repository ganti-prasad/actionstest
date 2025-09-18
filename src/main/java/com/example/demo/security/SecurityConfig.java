package com.example.demo.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.DefaultSecurityFilterChain;
import org.springframework.security.web.SecurityFilterChain;

/**
 * ! Defining my own Custom Security Configuration 
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig
{
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception{
        DefaultSecurityFilterChain out = http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(
                        (sesionManagement) ->
                                sesionManagement.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(
                        auth -> auth.requestMatchers("api/auth/**").permitAll()
                                .anyRequest().authenticated()
                )
                .build();

        return out;

        /*http.authorizeHttpRequests(expressionInterceptUrlRegistry ->
        expressionInterceptUrlRegistry
        .anyRequest()  //proccessing all defined requests
        .permitAll())  //allowing unrestricted access to all endpoints
        .csrf(AbstractHttpConfigurer::disable); //enabling CSRF protection
        return http.build(); //building the http object*/
    }
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }}