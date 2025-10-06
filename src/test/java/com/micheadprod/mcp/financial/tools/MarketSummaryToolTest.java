package com.micheadprod.mcp.financial.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.micheadprod.mcp.financial.models.CryptoQuote;
import com.micheadprod.mcp.financial.models.StockQuote;
import com.micheadprod.mcp.financial.services.CryptoService;
import com.micheadprod.mcp.financial.services.StockService;
import com.micheadprod.mcp.financial.tools.MarketSummaryTool;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Tests de integración para MarketSummaryTool.
 * Verifica la agregación de datos de múltiples fuentes en un único JSON.
 */
@ExtendWith(MockitoExtension.class)
class MarketSummaryToolTest {

    @Mock
    private StockService stockService;

    @Mock
    private CryptoService cryptoService;

    private MarketSummaryTool marketSummaryTool;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        marketSummaryTool = new MarketSummaryTool(stockService, cryptoService, objectMapper);
    }

    @Test
    void getMarketSummary_whenAllServicesSucceed_returnsCompleteJson() throws Exception {
        // Prepara datos de prueba para acciones
        StockQuote appleQuote = createStockQuote("AAPL", 177.25);
        StockQuote googleQuote = createStockQuote("GOOGL", 141.75);
        StockQuote msftQuote = createStockQuote("MSFT", 380.50);

        when(stockService.getStockQuote("AAPL")).thenReturn(appleQuote);
        when(stockService.getStockQuote("GOOGL")).thenReturn(googleQuote);
        when(stockService.getStockQuote("MSFT")).thenReturn(msftQuote);

        // Prepara datos de prueba para criptomonedas
        CryptoQuote bitcoinQuote = createCryptoQuote("bitcoin", "BTC", 42500.50);
        CryptoQuote ethereumQuote = createCryptoQuote("ethereum", "ETH", 2250.75);

        when(cryptoService.getCryptoQuote("bitcoin")).thenReturn(bitcoinQuote);
        when(cryptoService.getCryptoQuote("ethereum")).thenReturn(ethereumQuote);

        // Ejecuta el tool
        String jsonResult = marketSummaryTool.getMarketSummary();

        // Verifica que el JSON es válido
        assertThat(jsonResult).isNotNull();
        JsonNode jsonNode = objectMapper.readTree(jsonResult);

        // Verifica la estructura principal
        assertThat(jsonNode.has("stocks")).isTrue();
        assertThat(jsonNode.has("cryptocurrencies")).isTrue();
        assertThat(jsonNode.has("timestamp")).isTrue();
        assertThat(jsonNode.has("description")).isTrue();

        // Verifica que contiene las 3 acciones
        JsonNode stocks = jsonNode.get("stocks");
        assertThat(stocks.has("AAPL")).isTrue();
        assertThat(stocks.has("GOOGL")).isTrue();
        assertThat(stocks.has("MSFT")).isTrue();

        // Verifica que contiene las 2 criptomonedas
        JsonNode cryptos = jsonNode.get("cryptocurrencies");
        assertThat(cryptos.has("bitcoin")).isTrue();
        assertThat(cryptos.has("ethereum")).isTrue();

        // Verifica algunos valores
        assertThat(stocks.get("AAPL").get("price").asDouble()).isEqualTo(177.25);
        assertThat(cryptos.get("bitcoin").get("current_price").asDouble()).isEqualTo(42500.50);
    }

    @Test
    void getMarketSummary_hasCorrectJsonStructure() throws Exception {
        // Mock básico de servicios
        mockAllServices();

        // Ejecuta el tool
        String jsonResult = marketSummaryTool.getMarketSummary();
        JsonNode jsonNode = objectMapper.readTree(jsonResult);

        // Verifica que stocks es un objeto con estructura de mapa
        JsonNode stocks = jsonNode.get("stocks");
        assertThat(stocks.isObject()).isTrue();

        // Verifica que cryptocurrencies es un objeto con estructura de mapa
        JsonNode cryptos = jsonNode.get("cryptocurrencies");
        assertThat(cryptos.isObject()).isTrue();

        // Verifica que timestamp existe y no está vacío
        assertThat(jsonNode.get("timestamp").asText()).isNotEmpty();

        // Verifica que description existe
        assertThat(jsonNode.get("description").asText()).contains("Resumen del mercado");
    }

    @Test
    void getMarketSummary_whenOneStockFails_stillReturnsOtherStocks() throws Exception {
        // Mock donde AAPL y MSFT funcionan pero GOOGL falla
        when(stockService.getStockQuote("AAPL")).thenReturn(createStockQuote("AAPL", 177.25));
        when(stockService.getStockQuote("GOOGL")).thenReturn(StockQuote.error("GOOGL", "Error de API"));
        when(stockService.getStockQuote("MSFT")).thenReturn(createStockQuote("MSFT", 380.50));

        when(cryptoService.getCryptoQuote("bitcoin")).thenReturn(createCryptoQuote("bitcoin", "BTC", 42500.50));
        when(cryptoService.getCryptoQuote("ethereum")).thenReturn(createCryptoQuote("ethereum", "ETH", 2250.75));

        // Ejecuta el tool
        String jsonResult = marketSummaryTool.getMarketSummary();
        JsonNode jsonNode = objectMapper.readTree(jsonResult);

        // Verifica que aún retorna todas las acciones (incluida la que falló)
        JsonNode stocks = jsonNode.get("stocks");
        assertThat(stocks.has("AAPL")).isTrue();
        assertThat(stocks.has("GOOGL")).isTrue(); // Debe incluir el error
        assertThat(stocks.has("MSFT")).isTrue();

        // Verifica que GOOGL tiene un error
        assertThat(stocks.get("GOOGL").get("name").asText()).contains("Error");
    }

    @Test
    void getMarketSummary_whenOneCryptoFails_stillReturnsOtherCryptos() throws Exception {
        // Mock servicios
        when(stockService.getStockQuote("AAPL")).thenReturn(createStockQuote("AAPL", 177.25));
        when(stockService.getStockQuote("GOOGL")).thenReturn(createStockQuote("GOOGL", 141.75));
        when(stockService.getStockQuote("MSFT")).thenReturn(createStockQuote("MSFT", 380.50));

        // Bitcoin falla, Ethereum funciona
        when(cryptoService.getCryptoQuote("bitcoin")).thenReturn(CryptoQuote.error("bitcoin", "Network error"));
        when(cryptoService.getCryptoQuote("ethereum")).thenReturn(createCryptoQuote("ethereum", "ETH", 2250.75));

        // Ejecuta el tool
        String jsonResult = marketSummaryTool.getMarketSummary();
        JsonNode jsonNode = objectMapper.readTree(jsonResult);

        // Verifica que retorna ambas criptos
        JsonNode cryptos = jsonNode.get("cryptocurrencies");
        assertThat(cryptos.has("bitcoin")).isTrue();
        assertThat(cryptos.has("ethereum")).isTrue();

        // Verifica que bitcoin tiene error
        assertThat(cryptos.get("bitcoin").get("name").asText()).contains("Error");
        // Ethereum debe estar bien
        assertThat(cryptos.get("ethereum").get("current_price").asDouble()).isEqualTo(2250.75);
    }

    @Test
    void getMarketSummary_jsonIsPrettyPrinted() {
        // Mock básico de servicios
        mockAllServices();

        // Ejecuta el tool
        String jsonResult = marketSummaryTool.getMarketSummary();

        // Verifica que el JSON tiene formato pretty
        assertThat(jsonResult).contains("\n");
        assertThat(jsonResult).contains("  "); // Indentación
    }

    @Test
    void getMarketSummary_timestampIsPresent() throws Exception {
        // Mock básico de servicios
        mockAllServices();

        // Ejecuta el tool
        String jsonResult = marketSummaryTool.getMarketSummary();
        JsonNode jsonNode = objectMapper.readTree(jsonResult);

        // Verifica que timestamp existe y tiene formato válido
        String timestamp = jsonNode.get("timestamp").asText();
        assertThat(timestamp).isNotEmpty();
        // Debe contener fecha y hora (formato ISO o similar)
        assertThat(timestamp).matches(".*\\d{4}-\\d{2}-\\d{2}.*");
    }

    // Métodos auxiliares para crear objetos de prueba

    private StockQuote createStockQuote(String symbol, double price) {
        return StockQuote.builder()
                .symbol(symbol)
                .name(symbol)
                .price(new BigDecimal(String.valueOf(price)))
                .change(new BigDecimal("1.15"))
                .changePercent(new BigDecimal("0.65"))
                .openPrice(new BigDecimal(String.valueOf(price - 2)))
                .highPrice(new BigDecimal(String.valueOf(price + 1)))
                .lowPrice(new BigDecimal(String.valueOf(price - 3)))
                .volume(50000000L)
                .lastUpdated("2024-01-15")
                .build();
    }

    private CryptoQuote createCryptoQuote(String id, String symbol, double price) {
        return CryptoQuote.builder()
                .id(id)
                .symbol(symbol)
                .name(id.substring(0, 1).toUpperCase() + id.substring(1))
                .currentPrice(new BigDecimal(String.valueOf(price)))
                .marketCap(new BigDecimal("1000000000"))
                .marketCapRank(1)
                .totalVolume(new BigDecimal("50000000"))
                .high24h(new BigDecimal(String.valueOf(price + 100)))
                .low24h(new BigDecimal(String.valueOf(price - 100)))
                .priceChangePercentage24h(new BigDecimal("2.5"))
                .marketCapChangePercentage24h(new BigDecimal("2.3"))
                .lastUpdated("2024-01-15T10:30:00.000Z")
                .build();
    }

    private void mockAllServices() {
        when(stockService.getStockQuote("AAPL")).thenReturn(createStockQuote("AAPL", 177.25));
        when(stockService.getStockQuote("GOOGL")).thenReturn(createStockQuote("GOOGL", 141.75));
        when(stockService.getStockQuote("MSFT")).thenReturn(createStockQuote("MSFT", 380.50));
        when(cryptoService.getCryptoQuote("bitcoin")).thenReturn(createCryptoQuote("bitcoin", "BTC", 42500.50));
        when(cryptoService.getCryptoQuote("ethereum")).thenReturn(createCryptoQuote("ethereum", "ETH", 2250.75));
    }
}
