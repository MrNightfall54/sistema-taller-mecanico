package com.finalproject.workshop.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    private static final String ADMIN = "ADMINISTRADOR";
    private static final String RECEPCION = "RECEPCIONISTA";
    private static final String MECANICO = "MECANICO";

    // proteger rutas
    @Bean
    SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        AuthenticationEntryPoint noAutenticado = noAutenticado();
        AccessDeniedHandler sinPermiso = sinPermiso();
        http.csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e.authenticationEntryPoint(noAutenticado).accessDeniedHandler(sinPermiso))
                .authorizeHttpRequests(reglas -> reglas
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/me").hasAnyRole(ADMIN, RECEPCION, MECANICO)
                        .requestMatchers("/api/clientes", "/api/clientes/**",
                                "/api/vehiculos", "/api/vehiculos/**").hasAnyRole(ADMIN, RECEPCION)
                        .requestMatchers(HttpMethod.GET, "/api/servicios", "/api/servicios/**",
                                "/api/repuestos", "/api/repuestos/**").hasAnyRole(ADMIN, RECEPCION, MECANICO)
                        .requestMatchers("/api/servicios", "/api/servicios/**",
                                "/api/repuestos", "/api/repuestos/**").hasRole(ADMIN)
                        .anyRequest().denyAll())
                .oauth2ResourceServer(o -> o.authenticationEntryPoint(noAutenticado)
                        .accessDeniedHandler(sinPermiso)
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(leerRoles())));
        return http.build();
    }

    private JwtAuthenticationConverter leerRoles() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("roles");
        roles.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter convertidor = new JwtAuthenticationConverter();
        convertidor.setJwtGrantedAuthoritiesConverter(roles);
        return convertidor;
    }

    private AuthenticationEntryPoint noAutenticado() {
        BearerTokenAuthenticationEntryPoint delegado = new BearerTokenAuthenticationEntryPoint();
        return (request, response, error) -> {
            delegado.commence(request, response, error);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"mensaje\":\"Token ausente, invalido o expirado\"}");
        };
    }

    private AccessDeniedHandler sinPermiso() {
        BearerTokenAccessDeniedHandler delegado = new BearerTokenAccessDeniedHandler();
        return (request, response, error) -> {
            delegado.handle(request, response, error);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"mensaje\":\"No tienes permisos para esta operacion\"}");
        };
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuracion) throws Exception {
        return configuracion.getAuthenticationManager();
    }

    // pendiente para la semana 5
    /*@Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.origen:http://localhost:4200}") String origen) {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(List.of(origen));
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/**", cors);
        return fuente;
    }*/
}