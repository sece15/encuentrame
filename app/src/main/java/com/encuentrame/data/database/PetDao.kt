package com.example.data.database

import androidx.room.*
import com.example.data.model.ChatMessage
import com.example.data.model.Pet
import com.example.data.model.UserProfile
import com.example.data.model.UserAccount
import com.example.data.model.PetStoreOrder
import kotlinx.coroutines.flow.Flow

@Dao
interface PetDao {

    // --- USER ACCOUNTS ---
    @Query("SELECT * FROM user_accounts WHERE email = :email LIMIT 1")
    fun getUserAccount(email: String): Flow<UserAccount?>

    @Query("SELECT * FROM user_accounts")
    fun getAllUserAccounts(): Flow<List<UserAccount>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserAccount(account: UserAccount)

    // --- PET STORE ORDERS ---
    @Query("SELECT * FROM pet_store_orders WHERE userEmail = :userEmail ORDER BY timestamp DESC")
    fun getOrdersForUser(userEmail: String): Flow<List<PetStoreOrder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: PetStoreOrder): Long

    // --- LOST PETS ---
    @Query("SELECT * FROM pets ORDER BY dateAdded DESC")
    fun getAllPets(): Flow<List<Pet>>

    @Query("SELECT * FROM pets WHERE id = :petId LIMIT 1")
    fun getPetById(petId: Int): Flow<Pet?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPet(pet: Pet): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPets(pets: List<Pet>)

    @Update
    suspend fun updatePet(pet: Pet)

    @Delete
    suspend fun deletePet(pet: Pet)

    // --- ENCRYPTED COORDINATION CHATS ---
    @Query("SELECT * FROM chat_messages WHERE petId = :petId ORDER BY timestamp ASC")
    fun getChatMessagesForPet(petId: Int): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(msg: ChatMessage): Long

    // --- CRYPTO SECURE USER PROFILE & POINTS ---
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)
}
