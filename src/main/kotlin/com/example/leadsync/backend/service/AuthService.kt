package com.example.leadsync.backend.service

import com.example.leadsync.backend.model.AuthRequest
import com.example.leadsync.backend.model.AuthResponse
import com.example.leadsync.backend.model.UserRecord
import com.example.leadsync.backend.repository.UserRepository
import com.example.leadsync.backend.security.TokenService
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val tokenService: TokenService,
) {
    private val passwordEncoder = BCryptPasswordEncoder()

    fun register(request: AuthRequest): AuthResponse {
        if (userRepository.findByEmail(request.email) != null) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists.")
        }

        val user = userRepository.create(
            email = request.email.trim().lowercase(),
            passwordHash = passwordEncoder.encode(request.password),
        )
        return user.toAuthResponse()
    }

    fun login(request: AuthRequest): AuthResponse {
        val user = userRepository.findByEmail(request.email.trim().lowercase())
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password.")

        if (!passwordEncoder.matches(request.password, user.passwordHash)) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password.")
        }

        return user.toAuthResponse()
    }

    fun requireUser(authorizationHeader: String?): UserRecord {
        val token = extractToken(authorizationHeader)
        val claims = try {
            tokenService.parse(token)
        } catch (_: Exception) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid access token.")
        }
        val userId = claims.subject?.toLongOrNull()
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid access token.")
        return userRepository.findById(userId)
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found.")
    }

    private fun extractToken(authorizationHeader: String?): String {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing bearer token.")
        }
        return authorizationHeader.removePrefix("Bearer ").trim()
    }

    private fun UserRecord.toAuthResponse(): AuthResponse {
        return AuthResponse(
            accessToken = tokenService.createAccessToken(this),
            email = email,
        )
    }
}
