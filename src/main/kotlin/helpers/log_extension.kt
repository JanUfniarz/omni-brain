package helpers

import io.modelcontextprotocol.kotlin.sdk.*

/**
 * Logs the string to the console with optional color, prefix, and suffix.
 *
 * @param color the color to use for the log (red, green, yellow, blue, magenta, cyan).
 * @param prefix a string to prepend to the log message.
 * @param suffix a string to append to the log message.
 * @return the original string.
 */
fun String.log(
    color: String = "",
    prefix: String = "",
    suffix: String = ""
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
        else it.javaClass.name.log(prefix = "Tool result type: ", color = "yellow")
    }
    else javaClass.name.log(prefix = "Response type: ", color = "yellow")
}