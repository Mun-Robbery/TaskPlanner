package com.taskplanner.app.data

import kotlinx.coroutines.flow.Flow

class TaskRepository(private val dao: TaskDao) {
    fun observeTasks(): Flow<List<Task>> = dao.observeAll()

    fun observeTask(id: Long): Flow<Task?> = dao.observeById(id)

    suspend fun insert(task: Task): Long = dao.insert(task)

    suspend fun update(task: Task) = dao.update(task)

    suspend fun delete(task: Task) = dao.delete(task)

    suspend fun toggleCompleted(task: Task) {
        dao.update(task.copy(isCompleted = !task.isCompleted))
    }
}
