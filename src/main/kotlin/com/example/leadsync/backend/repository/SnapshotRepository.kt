package com.example.leadsync.backend.repository

import com.example.leadsync.backend.model.SnapshotPayload
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository

@Repository
class SnapshotRepository(
    private val jdbcTemplate: JdbcTemplate,
) {
    private val objectMapper = jacksonObjectMapper()

    fun findByUserId(userId: Long): StoredSnapshot? {
        return jdbcTemplate.query(
            "SELECT snapshot_json, updated_at FROM snapshots WHERE user_id = ?",
            { rs, _ ->
                StoredSnapshot(
                    snapshot = objectMapper.readValue(rs.getString("snapshot_json")),
                    updatedAt = rs.getLong("updated_at"),
                )
            },
            userId,
        ).firstOrNull()
    }

    fun upsert(userId: Long, snapshot: SnapshotPayload, updatedAt: Long): StoredSnapshot {
        jdbcTemplate.update(
            """
            INSERT INTO snapshots(user_id, snapshot_json, updated_at)
            VALUES (?, ?, ?)
            ON CONFLICT(user_id) DO UPDATE SET
                snapshot_json = excluded.snapshot_json,
                updated_at = excluded.updated_at
            """.trimIndent(),
            userId,
            objectMapper.writeValueAsString(snapshot),
            updatedAt,
        )
        return StoredSnapshot(snapshot = snapshot, updatedAt = updatedAt)
    }
}

data class StoredSnapshot(
    val snapshot: SnapshotPayload,
    val updatedAt: Long,
)
