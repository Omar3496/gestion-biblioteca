package org.idat.biblioteca.externalapi.controller;
import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.idat.biblioteca.externalapi.service.NagerDateService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import tools.jackson.databind.JsonNode;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/external/nager-date")
@Tag(name = "API externa - Nager.Date", description = "Consulta de feriados nacionales por país y año")
public class NagerDateController {

    private final NagerDateService nagerDateService;

    @GetMapping("/sincrono")
    @Operation(
            summary = "Consultar feriados de forma síncrona",
            description = "Consulta los feriados de un país y año mediante RestClient. Espera la respuesta antes de devolverla.")
    public ResponseEntity<JsonNode> consultarSincrono(
            @Parameter(description = "Año para consultar los feriados.", example = "2026", required = true) @RequestParam int year,
            @Parameter(description = "Código ISO del país.", example = "PE", required = true) @RequestParam String countryCode) {
        return ResponseEntity.ok(
                nagerDateService.consultarFeriadosSincrono(year, countryCode));
    }

    @GetMapping("/asincrono")
    @Operation(
            summary = "Consultar feriados de forma asíncrona",
            description = "Consulta los feriados mediante WebClient y devuelve un Mono sin bloquear el hilo.")
    public Mono<ResponseEntity<JsonNode>> consultarAsincrono(
            @Parameter(description = "Año para consultar los feriados.", example = "2026", required = true) @RequestParam int year,
            @Parameter(description = "Código ISO del país.", example = "PE", required = true) @RequestParam String countryCode) {
        return nagerDateService.consultarFeriadosAsincrono(year, countryCode)
                .map(ResponseEntity::ok);
    }
}
