package com.example.taskcatalog

import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.jdbc.support.GeneratedKeyHolder
import org.springframework.stereotype.Repository
import java.sql.Statement
import java.time.LocalDateTime

@Repository
class TaskRepository(
    private val jdbcClient: JdbcClient,
    private val jdbcTemplate: JdbcTemplate
) {

    fun save(task: Task): Task {
        val now = LocalDateTime.now()
        val keyHolder = GeneratedKeyHolder()

        jdbcTemplate.update({ connection ->
            val ps = connection.prepareStatement(
                """
                INSERT INTO TASKS (title, description, status, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?)
                """.trimIndent(),
                Statement.RETURN_GENERATED_KEYS
            )
            ps.setString(1, task.title)
            ps.setString(2, task.description)
            ps.setString(3, task.status.name)
            ps.setTimestamp(4, java.sql.Timestamp.valueOf(now))
            ps.setTimestamp(5, java.sql.Timestamp.valueOf(now))
            ps
        }, keyHolder)

        val id = keyHolder.key?.toLong() ?: throw IllegalStateException("Failed to get generated ID")
        return task.copy(id = id, createdAt = now, updatedAt = now)
    }

    fun findById(id: Long): Task? {
        return try {
            jdbcClient.sql("SELECT * FROM TASKS WHERE id = ?")
                .param(1, id)
                .query { rs, _ ->
                    Task(
                        id = rs.getLong("id"),
                        title = rs.getString("title"),
                        description = rs.getString("description"),
                        status = TaskStatus.valueOf(rs.getString("status")),
                        createdAt = rs.getTimestamp("created_at").toLocalDateTime(),
                        updatedAt = rs.getTimestamp("updated_at").toLocalDateTime()
                    )
                }
                .single()
        } catch (e: Exception) {
            null
        }
    }

    fun findAll(page: Int, size: Int, status: TaskStatus?): List<Task> {
        var sql = "SELECT * FROM TASKS"
        val params = mutableListOf<Any>()

        if (status != null) {
            sql += " WHERE status = ?"
            params.add(status.name)
        }

        sql += " ORDER BY created_at DESC LIMIT ? OFFSET ?"
        params.add(size)
        params.add(page * size)

        return jdbcClient.sql(sql)
            .params(params)
            .query { rs, _ ->
                Task(
                    id = rs.getLong("id"),
                    title = rs.getString("title"),
                    description = rs.getString("description"),
                    status = TaskStatus.valueOf(rs.getString("status")),
                    createdAt = rs.getTimestamp("created_at").toLocalDateTime(),
                    updatedAt = rs.getTimestamp("updated_at").toLocalDateTime()
                )
            }
            .list()
    }

    fun count(status: TaskStatus?): Int {
        var sql = "SELECT COUNT(*) FROM TASKS"
        val params = mutableListOf<Any>()

        if (status != null) {
            sql += " WHERE status = ?"
            params.add(status.name)
        }

        return jdbcClient.sql(sql)
            .params(params)
            .query { rs, _ -> rs.getInt(1) }
            .single()
    }

    fun updateStatus(id: Long, status: TaskStatus): Int {
        val now = LocalDateTime.now()
        return jdbcClient.sql("""
            UPDATE TASKS SET status = ?, updated_at = ? WHERE id = ?
        """.trimIndent())
            .param(1, status.name)
            .param(2, now)
            .param(3, id)
            .update()
    }

    fun deleteById(id: Long): Int {
        return jdbcClient.sql("DELETE FROM TASKS WHERE id = ?")
            .param(1, id)
            .update()
    }
}
