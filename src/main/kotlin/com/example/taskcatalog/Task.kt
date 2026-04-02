package com.example.taskcatalog

import java.time.LocalDateTime

data class Task(
    val id: Long? = null,
    val title: String,
    val description: String? = null,
    val status: TaskStatus,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

enum class TaskStatus {
    NEW,
    IN_PROGRESS,
    DONE,
    CANCELLED
}
