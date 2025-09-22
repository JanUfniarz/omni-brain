package helpers


/**
 * Helper class to track and log the flow of an AI agent's decision-making process.
 *
 * @param agentName the name of the agent, used in logging.
 */
class Flow(

    private val agentName: String

) {

    private var flow = mutableListOf<String>()

    /**
     * Adds one or more steps to the flow.
     *
     * @param step the steps to add.
     */
    fun add(vararg step: String) = flow.addAll(step)

    /**
     * Logs the current flow with an additional last step, then clears the flow.
     *
     * @param last the last step to add before logging.
     */
    fun log(last: String) = flow.apply {
        add(last)
        joinToString(
            separator = " -> ",
            prefix = "$agentName: "
        ).log("red")
        clear()
    }
}