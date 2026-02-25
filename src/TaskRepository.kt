import java.io.File
import kotlinx.serialization.*
import kotlinx.serialization.json.*

@Serializable
private data class SerializableTask(
    val title: String,
    val completed: Boolean,
    val priority: String
)

class TaskRepository {

    private val json = Json { prettyPrint = true }
    private val file = File("tasks.json")

    private var cachedTasks: List<Task> = emptyList()

    fun loadTasks(): List<Task> {
        if (!file.exists()) return emptyList()

        val content = file.readText()
        val serialized = json.decodeFromString<List<SerializableTask>>(content)
        cachedTasks = serialized.map {
            Task(it.title, it.completed, Priority.valueOf(it.priority))
        }
        return cachedTasks
    }

    fun updateTasks(tasks: List<Task>) {
        cachedTasks = tasks
        saveTasks()
    }

    fun saveTasks() {
        val serialized = cachedTasks.map {
            SerializableTask(it.title, it.completed, it.priority.name)
        }
        file.writeText(json.encodeToString(serialized))
    }
}

