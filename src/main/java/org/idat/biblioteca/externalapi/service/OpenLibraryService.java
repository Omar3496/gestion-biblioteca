package org.idat.biblioteca.externalapi.service;

import tools.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.concurrent.TimeoutException;

@Service
public class OpenLibraryService {

    private final WebClient webClient;
    private final Duration timeout;

    public OpenLibraryService(
            @Qualifier("openLibraryWebClient") WebClient webClient,
            @Value("${app.openlibrary.timeout-segundos:10}") long timeoutSegundos) {
        this.webClient = webClient;
        this.timeout = Duration.ofSeconds(timeoutSegundos);
    }

    /** Consumo asíncrono: devuelve un Mono y no bloquea el hilo que atiende la petición. */
    public Mono<JsonNode> buscarLibrosAsincrono(String titulo) {
        validarTitulo(titulo);

        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/search.json")
                        .queryParam("title", titulo.trim())
                        .queryParam("limit", 10)
                        .build())
                .retrieve()
                .onStatus(status -> status.is4xxClientError(), response ->
                        Mono.error(new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Open Library rechazó la consulta.")))
                .onStatus(status -> status.is5xxServerError(), response ->
                        Mono.error(new ResponseStatusException(
                                HttpStatus.BAD_GATEWAY,
                                "Open Library no está disponible.")))
                .bodyToMono(JsonNode.class)
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Open Library respondió sin contenido.")))
                .timeout(timeout)
                .onErrorMap(TimeoutException.class, error ->
                        new ResponseStatusException(
                                HttpStatus.GATEWAY_TIMEOUT,
                                "Se agotó el tiempo de espera al consultar Open Library.", error));
    }

    /** Consumo síncrono: espera el resultado del mismo flujo reactivo. */
    public JsonNode buscarLibrosSincrono(String titulo) {
        try {
            return buscarLibrosAsincrono(titulo).block(timeout.plusSeconds(1));
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "No fue posible completar la consulta a Open Library.", ex);
        }
    }

    private void validarTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El parámetro titulo es obligatorio.");
        }
    }
}
