package com.educational.mcp.financial.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Modelo de datos para representar una cotización de criptomoneda.
 * Contiene precio actual, capitalización de mercado y cambios porcentuales.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CryptoQuote {

    // Identificador de la criptomoneda (ej: bitcoin, ethereum)
    private String id;

    // Símbolo de la criptomoneda (ej: BTC, ETH)
    private String symbol;

    // Nombre de la criptomoneda
    private String name;

    // Precio actual en USD
    @JsonProperty("current_price")
    private BigDecimal currentPrice;

    // Capitalización de mercado
    @JsonProperty("market_cap")
    private BigDecimal marketCap;

    // Ranking por capitalización de mercado
    @JsonProperty("market_cap_rank")
    private Integer marketCapRank;

    // Volumen de trading en 24h
    @JsonProperty("total_volume")
    private BigDecimal totalVolume;

    // Máximo en 24h
    @JsonProperty("high_24h")
    private BigDecimal high24h;

    // Mínimo en 24h
    @JsonProperty("low_24h")
    private BigDecimal low24h;

    // Cambio de precio en 24h (porcentaje)
    @JsonProperty("price_change_percentage_24h")
    private BigDecimal priceChangePercentage24h;

    // Cambio de capitalización de mercado en 24h (porcentaje)
    @JsonProperty("market_cap_change_percentage_24h")
    private BigDecimal marketCapChangePercentage24h;

    // Última actualización
    @JsonProperty("last_updated")
    private String lastUpdated;

    /**
     * Crea un mensaje de error en formato de cotización cripto.
     */
    public static CryptoQuote error(String id, String errorMessage) {
        return CryptoQuote.builder()
                .id(id)
                .name("Error: " + errorMessage)
                .build();
    }
}
