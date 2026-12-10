package org.idat.biblioteca.externalapi.controller;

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
public class OpenLibraryController {

    private final OpenLibraryService openLibraryService;

    @GetMapping("/sincrono")
    public ResponseEntity<JsonNode> buscarSincrono(@RequestParam String titulo) {
        return ResponseEntity.ok(openLibraryService.buscarLibrosSincrono(titulo));
    }

    @GetMapping("/asincrono")
    public Mono<ResponseEntity<JsonNode>> buscarAsincrono(
            @RequestParam String titulo) {
        return openLibraryService.buscarLibrosAsincrono(titulo)
                .map(ResponseEntity::ok);
    }
}
