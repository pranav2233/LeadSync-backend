package com.example.leadsync.backend.security

import com.example.leadsync.backend.config.AppProperties
import com.example.leadsync.backend.model.UserRecord
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.stereotype.Service
import java.nio.charset.StandardCharsets
import java.util.Date
import javax.crypto.SecretKey

@Service
class TokenService(
    appProperties: AppProperties,
) {
    private val secretKey: SecretKey = appProperties.jwtSecret
        .toByteArray(StandardCharsets.UTF_8)
        .also { secretBytes ->
            require(secretBytes.size >= 32) {
                "leadsync.jwt-secret must be at least 32 bytes for HS256."
            }
        }
        .let(Keys::hmacShaKeyFor)
    private val tokenTtlMillis = appProperties.tokenTtlSeconds * 1000

    fun createAccessToken(user: UserRecord): String {
        val now = System.currentTimeMillis()
        return Jwts.builder()
            .subject(user.id.toString())
            .claim("email", user.email)
            .issuedAt(Date(now))
            .expiration(Date(now + tokenTtlMillis))
            .signWith(secretKey)
            .compact()
    }

    fun parse(token: String): Claims {
        return Jwts.parser()
            .verifyWith(secretKey)
            .build()
            .parseSignedClaims(token)
            .payload
    }
}
