package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pet_store_orders")
data class PetStoreOrder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userEmail: String,
    val productName: String,
    val pricePaid: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "ENTREGADO"
)
