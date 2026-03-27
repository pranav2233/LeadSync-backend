package com.example.leadsync.backend.repository

import com.example.leadsync.backend.model.UserRecord
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.query
import org.springframework.jdbc.support.GeneratedKeyHolder
import org.springframework.stereotype.Repository
import java.sql.PreparedStatement

@Repository
class UserRepository(
    private val jdbcTemplate: JdbcTemplate,
) {
    fun findByEmail(email: String): UserRecord? {
        return jdbcTemplate.query(
            "SELECT id, email, password_hash FROM users WHERE email = ?",
            { rs, _ ->
                UserRecord(
                    id = rs.getLong("id"),
                    email = rs.getString("email"),
                    passwordHash = rs.getString("password_hash"),
                )
            },
            email.lowercase(),
        ).firstOrNull()
    }

    fun findById(id: Long): UserRecord? {
        return jdbcTemplate.query(
            "SELECT id, email, password_hash FROM users WHERE id = ?",
            { rs, _ ->
                UserRecord(
                    id = rs.getLong("id"),
                    email = rs.getString("email"),
                    passwordHash = rs.getString("password_hash"),
                )
            },
            id,
        ).firstOrNull()
    }

    fun create(email: String, passwordHash: String): UserRecord {
        val keyHolder = GeneratedKeyHolder()
        jdbcTemplate.update({ connection ->
            connection.prepareStatement(
                "INSERT INTO users(email, password_hash, created_at) VALUES (?, ?, ?)",
                PreparedStatement.RETURN_GENERATED_KEYS,
            ).apply {
                setString(1, email.lowercase())
                setString(2, passwordHash)
                setLong(3, System.currentTimeMillis())
            }
        }, keyHolder)

        val userId = keyHolder.key?.toLong()
            ?: error("Failed to create user.")
        return findById(userId) ?: error("Created user could not be loaded.")
    }
}
