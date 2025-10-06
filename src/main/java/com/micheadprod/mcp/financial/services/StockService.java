package com.micheadprod.mcp.financial.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.micheadprod.mcp.financial.config.ApiConfiguration;
import com.micheadprod.mcp.financial.models.StockQuote;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Duration;

/**
 * Servicio para consultar datos de acciones usando Alpha Vantage API.
 * Demuestra el patrón de servicio en Spring Boot con inyección de dependencias.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StockService {

    private final WebClient.Builder webClientBuilder;
    private final ApiConfiguration apiConfig;

    /**
     * Obtiene la cotización actual de una acción.
     * Usa la función GLOBAL_QUOTE de Alpha Vantage.
     *
     * @param symbol Símbolo de la acción (ej: AAPL, GOOGL, MSFT)
     * @return Cotización actual de la acción
     */
    public StockQuote getStockQuote(String symbol) {
        log.debug("Consultando cotización para símbolo: {}", symbol);

        try {
            // Crea una instancia de WebClient con la URL base de Alpha Vantage
            WebClient webClient = webClientBuilder
                    .baseUrl(apiConfig.getAlphaVantage().getBaseUrl())
                    .build();

            // Realiza la llamada HTTP GET de forma reactiva
            JsonNode response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .queryParam("function", "GLOBAL_QUOTE")
                            .queryParam("symbol", symbol)
                            .queryParam("apikey", apiConfig.getAlphaVantage().getApiKey())
                            .build())
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .timeout(Duration.ofSeconds(apiConfig.getAlphaVantage().getTimeoutSeconds()))
                    .block(); // Bloquea para obtener el resultado (en producción considerar reactive)

            // Procesa la respuesta JSON
            return parseStockQuote(symbol, response);

        } catch (Exception e) {
            log.error("Error al consultar cotización para {}: {}", symbol, e.getMessage());
            return StockQuote.error(symbol, e.getMessage());
        }
    }

    /**
     * Parsea la respuesta JSON de Alpha Vantage a un objeto StockQuote.
     * Alpha Vantage retorna los datos bajo el nodo "Global Quote".
     */
    private StockQuote parseStockQuote(String symbol, JsonNode response) {
        // Verifica si hay mensaje de error
        if (response.has("Error Message")) {
            String error = response.get("Error Message").asText();
            return StockQuote.error(symbol, error);
        }

        // Verifica si hay nota informativa (ej: límite de API excedido)
        if (response.has("Note")) {
            String note = response.get("Note").asText();
            return StockQuote.error(symbol, note);
        }

        // Extrae el nodo "Global Quote"
        JsonNode quote = response.get("Global Quote");
        if (quote == null || quote.isEmpty()) {
            return StockQuote.error(symbol, "No se encontraron datos para el símbolo");
        }

        // Construye el objeto StockQuote con los datos extraídos
        return StockQuote.builder()
                .symbol(quote.path("01. symbol").asText())
                .price(new BigDecimal(quote.path("05. price").asText()))
                .change(new BigDecimal(quote.path("09. change").asText()))
                .changePercent(parseChangePercent(quote.path("10. change percent").asText()))
                .openPrice(new BigDecimal(quote.path("02. open").asText()))
                .highPrice(new BigDecimal(quote.path("03. high").asText()))
                .lowPrice(new BigDecimal(quote.path("04. low").asText()))
                .volume(quote.path("06. volume").asLong())
                .lastUpdated(quote.path("07. latest trading day").asText())
                .name(symbol) // Alpha Vantage no retorna el nombre en GLOBAL_QUOTE
                .build();
    }

    /**
     * Parsea el cambio porcentual removiendo el símbolo '%'.
     */
    private BigDecimal parseChangePercent(String changePercent) {
        if (changePercent == null || changePercent.isEmpty()) {
            return BigDecimal.ZERO;
        }
        // Remueve el símbolo '%' si existe
        String cleaned = changePercent.replace("%", "");
        return new BigDecimal(cleaned);
    }
}
