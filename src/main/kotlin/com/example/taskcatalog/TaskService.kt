package com.example.taskcatalog

import org.springframework.stereotype.Service
import reactor.core.publisher.Mono
import java.time.LocalDateTime

@Service
class TaskService(private val taskRepository: TaskRepository) {

    fun createTask(title: String, description: String?): Mono<Task> {
        val task = Task(
            title = title,
            description = description,
            status = TaskStatus.NEW,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        return Mono.just(taskRepository.save(task))
    }

    fun getTaskById(id: Long): Mono<Task> {
        val task = taskRepository.findById(id)
        return if (task != null) Mono.just(task)
        else Mono.empty()
    }

    fun getAllTasks(page: Int, size: Int, status: TaskStatus?): Mono<Map<String, Any>> {
        val tasks = taskRepository.findAll(page, size, status)
        val total = taskRepository.count(status)
        val totalPages = if (size > 0) (total + size - 1) / size else 0

        val response = mapOf(
            "content" to tasks,
            "page" to page,
            "size" to size,
            "totalElements" to total,
            "totalPages" to totalPages
        )
        return Mono.just(response)
    }

    fun updateTaskStatus(id: Long, status: TaskStatus): Mono<Task> {
        val updated = taskRepository.updateStatus(id, status)
        return if (updated > 0) getTaskById(id)
        else Mono.empty()
    }

    fun deleteTask(id: Long): Mono<Void> {
        taskRepository.deleteById(id)
        return Mono.empty()
    }
}
