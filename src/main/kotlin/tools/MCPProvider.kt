package tools

import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.mcp.McpToolRegistryProvider
import helpers.log
import kotlinx.coroutines.runBlocking

/**
 * Provides a registry of tools for the MCP (Model Context Protocol) services.
 */
@Suppress("unused")
object MCPProvider {


    private val commands: Map<String, List<String>> = mapOf(
        "duck-duck-go" to listOf( // language=powershell
            "uvx",
            "duckduckgo-mcp-server"
        ),

        "markdown-memory" to listOf( // language=powershell
            "python",
            "-m",
            "internal_mcp.markdown-memory.server",
            "project-data/markdown-memory"
        ),
    )



    /**
     * Retrieves a [ToolRegistry] for the specified MCP services.
     *
     * This function starts the necessary processes for the specified services and
     * combines their tool registries into a single [ToolRegistry].
     *
     * @param services The names of the services to include in the registry.
     * @return A [ToolRegistry] containing tools from the specified services.
     */
    fun getRegistryOf(vararg services: String): ToolRegistry = commands

        .filter { services.contains(it.key) }

        .map {
            McpToolRegistryProvider.defaultStdioTransport(
                ProcessBuilder(it.value)
                    .start()
            ).apply { onMessage { mes -> mes.log() } }
        }

        .map { runBlocking { McpToolRegistryProvider.fromTransport(it) } }

        .reduce { x, y -> x + y }

}