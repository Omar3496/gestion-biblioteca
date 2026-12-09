package org.idat.biblioteca.controller;

import jakarta.validation.Valid;
import org.idat.biblioteca.dto.LoginRequest;
import org.idat.biblioteca.dto.LoginResponse;
import org.idat.biblioteca.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    request.email(), request.password()));

            String rol = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("ROLE_SIN_ROL")
                .replace("ROLE_", "");

            String token = jwtService.generarToken(
                (org.springframework.security.core.userdetails.UserDetails)
                    authentication.getPrincipal());

            return new LoginResponse(token, "Bearer", request.email(), rol);
        } catch (org.springframework.security.core.AuthenticationException ex) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos");
        }
    }
}
