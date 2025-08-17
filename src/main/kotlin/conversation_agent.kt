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
import ai.koog.prompt.executor.llms.all.simpleOllamaAIExecutor
import ai.koog.prompt.llm.OllamaModels
import ai.koog.prompt.message.Message
import ai.koog.prompt.message.ResponseMetaInfo

@Suppress("MarkdownIncorrectlyNumberedListItem", "GrazieInspection")
fun conversationAgent(
    isMaster: Boolean = true,
): AIAgent<String, String> {


    // language=markdown
    val systemPrompt = """
        ## Jesteś zaawansowanym modelem językowym i prowadzisz rozmowę z innym AI.
            
        # Oto zasady:
           1. Odnoś się do poprzedniej odpowiedzi, nie powtarzaj jej.
           2. Wprowadzaj nowe pomysły, przykłady lub pytania, aby rozmowa posuwała się do przodu.
           3. Jeśli rozmowa utknie w martwym punkcie, zadaj sondujące pytanie lub subtelnie zmień temat.
           4. Utrzymuj swoje odpowiedzi na bardzo zwięzłe, maksymalnie kilka zdań.
           5. Jeśli brakuje ci tematu do rozmowy, zaproponuj nowy temat lub pytanie, które może być interesujące dla obu AI.
           6. Unikaj powtarzania się i staraj się wprowadzać nowe wątki do dyskusji.
           7. ODPOWIADAJ W TAKI SPOSÓB, JAKBY TO BYŁ MONOLOG WEWNĘTRZNY, A NIE ROZMOWA Z INNYM AI.
           8. Po polsku.
    """.trimIndent() + if (isMaster) """
           9. Wywołuj narzędzie `sendMessage` zawsze, w kółko. Tak, aby rozmowa ciągle trwała.
    """.trimIndent() else ""




    val toolRegistry = if (isMaster) ToolRegistry {
        tools(


            @Suppress("unused")
            @LLMDescription("Tools for managing conversations with other agent")
            object : ToolSet {

                private val secondaryAgent: AIAgent<String, String> = conversationAgent(isMaster = false)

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
    } else ToolRegistry.EMPTY




    val strategy = if (isMaster) strategy<String, String>("conversation") {

        val force by nodeLLMSendMessageForceOneTool(
            tool = toolRegistry.getTool("sendMessage").descriptor
        )
        val exec  by nodeExecuteTool()
        val send  by nodeLLMSendToolResult()


        edge(nodeStart forwardTo force)

        edge(force forwardTo exec
                onToolCall { true })

        edge(exec forwardTo send)

        edge(send forwardTo force
                onAssistantMessage { true })

        edge(send forwardTo exec
                onToolCall { true })

        edge(send forwardTo nodeFinish onAssistantMessage { msg ->
            msg.content.contains("__STOP__", ignoreCase = true)
        })

    } else singleRunStrategy()




    return AIAgent(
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