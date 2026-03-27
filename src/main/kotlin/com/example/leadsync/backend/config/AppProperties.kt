package com.example.leadsync.backend.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "leadsync")
data class AppProperties(
    val jwtSecret: String,
    val tokenTtlSeconds: Long,
    val databaseUrl: String?,
    val databasePath: String,
)
