package strategies

import ai.koog.agents.core.dsl.builder.forwardTo
import ai.koog.agents.core.dsl.builder.strategy
import ai.koog.agents.core.dsl.extension.*
import helpers.Flow
import helpers.log


/**
 * Creates a strategy that limits the number of tool calls an AI agent can make
 * before it must respond normally without using a tool.
 *
 * AI can only invoke a tool if it has sent at least [limit] assistant messages
 *
 * @param limit     the minimum number of assistant messages required before the agent can invoke tool call.
 * @param agentName the name of the agent, defaults to `"Agent"`.
 *
 * @return          a strategy that enforces the tool call limit.
 */
fun limitedToolsStrategy(
    limit: Int,
    agentName: String = "Agent"
) = strategy<String, String>("limited-tools") {


    val llm by nodeLLMRequest()
    val exec by nodeExecuteTool()
    val send by nodeLLMSendToolResult()


    var callsSinceLastTool = limit

    val flow = Flow(agentName)




    edge(nodeStart forwardTo llm
            transformed { it.also { flow.add("start", "llm") } }
    )

    edge(llm forwardTo exec
            onToolCall { callsSinceLastTool >= limit}
            transformed { it.also { callsSinceLastTool = 0 } }
            transformed { it.also { flow.log("exec") } }
    )

    edge(llm forwardTo llm
            onToolCall { callsSinceLastTool < limit }
            transformed { "You are using tools too often, answer normally." }
            transformed { it.also { flow.add("llm") } }
    )

    edge(exec forwardTo send
            transformed { it.also { flow.add("exec", "send") } }
    )

    edge(llm forwardTo nodeFinish
            onAssistantMessage {
                callsSinceLastTool++
                true
            }
            transformed { it.also { flow.log("finish") } }
    )

    edge(send forwardTo exec
            onToolCall { true }
            transformed { it.also { flow.log("exec") } }
    )

    edge(send forwardTo nodeFinish
            onAssistantMessage { true }
            transformed { it.also { flow.log("finish") } }
    )
}
