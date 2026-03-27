package com.example.leadsync.backend.config

import com.zaxxer.hikari.HikariDataSource
import org.springframework.boot.ApplicationRunner
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.jdbc.core.JdbcTemplate
import java.net.URI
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
        val databaseUrl = appProperties.databaseUrl?.trim().orEmpty()
        return if (databaseUrl.isNotEmpty()) {
            postgresDataSource(databaseUrl)
        } else {
            sqliteDataSource()
        }
    }

    @Bean
    fun schemaInitializer(jdbcTemplate: JdbcTemplate, dataSource: DataSource) = ApplicationRunner {
        val databaseProductName = dataSource.connection.use { connection ->
            connection.metaData.databaseProductName
        }

        when (databaseProductName) {
            "PostgreSQL" -> initializePostgresSchema(jdbcTemplate)
            else -> initializeSqliteSchema(jdbcTemplate)
        }
    }

    private fun sqliteDataSource(): DataSource {
        val databasePath = Path.of(appProperties.databasePath)
        databasePath.parent?.let { Files.createDirectories(it) }

        return HikariDataSource().apply {
            jdbcUrl = "jdbc:sqlite:${databasePath.toAbsolutePath()}"
            driverClassName = "org.sqlite.JDBC"
            maximumPoolSize = 1
            isAutoCommit = true
        }
    }

    private fun postgresDataSource(databaseUrl: String): DataSource {
        val normalizedUrl = databaseUrl.removePrefix("jdbc:")
        val uri = URI(normalizedUrl)
        require(uri.scheme == "postgresql" || uri.scheme == "postgres") {
            "DATABASE_URL must use postgres:// or postgresql://"
        }

        val host = uri.host ?: error("DATABASE_URL is missing a host.")
        val port = if (uri.port == -1) 5432 else uri.port
        val databaseName = uri.path.removePrefix("/")
        require(databaseName.isNotBlank()) {
            "DATABASE_URL is missing a database name."
        }

        val userInfo = uri.userInfo?.split(":", limit = 2)
        val username = userInfo?.getOrNull(0)
        val password = userInfo?.getOrNull(1)
        val query = uri.rawQuery?.let { "?$it" }.orEmpty()

        return HikariDataSource().apply {
            jdbcUrl = "jdbc:postgresql://$host:$port/$databaseName$query"
            driverClassName = "org.postgresql.Driver"
            username?.let { this.username = it }
            password?.let { this.password = it }
            maximumPoolSize = 5
            isAutoCommit = true
        }
    }

    private fun initializeSqliteSchema(jdbcTemplate: JdbcTemplate) {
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

    private fun initializePostgresSchema(jdbcTemplate: JdbcTemplate) {
        jdbcTemplate.execute(
            """
            CREATE TABLE IF NOT EXISTS users (
                id BIGSERIAL PRIMARY KEY,
                email TEXT NOT NULL UNIQUE,
                password_hash TEXT NOT NULL,
                created_at BIGINT NOT NULL
            )
            """.trimIndent(),
        )
        jdbcTemplate.execute(
            """
            CREATE TABLE IF NOT EXISTS snapshots (
                user_id BIGINT PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
                snapshot_json TEXT NOT NULL,
                updated_at BIGINT NOT NULL
            )
            """.trimIndent(),
        )
    }
}
