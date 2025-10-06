package com.micheadprod.mcp.financial.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.micheadprod.mcp.financial.models.StockQuote;
import com.micheadprod.mcp.financial.services.StockService;
import com.micheadprod.mcp.financial.tools.StockPriceTool;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Tests de integración para StockPriceTool.
 * Verifica la integración completa: Tool → Service → ObjectMapper → JSON.
 */
@ExtendWith(MockitoExtension.class)
class StockPriceToolTest {

    @Mock
    private StockService stockService;

    private StockPriceTool stockPriceTool;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        stockPriceTool = new StockPriceTool(stockService, objectMapper);
    }

    @Test
    void getStockPrice_whenValidSymbol_returnsValidJsonWithAllFields() throws Exception {
        // Prepara datos de prueba
        StockQuote mockQuote = StockQuote.builder()
                .symbol("AAPL")
                .name("AAPL")
                .price(new BigDecimal("177.25"))
                .change(new BigDecimal("1.15"))
                .changePercent(new BigDecimal("0.65"))
                .openPrice(new BigDecimal("175.50"))
                .highPrice(new BigDecimal("178.00"))
                .lowPrice(new BigDecimal("174.20"))
                .volume(52341234L)
                .lastUpdated("2024-01-15")
                .build();

        when(stockService.getStockQuote("AAPL")).thenReturn(mockQuote);

        // Ejecuta el tool completo
        String jsonResult = stockPriceTool.getStockPrice("AAPL");

        // Verifica que el JSON es válido
        assertThat(jsonResult).isNotNull();
        JsonNode jsonNode = objectMapper.readTree(jsonResult);

        // Verifica que contiene todos los campos esperados
        assertThat(jsonNode.has("symbol")).isTrue();
        assertThat(jsonNode.has("name")).isTrue();
        assertThat(jsonNode.has("price")).isTrue();
        assertThat(jsonNode.has("change")).isTrue();
        assertThat(jsonNode.has("change_percent")).isTrue();
        assertThat(jsonNode.has("open_price")).isTrue();
        assertThat(jsonNode.has("high_price")).isTrue();
        assertThat(jsonNode.has("low_price")).isTrue();
        assertThat(jsonNode.has("volume")).isTrue();
        assertThat(jsonNode.has("last_updated")).isTrue();

        // Verifica los valores
        assertThat(jsonNode.get("symbol").asText()).isEqualTo("AAPL");
        assertThat(jsonNode.get("price").asDouble()).isEqualTo(177.25);
        assertThat(jsonNode.get("volume").asLong()).isEqualTo(52341234L);
    }

    @Test
    void getStockPrice_jsonCanBeDeserializedBackToObject() throws Exception {
        // Prepara datos de prueba
        StockQuote mockQuote = StockQuote.builder()
                .symbol("GOOGL")
                .name("GOOGL")
                .price(new BigDecimal("141.75"))
                .change(new BigDecimal("1.75"))
                .changePercent(new BigDecimal("1.25"))
                .openPrice(new BigDecimal("140.00"))
                .highPrice(new BigDecimal("142.50"))
                .lowPrice(new BigDecimal("139.80"))
                .volume(25678901L)
                .lastUpdated("2024-01-15")
                .build();

        when(stockService.getStockQuote("GOOGL")).thenReturn(mockQuote);

        // Ejecuta el tool
        String jsonResult = stockPriceTool.getStockPrice("GOOGL");

        // Deserializa de vuelta a objeto
        StockQuote deserializedQuote = objectMapper.readValue(jsonResult, StockQuote.class);

        // Verifica que el objeto deserializado coincide con el original
        assertThat(deserializedQuote.getSymbol()).isEqualTo("GOOGL");
        assertThat(deserializedQuote.getPrice()).isEqualByComparingTo(new BigDecimal("141.75"));
        assertThat(deserializedQuote.getVolume()).isEqualTo(25678901L);
    }

    @Test
    void getStockPrice_whenNullSymbol_returnsErrorJson() throws Exception {
        // Ejecuta el tool con parámetro nulo
        String jsonResult = stockPriceTool.getStockPrice(null);

        // Verifica que retorna JSON de error
        assertThat(jsonResult).isNotNull();
        JsonNode jsonNode = objectMapper.readTree(jsonResult);

        assertThat(jsonNode.has("name")).isTrue();
        assertThat(jsonNode.get("name").asText()).contains("Error");
    }

    @Test
    void getStockPrice_whenEmptySymbol_returnsErrorJson() throws Exception {
        // Ejecuta el tool con parámetro vacío
        String jsonResult = stockPriceTool.getStockPrice("   ");

        // Verifica que retorna JSON de error
        assertThat(jsonResult).isNotNull();
        JsonNode jsonNode = objectMapper.readTree(jsonResult);

        assertThat(jsonNode.has("name")).isTrue();
        assertThat(jsonNode.get("name").asText()).contains("Error");
    }

    @Test
    void getStockPrice_whenServiceThrowsException_returnsErrorJson() throws Exception {
        // Mock del service que lanza excepción
        when(stockService.getStockQuote("INVALID"))
                .thenThrow(new RuntimeException("API Error"));

        // Ejecuta el tool
        String jsonResult = stockPriceTool.getStockPrice("INVALID");

        // Verifica que maneja el error y retorna JSON válido
        assertThat(jsonResult).isNotNull();
        JsonNode jsonNode = objectMapper.readTree(jsonResult);

        assertThat(jsonNode.has("name")).isTrue();
        assertThat(jsonNode.get("name").asText()).contains("Error");
    }

    @Test
    void getStockPrice_jsonIsPrettyPrinted() {
        // Prepara datos de prueba
        StockQuote mockQuote = StockQuote.builder()
                .symbol("MSFT")
                .name("MSFT")
                .price(new BigDecimal("380.50"))
                .change(new BigDecimal("5.20"))
                .changePercent(new BigDecimal("1.38"))
                .openPrice(new BigDecimal("375.30"))
                .highPrice(new BigDecimal("381.00"))
                .lowPrice(new BigDecimal("374.80"))
                .volume(28456789L)
                .lastUpdated("2024-01-15")
                .build();

        when(stockService.getStockQuote("MSFT")).thenReturn(mockQuote);

        // Ejecuta el tool
        String jsonResult = stockPriceTool.getStockPrice("MSFT");

        // Verifica que el JSON tiene formato pretty (contiene saltos de línea)
        assertThat(jsonResult).contains("\n");
        assertThat(jsonResult).contains("  "); // Indentación
    }

    @Test
    void getStockPrice_normalizesSybmolToUppercase() throws Exception {
        // Prepara datos de prueba
        StockQuote mockQuote = StockQuote.builder()
                .symbol("TSLA")
                .name("TSLA")
                .price(new BigDecimal("245.60"))
                .change(new BigDecimal("-3.40"))
                .changePercent(new BigDecimal("-1.37"))
                .openPrice(new BigDecimal("249.00"))
                .highPrice(new BigDecimal("250.20"))
                .lowPrice(new BigDecimal("244.30"))
                .volume(89765432L)
                .lastUpdated("2024-01-15")
                .build();

        when(stockService.getStockQuote("TSLA")).thenReturn(mockQuote);

        // Ejecuta el tool con símbolo en minúsculas
        String jsonResult = stockPriceTool.getStockPrice("tsla");

        // Verifica que se normalizó correctamente
        JsonNode jsonNode = objectMapper.readTree(jsonResult);
        assertThat(jsonNode.get("symbol").asText()).isEqualTo("TSLA");
    }
}
