import ai.koog.agents.mcp.McpToolRegistryProvider

object MCPProvider {

    private val commands: Map<String, List<String>> = mapOf(
        "duck-duck-go" to listOf("uvx", "duckduckgo-mcp-server")
    )

    fun getTransport(service: String) = getTransports(service).first()

    @Suppress("MemberVisibilityCanBePrivate")
    fun getTransports(vararg services: String) = commands
        .filter { services.contains(it.key) }
        .map {
            McpToolRegistryProvider.defaultStdioTransport(
                ProcessBuilder(it.value)
                    .start()
            ).apply { onMessage { mes -> mes.log() } }
        }

}