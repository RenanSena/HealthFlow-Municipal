package com.healthflow.request.infrastructure.security;

import java.util.Arrays;
import java.util.Collection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

  @Bean
  CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(Arrays.asList("http://localhost:5173"));
    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
    configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type"));
    configuration.setAllowCredentials(true);
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }

  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
      .cors(cors -> cors.configurationSource(corsConfigurationSource()))
      .csrf(csrf -> csrf.disable())
      .authorizeHttpRequests(auth -> auth
        .requestMatchers("/actuator/health").permitAll()
        .requestMatchers("/api/public/**").permitAll()
        .requestMatchers("POST", "/api/requests").hasAnyRole("CASE_AGENT", "CASE_MANAGER")
        .requestMatchers("PATCH", "/api/requests/*/complete").hasAnyRole("CASE_AGENT", "CASE_MANAGER")
        .requestMatchers("GET", "/api/requests/out-of-sla").hasAnyRole("CASE_AGENT", "CASE_MANAGER", "AUDITOR")
        .requestMatchers("GET", "/api/requests/critical").hasAnyRole("CASE_AGENT", "CASE_MANAGER", "AUDITOR")
        .requestMatchers("GET", "/api/requests").hasAnyRole("CASE_AGENT", "CASE_MANAGER", "AUDITOR")
        .requestMatchers("/api/requests/**").hasAnyRole("CASE_AGENT", "CASE_MANAGER", "AUDITOR")
        .requestMatchers("/api/dashboard/**").hasAnyRole("CASE_AGENT", "CASE_MANAGER", "AUDITOR")
        .requestMatchers("/api/export/**").hasAnyRole("CASE_MANAGER", "AUDITOR")
        .anyRequest().authenticated()
      )
      .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));

    return http.build();
  }

  @Bean
  JwtAuthenticationConverter jwtAuthenticationConverter() {
    JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
    converter.setJwtGrantedAuthoritiesConverter(jwt -> {
      JwtGrantedAuthoritiesConverter defaultConverter = new JwtGrantedAuthoritiesConverter();
      Collection<GrantedAuthority> authorities = defaultConverter.convert(jwt);
      
      Object realmAccessObj = jwt.getClaims().get("realm_access");
      if (realmAccessObj instanceof java.util.Map<?, ?> realmAccess) {
        Object rolesObj = realmAccess.get("roles");
        if (rolesObj instanceof java.util.Collection<?> roles) {
          for (Object role : roles) {
            if (role instanceof String roleName && !roleName.isBlank()) {
              authorities.add(new SimpleGrantedAuthority("ROLE_" + roleName));
            }
          }
        }
      }
      
      return authorities;
    });
    return converter;
  }
}
