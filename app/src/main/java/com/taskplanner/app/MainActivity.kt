package com.taskplanner.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.taskplanner.app.data.TaskRepository
import com.taskplanner.app.ui.TaskListScreen
import com.taskplanner.app.ui.TaskViewModel
import com.taskplanner.app.ui.theme.TaskPlannerTheme

class MainActivity : ComponentActivity() {
    private val viewModel: TaskViewModel by viewModels {
        val app = application as TaskPlannerApplication
        val repository = TaskRepository(app.database.taskDao())
        TaskViewModel.factory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TaskPlannerTheme {
                TaskListScreen(viewModel = viewModel)
            }
        }
    }
}
