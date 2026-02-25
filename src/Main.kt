import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

fun main() = application {
    val repository = TaskRepository()

    Window(
        onCloseRequest = {
            repository.saveTasks()
            exitApplication()
        },
        title = "Advanced Productivity App"
    ) {
        App(repository)
    }
}

data class Task(
    val title: String,
    val completed: Boolean = false,
    val priority: Priority = Priority.MEDIUM
)

enum class Priority { LOW, MEDIUM, HIGH }

@Composable
fun App(repository: TaskRepository) {
    var inputText by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf(Priority.MEDIUM) }
    var tasks by remember { mutableStateOf(repository.loadTasks()) }

    var timerRunning by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableStateOf(25 * 60) }
    val scope = rememberCoroutineScope()

    MaterialTheme {
        Column(Modifier.fillMaxSize().padding(20.dp)) {
            Text("Productivity Dashboard", style = MaterialTheme.typography.headlineMedium)

            Spacer(Modifier.height(16.dp))

            // Add Task Section
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    label = { Text("New Task") },
                    modifier = Modifier.weight(1f)
                )

                Spacer(Modifier.width(8.dp))

                DropdownMenuBox(selectedPriority) { selectedPriority = it }

                Spacer(Modifier.width(8.dp))

                Button(onClick = {
                    if (inputText.isNotBlank()) {
                        val newTask = Task(inputText, false, selectedPriority)
                        tasks = tasks + newTask
                        repository.updateTasks(tasks)
                        inputText = ""
                    }
                }) { Text("Add") }
            }

            Spacer(Modifier.height(20.dp))

            // Task List
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                itemsIndexed(tasks.sortedByDescending { it.priority }) { index, task ->
                    Card(Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = task.completed,
                                onCheckedChange = {
                                    val updated = tasks.toMutableList()
                                    updated[index] = task.copy(completed = !task.completed)
                                    tasks = updated
                                    repository.updateTasks(tasks)
                                }
                            )

                            Spacer(Modifier.width(8.dp))

                            Column(Modifier.weight(1f)) {
                                Text(
                                    task.title,
                                    textDecoration = if (task.completed)
                                        TextDecoration.LineThrough
                                    else TextDecoration.None
                                )
                                Text("Priority: ${task.priority}")
                            }

                            Button(onClick = {
                                tasks = tasks.toMutableList().also { it.removeAt(index) }
                                repository.updateTasks(tasks)
                            }) { Text("Delete") }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Pomodoro Timer
            Text("Pomodoro Timer", style = MaterialTheme.typography.titleLarge)
            Text("${timeLeft / 60}:${(timeLeft % 60).toString().padStart(2, '0')}")

            Row {
                Button(onClick = {
                    if (!timerRunning) {
                        timerRunning = true
                        scope.launch {
                            while (timeLeft > 0 && timerRunning) {
                                delay(1000)
                                timeLeft--
                            }
                            timerRunning = false
                        }
                    }
                }) { Text("Start") }

                Spacer(Modifier.width(8.dp))

                Button(onClick = {
                    timerRunning = false
                    timeLeft = 25 * 60
                }) { Text("Reset") }
            }
        }
    }
}

@Composable
fun DropdownMenuBox(selected: Priority, onSelect: (Priority) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Button(onClick = { expanded = true }) {
            Text(selected.name)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            Priority.values().forEach {
                DropdownMenuItem(text = { Text(it.name) }, onClick = {
                    onSelect(it)
                    expanded = false
                })
            }
        }
    }
}

