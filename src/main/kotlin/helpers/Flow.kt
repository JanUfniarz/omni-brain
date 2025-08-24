package helpers

class Flow(

    private val agentName: String

) {

    private var flow = mutableListOf<String>()

    fun add(vararg step: String) = flow.addAll(step)

    fun log(last: String) = flow.apply {
        add(last)
        joinToString(
            separator = " -> ",
            prefix = "$agentName: "
        ).log("red")
        clear()
    }
}