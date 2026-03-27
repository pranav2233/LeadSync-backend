package com.example.leadsync.backend.model

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Size

data class AuthRequest(
    @field:Email
    val email: String,
    @field:Size(min = 8)
    val password: String,
)

data class AuthResponse(
    val accessToken: String,
    val email: String,
)
