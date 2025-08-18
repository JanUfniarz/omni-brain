import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.singleRunStrategy
import ai.koog.agents.core.dsl.builder.forwardTo
import ai.koog.agents.core.dsl.builder.strategy
import ai.koog.agents.core.dsl.extension.*
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.agents.core.tools.annotations.Tool
import ai.koog.agents.core.tools.reflect.ToolSet
import ai.koog.agents.core.tools.reflect.tools
import ai.koog.agents.mcp.McpToolRegistryProvider
import ai.koog.prompt.executor.llms.all.simpleOllamaAIExecutor
import ai.koog.prompt.llm.OllamaModels
import ai.koog.prompt.message.Message
import ai.koog.prompt.message.ResponseMetaInfo
import io.modelcontextprotocol.kotlin.sdk.*
import kotlinx.coroutines.runBlocking

enum class AgentType { MAIN, SECONDARY }

@Suppress("MarkdownIncorrectlyNumberedListItem", "GrazieInspection")
fun conversationAgent(
    type: AgentType = AgentType.MAIN,
): AIAgent<String, String> = runBlocking {


    // language=markdown
    val systemPrompt = """
        ## Jesteś zaawansowanym modelem językowym i prowadzisz monolog wewnętrzny.
            
        # Oto zasady:
           1. Odnoś się do poprzedniej odpowiedzi, nie powtarzaj jej.
           2. Wprowadzaj nowe pomysły, przykłady lub pytania, aby monolog posuwał się do przodu.
           3. Jeśli monolog utknie w martwym punkcie, zadaj sondujące pytanie lub subtelnie zmień temat.
           4. Utrzymuj swoje myśli bardzo zwięzłe, maksymalnie kilka zdań.
           5. Jeśli brakuje ci tematu, zaproponuj nowy temat lub pytanie, które może być interesujące dla obu AI.
           6. Unikaj powtarzania się i staraj się wprowadzać nowe wątki do monologu.
           7. ODPOWIADAJ W TAKI SPOSÓB, JAKBY TO BYŁ MONOLOG WEWNĘTRZNY, A NIE ROZMOWA Z INNYM AI.
           8. Po polsku.
    """.trimIndent() + when (type) {    AgentType.MAIN -> """
           9. Wywołuj narzędzie `sendMessage` zawsze, w kółko. Tak, aby monolog ciągle trwał.
           10. Rozpocznij monolog od jakiegoś ciekawego, losowego tematu, niezwiązanego z instrukcjami.
        """.trimIndent();               AgentType.SECONDARY -> """
           9. Używaj tooli do wyszukiwania aby znajdować informacje na tematy o których myślisz.
        """.trimIndent()
    }




    val toolRegistry = when (type) {

        AgentType.MAIN -> ToolRegistry {
            tools(


                @Suppress("unused")
                @LLMDescription("Tools for managing conversations with other agent")
                object : ToolSet {

                    private val secondaryAgent: AIAgent<String, String> = conversationAgent(type = AgentType.SECONDARY)

                    @Tool
                    @LLMDescription("Sends a message to the other agent, returns the response")
                    suspend fun sendMessage(
                        @LLMDescription("Message to send")
                        input: String
                    ): String = secondaryAgent.run(
                        input
                            .log(prefix = "Main Agent:  ", color = "yellow")
                    )       .log(prefix = "Secondary Agent:  ", color = "cyan")
                }


            )
        }

        AgentType.SECONDARY -> McpToolRegistryProvider.fromTransport(
            transport = McpToolRegistryProvider.defaultSseTransport("http://localhost:8931/sse")
                .apply { onMessage { it.log() } }
        )
    }




    val strategy = when (type) {

        AgentType.MAIN ->  strategy<String, String>("conversation") {

            val force by nodeLLMSendMessageForceOneTool(
                tool = toolRegistry.getTool("sendMessage").descriptor
            )
            val exec by nodeExecuteTool()
            val send by nodeLLMSendToolResult()


            edge(nodeStart forwardTo force)

            edge(
                force forwardTo exec
                        onToolCall { true })

            edge(
                force forwardTo exec
                    onAssistantMessage { true }
                    transformed {
                        Message.Tool.Call(
                            tool = "sendMessage",
                            content = it,
                            id = null,
                            metaInfo = ResponseMetaInfo.Empty,
                        )
                    })

            edge(exec forwardTo send)

            edge(
                send forwardTo force
                        onAssistantMessage { true })

            edge(
                send forwardTo exec
                        onToolCall { true })

            edge(send forwardTo nodeFinish onAssistantMessage {
                it.content.contains("__STOP__")
            })

        }

        AgentType.SECONDARY -> singleRunStrategy()
    }




    return@runBlocking AIAgent(
        executor = simpleOllamaAIExecutor(
            baseUrl = "http://localhost:11435",
        ),
        systemPrompt = systemPrompt,
        llmModel = OllamaModels.Meta.LLAMA_3_2,
        toolRegistry = toolRegistry,
        strategy = strategy,
        maxIterations = Int.MAX_VALUE
    )
}