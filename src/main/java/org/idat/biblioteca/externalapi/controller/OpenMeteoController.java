package org.idat.biblioteca.externalapi.controller;
import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.idat.biblioteca.externalapi.service.OpenMeteoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import tools.jackson.databind.JsonNode;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/external/open-meteo")
@Tag(
        name = "API externa - Open-Meteo",
        description = "Consulta del clima actual y pronóstico mediante coordenadas geográficas."
)
public class OpenMeteoController {

    private final OpenMeteoService openMeteoService;

    @GetMapping("/sincrono")
    @Operation(
            summary = "Consultar clima de forma síncrona",
            description = "Consume Open-Meteo mediante RestClient. La petición espera la respuesta externa."
    )
    public ResponseEntity<JsonNode> consultarSincrono(
            @Parameter(description = "Latitud geográfica del lugar.", example = "-12.0464", required = true) @RequestParam double latitude,
            @Parameter(description = "Longitud geográfica del lugar.", example = "-77.0428", required = true) @RequestParam double longitude) {

        return ResponseEntity.ok(
                openMeteoService.consultarClimaSincrono(latitude, longitude));
    }

    @GetMapping("/asincrono")
    @Operation(
            summary = "Consultar clima de forma asíncrona",
            description = "Consume Open-Meteo mediante WebClient y devuelve un Mono sin bloquear el hilo."
    )
    public Mono<ResponseEntity<JsonNode>> consultarAsincrono(
            @Parameter(description = "Latitud geográfica del lugar.", example = "-12.0464", required = true) @RequestParam double latitude,
            @Parameter(description = "Longitud geográfica del lugar.", example = "-77.0428", required = true) @RequestParam double longitude) {

        return openMeteoService
                .consultarClimaAsincrono(latitude, longitude)
                .map(ResponseEntity::ok);
    }
}
