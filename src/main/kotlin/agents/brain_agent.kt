package agents

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.core.tools.reflect.tools
import ai.koog.prompt.llm.OllamaModels
import enums.BrainAgentType
import enums.ServerType
import kotlinx.coroutines.runBlocking
import strategies.forcedLoopStrategy
import strategies.limitedToolsStrategy
import tools.ConversationTool
import tools.MCPProvider


/**
 * Creates a brain agent that continuously engages in an internal monologue.
 *
 * This agent uses a [forcedLoopStrategy] to keep the conversation going indefinitely,
 * invoking the `sendMessage` tool repeatedly.
 *
 * @return An instance of [AIAgent] configured for the brain agent.
 */
fun brainAgent(server: ServerType) = configureBrainAgent(server)


@Suppress("MarkdownIncorrectlyNumberedListItem", "GrazieInspection")
private fun configureBrainAgent(
    server: ServerType,
    type: BrainAgentType = BrainAgentType.MAIN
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
    """.trimIndent() + when (type) {    BrainAgentType.MAIN -> """
           9. Wywołuj narzędzie `sendMessage` w kółko. Tak, aby monolog ciągle trwał.
           10. Rozpocznij monolog od jakiegoś ciekawego, losowego tematu, niezwiązanego z instrukcjami.
        """.trimIndent();               BrainAgentType.SECONDARY -> """
           11. Używaj tooli do wyszukiwania w internecie, jeśli potrzebujesz informacji 
               na temat, ale tylko kiedy naprawdę tego potrzebujesz.
           12. Używaj tooli do zapisywania swoich myśli, jeśli chcesz coś zapamiętać lub wrócić do tego później.
           13. Zapisuj tylko te myśli, które są naprawdę istotne lub interesujące i poprzedzone rozmyślaniem na dany temat.
           14. Wracaj się do zapisanych myśli, jeśli potrzebujesz inspiracji lub chcesz kontynuować temat.
        """.trimIndent()
    }




    val model = when (type) {

        BrainAgentType.MAIN -> OllamaModels.Groq.LLAMA_3_GROK_TOOL_USE_8B // * wolniejszy | niechętny do używania tooli

        BrainAgentType.SECONDARY -> OllamaModels.Meta.LLAMA_3_2 // * szybszy | durny
    }




    val toolRegistry = when (type) {

        BrainAgentType.MAIN -> ToolRegistry {
            tools(
                ConversationTool(
                    configureBrainAgent(server, BrainAgentType.SECONDARY)
                )
            )
        }

        BrainAgentType.SECONDARY -> MCPProvider.getRegistryOf(
            "duck-duck-go",
            "markdown-memory",
        )
    }




    val strategy = when (type) {

        BrainAgentType.MAIN -> forcedLoopStrategy(
            forcedTool = toolRegistry.getTool("sendMessage").descriptor,
            name = "conversation-loop",
            agentName = "Main Agent"
        )

        BrainAgentType.SECONDARY -> limitedToolsStrategy(
            limit = 3,
            agentName = "Secondary Agent"
        )
    }




    return@runBlocking AIAgent(
        executor = server.executor,
        systemPrompt = systemPrompt,
        llmModel = model,
        toolRegistry = toolRegistry,
        strategy = strategy,
        maxIterations = Int.MAX_VALUE
    )
}