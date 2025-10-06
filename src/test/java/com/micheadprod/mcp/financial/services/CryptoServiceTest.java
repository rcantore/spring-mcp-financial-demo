package com.micheadprod.mcp.financial.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.micheadprod.mcp.financial.config.ApiConfiguration;
import com.micheadprod.mcp.financial.models.CryptoQuote;
import com.micheadprod.mcp.financial.services.CryptoService;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitarios para CryptoService.
 * Usa MockWebServer para simular las respuestas de CoinGecko API.
 */
class CryptoServiceTest {

    private MockWebServer mockWebServer;
    private CryptoService cryptoService;
    private ApiConfiguration apiConfig;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() throws IOException {
        // Inicia un servidor HTTP mock
        mockWebServer = new MockWebServer();
        mockWebServer.start();

        // Configura ApiConfiguration con la URL del servidor mock
        apiConfig = new ApiConfiguration();
        ApiConfiguration.CoinGeckoConfig coinGeckoConfig = new ApiConfiguration.CoinGeckoConfig();
        coinGeckoConfig.setBaseUrl(mockWebServer.url("/").toString());
        coinGeckoConfig.setTimeoutSeconds(5);
        apiConfig.setCoingecko(coinGeckoConfig);

        // Crea ObjectMapper para serialización JSON
        objectMapper = new ObjectMapper();

        // Crea instancia del servicio con las dependencias
        cryptoService = new CryptoService(WebClient.builder(), apiConfig, objectMapper);
    }

    @AfterEach
    void tearDown() throws IOException {
        // Detiene el servidor mock después de cada test
        mockWebServer.shutdown();
    }

    @Test
    void getCryptoQuote_whenValidCryptoId_returnsCryptoData() {
        // Simula una respuesta exitosa de CoinGecko
        String jsonResponse = """
                [
                    {
                        "id": "bitcoin",
                        "symbol": "btc",
                        "name": "Bitcoin",
                        "current_price": 42500.50,
                        "market_cap": 831245678900,
                        "market_cap_rank": 1,
                        "total_volume": 25678901234,
                        "high_24h": 43100.00,
                        "low_24h": 41800.00,
                        "price_change_percentage_24h": 2.35,
                        "market_cap_change_percentage_24h": 2.12,
                        "last_updated": "2024-01-15T10:30:00.000Z"
                    }
                ]
                """;

        mockWebServer.enqueue(new MockResponse()
                .setBody(jsonResponse)
                .setHeader("Content-Type", "application/json"));

        // Ejecuta el método a probar
        CryptoQuote result = cryptoService.getCryptoQuote("bitcoin");

        // Verifica los resultados
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("bitcoin");
        assertThat(result.getSymbol()).isEqualTo("BTC");
        assertThat(result.getName()).isEqualTo("Bitcoin");
        assertThat(result.getCurrentPrice()).isEqualByComparingTo(new BigDecimal("42500.50"));
        assertThat(result.getMarketCap()).isEqualByComparingTo(new BigDecimal("831245678900"));
        assertThat(result.getMarketCapRank()).isEqualTo(1);
        assertThat(result.getTotalVolume()).isEqualByComparingTo(new BigDecimal("25678901234"));
        assertThat(result.getHigh24h()).isEqualByComparingTo(new BigDecimal("43100.00"));
        assertThat(result.getLow24h()).isEqualByComparingTo(new BigDecimal("41800.00"));
        assertThat(result.getPriceChangePercentage24h()).isEqualByComparingTo(new BigDecimal("2.35"));
        assertThat(result.getLastUpdated()).isEqualTo("2024-01-15T10:30:00.000Z");
    }

    @Test
    void getCryptoQuote_whenInvalidCryptoId_returnsError() {
        // Simula una respuesta vacía (criptomoneda no encontrada)
        String jsonResponse = "[]";

        mockWebServer.enqueue(new MockResponse()
                .setBody(jsonResponse)
                .setHeader("Content-Type", "application/json"));

        // Ejecuta el método a probar
        CryptoQuote result = cryptoService.getCryptoQuote("invalid-crypto");

        // Verifica que retorne un error
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("invalid-crypto");
        assertThat(result.getName()).contains("Error");
    }

