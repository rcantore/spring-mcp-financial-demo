package com.micheadprod.mcp.financial.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Modelo de datos para representar información histórica de precios.
 * Contiene una serie temporal de datos de precios.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HistoricalData {

    // Símbolo o identificador del activo
    private String symbol;

    // Nombre del activo
    private String name;

    // Lista de puntos de datos históricos
    @JsonProperty("data_points")
    private List<DataPoint> dataPoints;

    /**
     * Representa un punto individual en la serie temporal.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DataPoint {
        // Fecha del dato
        private String date;

        // Precio de apertura
        private BigDecimal open;

        // Precio máximo
        private BigDecimal high;

        // Precio mínimo
        private BigDecimal low;

        // Precio de cierre
        private BigDecimal close;

        // Volumen de transacciones
        private Long volume;
    }

    /**
     * Crea un mensaje de error en formato de datos históricos.
     */
    public static HistoricalData error(String symbol, String errorMessage) {
        return HistoricalData.builder()
                .symbol(symbol)
                .name("Error: " + errorMessage)
                .build();
    }
}
