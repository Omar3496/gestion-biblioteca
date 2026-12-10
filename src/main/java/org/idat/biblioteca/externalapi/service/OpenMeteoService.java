package org.idat.biblioteca.externalapi.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import tools.jackson.databind.JsonNode;

import java.time.Duration;
import java.util.concurrent.TimeoutException;

/**
 * Integración con Open-Meteo.
 * Consulta el pronóstico meteorológico por coordenadas geográficas.
 */
@Service
public class OpenMeteoService {

    private final RestClient restClient;
    private final WebClient webClient;
    private final Duration timeout = Duration.ofSeconds(15);

    private static final String CURRENT_FIELDS =
            "temperature_2m,relative_humidity_2m,apparent_temperature,"
                    + "is_day,precipitation,weather_code,wind_speed_10m";

    private static final String DAILY_FIELDS =
            "weather_code,temperature_2m_max,temperature_2m_min";

    public OpenMeteoService(
            @Qualifier("openMeteoRestClient") RestClient restClient,
            @Qualifier("openMeteoWebClient") WebClient webClient) {
        this.restClient = restClient;
        this.webClient = webClient;
    }

    /**
     * Consumo síncrono: RestClient espera la respuesta de Open-Meteo.
     */
    public JsonNode consultarClimaSincrono(double latitude, double longitude) {
        validarCoordenadas(latitude, longitude);

        try {
            JsonNode respuesta = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/v1/forecast")
                            .queryParam("latitude", latitude)
                            .queryParam("longitude", longitude)
                            .queryParam("current", CURRENT_FIELDS)
                            .queryParam("daily", DAILY_FIELDS)
                            .queryParam("forecast_days", 3)
                            .queryParam("timezone", "auto")
                            .build())
                    .retrieve()
                    .body(JsonNode.class);

            if (respuesta == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Open-Meteo respondió sin contenido.");
            }

            return respuesta;

        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (RestClientException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "No fue posible consultar Open-Meteo.",
                    ex);
        }
    }

    /**
     * Consumo asíncrono: WebClient devuelve un Mono sin bloquear el hilo.
     */
    public Mono<JsonNode> consultarClimaAsincrono(
            double latitude, double longitude) {

        validarCoordenadas(latitude, longitude);

        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/v1/forecast")
                        .queryParam("latitude", latitude)
                        .queryParam("longitude", longitude)
                        .queryParam("current", CURRENT_FIELDS)
                        .queryParam("daily", DAILY_FIELDS)
                        .queryParam("forecast_days", 3)
                        .queryParam("timezone", "auto")
                        .build())
                .retrieve()
                .onStatus(status -> status.is4xxClientError(), response ->
                        Mono.error(new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Open-Meteo rechazó las coordenadas indicadas.")))
                .onStatus(status -> status.is5xxServerError(), response ->
                        Mono.error(new ResponseStatusException(
                                HttpStatus.BAD_GATEWAY,
                                "Open-Meteo no está disponible.")))
                .bodyToMono(JsonNode.class)
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Open-Meteo respondió sin contenido.")))
                .timeout(timeout)
                .onErrorMap(TimeoutException.class, error ->
                        new ResponseStatusException(
                                HttpStatus.GATEWAY_TIMEOUT,
                                "Se agotó el tiempo de espera de Open-Meteo.",
                                error));
    }

    private void validarCoordenadas(double latitude, double longitude) {
        if (!Double.isFinite(latitude) || latitude < -90 || latitude > 90) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "latitude debe estar entre -90 y 90.");
        }

        if (!Double.isFinite(longitude) || longitude < -180 || longitude > 180) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "longitude debe estar entre -180 y 180.");
        }
    }
}
