package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_accounts")
data class UserAccount(
    @PrimaryKey val email: String,
    val name: String,
    val phone: String,
    val passwordHash: String,
    val points: Int = 250,
    val rankTitle: String = "Novato Auxiliar",
    val verificationStatus: String = "UNVERIFIED",
    val mfaEnabled: Boolean = false,
    val securityEncryptionKey: String = "E2E_RSA_KEY_MOCK_4096_SHA256",
    val complianceAuditPassed: Boolean = true,
    val lastAuditTimestamp: Long = System.currentTimeMillis() - (3600 * 24 * 5 * 1000L),
    val solvedReunions: Int = 0,
    val petsReported: Int = 0,
    val isDarkTheme: Boolean = false
)
