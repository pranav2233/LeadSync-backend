package com.example.leadsync.backend

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class LeadSyncBackendApplication

fun main(args: Array<String>) {
    runApplication<LeadSyncBackendApplication>(*args)
}
