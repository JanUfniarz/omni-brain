import agents.brainAgent
import enums.ServerType
import kotlinx.coroutines.runBlocking

fun main(): Unit = runBlocking {

    val agentA = brainAgent(ServerType.REMOTE)

    runBlocking {
        agentA.run("Rozpocznij rozmyślanie na dowolny temat.")
    }
}