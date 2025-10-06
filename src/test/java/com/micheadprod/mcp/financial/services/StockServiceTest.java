package com.micheadprod.mcp.financial.services;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import com.micheadprod.mcp.financial.config.ApiConfiguration;
import com.micheadprod.mcp.financial.models.StockQuote;
import com.micheadprod.mcp.financial.services.StockService;

import java.io.IOException;
import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitarios para StockService.
 * Usa MockWebServer para simular las respuestas de Alpha Vantage API.
 */
class StockServiceTest {

    private MockWebServer mockWebServer;
    private StockService stockService;
    private ApiConfiguration apiConfig;

    @BeforeEach
    void setUp() throws IOException {
        // Inicia un servidor HTTP mock
        mockWebServer = new MockWebServer();
        mockWebServer.start();

        // Configura ApiConfiguration con la URL del servidor mock
        apiConfig = new ApiConfiguration();
        ApiConfiguration.AlphaVantageConfig alphaConfig = new ApiConfiguration.AlphaVantageConfig();
        alphaConfig.setBaseUrl(mockWebServer.url("/").toString());
        alphaConfig.setApiKey("test-api-key");
        alphaConfig.setTimeoutSeconds(5);
        apiConfig.setAlphaVantage(alphaConfig);

        // Crea instancia del servicio con las dependencias
        stockService = new StockService(WebClient.builder(), apiConfig);
    }

    @AfterEach
    void tearDown() throws IOException {
        // Detiene el servidor mock después de cada test
        mockWebServer.shutdown();
    }

    @Test
    void getStockQuote_whenValidSymbol_returnsStockData() {
        // Simula una respuesta exitosa de Alpha Vantage
        String jsonResponse = """
                {
                    "Global Quote": {
                        "01. symbol": "AAPL",
                        "02. open": "175.50",
                        "03. high": "178.00",
                        "04. low": "174.20",
                        "05. price": "177.25",
                        "06. volume": "52341234",
                        "07. latest trading day": "2024-01-15",
                        "08. previous close": "176.10",
                        "09. change": "1.15",
                        "10. change percent": "0.65%"
                    }
                }
                """;

        mockWebServer.enqueue(new MockResponse()
                .setBody(jsonResponse)
                .setHeader("Content-Type", "application/json"));

        // Ejecuta el método a probar
        StockQuote result = stockService.getStockQuote("AAPL");

        // Verifica los resultados
        assertThat(result).isNotNull();
        assertThat(result.getSymbol()).isEqualTo("AAPL");
        assertThat(result.getPrice()).isEqualByComparingTo(new BigDecimal("177.25"));
        assertThat(result.getChange()).isEqualByComparingTo(new BigDecimal("1.15"));
        assertThat(result.getChangePercent()).isEqualByComparingTo(new BigDecimal("0.65"));
        assertThat(result.getOpenPrice()).isEqualByComparingTo(new BigDecimal("175.50"));
        assertThat(result.getHighPrice()).isEqualByComparingTo(new BigDecimal("178.00"));
        assertThat(result.getLowPrice()).isEqualByComparingTo(new BigDecimal("174.20"));
        assertThat(result.getVolume()).isEqualTo(52341234L);
        assertThat(result.getLastUpdated()).isEqualTo("2024-01-15");
    }

    @Test
    void getStockQuote_whenInvalidSymbol_returnsError() {
        // Simula una respuesta de error de Alpha Vantage
        String jsonResponse = """
                {
                    "Error Message": "Invalid API call. Please retry or visit the documentation."
                }
                """;

        mockWebServer.enqueue(new MockResponse()
                .setBody(jsonResponse)
                .setHeader("Content-Type", "application/json"));

        // Ejecuta el método a probar
        StockQuote result = stockService.getStockQuote("INVALID");

        // Verifica que retorne un error
        assertThat(result).isNotNull();
        assertThat(result.getSymbol()).isEqualTo("INVALID");
        assertThat(result.getName()).contains("Error");
    }

    @Test
    void getStockQuote_whenApiLimitExceeded_returnsError() {
        // Simula la respuesta cuando se excede el límite de la API
        String jsonResponse = """
                {
                    "Note": "Thank you for using Alpha Vantage! Our standard API rate limit is 25 requests per day."
                }
                """;

        mockWebServer.enqueue(new MockResponse()
                .setBody(jsonResponse)
                .setHeader("Content-Type", "application/json"));

        // Ejecuta el método a probar
        StockQuote result = stockService.getStockQuote("AAPL");

        // Verifica que retorne un error con el mensaje de límite
        assertThat(result).isNotNull();
        assertThat(result.getName()).contains("Error");
    }

    @Test
    void getStockQuote_whenEmptyResponse_returnsError() {
        // Simula una respuesta vacía
        String jsonResponse = """
                {
                    "Global Quote": {}
                }
                """;

        mockWebServer.enqueue(new MockResponse()
                .setBody(jsonResponse)
                .setHeader("Content-Type", "application/json"));

        // Ejecuta el método a probar
        StockQuote result = stockService.getStockQuote("AAPL");

        // Verifica que retorne un error
        assertThat(result).isNotNull();
        assertThat(result.getName()).contains("Error");
    }

    @Test
    void getStockQuote_whenNetworkError_returnsError() {
        // Simula un error de red devolviendo error 500
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(500)
                .setBody("Internal Server Error"));

        // Ejecuta el método a probar
        StockQuote result = stockService.getStockQuote("AAPL");

        // Verifica que maneje el error correctamente
        assertThat(result).isNotNull();
        assertThat(result.getName()).contains("Error");
    }

    @Test
    void getStockQuote_withDifferentChangePercentFormats_parsesCorrectly() {
        // Simula una respuesta con porcentaje sin símbolo %
        String jsonResponse = """
                {
                    "Global Quote": {
                        "01. symbol": "GOOGL",
                        "02. open": "140.00",
                        "03. high": "142.50",
                        "04. low": "139.80",
                        "05. price": "141.75",
                        "06. volume": "25678901",
                        "07. latest trading day": "2024-01-15",
                        "08. previous close": "140.00",
                        "09. change": "1.75",
                        "10. change percent": "1.25"
                    }
                }
                """;

        mockWebServer.enqueue(new MockResponse()
                .setBody(jsonResponse)
                .setHeader("Content-Type", "application/json"));

        // Ejecuta el método a probar
        StockQuote result = stockService.getStockQuote("GOOGL");

        // Verifica que parsee correctamente el porcentaje sin símbolo %
        assertThat(result).isNotNull();
        assertThat(result.getChangePercent()).isEqualByComparingTo(new BigDecimal("1.25"));
    }
}
