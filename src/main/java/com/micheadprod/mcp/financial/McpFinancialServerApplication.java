package com.micheadprod.mcp.financial;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal de la aplicación MCP Financial Server.
 *
 * Esta aplicación demuestra cómo crear un servidor MCP (Model Context Protocol)
 * usando Spring Boot y Spring AI. El servidor expone herramientas (tools) que
 * pueden ser invocadas por clientes MCP como Claude para consultar datos
 * financieros en tiempo real.
 *
 * Conceptos clave:
 * - @SpringBootApplication: Habilita la configuración automática de Spring Boot
 * - Spring AI MCP Server: Framework para crear servidores MCP
 * - Tools: Funciones expuestas que pueden ser invocadas remotamente
 * - Dependency Injection: Patrón usado para gestionar componentes
 *
 * El servidor se comunica vía stdio (entrada/salida estándar), lo que permite
 * la integración con Claude Desktop y otros clientes MCP.
 */
@Slf4j
@SpringBootApplication
public class McpFinancialServerApplication {

    /**
     * Punto de entrada de la aplicación.
     *
     * @param args Argumentos de línea de comandos
     */
    public static void main(String[] args) {
        // IMPORTANTE: No usar log.info() aquí porque contamina stdout
        // El servidor MCP usa stdio para comunicación JSON-RPC
        // Los logs van al archivo logs/mcp-financial-server.log

        SpringApplication.run(McpFinancialServerApplication.class, args);
    }
}
