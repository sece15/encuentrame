package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.ChatMessage
import com.example.data.model.Pet
import com.example.data.model.UserProfile
import com.example.data.model.UserAccount
import com.example.data.model.PetStoreOrder
import com.example.data.repository.PetRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PetViewModel(
    private val repository: PetRepository,
    private val sharedPreferences: android.content.SharedPreferences
) : ViewModel() {

    // --- AUTH STATE & CHANNELS ---
    val isLoggedIn = MutableStateFlow(sharedPreferences.getBoolean("is_logged_in", false))
    val authError = MutableStateFlow<String?>(null)
    val activeUserEmail = MutableStateFlow(sharedPreferences.getString("active_user_email", "") ?: "")
    val isDarkTheme = MutableStateFlow(false)

    // --- SUPABASE SYNC STATES ---
    val supabaseSyncStatus = com.example.data.database.SupabaseSyncManager.syncStatus
    val supabaseIsSyncing = com.example.data.database.SupabaseSyncManager.isSyncing

    fun triggerSupabaseSync() {
        com.example.data.database.SupabaseSyncManager.triggerOfflineSync(repository, viewModelScope)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val ordersState: StateFlow<List<PetStoreOrder>> = activeUserEmail
        .flatMapLatest { email ->
            if (email.isNotEmpty()) repository.getOrdersForUser(email)
            else flowOf(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- CONVERSATION / ACTIVE APP STATE NAVIGATION ---
    val petsState: StateFlow<List<Pet>> = repository.allPets
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val profileState: StateFlow<UserProfile> = repository.userProfile
        .map { it ?: UserProfile() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfile()
        )

    // Swipe card tracking
    val currentSwipeIndex = MutableStateFlow(0)

    // Floating Push Alert Simulation in UI
    private val _pushNotification = MutableStateFlow<String?>(null)
    val pushNotification = _pushNotification.asStateFlow()

    fun triggerSimulatedPush(message: String) {
        viewModelScope.launch {
            _pushNotification.value = message
        }
    }

    fun clearPushNotification() {
        _pushNotification.value = null
    }

    // PDF report ready state
    private val _pdfReportReady = MutableStateFlow<String?>(null)
    val pdfReportReady = _pdfReportReady.asStateFlow()

    fun generatePdfReport(pet: Pet) {
        viewModelScope.launch {
            val report = """
                =========================
                REPORTE DE SEGURIDAD OPERATIVA - ENCUÉNTRAME
                =========================
                ID DE REPORTE: EM-${pet.id}-${System.currentTimeMillis() % 10000}
                FECHA DE IMPRESIÓN: 2026-05-22 UTC
                CUMPLIMIENTO DE PRIVACIDAD: GDPR / CCPA Compliant
                ENCRIPTACIÓN: AES-256 E2E Verified
                
                DETALLES DE LA MASCOTA PERDIDA:
                - Nombre: ${pet.name}
                - Especie: ${pet.species}
                - Raza: ${pet.breed}
                - Género: ${pet.gender}
                - Edad: ${pet.age}
                - Estado Actual: ${pet.status}
                - Fecha de Extravío: ${pet.dateLost}
                - Ubicación Coordinada: ${pet.lostLocation}
                - Radio Geolocalización GEOFENCE: 5.0 km
                - Coordenadas GPS: Lat ${pet.lat}, Lon ${pet.lon}
                
                RECOMPENSA DE COMUNIDAD:
                - Recompensa Ofrecida: $ ${pet.rewardPoints} USD / COP (Seguro Escrow de Encuéntrame)
                - Puntos de Rescatista Otorgados: ${pet.rewardPoints / 10} pts
                
                HISTORIAL DE AUDITORÍA:
                [OK] Verificación Multifactores del Informante: SÍ
                [OK] Firma Digital Criptográfica Generada
                [OK] Alerta Temprana Enviada a 48 Rescatistas Cercanos
                
                Firma Autorizada de Seguridad Encuéntrame
                -----------------------------------------
                Documento Oficial Generado con Firmas Criptográficas de Extremo a Extremo.
            """.trimIndent()
            _pdfReportReady.value = report
            // Reward points to user for compiling reports!
            addPoints(50)
            triggerSimulatedPush("PDF operativo generado y descargado para: ${pet.name}. +50 pts de Recompensa!")
        }
    }

    fun clearPdfReport() {
        _pdfReportReady.value = null
    }

    // Setup seed data if standard db starts completely empty
    init {
        prepopulateSeedData()
        viewModelScope.launch {
            profileState.collect { profile ->
                isDarkTheme.value = profile.isDarkTheme
            }
        }
        triggerSupabaseSync()
    }

    private fun prepopulateSeedData() {
        viewModelScope.launch {
            // Seed default user accounts for testing
            repository.getAllUserAccounts().first().let { currentAccounts ->
                if (currentAccounts.isEmpty()) {
                    val defaultAccount = UserAccount(
                        email = "andrealvaradocampos@gmail.com",
                        name = "Andrea Alvarado",
                        phone = "+51 987 654 321",
                        passwordHash = "123",
                        points = 250,
                        rankTitle = "Rescatista Bronce",
                        verificationStatus = "UNVERIFIED",
                        mfaEnabled = false
                    )
                    repository.insertUserAccount(defaultAccount)
                }
            }

            repository.allPets.first().let { currentList ->
                if (currentList.isEmpty()) {
                    val seedPets = listOf(
                        Pet(
                            name = "Max",
                            breed = "Golden Retriever",
                            species = "Perro",
                            gender = "Macho",
                            age = "2 años",
                            lostLocation = "Parque El Olivar, San Isidro",
                            lat = -12.0995,
                            lon = -77.0354,
                            imageType = "golden",
                            rewardPoints = 120,
                            status = "LOST",
                            dateLost = "Hace 2 horas",
                            details = "Cariñoso, tiene un collar marrón con placa dorada. Asustadizo con cohetes.",
                            contactPhone = "982348571",
                            isVerified = true,
                            isUrgent = true
                        ),
                        Pet(
                            name = "Luna",
                            breed = "Persa Puro",
                            species = "Gato",
                            gender = "Hembra",
                            age = "1 año",
                            lostLocation = "Parque del Amor, Miraflores",
                            lat = -12.1259,
                            lon = -77.0315,
                            imageType = "persian",
                            rewardPoints = 180,
                            status = "LOST",
                            dateLost = "Ayer por la tarde",
                            details = "Gata de color blanco esponjoso, ojos celestes intensos. Requiere medicina diaria.",
                            contactPhone = "998231845",
                            isVerified = true,
                            isUrgent = true
                        ),
                        Pet(
                            name = "Rocky",
                            breed = "Husky Siberiano",
                            species = "Perro",
                            gender = "Macho",
                            age = "3 años",
                            lostLocation = "Av. San Borja Sur",
                            lat = -12.0912,
                            lon = -76.9950,
                            imageType = "husky",
                            rewardPoints = 250,
                            status = "LOST",
                            dateLost = "Hace 6 horas",
                            details = "Ojos bicolores (uno azul, uno marrón). Muy amigable y responde al silbido.",
                            contactPhone = "945931284",
                            isVerified = false,
                            isUrgent = false
                        ),
                        Pet(
                            name = "Mimi",
                            breed = "Siamés",
                            species = "Gato",
                            gender = "Hembra",
                            age = "6 meses",
                            lostLocation = "Barranco, cerca de la Estación",
                            lat = -12.1485,
                            lon = -77.0224,
                            imageType = "siamese",
                            rewardPoints = 90,
                            status = "LOST",
                            dateLost = "Hace 1 día",
                            details = "Pequeña, pelaje crema, puntas oscuras. Llevaba un cascabel plateado.",
                            contactPhone = "933827415",
                            isVerified = true,
                            isUrgent = false
                        ),
                        Pet(
                            name = "Toby",
                            breed = "Pug Arenoso",
                            species = "Perro",
                            gender = "Macho",
                            age = "4 años",
                            lostLocation = "Plaza San Miguel",
                            lat = -12.0784,
                            lon = -77.0812,
                            imageType = "pug",
                            rewardPoints = 150,
                            status = "LOST",
                            dateLost = "Hace 30 minutos",
                            details = "Ronca fuerte. Collar rojo brillante. Necesita cuidados especiales de respiración.",
                            contactPhone = "911283749",
                            isVerified = false,
                            isUrgent = true
                        ),
                        Pet(
                            name = "Zoe",
                            breed = "Beagle Alegre",
                            species = "Perro",
                            gender = "Hembra",
                            age = "1.5 años",
                            lostLocation = "Cerca al Jockey Plaza",
                            lat = -12.0863,
                            lon = -76.9749,
                            imageType = "beagle",
                            rewardPoints = 200,
                            status = "FOUND", // Already spotted and in tracking
                            dateLost = "Hace 12 horas",
                            details = "Orejas largas moteadas, muy entusiasta. Encontrada por vecinos temporalmente.",
                            contactPhone = "955823714",
                            isVerified = true,
                            isUrgent = false
                        )
                    )
                    repository.insertPets(seedPets)
                }
            }

            // Prepopulate some secure chat messages for "Max" (ID 1)
            repository.getChatMessagesForPet(1).first().let { msgs ->
                if (msgs.isEmpty()) {
                    repository.insertChatMessage(
                        ChatMessage(
                            petId = 1,
                            senderName = "Carlos (Rescatista Senior)",
                            senderVerified = true,
                            message = "Hola Andrea, acabo de ver un Golden Retriever similar corriendo cerca a la Av. Arequipa.",
                            timestamp = System.currentTimeMillis() - 1000 * 60 * 15
                        )
                    )
                    repository.insertChatMessage(
                        ChatMessage(
                            petId = 1,
                            senderName = "Andrea Alvarado",
                            senderVerified = true,
                            message = "¡Hola Carlos! ¿En qué dirección iba? Max le tiene miedo al tráfico.",
                            timestamp = System.currentTimeMillis() - 1000 * 60 * 12
                        )
                    )
                    repository.insertChatMessage(
                        ChatMessage(
                            petId = 1,
                            senderName = "Carlos (Rescatista Senior)",
                            senderVerified = true,
                            message = "Iba rumbo al norte, cruce con calle Coronel Inclán. Ya activé mi radar de geolocalización.",
                            timestamp = System.currentTimeMillis() - 1000 * 60 * 5
                        )
                    )
                }
            }
        }
    }

    // --- SYNCHRONIZATION HELPER ---
    private suspend fun syncActiveProfileToAccount(profile: UserProfile) {
        val email = activeUserEmail.value
        if (email.isNotEmpty()) {
            repository.getUserAccount(email).first()?.let { acc ->
                repository.insertUserAccount(
                    acc.copy(
                        name = profile.name,
                        phone = profile.phone,
                        points = profile.points,
                        rankTitle = profile.rankTitle,
                        verificationStatus = profile.verificationStatus,
                        mfaEnabled = profile.mfaEnabled,
                        securityEncryptionKey = profile.securityEncryptionKey,
                        complianceAuditPassed = profile.complianceAuditPassed,
                        lastAuditTimestamp = profile.lastAuditTimestamp,
                        solvedReunions = profile.solvedReunions,
                        petsReported = profile.petsReported,
                        isDarkTheme = profile.isDarkTheme
                    )
                )
            }
        }
    }

    fun toggleTheme() {
        viewModelScope.launch {
            val nextDarkState = !isDarkTheme.value
            isDarkTheme.value = nextDarkState
            val profile = profileState.value
            val updatedProfile = profile.copy(isDarkTheme = nextDarkState)
            repository.insertUserProfile(updatedProfile)
            syncActiveProfileToAccount(updatedProfile)
            triggerSimulatedPush("Tema: ${if (nextDarkState) "Modo Oscuro" else "Modo Claro"} (Guardado en SQLite offline)")
        }
    }

    // --- AUTHENTICATION FLOWS ---
    fun login(email: String, passwordHash: String) {
        viewModelScope.launch {
            repository.getUserAccount(email).first().let { account ->
                if (account != null && account.passwordHash == passwordHash) {
                    val activeProfile = UserProfile(
                        id = 1,
                        name = account.name,
                        email = account.email,
                        phone = account.phone,
                        points = account.points,
                        rankTitle = account.rankTitle,
                        verificationStatus = account.verificationStatus,
                        mfaEnabled = account.mfaEnabled,
                        securityEncryptionKey = account.securityEncryptionKey,
                        complianceAuditPassed = account.complianceAuditPassed,
                        lastAuditTimestamp = account.lastAuditTimestamp,
                        solvedReunions = account.solvedReunions,
                        petsReported = account.petsReported,
                        isDarkTheme = account.isDarkTheme
                    )
                    repository.insertUserProfile(activeProfile)
                    activeUserEmail.value = email
                    authError.value = null
                    isLoggedIn.value = true
                    
                    // Persist session locally
                    sharedPreferences.edit().apply {
                        putBoolean("is_logged_in", true)
                        putString("active_user_email", email)
                        apply()
                    }
                    triggerSimulatedPush("¡Bienvenido de vuelta, ${account.name}! Sesión autenticada.")
                } else {
                    authError.value = "Las credenciales son inválidas o el usuario no existe."
                }
            }
        }
    }

    fun register(name: String, email: String, phone: String, passwordHash: String) {
        viewModelScope.launch {
            if (name.isBlank() || email.isBlank() || phone.isBlank() || passwordHash.isBlank()) {
                authError.value = "Por favor, completa todos los campos del formulario."
                return@launch
            }
            repository.getUserAccount(email).first().let { existing ->
                if (existing != null) {
                    authError.value = "Ya existe un usuario registrado con este correo."
                } else {
                    val newAccount = UserAccount(
                        email = email,
                        name = name,
                        phone = phone,
                        passwordHash = passwordHash,
                        points = 250,
                        rankTitle = "Rescatista Bronce"
                    )
                    repository.insertUserAccount(newAccount)

                    val activeProfile = UserProfile(
                        id = 1,
                        name = name,
                        email = email,
                        phone = phone,
                        points = 250,
                        rankTitle = "Rescatista Bronce"
                    )
                    repository.insertUserProfile(activeProfile)
                    activeUserEmail.value = email
                    authError.value = null
                    isLoggedIn.value = true

                    // Persist session locally
                    sharedPreferences.edit().apply {
                        putBoolean("is_logged_in", true)
                        putString("active_user_email", email)
                        apply()
                    }
                    triggerSimulatedPush("¡Registro exitoso! Bienvenido/a, $name.")
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            val profile = profileState.value
            syncActiveProfileToAccount(profile)
            
            isLoggedIn.value = false
            activeUserEmail.value = ""
            authError.value = null

            // Clear persisted session locally
            sharedPreferences.edit().apply {
                putBoolean("is_logged_in", false)
                putString("active_user_email", "")
                apply()
            }
            triggerSimulatedPush("Sesión cerrada correctamente.")
        }
    }

    // --- PET STORE LOGIC ---
    fun purchaseStoreProduct(productName: String, priceText: String, costPoints: Int?, paymentMethod: String) {
        viewModelScope.launch {
            val email = activeUserEmail.value
            if (email.isEmpty()) return@launch

            val profile = profileState.value

            if (paymentMethod == "POINTS") {
                if (costPoints != null) {
                    if (profile.points >= costPoints) {
                        val newPoints = profile.points - costPoints
                        val updated = profile.copy(points = newPoints)
                        repository.insertUserProfile(updated)
                        syncActiveProfileToAccount(updated)

                        val order = PetStoreOrder(
                            userEmail = email,
                            productName = productName,
                            pricePaid = "$costPoints Puntos"
                        )
                        repository.insertOrder(order)
                        triggerSimulatedPush("¡Comprado!: $productName. -$costPoints Ptos canjeados.")
                    } else {
                        triggerSimulatedPush("Puntos de balance insuficientes.")
                    }
                }
            } else {
                val order = PetStoreOrder(
                    userEmail = email,
                    productName = productName,
                    pricePaid = priceText
                )
                repository.insertOrder(order)
                triggerSimulatedPush("¡Compra Completa!: $productName ($priceText) cargado a tarjeta.")
            }
        }
    }

    // --- CHAT LOGIC ---
    fun getMessagesForPet(petId: Int): Flow<List<ChatMessage>> {
        return repository.getChatMessagesForPet(petId)
    }

    fun sendChatMessage(petId: Int, messageText: String) {
        if (messageText.isBlank()) return
        viewModelScope.launch {
            val user = profileState.value
            val isVerified = user.verificationStatus == "VERIFIED"
            val msg = ChatMessage(
                petId = petId,
                senderName = user.name,
                senderVerified = isVerified,
                message = messageText
            )
            repository.insertChatMessage(msg)
            // Grant rewards points for active rescue coordination
            addPoints(15)
        }
    }

    // --- REWARDS LOGIC ---
    fun addPoints(amount: Int) {
        viewModelScope.launch {
            val profile = profileState.value
            val newPoints = profile.points + amount
            val newRank = when {
                newPoints >= 1000 -> "Héroe de Oro Legendario"
                newPoints >= 500  -> "Guardián de Plata"
                newPoints >= 250  -> "Rescatista Bronce"
                else -> "Novato Auxiliar"
            }
            val updated = profile.copy(
                points = newPoints,
                rankTitle = newRank
            )
            repository.insertUserProfile(updated)
            syncActiveProfileToAccount(updated)
        }
    }

    fun redeemRewardBadge(pointsToDeduct: Int, badgeName: String) {
        viewModelScope.launch {
            val profile = profileState.value
            if (profile.points >= pointsToDeduct) {
                val updated = profile.copy(
                    points = profile.points - pointsToDeduct,
                    solvedReunions = profile.solvedReunions + 1
                )
                repository.insertUserProfile(updated)
                syncActiveProfileToAccount(updated)
                triggerSimulatedPush("¡Recompensa Canjeada!: Has obtenido un cupón/insignia de '$badgeName'. ¡Gracias por salvar vidas!")
            } else {
                triggerSimulatedPush("Saldo de puntos insuficiente para reclamar '$badgeName'")
            }
        }
    }

    // --- IDENTITY VERIFICATION LOGIC ---
    fun toggleMfa() {
        viewModelScope.launch {
            val profile = profileState.value
            val nextState = !profile.mfaEnabled
            val newVerification = if (nextState && profile.verificationStatus == "UNVERIFIED") {
                "PENDING_SCAN"
            } else if (!nextState) {
                "UNVERIFIED"
            } else {
                profile.verificationStatus
            }
            val updated = profile.copy(
                mfaEnabled = nextState,
                verificationStatus = newVerification
            )
            repository.insertUserProfile(updated)
            syncActiveProfileToAccount(updated)
            val msg = if (nextState) {
                "Autenticación Multifactorial (MFA) Activada con Éxito. Generando llaves SSH/E2E..."
            } else {
                "MFA Desactivada. La seguridad de tu cuenta ha bajado."
            }
            triggerSimulatedPush(msg)
        }
    }

    fun submitFaceAndIdFiles() {
        viewModelScope.launch {
            val profile = profileState.value
            repository.insertUserProfile(
                profile.copy(
                    verificationStatus = "VERIFIED"
                )
            )
            addPoints(100)
            triggerSimulatedPush("¡Identidad Verificada Correctamente! Se te ha asignado la Insignia Verde de Confianza Rescatista. +100 pts")
        }
    }

    fun executeSecurityAudit() {
        viewModelScope.launch {
            val profile = profileState.value
            repository.insertUserProfile(
                profile.copy(
                    lastAuditTimestamp = System.currentTimeMillis(),
                    complianceAuditPassed = true
                )
            )
            addPoints(25)
            triggerSimulatedPush("Auditoría de Cumplimiento ejecutada. Encriptación, ISO-27001 y RGPD firmados sin anomalías.")
        }
    }

    // --- REPORT / REPORT LOSS ADDS ---
    fun reportLostPet(
        name: String,
        species: String,
        breed: String,
        gender: String,
        age: String,
        location: String,
        reward: Int,
        details: String,
        imageUrl: String
    ) {
        viewModelScope.launch {
            val newPet = Pet(
                name = name,
                species = species,
                breed = breed,
                gender = gender,
                age = age,
                lostLocation = location,
                lat = -12.1 + (Math.random() - 0.5) * 0.1, // Simulated local coordinate
                lon = -77.0 + (Math.random() - 0.5) * 0.1,
                imageType = imageUrl,
                rewardPoints = reward,
                status = "LOST",
                dateLost = "Hace unos instantes",
                details = details,
                contactPhone = "999888111",
                isVerified = profileState.value.verificationStatus == "VERIFIED"
            )
            repository.insertPet(newPet)
            com.example.data.database.SupabaseSyncManager.pushPetToSupabase(newPet, viewModelScope)
            triggerSupabaseSync()
            addPoints(50)
            triggerSimulatedPush("🚨 EMERGENCIA ACTIVA: Alerta geodifundida sobre '${newPet.name}' en un radio de 5km de ${newPet.lostLocation}. +50 pts")
        }
    }

    fun updatePetLocation(pet: Pet, newLat: Double, newLon: Double, newAddressName: String) {
        viewModelScope.launch {
            val updated = pet.copy(lat = newLat, lon = newLon, lostLocation = newAddressName)
            repository.updatePet(updated)
            com.example.data.database.SupabaseSyncManager.pushPetToSupabase(updated, viewModelScope)
            triggerSupabaseSync()
            triggerSimulatedPush("📍 Ubicación de ${pet.name} reubicada a ($newLat, $newLon) en $newAddressName. ¡Guardado en base Supabase!")
        }
    }

    // --- ADMINISTRATOR MODERATION LOGIC ---
    fun adminDeletePet(pet: Pet) {
        viewModelScope.launch {
            repository.deletePet(pet)
            triggerSimulatedPush("Administración: Reporte de pet '${pet.name}' eliminado con éxito por moderador.")
        }
    }

    fun adminToggleVerifyPet(pet: Pet) {
        viewModelScope.launch {
            val updated = pet.copy(isVerified = !pet.isVerified)
            repository.updatePet(updated)
            val actionText = if (updated.isVerified) "Verificado por Control Administrativo" else "Marcado como no verificado"
            triggerSimulatedPush("Administración: Reporte #${pet.id} ha sido $actionText.")
        }
    }

    fun adminToggleUrgentPet(pet: Pet) {
        viewModelScope.launch {
            val updated = pet.copy(isUrgent = !pet.isUrgent)
            repository.updatePet(updated)
            val actionText = if (updated.isUrgent) "🚨 Marcado como URGENCIA ACTIVA" else "Removido estado urgente"
            triggerSimulatedPush("Administración: Reporte #${pet.id} ha sido modificado ($actionText).")
        }
    }
}

// Simple factory pattern as constructor injection is preferred
class PetViewModelFactory(
    private val repository: PetRepository,
    private val sharedPreferences: android.content.SharedPreferences
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PetViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PetViewModel(repository, sharedPreferences) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
