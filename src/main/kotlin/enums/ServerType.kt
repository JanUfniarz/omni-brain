package enums

import ai.koog.prompt.executor.llms.all.simpleOllamaAIExecutor

enum class ServerType(
    private val host: String,
    private val port: Int = 11434
) {
    LOCAL("localhost"),
    REMOTE("192.168.0.171");

    val executor get() = simpleOllamaAIExecutor(
        baseUrl = "http://$host:$port"
    )
}