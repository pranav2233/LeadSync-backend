package com.example.leadsync.backend.model

data class UserRecord(
    val id: Long,
    val email: String,
    val passwordHash: String,
)
