package tools

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.agents.core.tools.annotations.Tool
import ai.koog.agents.core.tools.reflect.ToolSet
import helpers.log

@Suppress("unused")
@LLMDescription("Tools for managing conversations with other agent")
class ConversationTool(

    private val secondaryAgent: AIAgent<String, String>

) : ToolSet {


    @Tool
    @LLMDescription("Sends a message to the other agent, returns the response")
    suspend fun sendMessage(
        @LLMDescription("Message to send")
        input: String
    ): String = secondaryAgent.run(
        input
            .log(prefix = "Main Agent:  ", color = "magenta")
    )       .log(prefix = "Secondary Agent:  ", color = "cyan")


}