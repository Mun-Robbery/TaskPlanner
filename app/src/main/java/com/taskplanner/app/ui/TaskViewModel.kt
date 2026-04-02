package com.taskplanner.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.taskplanner.app.data.Task
import com.taskplanner.app.data.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskViewModel(private val repository: TaskRepository) : ViewModel() {
    val tasks: StateFlow<List<Task>> =
        repository.observeTasks().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList(),
        )

    private val _editorState = MutableStateFlow<TaskEditorState?>(null)
    val editorState: StateFlow<TaskEditorState?> = _editorState

    fun openNewTask() {
        _editorState.value = TaskEditorState(
            taskId = null,
            title = "",
            description = "",
            dueDateMillis = null,
            priority = Task.PRIORITY_NORMAL,
        )
    }

    fun openEdit(task: Task) {
        _editorState.value = TaskEditorState(
            taskId = task.id,
            title = task.title,
            description = task.description,
            dueDateMillis = task.dueDateMillis,
            priority = task.priority,
            isCompleted = task.isCompleted,
        )
    }

    fun dismissEditor() {
        _editorState.value = null
    }

    fun updateEditor(
        title: String? = null,
        description: String? = null,
        dueDateMillis: Long? = null,
        clearDueDate: Boolean = false,
        priority: Int? = null,
    ) {
        val current = _editorState.value ?: return
        _editorState.value = current.copy(
            title = title ?: current.title,
            description = description ?: current.description,
            dueDateMillis = when {
                clearDueDate -> null
                dueDateMillis != null -> dueDateMillis
                else -> current.dueDateMillis
            },
            priority = priority ?: current.priority,
        )
    }

    fun saveEditor() {
        val state = _editorState.value ?: return
        val title = state.title.trim()
        if (title.isEmpty()) return
        viewModelScope.launch {
            if (state.taskId == null) {
                repository.insert(
                    Task(
                        title = title,
                        description = state.description.trim(),
                        dueDateMillis = state.dueDateMillis,
                        priority = state.priority,
                    ),
                )
            } else {
                repository.update(
                    Task(
                        id = state.taskId,
                        title = title,
                        description = state.description.trim(),
                        dueDateMillis = state.dueDateMillis,
                        isCompleted = state.isCompleted,
                        priority = state.priority,
                    ),
                )
            }
            dismissEditor()
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch { repository.delete(task) }
    }

    fun toggleCompleted(task: Task) {
        viewModelScope.launch { repository.toggleCompleted(task) }
    }

    companion object {
        fun factory(repository: TaskRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return TaskViewModel(repository) as T
                }
            }
    }
}

data class TaskEditorState(
    val taskId: Long?,
    val title: String,
    val description: String,
    val dueDateMillis: Long?,
    val priority: Int,
    val isCompleted: Boolean = false,
)
