package com.example.taskcatalog

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*
import reactor.test.StepVerifier
import java.time.LocalDateTime

class TaskServiceTest {

    private lateinit var taskRepository: TaskRepository
    private lateinit var taskService: TaskService

    @BeforeEach
    fun setUp() {
        taskRepository = mock(TaskRepository::class.java)
        taskService = TaskService(taskRepository)
    }

    @Test
    fun `createTask should save and return task`() {
        val title = "Test Task"
        val description = "Test Description"
        val expectedTask = Task(
            id = 1L,
            title = title,
            description = description,
            status = TaskStatus.NEW,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )

        `when`(taskRepository.save(any())).thenReturn(expectedTask)

        val result = taskService.createTask(title, description)

        StepVerifier.create(result)
            .expectNextMatches { task ->
                task.title == title && task.status == TaskStatus.NEW
            }
            .verifyComplete()

        verify(taskRepository, times(1)).save(any())
    }

    @Test
    fun `getTaskById should return task when exists`() {
        val taskId = 1L
        val expectedTask = Task(
            id = taskId,
            title = "Test",
            description = null,
            status = TaskStatus.NEW,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )

        `when`(taskRepository.findById(taskId)).thenReturn(expectedTask)

        val result = taskService.getTaskById(taskId)

        StepVerifier.create(result)
            .expectNext(expectedTask)
            .verifyComplete()
    }

    @Test
    fun `getTaskById should return empty when task not found`() {
        val taskId = 999L

        `when`(taskRepository.findById(taskId)).thenReturn(null)

        val result = taskService.getTaskById(taskId)

        StepVerifier.create(result)
            .verifyComplete()
    }

    @Test
    fun `updateTaskStatus should update and return task`() {
        val taskId = 1L
        val newStatus = TaskStatus.IN_PROGRESS
        val updatedTask = Task(
            id = taskId,
            title = "Test",
            description = null,
            status = newStatus,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )

        `when`(taskRepository.updateStatus(taskId, newStatus)).thenReturn(1)
        `when`(taskRepository.findById(taskId)).thenReturn(updatedTask)

        val result = taskService.updateTaskStatus(taskId, newStatus)

        StepVerifier.create(result)
            .expectNext(updatedTask)
            .verifyComplete()
    }

    @Test
    fun `updateTaskStatus should return empty when task not found`() {
        val taskId = 999L
        val newStatus = TaskStatus.IN_PROGRESS

        `when`(taskRepository.updateStatus(taskId, newStatus)).thenReturn(0)

        val result = taskService.updateTaskStatus(taskId, newStatus)

        StepVerifier.create(result)
            .verifyComplete()
    }

    @Test
    fun `deleteTask should delete task`() {
        val taskId = 1L

        `when`(taskRepository.deleteById(taskId)).thenReturn(1)

        val result = taskService.deleteTask(taskId)

        StepVerifier.create(result)
            .verifyComplete()

        verify(taskRepository, times(1)).deleteById(taskId)
    }

    @Test
    fun `getAllTasks should return paginated response`() {
        val page = 0
        val size = 10
        val status = TaskStatus.NEW
        val tasks = listOf(
            Task(
                id = 1L,
                title = "Task 1",
                description = null,
                status = TaskStatus.NEW,
                createdAt = LocalDateTime.now(),
                updatedAt = LocalDateTime.now()
            )
        )
        val total = 1

        `when`(taskRepository.findAll(page, size, status)).thenReturn(tasks)
        `when`(taskRepository.count(status)).thenReturn(total)

        val result = taskService.getAllTasks(page, size, status)

        StepVerifier.create(result)
            .expectNextMatches { response ->
                val content = response["content"] as List<*>
                content.size == 1 && response["totalPages"] == 1
            }
            .verifyComplete()
    }
}
