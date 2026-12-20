package com.example.taskmanager

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/** Максимальная длина названия задачи. */
const val MAX_TITLE_LENGTH = 50

/** Сохраняет список задач при повороте экрана. */
private val TasksSaver = listSaver<SnapshotStateList<Task>, String>(
    save = { list -> list.map { "${it.id}|${it.completed}|${it.title}" } },
    restore = { saved ->
        saved.map { line ->
            val parts = line.split("|", limit = 3)
            Task(
                id = parts[0].toInt(),
                title = parts[2],
                completed = parts[1].toBoolean()
            )
        }.toMutableStateList()
    }
)

@Composable
fun TaskScreen() {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var taskName by rememberSaveable { mutableStateOf("") }
    var hasError by rememberSaveable { mutableStateOf(false) }
    val tasks = rememberSaveable(saver = TasksSaver) {
        mutableStateListOf<Task>()
    }

    // 3.3. автоматический подсчёт выполненных и общего количества задач
    val completedCount = tasks.count { it.completed }

    fun showMessage(text: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(text)
        }
    }

    // 3.1. добавление задачи
    fun addTask() {
        val title = taskName.trim()
        if (title.isEmpty()) {
            // 3.1.1 + 3.1.2: запрет пустых задач и сообщение пользователю
            hasError = true
            showMessage("Нельзя добавить пустую задачу")
            return
        }
        val nextId = (tasks.maxOfOrNull { it.id } ?: 0) + 1
        tasks.add(Task(id = nextId, title = title))
        taskName = ""
        hasError = false
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .imePadding()
                .padding(16.dp)
        ) {
            Text(
                text = "Мои задачи",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 2.1.1. поле для ввода текста
            OutlinedTextField(
                value = taskName,
                onValueChange = { newValue ->
                    // 3.1.3. ограничение длины названия задачи
                    if (newValue.length <= MAX_TITLE_LENGTH) {
                        taskName = newValue
                        hasError = false
                    } else {
                        showMessage("Максимальная длина названия — $MAX_TITLE_LENGTH символов")
                    }
                },
                label = { Text("Введите задачу") },
                singleLine = true,
                isError = hasError,
                supportingText = {
                    Text(
                        if (hasError) "Название задачи не может быть пустым"
                        else "${taskName.length} / $MAX_TITLE_LENGTH"
                    )
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { addTask() }),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 2.1.2. кнопка с текстом
            Button(
                onClick = { addTask() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Добавить задачу")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2.1.5. итоговое количество задач
            Text(
                text = "Всего задач: ${tasks.size}",
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = "Выполнено: $completedCount из ${tasks.size}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (tasks.isEmpty()) {
                Text(
                    text = "Список пуст. Добавьте первую задачу.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 2.1.3. поле для отображения задач списком
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = tasks,
                    key = { it.id }
                ) { task ->
                    TaskItem(
                        task = task,
                        // 3.2. смена состояния новая / выполнено
                        onCheckedChange = { checked ->
                            val index = tasks.indexOfFirst { it.id == task.id }
                            if (index != -1) {
                                tasks[index] = task.copy(completed = checked)
                            }
                        },
                        // 3.5. запись в календарь телефона
                        onCalendar = { addTaskToCalendar(context, task) },
                        // 3.4. удаление задачи
                        onDelete = {
                            tasks.removeAll { it.id == task.id }
                        }
                    )
                }
            }
        }
    }
}

/** 2.1.4. Карточка задачи: флажок, текст, кнопки календаря и удаления. */
@Composable
fun TaskItem(
    task: Task,
    onCheckedChange: (Boolean) -> Unit,
    onCalendar: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.completed,
                onCheckedChange = onCheckedChange
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (task.completed) {
                        TextDecoration.LineThrough
                    } else {
                        TextDecoration.None
                    }
                )
                Text(
                    text = if (task.completed) "Выполнено" else "Новая",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onCalendar) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = "Добавить в календарь"
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Удалить задачу"
                )
            }
        }
    }
}
