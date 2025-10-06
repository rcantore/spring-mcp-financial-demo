package com.micheadprod.mcp.financial.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.micheadprod.mcp.financial.config.ApiConfiguration;
import com.micheadprod.mcp.financial.models.CryptoQuote;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Servicio para consultar datos de criptomonedas usando CoinGecko API.
 * CoinGecko ofrece una API gratuita sin necesidad de API key.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CryptoService {

    private final WebClient.Builder webClientBuilder;
    private final ApiConfiguration apiConfig;
    private final ObjectMapper objectMapper;

    /**
     * Obtiene la cotización actual de una criptomoneda.
     *
     * @param cryptoId Identificador de la criptomoneda (ej: bitcoin, ethereum, cardano)
     * @return Cotización actual de la criptomoneda
     */
    public CryptoQuote getCryptoQuote(String cryptoId) {
        log.debug("Consultando cotización de criptomoneda: {}", cryptoId);

        try {
            // Crea WebClient con la URL base de CoinGecko
            WebClient webClient = webClientBuilder
                    .baseUrl(apiConfig.getCoingecko().getBaseUrl())
                    .build();

            // Realiza la llamada al endpoint /coins/markets
            // Este endpoint retorna datos de mercado detallados
            String response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/coins/markets")
                            .queryParam("vs_currency", "usd")
                            .queryParam("ids", cryptoId)
                            .queryParam("order", "market_cap_desc")
                            .queryParam("per_page", "1")
                            .queryParam("page", "1")
                            .queryParam("sparkline", "false")
                            .build())
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(apiConfig.getCoingecko().getTimeoutSeconds()))
                    .block();

            // Parsea la respuesta JSON
            return parseCryptoQuote(cryptoId, response);

        } catch (Exception e) {
            log.error("Error al consultar criptomoneda {}: {}", cryptoId, e.getMessage());
            return CryptoQuote.error(cryptoId, e.getMessage());
        }
    }

    /**
     * Parsea la respuesta JSON de CoinGecko a un objeto CryptoQuote.
     * CoinGecko retorna un array con los datos de mercado.
     */
    private CryptoQuote parseCryptoQuote(String cryptoId, String response) {
        try {
            // Deserializa el JSON a una lista de mapas
            List<Map<String, Object>> marketData = objectMapper.readValue(
                    response,
                    new TypeReference<List<Map<String, Object>>>() {}
            );

            // Verifica si se encontraron datos
            if (marketData == null || marketData.isEmpty()) {
                return CryptoQuote.error(cryptoId, "No se encontraron datos para esta criptomoneda");
            }

            // Extrae el primer elemento (único resultado esperado)
            Map<String, Object> data = marketData.get(0);

            // Construye el objeto CryptoQuote
            return CryptoQuote.builder()
                    .id(getString(data, "id"))
                    .symbol(getString(data, "symbol").toUpperCase())
                    .name(getString(data, "name"))
                    .currentPrice(getNumber(data, "current_price"))
                    .marketCap(getNumber(data, "market_cap"))
                    .marketCapRank(getInteger(data, "market_cap_rank"))
                    .totalVolume(getNumber(data, "total_volume"))
                    .high24h(getNumber(data, "high_24h"))
                    .low24h(getNumber(data, "low_24h"))
                    .priceChangePercentage24h(getNumber(data, "price_change_percentage_24h"))
                    .marketCapChangePercentage24h(getNumber(data, "market_cap_change_percentage_24h"))
                    .lastUpdated(getString(data, "last_updated"))
                    .build();

        } catch (Exception e) {
            log.error("Error al parsear respuesta de CoinGecko: {}", e.getMessage());
            return CryptoQuote.error(cryptoId, "Error al procesar respuesta: " + e.getMessage());
        }
    }

    // Métodos auxiliares para extraer datos del Map de forma segura

    private String getString(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : "";
    }

    private java.math.BigDecimal getNumber(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return java.math.BigDecimal.ZERO;
        }
        return new java.math.BigDecimal(value.toString());
    }

    private Integer getInteger(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return 0;
        }
        return Integer.parseInt(value.toString().split("\\.")[0]);
    }
}
