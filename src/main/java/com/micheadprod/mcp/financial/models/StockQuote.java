package com.micheadprod.mcp.financial.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Modelo de datos para representar una cotización de acción.
 * Contiene información básica del precio actual y cambios.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockQuote {

    // Símbolo de la acción (ej: AAPL, GOOGL)
    private String symbol;

    // Nombre de la empresa
    private String name;

    // Precio actual de la acción
    private BigDecimal price;

    // Cambio absoluto en el precio
    private BigDecimal change;

    // Cambio porcentual en el precio
    @JsonProperty("change_percent")
    private BigDecimal changePercent;

    // Precio de apertura del día
    @JsonProperty("open_price")
    private BigDecimal openPrice;

    // Precio máximo del día
    @JsonProperty("high_price")
    private BigDecimal highPrice;

    // Precio mínimo del día
    @JsonProperty("low_price")
    private BigDecimal lowPrice;

    // Volumen de transacciones
    private Long volume;

    // Última actualización (timestamp)
    @JsonProperty("last_updated")
    private String lastUpdated;

    /**
     * Crea un mensaje de error en formato de cotización.
     */
    public static StockQuote error(String symbol, String errorMessage) {
        return StockQuote.builder()
                .symbol(symbol)
                .name("Error: " + errorMessage)
                .build();
    }
}
