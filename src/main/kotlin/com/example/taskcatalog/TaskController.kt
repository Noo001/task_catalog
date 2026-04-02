package com.example.taskcatalog

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import reactor.core.publisher.Mono

@RestController
@RequestMapping("/api/tasks")
class TaskController(private val taskService: TaskService) {

    @PostMapping
    fun createTask(@Valid @RequestBody request: CreateTaskRequest): Mono<ResponseEntity<Task>> {
        return taskService.createTask(request.title, request.description)
            .map { ResponseEntity.status(HttpStatus.CREATED).body(it) }
    }

    @GetMapping("/{id}")
    fun getTaskById(@PathVariable id: Long): Mono<ResponseEntity<Task>> {
        return taskService.getTaskById(id)
            .map { ResponseEntity.ok(it) }
            .switchIfEmpty(Mono.just(ResponseEntity.notFound().build()))
    }

    @GetMapping
    fun getAllTasks(
        @RequestParam page: Int,
        @RequestParam size: Int,
        @RequestParam(required = false) status: TaskStatus?
    ): Mono<ResponseEntity<Map<String, Any>>> {
        return taskService.getAllTasks(page, size, status)
            .map { ResponseEntity.ok(it) }
    }

    @PatchMapping("/{id}/status")
    fun updateTaskStatus(
        @PathVariable id: Long,
        @RequestBody request: UpdateStatusRequest
    ): Mono<ResponseEntity<Task>> {
        return taskService.updateTaskStatus(id, request.status)
            .map { ResponseEntity.ok(it) }
            .switchIfEmpty(Mono.just(ResponseEntity.notFound().build()))
    }

    @DeleteMapping("/{id}")
    fun deleteTask(@PathVariable id: Long): Mono<ResponseEntity<Void>> {
        return taskService.deleteTask(id)
            .then(Mono.just(ResponseEntity.noContent().build()))
    }
}

data class CreateTaskRequest(
    @field:NotBlank(message = "Title is required")
    @field:Size(min = 3, max = 100, message = "Title must be between 3 and 100 characters")
    val title: String,
    val description: String? = null
)

data class UpdateStatusRequest(
    val status: TaskStatus
)
