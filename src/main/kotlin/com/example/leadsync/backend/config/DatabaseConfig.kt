package com.example.leadsync.backend.config

import com.zaxxer.hikari.HikariDataSource
import jakarta.annotation.PostConstruct
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.jdbc.core.JdbcTemplate
import java.nio.file.Files
import java.nio.file.Path
import javax.sql.DataSource

@Configuration
@EnableConfigurationProperties(AppProperties::class)
class DatabaseConfig(
    private val appProperties: AppProperties,
) {
    @Bean
    fun dataSource(): DataSource {
        val databasePath = Path.of(appProperties.databasePath)
        databasePath.parent?.let { Files.createDirectories(it) }

        return HikariDataSource().apply {
            jdbcUrl = "jdbc:sqlite:${databasePath.toAbsolutePath()}"
            driverClassName = "org.sqlite.JDBC"
            maximumPoolSize = 1
            isAutoCommit = true
        }
    }

    @PostConstruct
    fun initializeSchema() {
        val jdbcTemplate = JdbcTemplate(dataSource())
        jdbcTemplate.execute(
            """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                email TEXT NOT NULL UNIQUE,
                password_hash TEXT NOT NULL,
                created_at INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        jdbcTemplate.execute(
            """
            CREATE TABLE IF NOT EXISTS snapshots (
                user_id INTEGER PRIMARY KEY,
                snapshot_json TEXT NOT NULL,
                updated_at INTEGER NOT NULL,
                FOREIGN KEY(user_id) REFERENCES users(id)
            )
            """.trimIndent(),
        )
    }
}
