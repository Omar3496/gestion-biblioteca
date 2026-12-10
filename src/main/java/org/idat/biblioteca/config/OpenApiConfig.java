package org.idat.biblioteca.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI bibliotecaOpenAPI() {
        final String esquemaSeguridad = "Bearer Authentication";

        String descripcion = "API REST del Sistema de Gestión de Biblioteca. "
                + "Incluye administración de libros, usuarios y préstamos; "
                + "autenticación JWT y autorización por roles; consultas JPQL; "
                + "persistencia MySQL e historial en MongoDB; además de integraciones "
                + "externas síncronas y asíncronas con Open Library, Open-Meteo y Nager.Date."
                + "\n\n"
                + "Para probar operaciones protegidas, utiliza el botón Authorize de Swagger UI "
                + "e introduce el token JWT recibido en /api/auth/login. "
                + "Escribe el token sin anteponer la palabra Bearer; Swagger la agrega "
                + "mediante el esquema HTTP Bearer.";

        return new OpenAPI()
                .info(new Info()
                        .title("Sistema de Gestión de Biblioteca")
                        .version("1.0")
                        .description(descripcion))
                .addSecurityItem(new SecurityRequirement()
                        .addList(esquemaSeguridad))
                .components(new Components()
                        .addSecuritySchemes(esquemaSeguridad,
                                new SecurityScheme()
                                        .name(esquemaSeguridad)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")));
    }
}
