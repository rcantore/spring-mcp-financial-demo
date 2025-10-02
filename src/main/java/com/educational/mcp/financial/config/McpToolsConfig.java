package com.educational.mcp.financial.config;

import com.educational.mcp.financial.tools.CryptoPriceTool;
import com.educational.mcp.financial.tools.MarketSummaryTool;
import com.educational.mcp.financial.tools.StockPriceTool;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuracion de los tools MCP.
 * Registra los services como tools disponibles en el servidor MCP.
 */
@Configuration
public class McpToolsConfig {

    /**
     * Registra todos los tools financieros en el servidor MCP.
     * Spring AI detecta automaticamente los metodos anotados con @Tool
     * y los expone via el protocolo MCP.
     */
    @Bean
    public ToolCallbackProvider financialTools(
            StockPriceTool stockPriceTool,
            CryptoPriceTool cryptoPriceTool,
            MarketSummaryTool marketSummaryTool) {

        return MethodToolCallbackProvider.builder()
                .toolObjects(stockPriceTool, cryptoPriceTool, marketSummaryTool)
                .build();
    }
}