    @Test
    void getCryptoQuote_whenEthereumRequested_returnsCorrectData() {
        // Simula la respuesta para Ethereum
        String jsonResponse = """
                [
                    {
                        "id": "ethereum",
                        "symbol": "eth",
                        "name": "Ethereum",
                        "current_price": 2250.75,
                        "market_cap": 270345678900,
                        "market_cap_rank": 2,
                        "total_volume": 15678901234,
                        "high_24h": 2280.00,
                        "low_24h": 2230.00,
                        "price_change_percentage_24h": 1.85,
                        "market_cap_change_percentage_24h": 1.72,
                        "last_updated": "2024-01-15T10:30:00.000Z"
                    }
                ]
                """;

        mockWebServer.enqueue(new MockResponse()
                .setBody(jsonResponse)
                .setHeader("Content-Type", "application/json"));

        // Ejecuta el método a probar
        CryptoQuote result = cryptoService.getCryptoQuote("ethereum");

        // Verifica los resultados específicos de Ethereum
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("ethereum");
        assertThat(result.getSymbol()).isEqualTo("ETH");
        assertThat(result.getName()).isEqualTo("Ethereum");
        assertThat(result.getMarketCapRank()).isEqualTo(2);
    }

    @Test
    void getCryptoQuote_whenNetworkError_returnsError() {
        // Simula un error de red devolviendo error 503
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(503)
                .setBody("Service Temporarily Unavailable"));

        // Ejecuta el método a probar
        CryptoQuote result = cryptoService.getCryptoQuote("bitcoin");

        // Verifica que maneje el error correctamente
        assertThat(result).isNotNull();
        assertThat(result.getName()).contains("Error");
    }

    @Test
    void getCryptoQuote_whenMalformedJson_returnsError() {
        // Simula una respuesta con JSON malformado
        String jsonResponse = "{ invalid json }";

        mockWebServer.enqueue(new MockResponse()
                .setBody(jsonResponse)
                .setHeader("Content-Type", "application/json"));

        // Ejecuta el método a probar
        CryptoQuote result = cryptoService.getCryptoQuote("bitcoin");

        // Verifica que maneje el error de parseo correctamente
        assertThat(result).isNotNull();
        assertThat(result.getName()).contains("Error");
    }

    @Test
    void getCryptoQuote_withNullValues_handlesGracefully() {
        // Simula una respuesta con algunos valores nulos
        String jsonResponse = """
                [
                    {
                        "id": "test-coin",
                        "symbol": "test",
                        "name": "Test Coin",
                        "current_price": 100.00,
                        "market_cap": null,
                        "market_cap_rank": null,
                        "total_volume": 1000000,
                        "high_24h": null,
                        "low_24h": null,
                        "price_change_percentage_24h": 0,
                        "market_cap_change_percentage_24h": null,
                        "last_updated": "2024-01-15T10:30:00.000Z"
                    }
                ]
                """;

        mockWebServer.enqueue(new MockResponse()
                .setBody(jsonResponse)
                .setHeader("Content-Type", "application/json"));

        // Ejecuta el método a probar
        CryptoQuote result = cryptoService.getCryptoQuote("test-coin");

        // Verifica que maneje valores nulos correctamente
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("test-coin");
        assertThat(result.getCurrentPrice()).isEqualByComparingTo(new BigDecimal("100.00"));
        assertThat(result.getMarketCap()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.getMarketCapRank()).isEqualTo(0);
    }

    @Test
    void getCryptoQuote_symbolIsConvertedToUpperCase() {
        // Simula una respuesta con símbolo en minúsculas
        String jsonResponse = """
                [
                    {
                        "id": "cardano",
                        "symbol": "ada",
                        "name": "Cardano",
                        "current_price": 0.45,
                        "market_cap": 15000000000,
                        "market_cap_rank": 8,
                        "total_volume": 500000000,
                        "high_24h": 0.47,
                        "low_24h": 0.44,
                        "price_change_percentage_24h": 1.5,
                        "market_cap_change_percentage_24h": 1.3,
                        "last_updated": "2024-01-15T10:30:00.000Z"
                    }
                ]
                """;

        mockWebServer.enqueue(new MockResponse()
                .setBody(jsonResponse)
                .setHeader("Content-Type", "application/json"));

        // Ejecuta el método a probar
        CryptoQuote result = cryptoService.getCryptoQuote("cardano");

        // Verifica que el símbolo se convierta a mayúsculas
        assertThat(result).isNotNull();
        assertThat(result.getSymbol()).isEqualTo("ADA");
    }
}
