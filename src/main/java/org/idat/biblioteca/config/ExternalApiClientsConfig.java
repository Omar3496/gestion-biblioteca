package org.idat.biblioteca.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Clientes HTTP para las APIs externas adicionales.
 * RestClient se utiliza para el consumo síncrono.
 * WebClient se utiliza para el consumo asíncrono.
 */
@Configuration
public class ExternalApiClientsConfig {

    @Bean("openMeteoRestClient")
    public RestClient openMeteoRestClient() {
        return RestClient.builder()
                .baseUrl("https://api.open-meteo.com")
                .defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Bean("openMeteoWebClient")
    public WebClient openMeteoWebClient() {
        return WebClient.builder()
                .baseUrl("https://api.open-meteo.com")
                .defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    // Se conservan los clientes de Nager.Date que ya utiliza el proyecto.
    @Bean("nagerDateRestClient")
    public RestClient nagerDateRestClient() {
        return RestClient.builder()
                .baseUrl("https://nagerholidays.com")
                .defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Bean("nagerDateWebClient")
    public WebClient nagerDateWebClient() {
        return WebClient.builder()
                .baseUrl("https://nagerholidays.com")
                .defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
}
