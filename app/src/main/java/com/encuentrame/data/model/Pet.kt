package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "pets")
@kotlinx.serialization.Serializable
data class Pet(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val breed: String,
    val species: String, // "Perro", "Gato", "Otro"
    val gender: String,  // "Macho", "Hembra"
    val age: String,     // e.g., "2 años", "6 meses"
    val lostLocation: String,
    val lat: Double,
    val lon: Double,
    val imageType: String, // e.g. "husky", "golden", "persian", "siamese", "pug", "beagle", "tabby"
    val rewardPoints: Int,
    val status: String, // "LOST", "FOUND", "REUNITED"
    val dateLost: String,
    val details: String,
    val contactPhone: String,
    val isVerified: Boolean = false, // verified rescuer / report
    val isUrgent: Boolean = false,
    val dateAdded: Long = System.currentTimeMillis()
) : Serializable
