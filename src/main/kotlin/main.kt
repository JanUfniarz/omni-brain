import kotlinx.coroutines.runBlocking

fun main(): Unit = runBlocking {

    val agentA = conversationAgent()

    runBlocking {
        agentA.run("Rozpocznij rozmyślanie na dowolny temat.")
    }
}

