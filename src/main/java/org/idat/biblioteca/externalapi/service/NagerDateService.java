package org.idat.biblioteca.externalapi.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import tools.jackson.databind.JsonNode;

import java.time.Duration;
import java.util.Locale;
import java.util.concurrent.TimeoutException;

/**
 * Integración con Nager.Date API v4 para consultar feriados nacionales.
 * Endpoint: GET /api/v4/Holidays/{countryCode}/{year}.
 */
@Service
public class NagerDateService {

    private final RestClient restClient;
    private final WebClient webClient;
    private final Duration timeout = Duration.ofSeconds(12);

    public NagerDateService(
            @Qualifier("nagerDateRestClient") RestClient restClient,
            @Qualifier("nagerDateWebClient") WebClient webClient) {
        this.restClient = restClient;
        this.webClient = webClient;
    }

    /**
     * Consumo síncrono: RestClient espera la respuesta de Nager.Date.
     */
    public JsonNode consultarFeriadosSincrono(int year, String countryCode) {
        validarParametros(year, countryCode);
        String codigo = countryCode.trim().toUpperCase(Locale.ROOT);

        try {
            JsonNode respuesta = restClient.get()
                    .uri("/api/v4/Holidays/{countryCode}/{year}", codigo, year)
                    .retrieve()
                    .body(JsonNode.class);

            if (respuesta == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Nager.Date respondió sin contenido.");
            }
            return respuesta;

        } catch (HttpClientErrorException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Nager.Date rechazó el país o el año indicado.", ex);
        } catch (RestClientException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "No fue posible consultar Nager.Date.", ex);
        }
    }

    /**
     * Consumo asíncrono: WebClient devuelve un Mono sin bloquear el hilo
     * que atiende la petición HTTP.
     */
    public Mono<JsonNode> consultarFeriadosAsincrono(int year, String countryCode) {
        validarParametros(year, countryCode);
        String codigo = countryCode.trim().toUpperCase(Locale.ROOT);

        return webClient.get()
                .uri("/api/v4/Holidays/{countryCode}/{year}", codigo, year)
                .retrieve()
                .onStatus(status -> status.is4xxClientError(), response ->
                        Mono.error(new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Nager.Date rechazó el país o el año indicado.")))
                .onStatus(status -> status.is5xxServerError(), response ->
                        Mono.error(new ResponseStatusException(
                                HttpStatus.BAD_GATEWAY,
                                "Nager.Date no está disponible.")))
                .bodyToMono(JsonNode.class)
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Nager.Date respondió sin contenido.")))
                .timeout(timeout)
                .onErrorMap(TimeoutException.class, error ->
                        new ResponseStatusException(
                                HttpStatus.GATEWAY_TIMEOUT,
                                "Se agotó el tiempo de espera de Nager.Date.", error));
    }

    private void validarParametros(int year, String countryCode) {
        if (year < 1900 || year > 2100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El año debe estar entre 1900 y 2100.");
        }

        if (countryCode == null || !countryCode.trim().matches("(?i)[a-z]{2}")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "countryCode debe ser un código de país de dos letras, por ejemplo PE.");
        }
    }
}
