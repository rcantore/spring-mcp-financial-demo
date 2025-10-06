package com.micheadprod.mcp.financial.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.micheadprod.mcp.financial.models.CryptoQuote;
import com.micheadprod.mcp.financial.services.CryptoService;
import com.micheadprod.mcp.financial.tools.CryptoPriceTool;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Tests de integración para CryptoPriceTool.
 * Verifica la integración completa: Tool → Service → ObjectMapper → JSON.
 */
@ExtendWith(MockitoExtension.class)
class CryptoPriceToolTest {

    @Mock
    private CryptoService cryptoService;

    private CryptoPriceTool cryptoPriceTool;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        cryptoPriceTool = new CryptoPriceTool(cryptoService, objectMapper);
    }

    @Test
    void getCryptoPrice_whenValidCryptoId_returnsValidJsonWithAllFields() throws Exception {
        // Prepara datos de prueba
        CryptoQuote mockQuote = CryptoQuote.builder()
                .id("bitcoin")
                .symbol("BTC")
                .name("Bitcoin")
                .currentPrice(new BigDecimal("42500.50"))
                .marketCap(new BigDecimal("831245678900"))
                .marketCapRank(1)
                .totalVolume(new BigDecimal("25678901234"))
                .high24h(new BigDecimal("43100.00"))
                .low24h(new BigDecimal("41800.00"))
                .priceChangePercentage24h(new BigDecimal("2.35"))
                .marketCapChangePercentage24h(new BigDecimal("2.12"))
                .lastUpdated("2024-01-15T10:30:00.000Z")
                .build();

        when(cryptoService.getCryptoQuote("bitcoin")).thenReturn(mockQuote);

        // Ejecuta el tool completo
        String jsonResult = cryptoPriceTool.getCryptoPrice("bitcoin");

        // Verifica que el JSON es válido
        assertThat(jsonResult).isNotNull();
        JsonNode jsonNode = objectMapper.readTree(jsonResult);

        // Verifica que contiene todos los campos esperados
        assertThat(jsonNode.has("id")).isTrue();
        assertThat(jsonNode.has("symbol")).isTrue();
        assertThat(jsonNode.has("name")).isTrue();
        assertThat(jsonNode.has("current_price")).isTrue();
        assertThat(jsonNode.has("market_cap")).isTrue();
        assertThat(jsonNode.has("market_cap_rank")).isTrue();
        assertThat(jsonNode.has("total_volume")).isTrue();
        assertThat(jsonNode.has("high_24h")).isTrue();
        assertThat(jsonNode.has("low_24h")).isTrue();
        assertThat(jsonNode.has("price_change_percentage_24h")).isTrue();
        assertThat(jsonNode.has("last_updated")).isTrue();

        // Verifica los valores
        assertThat(jsonNode.get("id").asText()).isEqualTo("bitcoin");
        assertThat(jsonNode.get("symbol").asText()).isEqualTo("BTC");
        assertThat(jsonNode.get("market_cap_rank").asInt()).isEqualTo(1);
    }

    @Test
    void getCryptoPrice_jsonCanBeDeserializedBackToObject() throws Exception {
        // Prepara datos de prueba
        CryptoQuote mockQuote = CryptoQuote.builder()
                .id("ethereum")
                .symbol("ETH")
                .name("Ethereum")
                .currentPrice(new BigDecimal("2250.75"))
                .marketCap(new BigDecimal("270345678900"))
                .marketCapRank(2)
                .totalVolume(new BigDecimal("15678901234"))
                .high24h(new BigDecimal("2280.00"))
                .low24h(new BigDecimal("2230.00"))
                .priceChangePercentage24h(new BigDecimal("1.85"))
                .marketCapChangePercentage24h(new BigDecimal("1.72"))
                .lastUpdated("2024-01-15T10:30:00.000Z")
                .build();

        when(cryptoService.getCryptoQuote("ethereum")).thenReturn(mockQuote);

        // Ejecuta el tool
        String jsonResult = cryptoPriceTool.getCryptoPrice("ethereum");

        // Deserializa de vuelta a objeto
        CryptoQuote deserializedQuote = objectMapper.readValue(jsonResult, CryptoQuote.class);

        // Verifica que el objeto deserializado coincide con el original
        assertThat(deserializedQuote.getId()).isEqualTo("ethereum");
        assertThat(deserializedQuote.getSymbol()).isEqualTo("ETH");
        assertThat(deserializedQuote.getCurrentPrice()).isEqualByComparingTo(new BigDecimal("2250.75"));
        assertThat(deserializedQuote.getMarketCapRank()).isEqualTo(2);
    }

    @Test
    void getCryptoPrice_whenNullCryptoId_returnsErrorJson() throws Exception {
        // Ejecuta el tool con parámetro nulo
        String jsonResult = cryptoPriceTool.getCryptoPrice(null);

        // Verifica que retorna JSON de error
        assertThat(jsonResult).isNotNull();
        JsonNode jsonNode = objectMapper.readTree(jsonResult);

        assertThat(jsonNode.has("name")).isTrue();
        assertThat(jsonNode.get("name").asText()).contains("Error");
    }

    @Test
    void getCryptoPrice_whenEmptyCryptoId_returnsErrorJson() throws Exception {
        // Ejecuta el tool con parámetro vacío
        String jsonResult = cryptoPriceTool.getCryptoPrice("   ");

        // Verifica que retorna JSON de error
        assertThat(jsonResult).isNotNull();
        JsonNode jsonNode = objectMapper.readTree(jsonResult);

        assertThat(jsonNode.has("name")).isTrue();
        assertThat(jsonNode.get("name").asText()).contains("Error");
    }

    @Test
    void getCryptoPrice_whenServiceThrowsException_returnsErrorJson() throws Exception {
        // Mock del service que lanza excepción
        when(cryptoService.getCryptoQuote("invalid-coin"))
                .thenThrow(new RuntimeException("Crypto not found"));

        // Ejecuta el tool
        String jsonResult = cryptoPriceTool.getCryptoPrice("invalid-coin");

        // Verifica que maneja el error y retorna JSON válido
        assertThat(jsonResult).isNotNull();
        JsonNode jsonNode = objectMapper.readTree(jsonResult);

        assertThat(jsonNode.has("name")).isTrue();
        assertThat(jsonNode.get("name").asText()).contains("Error");
    }

    @Test
    void getCryptoPrice_normalizesIdToLowercase() throws Exception {
        // Prepara datos de prueba
        CryptoQuote mockQuote = CryptoQuote.builder()
                .id("cardano")
                .symbol("ADA")
                .name("Cardano")
                .currentPrice(new BigDecimal("0.45"))
                .marketCap(new BigDecimal("15000000000"))
                .marketCapRank(8)
                .totalVolume(new BigDecimal("500000000"))
                .high24h(new BigDecimal("0.47"))
                .low24h(new BigDecimal("0.44"))
                .priceChangePercentage24h(new BigDecimal("1.5"))
                .marketCapChangePercentage24h(new BigDecimal("1.3"))
                .lastUpdated("2024-01-15T10:30:00.000Z")
                .build();

        when(cryptoService.getCryptoQuote("cardano")).thenReturn(mockQuote);

        // Ejecuta el tool con ID en mayúsculas/mixto
        String jsonResult = cryptoPriceTool.getCryptoPrice("CARDANO");

        // Verifica que se normalizó correctamente
        JsonNode jsonNode = objectMapper.readTree(jsonResult);
        assertThat(jsonNode.get("id").asText()).isEqualTo("cardano");
    }

    @Test
    void getCryptoPrice_jsonIsPrettyPrinted() {
        // Prepara datos de prueba
        CryptoQuote mockQuote = CryptoQuote.builder()
                .id("solana")
                .symbol("SOL")
                .name("Solana")
                .currentPrice(new BigDecimal("105.80"))
                .marketCap(new BigDecimal("45000000000"))
                .marketCapRank(5)
                .totalVolume(new BigDecimal("2500000000"))
                .high24h(new BigDecimal("108.50"))
                .low24h(new BigDecimal("103.20"))
                .priceChangePercentage24h(new BigDecimal("3.25"))
                .marketCapChangePercentage24h(new BigDecimal("3.10"))
                .lastUpdated("2024-01-15T10:30:00.000Z")
                .build();

        when(cryptoService.getCryptoQuote("solana")).thenReturn(mockQuote);

        // Ejecuta el tool
        String jsonResult = cryptoPriceTool.getCryptoPrice("solana");

        // Verifica que el JSON tiene formato pretty (contiene saltos de línea)
        assertThat(jsonResult).contains("\n");
        assertThat(jsonResult).contains("  "); // Indentación
    }
}
