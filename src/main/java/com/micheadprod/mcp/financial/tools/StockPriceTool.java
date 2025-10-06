package com.micheadprod.mcp.financial.tools;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.micheadprod.mcp.financial.models.StockQuote;
import com.micheadprod.mcp.financial.services.StockService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

/**
 * Tool MCP para consultar el precio actual de una acción.
 * Un tool en MCP es una función que puede ser invocada por un cliente
 * (como Claude) para realizar operaciones específicas.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StockPriceTool {

    private final StockService stockService;
    private final ObjectMapper objectMapper;

    /**
     * Define el tool MCP para consultar precios de acciones.
     * La anotación @ServerMcpTool registra este método como una herramienta
     * disponible en el servidor MCP.
     *
     * @return Definición del tool MCP
     */
    @Tool(description = "Obtiene el precio actual y datos de mercado de una acción. " +
            "Proporciona información como precio actual, cambio porcentual, " +
            "volumen y precios máximo/mínimo del día. " +
            "Ejemplos de símbolos: AAPL (Apple), GOOGL (Google), MSFT (Microsoft), TSLA (Tesla).")
    public String getStockPrice(String symbol) {
        log.info("Ejecutando tool get_stock_price para símbolo: {}", symbol);

        try {
            // Valida el input
            if (symbol == null || symbol.isBlank()) {
                return formatError("El símbolo de la acción es requerido");
            }

            // Normaliza el símbolo a mayúsculas
            String normalizedSymbol = symbol.trim().toUpperCase();

            // Llama al servicio para obtener la cotización
            StockQuote quote = stockService.getStockQuote(normalizedSymbol);

            // Serializa el resultado a JSON
            return objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValueAsString(quote);

        } catch (Exception e) {
            log.error("Error en get_stock_price: {}", e.getMessage(), e);
            return formatError("Error al consultar precio de acción: " + e.getMessage());
        }
    }

    /**
     * Formatea un mensaje de error como JSON.
     */
    private String formatError(String message) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValueAsString(StockQuote.error("N/A", message));
        } catch (Exception e) {
            return "{\"error\": \"" + message + "\"}";
        }
    }
}
