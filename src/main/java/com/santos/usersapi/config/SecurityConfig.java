package com.santos.usersapi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Deshabilitar CSRF para APIs REST
                .csrf(csrf -> csrf.disable())

                // Permitir TODAS las peticiones (para desarrollo)
                .authorizeHttpRequests(authz -> authz
                        .anyRequest().permitAll())

                // Deshabilitar autenticacion basica
                .httpBasic(httpBasic -> httpBasic.disable())

                // Deshabilitar formulario de login
                .formLogin(formLogin -> formLogin.disable());

        return http.build();
    }
}