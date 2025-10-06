package com.micheadprod.mcp.financial.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de las APIs externas.
 * Lee las propiedades del archivo application.yml bajo el prefijo 'financial.apis'.
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "financial.apis")
public class ApiConfiguration {

    // Configuración de Alpha Vantage
    private AlphaVantageConfig alphaVantage;

    // Configuración de CoinGecko
    private CoinGeckoConfig coingecko;

    @Data
    public static class AlphaVantageConfig {
        private String baseUrl;
        private String apiKey;
        private int timeoutSeconds;
    }

    @Data
    public static class CoinGeckoConfig {
        private String baseUrl;
        private int timeoutSeconds;
    }
}
