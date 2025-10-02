package com.educational.mcp.financial.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;

/**
 * Configuración de WebClient para realizar llamadas HTTP a APIs externas.
 * WebClient es el cliente HTTP reactivo de Spring, recomendado sobre RestTemplate.
 */
@Configuration
public class WebClientConfig {

    /**
     * Crea un WebClient.Builder configurado con timeouts razonables.
     * El patrón Builder permite crear instancias personalizadas de WebClient
     * para diferentes servicios.
     */
    @Bean
    public WebClient.Builder webClientBuilder() {
        // Configura el cliente HTTP subyacente con timeouts
        HttpClient httpClient = HttpClient.create()
                .responseTimeout(Duration.ofSeconds(15));

        // Retorna un Builder con la configuración base
        return WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(httpClient));
    }
}
