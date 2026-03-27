package com.example.leadsync.backend.service

import com.example.leadsync.backend.model.SnapshotPayload
import com.example.leadsync.backend.model.SnapshotResponse
import com.example.leadsync.backend.repository.SnapshotRepository
import org.springframework.stereotype.Service

@Service
class SyncService(
    private val snapshotRepository: SnapshotRepository,
) {
    fun getSnapshot(userId: Long): SnapshotResponse {
        val stored = snapshotRepository.findByUserId(userId)
            ?: return SnapshotResponse(snapshot = null, updatedAt = null)
        return SnapshotResponse(
            snapshot = stored.snapshot,
            updatedAt = stored.updatedAt,
        )
    }

    fun putSnapshot(userId: Long, snapshot: SnapshotPayload): SnapshotResponse {
        val updatedAt = System.currentTimeMillis()
        val stored = snapshotRepository.upsert(
            userId = userId,
            snapshot = snapshot,
            updatedAt = updatedAt,
        )
        return SnapshotResponse(
            snapshot = stored.snapshot,
            updatedAt = stored.updatedAt,
        )
    }
}
