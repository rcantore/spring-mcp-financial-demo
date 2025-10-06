package com.micheadprod.mcp.financial.tools;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.micheadprod.mcp.financial.models.CryptoQuote;
import com.micheadprod.mcp.financial.services.CryptoService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

/**
 * Tool MCP para consultar el precio actual de una criptomoneda.
 * Proporciona datos de mercado actualizados de CoinGecko.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CryptoPriceTool {

    private final CryptoService cryptoService;
    private final ObjectMapper objectMapper;

    /**
     * Define el tool MCP para consultar precios de criptomonedas.
     *
     * @return Definición del tool MCP
     */
    @Tool(description = "Obtiene el precio actual y datos de mercado de una criptomoneda. " +
            "Proporciona información como precio en USD, capitalización de mercado, " +
            "volumen de trading 24h, cambio porcentual y ranking. " +
            "Ejemplos de IDs: bitcoin, ethereum, cardano, solana, dogecoin.")
    public String getCryptoPrice(String cryptoId) {
        log.info("Ejecutando tool get_crypto_price para: {}", cryptoId);

        try {
            // Valida el input
            if (cryptoId == null || cryptoId.isBlank()) {
                return formatError("El ID de la criptomoneda es requerido");
            }

            // Normaliza el ID a minúsculas
            String normalizedId = cryptoId.trim().toLowerCase();

            // Llama al servicio para obtener la cotización
            CryptoQuote quote = cryptoService.getCryptoQuote(normalizedId);

            // Serializa el resultado a JSON
            return objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValueAsString(quote);

        } catch (Exception e) {
            log.error("Error en get_crypto_price: {}", e.getMessage(), e);
            return formatError("Error al consultar precio de criptomoneda: " + e.getMessage());
        }
    }

    /**
     * Formatea un mensaje de error como JSON.
     */
    private String formatError(String message) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValueAsString(CryptoQuote.error("N/A", message));
        } catch (Exception e) {
            return "{\"error\": \"" + message + "\"}";
        }
    }
}
