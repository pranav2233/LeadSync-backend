package com.example.leadsync.backend.model

data class PersonPayload(
    val id: Long,
    val name: String,
    val roleTitle: String,
    val team: String,
    val personType: String,
    val notes: String,
    val createdAt: Long,
)

data class MeetingPayload(
    val id: Long,
    val personId: Long,
    val interactionType: String,
    val scheduledAt: Long,
    val agenda: String,
    val progressSummary: String,
    val feedback: String,
    val createdAt: Long,
)

data class ActionItemPayload(
    val id: Long,
    val meetingId: Long,
    val title: String,
    val owner: String,
    val dueAt: Long? = null,
    val status: String,
    val notes: String,
    val createdAt: Long,
)

data class SnapshotPayload(
    val people: List<PersonPayload>,
    val meetings: List<MeetingPayload>,
    val actionItems: List<ActionItemPayload>,
)

data class SnapshotRequest(
    val snapshot: SnapshotPayload,
)

data class SnapshotResponse(
    val snapshot: SnapshotPayload? = null,
    val updatedAt: Long? = null,
)
