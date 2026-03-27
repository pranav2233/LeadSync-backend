package com.example.leadsync.backend.controller

import com.example.leadsync.backend.model.SnapshotRequest
import com.example.leadsync.backend.model.SnapshotResponse
import com.example.leadsync.backend.service.AuthService
import com.example.leadsync.backend.service.SyncService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/sync")
class SyncController(
    private val authService: AuthService,
    private val syncService: SyncService,
) {
    @GetMapping("/snapshot")
    fun getSnapshot(
        @RequestHeader("Authorization", required = false) authorizationHeader: String?,
    ): SnapshotResponse {
        val user = authService.requireUser(authorizationHeader)
        return syncService.getSnapshot(user.id)
    }

    @PutMapping("/snapshot")
    fun putSnapshot(
        @RequestHeader("Authorization", required = false) authorizationHeader: String?,
        @RequestBody request: SnapshotRequest,
    ): SnapshotResponse {
        val user = authService.requireUser(authorizationHeader)
        return syncService.putSnapshot(user.id, request.snapshot)
    }
}
