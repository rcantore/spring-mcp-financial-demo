package com.micheadprod.mcp.financial.tools;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.micheadprod.mcp.financial.models.CryptoQuote;
import com.micheadprod.mcp.financial.models.StockQuote;
import com.micheadprod.mcp.financial.services.CryptoService;
import com.micheadprod.mcp.financial.services.StockService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Tool MCP para obtener un resumen del mercado.
 * Combina datos de múltiples activos en una sola respuesta.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MarketSummaryTool {

    private final StockService stockService;
    private final CryptoService cryptoService;
    private final ObjectMapper objectMapper;

    /**
     * Define el tool MCP para obtener un resumen del mercado.
     * Este tool consulta múltiples activos en paralelo y retorna un resumen.
     */
    @Tool(description = "Obtiene un resumen rápido del mercado con precios de activos populares. " +
            "Incluye acciones tecnológicas principales (AAPL, GOOGL, MSFT) y " +
            "criptomonedas principales (Bitcoin, Ethereum). " +
            "Útil para obtener una vista general del mercado.")
    public String getMarketSummary() {
        log.info("Ejecutando tool get_market_summary");

        try {
            // Crea un mapa para almacenar el resumen
            Map<String, Object> summary = new HashMap<>();

            // Consulta acciones principales
            Map<String, StockQuote> stocks = new HashMap<>();
            stocks.put("AAPL", stockService.getStockQuote("AAPL"));
            stocks.put("GOOGL", stockService.getStockQuote("GOOGL"));
            stocks.put("MSFT", stockService.getStockQuote("MSFT"));
            summary.put("stocks", stocks);

            // Consulta criptomonedas principales
            Map<String, CryptoQuote> cryptos = new HashMap<>();
            cryptos.put("bitcoin", cryptoService.getCryptoQuote("bitcoin"));
            cryptos.put("ethereum", cryptoService.getCryptoQuote("ethereum"));
            summary.put("cryptocurrencies", cryptos);

            // Agrega timestamp
            summary.put("timestamp", java.time.Instant.now().toString());
            summary.put("description", "Resumen del mercado con activos principales");

            // Serializa el resultado a JSON
            return objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValueAsString(summary);

        } catch (Exception e) {
            log.error("Error en get_market_summary: {}", e.getMessage(), e);
            return formatError("Error al generar resumen del mercado: " + e.getMessage());
        }
    }

    /**
     * Formatea un mensaje de error como JSON.
     */
    private String formatError(String message) {
        Map<String, String> error = new HashMap<>();
        error.put("error", message);
        try {
            return objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValueAsString(error);
        } catch (Exception e) {
            return "{\"error\": \"" + message + "\"}";
        }
    }
}
