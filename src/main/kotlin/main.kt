import agents.brainAgent
import kotlinx.coroutines.runBlocking

fun main(): Unit = runBlocking {

    val agentA = brainAgent()

    runBlocking {
        agentA.run("Rozpocznij rozmyślanie na dowolny temat.")
    }
}

