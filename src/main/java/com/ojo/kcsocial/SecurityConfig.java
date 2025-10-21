package com.ojo.kcsocial;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity()
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/public/**").permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt -> {
                            // This empty lambda signals Spring to use the configured JwtDecoder bean
                        })
                );
        return http.build();
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        // Use Keycloak realm issuer-uri to configure JWT validation automatically
        return NimbusJwtDecoder.withJwkSetUri(
        "http://localhost:8088/realms/naijajug/protocol/openid-connect/certs"
        ).build();
    }
}