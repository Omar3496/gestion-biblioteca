package org.idat.biblioteca.externalapi.controller;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import tools.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.idat.biblioteca.externalapi.service.OpenLibraryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/external/openlibrary")
@Tag(name = "API externa - Open Library", description = "Búsqueda de libros en el catálogo público de Open Library.")
@SecurityRequirement(name = "Bearer Authentication")
public class OpenLibraryController {

    private final OpenLibraryService openLibraryService;

    @GetMapping("/sincrono")
    @Operation(summary = "Buscar libros de forma síncrona", description = "Consume Open Library mediante una llamada síncrona: el servidor espera la respuesta del servicio externo antes de responder al cliente.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Respuesta recibida desde Open Library"),
        @ApiResponse(responseCode = "400", description = "El título de búsqueda es obligatorio"),
        @ApiResponse(responseCode = "502", description = "El servicio externo devolvió una respuesta no válida")
    })
    public ResponseEntity<JsonNode> buscarSincrono(@Parameter(description = "Título o palabras clave para buscar libros.", example = "Clean Code", required = true) @RequestParam String titulo) {
        return ResponseEntity.ok(openLibraryService.buscarLibrosSincrono(titulo));
    }

    @GetMapping("/asincrono")
    @Operation(summary = "Buscar libros de forma asíncrona", description = "Consume Open Library mediante WebClient y composición reactiva con Mono, evitando bloquear el hilo mientras se espera la respuesta externa.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Respuesta recibida desde Open Library"),
        @ApiResponse(responseCode = "400", description = "El título de búsqueda es obligatorio"),
        @ApiResponse(responseCode = "502", description = "El servicio externo devolvió una respuesta no válida")
    })
    public Mono<ResponseEntity<JsonNode>> buscarAsincrono(
            @Parameter(description = "Título o palabras clave para buscar libros.", example = "Clean Code", required = true) @RequestParam String titulo) {
        return openLibraryService.buscarLibrosAsincrono(titulo)
                .map(ResponseEntity::ok);
    }
}
