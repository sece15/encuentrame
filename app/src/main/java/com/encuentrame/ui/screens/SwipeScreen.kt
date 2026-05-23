package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.data.model.Pet
import com.example.ui.components.*
import com.example.ui.theme.AuraRadius
import com.example.ui.theme.AuraSpacing
import com.example.ui.viewmodel.PetViewModel

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun SwipeScreen(
    viewModel: PetViewModel,
    onNavigateToChat: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val pets by viewModel.petsState.collectAsState()
    val currentIndex by viewModel.currentSwipeIndex.collectAsState()
    val isDark by viewModel.isDarkTheme.collectAsState()
    val borderBrown = if (isDark) Color(0xFF8A7E7C) else Color(0xFF3D2D29)
    var showReportDialog by remember { mutableStateOf(false) }
    var showCredentialsDialog by remember { mutableStateOf(false) }

    // Filter out only lost models or show all for rescue swiping
    val activePets = pets.filter { it.status == "LOST" }

    // Reusable credentials dialog component
    ApiCredentialsDialog(
        showDialog = showCredentialsDialog,
        onDismiss = { showCredentialsDialog = false }
    )

    // Reusable report dialog component
    ReportLostPetDialog(
        showDialog = showReportDialog,
        onDismiss = { showReportDialog = false },
        viewModel = viewModel
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(AuraSpacing.Medium)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Welcome Header (Only in Home Screen)
            val profile by viewModel.profileState.collectAsState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp), // More compact padding
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f))
                            .border(2.dp, borderBrown, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Usuario",
                            modifier = Modifier.size(24.dp),
                            tint = borderBrown
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(10.dp))
                    
                    Column {
                        Text(
                            text = "Bienvenido, 👋",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = profile.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                IconButton(
                    onClick = { viewModel.toggleTheme() },
                    modifier = Modifier.testTag("theme_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = if (isDark) "Modo Claro" else "Modo Oscuro",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp)) // Significantly compact spacer

            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Listo para rescatar",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.clickable { showReportDialog = true }
                ) {
                    Text(
                        text = "Reportar\nmascota perdida",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.End,
                        modifier = Modifier.padding(end = 6.dp)
                    )

                    NeobrutalistButton(
                        onClick = { showReportDialog = true },
                        modifier = Modifier
                            .testTag("report_fab")
                            .size(58.dp),
                        backgroundColor = MaterialTheme.colorScheme.primary, // Naranja igual que Coordinar
                        shadowColor = borderBrown,
                        cornerRadius = 50.dp,
                        shadowOffset = 4.dp,
                        contentPadding = PaddingValues(0.dp),
                        fillMaxSize = true
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Reportar extravío",
                            modifier = Modifier.size(28.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(AuraSpacing.Medium))

            if (currentIndex < activePets.size) {
                val pet = activePets[currentIndex]

                val coroutineScope = rememberCoroutineScope()
                var offsetX by remember { mutableStateOf(0f) }

                // Reusable Tinder-style swipeable pet card component
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    SwipePetCard(
                        pet = pet,
                        viewModel = viewModel,
                        offsetX = offsetX,
                        onOffsetXChange = { offsetX = it },
                        coroutineScope = coroutineScope,
                        onNavigateToChat = onNavigateToChat
                    )
                }

                Spacer(modifier = Modifier.height(AuraSpacing.Medium))

                // Action buttons styled with psychological Retention triggers and touch target spacing
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .padding(bottom = AuraSpacing.Medium),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Siguiente
                    NeobrutalistButton(
                        onClick = { viewModel.currentSwipeIndex.value += 1 },
                        modifier = Modifier
                            .size(58.dp)
                            .testTag("dislike_button"),
                        backgroundColor = MaterialTheme.colorScheme.surface,
                        cornerRadius = 50.dp,
                        shadowOffset = 4.dp,
                        fillMaxSize = true,
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Siguiente", tint = MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(28.dp))
                    }

                    // Coordinar Rescate
                    NeobrutalistButton(
                        onClick = { onNavigateToChat(pet.id) },
                        modifier = Modifier
                            .height(58.dp)
                            .weight(1f)
                            .padding(horizontal = AuraSpacing.Medium)
                            .testTag("chat_coordinar_button"),
                        backgroundColor = MaterialTheme.colorScheme.primary,
                        cornerRadius = AuraRadius.Pill,
                        shadowOffset = 4.dp,
                        fillMaxSize = true,
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Chat, contentDescription = "Chatear", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(AuraSpacing.Compact))
                        Text("Coordinar", fontWeight = FontWeight.Black, fontSize = 14.sp, maxLines = 1, softWrap = false, color = MaterialTheme.colorScheme.onPrimary)
                    }

                    // He visto / Apoyar (Right swipe equivalent)
                    NeobrutalistButton(
                        onClick = {
                            viewModel.addPoints(30)
                            viewModel.triggerSimulatedPush("🚨 ALERTA GEOCERCANA: Has reportado avistamiento de '${pet.name}'. Se notificó a la comunidad en un radio de 3 km. +30 pts!")
                            viewModel.currentSwipeIndex.value += 1
                        },
                        modifier = Modifier
                            .size(58.dp)
                            .testTag("like_button"),
                        backgroundColor = MaterialTheme.colorScheme.secondary,
                        cornerRadius = 50.dp,
                        shadowOffset = 4.dp,
                        fillMaxSize = true,
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = "He visto / Reportar avistamiento", tint = MaterialTheme.colorScheme.onSecondary, modifier = Modifier.size(28.dp))
                    }
                }

            } else {
                // Reusable deck empty state component
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyDeckView(
                        viewModel = viewModel,
                        onReportClick = { showReportDialog = true }
                    )
                }
                Spacer(modifier = Modifier.height(AuraSpacing.Huge))
            }
        }
    }
}
