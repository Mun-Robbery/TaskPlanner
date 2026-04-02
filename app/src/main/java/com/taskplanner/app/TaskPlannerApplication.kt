package com.taskplanner.app

import android.app.Application
import com.taskplanner.app.data.TaskDatabase

class TaskPlannerApplication : Application() {
    val database by lazy { TaskDatabase.getInstance(this) }
}
