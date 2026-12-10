package org.idat.biblioteca.controller;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;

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
@Tag(name = "Autenticación", description = "Inicio de sesión y generación de tokens JWT.")
@SecurityRequirements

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
    @Operation(
        summary = "Iniciar sesión",
        description = "Valida las credenciales del usuario y devuelve un token JWT tipo Bearer junto con el correo y el rol asignado. Este endpoint es público y no requiere un token previo."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Autenticación correcta; se devuelve el token JWT",
            content = @Content(schema = @Schema(implementation = LoginResponse.class))),
        @ApiResponse(responseCode = "400", description = "Formato de solicitud inválido"),
        @ApiResponse(responseCode = "401", description = "Correo o contraseña incorrectos")
    })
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
