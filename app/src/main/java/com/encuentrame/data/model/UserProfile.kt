package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1, // Single local active user profile
    val name: String = "Andrea Alvarado",
    val email: String = "andrealvaradocampos@gmail.com",
    val phone: String = "+51 987 654 321",
    val points: Int = 250, // Initial points
    val rankTitle: String = "Rescatista Bronce",
    val verificationStatus: String = "UNVERIFIED", // UNVERIFIED, PENDING_MFA, PENDING_SCAN, VERIFIED
    val mfaEnabled: Boolean = false,
    val securityEncryptionKey: String = "E2E_RSA_KEY_MOCK_4096_SHA256",
    val complianceAuditPassed: Boolean = true,
    val lastAuditTimestamp: Long = System.currentTimeMillis() - (3600 * 24 * 5 * 1000L), // 5 days ago
    val solvedReunions: Int = 1,
    val petsReported: Int = 1,
    val isDarkTheme: Boolean = false
)
