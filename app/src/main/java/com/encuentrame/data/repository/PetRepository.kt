package com.example.data.repository

import com.example.data.database.PetDao
import com.example.data.model.ChatMessage
import com.example.data.model.Pet
import com.example.data.model.UserProfile
import com.example.data.model.UserAccount
import com.example.data.model.PetStoreOrder
import kotlinx.coroutines.flow.Flow

class PetRepository(private val petDao: PetDao) {

    val allPets: Flow<List<Pet>> = petDao.getAllPets()
    
    val userProfile: Flow<UserProfile?> = petDao.getUserProfile()

    fun getUserAccount(email: String): Flow<UserAccount?> {
        return petDao.getUserAccount(email)
    }

    fun getAllUserAccounts(): Flow<List<UserAccount>> {
        return petDao.getAllUserAccounts()
    }

    suspend fun insertUserAccount(account: UserAccount) {
        petDao.insertUserAccount(account)
    }

    fun getOrdersForUser(userEmail: String): Flow<List<PetStoreOrder>> {
        return petDao.getOrdersForUser(userEmail)
    }

    suspend fun insertOrder(order: PetStoreOrder): Long {
        return petDao.insertOrder(order)
    }

    fun getPetById(id: Int): Flow<Pet?> {
        return petDao.getPetById(id)
    }

    fun getChatMessagesForPet(petId: Int): Flow<List<ChatMessage>> {
        return petDao.getChatMessagesForPet(petId)
    }

    suspend fun insertPet(pet: Pet): Long {
        return petDao.insertPet(pet)
    }

    suspend fun insertPets(pets: List<Pet>) {
        petDao.insertPets(pets)
    }

    suspend fun updatePet(pet: Pet) {
        petDao.updatePet(pet)
    }

    suspend fun deletePet(pet: Pet) {
        petDao.deletePet(pet)
    }

    suspend fun insertChatMessage(msg: ChatMessage): Long {
        return petDao.insertChatMessage(msg)
    }

    suspend fun insertUserProfile(profile: UserProfile) {
        petDao.insertUserProfile(profile)
    }
}
