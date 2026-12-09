package com.amjad.todo

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

data class Task(val id: Long, val title: String, val done: Boolean)

/** Saves tasks to SharedPreferences as JSON so they survive app restarts. */
class TaskStore(context: Context) {
    private val prefs = context.getSharedPreferences("tasks", Context.MODE_PRIVATE)

    fun load(): List<Task> {
        val json = prefs.getString("items", "[]") ?: "[]"
        val arr = JSONArray(json)
        return (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            Task(o.getLong("id"), o.getString("title"), o.getBoolean("done"))
        }
    }

    fun save(tasks: List<Task>) {
        val arr = JSONArray()
        tasks.forEach {
            arr.put(JSONObject().put("id", it.id).put("title", it.title).put("done", it.done))
        }
        prefs.edit().putString("items", arr.toString()).apply()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF3F51B5))) {
                Surface(Modifier.fillMaxSize()) { TodoScreen() }
            }
        }
    }
}

enum class Filter { All, Active, Done }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoScreen() {
    val context = LocalContext.current
    val store = remember { TaskStore(context) }
    val tasks = remember { mutableStateListOf<Task>().apply { addAll(store.load()) } }
    var input by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(Filter.All) }

    fun persist() = store.save(tasks.toList())

    val visible = when (filter) {
        Filter.All -> tasks
        Filter.Active -> tasks.filter { !it.done }
        Filter.Done -> tasks.filter { it.done }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("TaskFlow  •  ${tasks.count { !it.done }} left") })
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("New task") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        if (input.isNotBlank()) {
                            tasks.add(0, Task(System.currentTimeMillis(), input.trim(), false))
                            input = ""
                            persist()
                        }
                    },
                    modifier = Modifier.padding(start = 8.dp)
                ) { Text("Add") }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Filter.entries.forEach { f ->
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text(f.name) }
                    )
                }
                if (tasks.any { it.done }) {
                    TextButton(onClick = { tasks.removeAll { it.done }; persist() }) {
                        Text("Clear done")
                    }
                }
            }

            if (visible.isEmpty()) {
                Text(
                    "Nothing here yet.",
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 32.dp).fillMaxWidth()
                )
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(visible, key = { it.id }) { task ->
                    Card(Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Checkbox(
                                checked = task.done,
                                onCheckedChange = { checked ->
                                    val i = tasks.indexOfFirst { it.id == task.id }
                                    if (i >= 0) tasks[i] = task.copy(done = checked)
                                    persist()
                                }
                            )
                            Text(
                                task.title,
                                textDecoration = if (task.done) TextDecoration.LineThrough else null,
                                color = if (task.done) Color.Gray else Color.Unspecified,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = {
                                tasks.removeAll { it.id == task.id }
                                persist()
                            }) { Text("Delete") }
                        }
                    }
                }
            }
        }
    }
}
