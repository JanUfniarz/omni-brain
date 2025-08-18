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

fun JSONRPCMessage.log() = when (this) {
    is JSONRPCRequest -> params.toString().log(prefix = "MCP Request: ", color = "magenta")
    is JSONRPCResponse -> result.toString().log(prefix = "MCP Response: ", color = "green")
    is JSONRPCError -> message.log(prefix = "MCP Error: ", color = "red")
    is JSONRPCNotification -> jsonrpc.log(prefix = "MCP Notification: ", color = "blue")
}