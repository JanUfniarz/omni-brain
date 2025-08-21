package strategies

import ai.koog.agents.core.dsl.builder.forwardTo
import ai.koog.agents.core.dsl.builder.strategy
import ai.koog.agents.core.dsl.extension.*
import ai.koog.agents.core.tools.ToolDescriptor
import helpers.log


/**
 * Creates a forced-loop strategy for an AI agent.
 *
 * This strategy enforces the use of a specific tool in a loop until a termination condition
 * is met. I model wants to answer, it forces i to use the forced tool, the tool is executed, and the result
 * is sent back to the LLM, forming a closed loop of execution. The loop terminates only
 * when the assistant message contains the marker `"__STOP__"`.
 *
 * @param forcedTool the [ToolDescriptor] representing the tool to be enforced
 *                   during each iteration of the loop.
 *
 * @param name       the name of the strategy, defaults to `"forced-loop"`.
 *
 * @return a strategy that repeatedly executes the enforced tool and handles the LLM messages
 */
fun forcedLoopStrategy(
    forcedTool: ToolDescriptor,
    name: String = "forced-loop"
) = strategy(name) {

    fun String.isStopCall(): Boolean = this == "__STOP__"

    val force by nodeLLMSendMessageForceOneTool(
        tool = forcedTool
    )
    val exec by nodeExecuteTool()
    val send by nodeLLMSendToolResult()



    edge(nodeStart forwardTo force)

    edge(force forwardTo exec
            onToolCall { true }
            transformed { it.also { "force -> exec".log("red") } }
    )

    edge(force forwardTo force
            onAssistantMessage {true}
            transformed {
                "Do not ever respond directly, but instead use the tool: ${forcedTool.name}"
                    .also { "force -> force".log("red") }
            }
    )

    edge(exec forwardTo send
            transformed { it.also { "exec -> send".log("red") } }
    )

    edge(send forwardTo force
            onAssistantMessage { !it.content.isStopCall() }
            transformed { it.also { "send -> force".log("red") } }
    )

    edge(send forwardTo exec
            onToolCall { true }
            transformed { it.also { "send -> exec".log("red") } }
    )

    edge(send forwardTo nodeFinish
            onAssistantMessage { it.content.isStopCall() }
    )

}