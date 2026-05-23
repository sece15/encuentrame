package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.encuentrameColors
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.ViewModelProvider
import com.example.data.database.AppDatabase
import com.example.data.repository.PetRepository
import com.example.ui.theme.AuraRadius
import com.example.ui.theme.AuraSpacing
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.screens.*
import com.example.ui.viewmodel.PetViewModel
import com.example.ui.viewmodel.PetViewModelFactory
import com.example.ui.components.NeobrutalistContainer

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Mantener la pantalla del celular encendida sin apagarse ni entrar en modo descanso
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        
        // Initialize Room DB & repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = PetRepository(database.petDao())
        
        // Initialize SharedPreferences for secure local session storage (like MMKV / AsyncStorage)
        val sharedPreferences = applicationContext.getSharedPreferences("encuentrame_session", android.content.Context.MODE_PRIVATE)
        
        // Create ViewModel through simple Factory initializer
        val viewModel: PetViewModel = ViewModelProvider(
            this,
            PetViewModelFactory(repository, sharedPreferences)
        )[PetViewModel::class.java]

        enableEdgeToEdge()
        setContent {
            val isDark by viewModel.isDarkTheme.collectAsState()
            MyApplicationTheme(darkTheme = isDark) {
                MainShell(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MainShell(viewModel: PetViewModel) {
    var currentTab by remember { mutableIntStateOf(0) }
    var selectedPetIdForChat by remember { mutableStateOf<Int?>(null) }
    
    val pushMsg by viewModel.pushNotification.collectAsState()
    val pdfReport by viewModel.pdfReportReady.collectAsState()
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()

    // Slide down push notification automatically after 5 seconds to prevent block
    LaunchedEffect(pushMsg) {
        if (pushMsg != null) {
            kotlinx.coroutines.delay(5000)
            viewModel.clearPushNotification()
        }
    }

    if (!isLoggedIn) {
        AuthScreen(viewModel = viewModel)
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
        
        // Push Alert Overlay (Simulating advanced geofenced alarms)
        AnimatedVisibility(
            visible = pushMsg != null,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(100f)
                .statusBarsPadding()
                .padding(AuraSpacing.Medium)
        ) {
            pushMsg?.let { msg ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .clickable { viewModel.clearPushNotification() }
                        .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(AuraRadius.Large)),
                    shape = RoundedCornerShape(AuraRadius.Large),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(AuraSpacing.Medium),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.NotificationsActive, contentDescription = "", tint = MaterialTheme.colorScheme.onPrimary)
                        }
                        
                        Spacer(modifier = Modifier.width(AuraSpacing.Medium))
                        
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ALERTA EN TIEMPO REAL ENCUÉNTRAME",
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        IconButton(onClick = { viewModel.clearPushNotification() }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar")
                        }
                    }
                }
            }
        }

        // PDF flyer inspector dialog overlay
        if (pdfReport != null) {
            AlertDialog(
                onDismissRequest = { viewModel.clearPdfReport() },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = "", tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(AuraSpacing.Compact))
                        Text(
                            text = "Folleto PDF de Búsqueda Listo",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.6f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(AuraSpacing.Compact)
                    ) {
                        Text(
                            text = "Fichero PDF certificado encriptadamente listo para descargar e imprimir en locales.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.encuentrameColors.mutedText
                        )
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.dp, MaterialTheme.colorScheme.outline)
                                .padding(AuraSpacing.Medium)
                        ) {
                            Text(
                                text = pdfReport!!,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 10.sp
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.clearPdfReport() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Cerrar / Imprimir", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        // Main Scaffold Layout
        Scaffold(
            bottomBar = {
                val isKeyboardVisible = WindowInsets.ime.getBottom(androidx.compose.ui.platform.LocalDensity.current) > 0
                if (!isKeyboardVisible) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                            .testTag("app_bottom_nav_bar"),
                        contentAlignment = Alignment.Center
                    ) {
                        NeobrutalistContainer(
                            modifier = Modifier.fillMaxWidth(0.95f),
                            backgroundColor = MaterialTheme.colorScheme.primary, // Brand color (Coral)
                            shadowColor = MaterialTheme.colorScheme.onBackground,
                            shadowOffset = 4.dp,
                            cornerRadius = AuraRadius.Pill,
                            borderWidth = 3.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                val items = listOf(
                                    Triple(0, Icons.Default.Pets, "nav_item_swipe"),
                                    Triple(1, Icons.Default.Map, "nav_item_map"),
                                    Triple(2, Icons.Default.Chat, "nav_item_chat"),
                                    Triple(3, Icons.Default.MilitaryTech, "nav_item_rewards"),
                                    Triple(4, Icons.Default.Security, "nav_item_security")
                                )
                                
                                items.forEach { (index, icon, tag) ->
                                    val isSelected = currentTab == index
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            // Selected state: capsule with border and background highlight (Yellow/Amber)
                                            Box(
                                                modifier = Modifier
                                                    .height(42.dp)
                                                    .fillMaxWidth(0.85f)
                                                    .background(
                                                        color = MaterialTheme.colorScheme.tertiary, // Yellow/Amber
                                                        shape = RoundedCornerShape(AuraRadius.Pill)
                                                    )
                                                    .border(
                                                        width = 2.5.dp,
                                                        color = MaterialTheme.colorScheme.onBackground,
                                                        shape = RoundedCornerShape(AuraRadius.Pill)
                                                    )
                                                    .clickable { currentTab = index }
                                                    .testTag(tag),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = icon,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onBackground,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                        } else {
                                            // Unselected state: plain icon with no background
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clickable { currentTab = index }
                                                    .testTag(tag),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = icon,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            val isKeyboardVisible = WindowInsets.ime.getBottom(androidx.compose.ui.platform.LocalDensity.current) > 0
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = innerPadding.calculateTopPadding(),
                        bottom = if (isKeyboardVisible) 0.dp else innerPadding.calculateBottomPadding()
                    )
            ) {
                when (currentTab) {
                    0 -> SwipeScreen(
                        viewModel = viewModel,
                        onNavigateToChat = { petId ->
                            selectedPetIdForChat = petId
                            currentTab = 2 // Transition to Chat tab (index 2 now!)
                        }
                    )
                    1 -> MapScreen(viewModel = viewModel)
                    2 -> ChatScreen(viewModel = viewModel, initialPetId = selectedPetIdForChat)
                    3 -> RewardsScreen(viewModel = viewModel)
                    4 -> VerificationScreen(viewModel = viewModel)
                }
            }
        }
    }
}
}
