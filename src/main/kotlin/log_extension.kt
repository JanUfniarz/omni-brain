import ai.koog.prompt.text.text
import io.modelcontextprotocol.kotlin.sdk.*

fun String.log(
    prefix: String = "",
    suffix: String = "",
    color: String = ""
): String = this.also { println(

    "\u001B["
            + when (color.lowercase()) {
        "red" -> "31m"
        "green" -> "32m"
        "yellow" -> "33m"
        "blue" -> "34m"
        "magenta" -> "35m"
        "cyan" -> "36m"
        else -> "0m"
    }

            + "$prefix$it$suffix"

            + "\u001B[0m"
) }

fun JSONRPCMessage.log() = (this as JSONRPCResponse).result?.apply {
    if (this is CallToolResult) content.forEach {
        if (it is TextContent) it.text?.log(prefix = "Tool result: ", color = "green")
        else it.javaClass.name.log(prefix = "Tool result type: ", color = "magenta")
    }
    else javaClass.name.log(prefix = "Response type: ", color = "magenta")
}