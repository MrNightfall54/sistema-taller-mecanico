package com.finalproject.workshop.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import com.finalproject.workshop.dto.*;
import com.finalproject.workshop.repository.UsuarioRepository;
import com.finalproject.workshop.entity.Usuario;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;
    private final UsuarioRepository repository;
    private final long minutos;

    public AuthService(AuthenticationManager authenticationManager, JwtEncoder jwtEncoder,
                       UsuarioRepository repository, @Value("${app.jwt.minutos}") long minutos) {
        this.authenticationManager = authenticationManager;
        this.jwtEncoder = jwtEncoder;
        this.repository = repository;
        if (minutos <= 0) throw new IllegalArgumentException("app.jwt.minutos debe ser positivo");
        this.minutos = minutos;
    }

    public LoginResponse login(LoginRequest request) {
        // comprueba credenciales
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.correo(), request.password()));

        // arma el token con el usuario, su rol y la hora de vencimiento
        Usuario usuario = repository.findByCorreo(request.correo())
                .orElseThrow(() -> new BadCredentialsException("Credenciales incorrectas"));
        if (!usuario.isActivo()) throw new DisabledException("Usuario inactivo");
        String rol = usuario.getRol().getNombre();
        Instant ahora = Instant.now();
        JwtClaimsSet datos = JwtClaimsSet.builder()
                .issuer("workshop")
                .subject(usuario.getCorreo())
                .issuedAt(ahora)
                .expiresAt(ahora.plus(minutos, ChronoUnit.MINUTES))
                .claim("roles", List.of(rol))
                .build();

        // 3. firma
        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), datos)).getTokenValue();
        return new LoginResponse(token, usuario.getNombre(), rol);
    }

    public UsuarioActual actual(String correo) {
        Usuario u = repository.findByCorreo(correo).filter(Usuario::isActivo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no disponible"));
        return new UsuarioActual(u.getId(), u.getNombre(), u.getCorreo(), u.getRol().getNombre());
    }

}