package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatMessage
import com.example.data.model.Pet
import com.example.ui.theme.AuraRadius
import com.example.ui.components.NeobrutalistButton
import com.example.ui.theme.AuraSpacing
import com.example.ui.viewmodel.PetViewModel
import kotlinx.coroutines.launch

@Composable
fun ChatScreen(
    viewModel: PetViewModel,
    initialPetId: Int?,
    modifier: Modifier = Modifier
) {
    val pets by viewModel.petsState.collectAsState()
    val activePets = pets.filter { it.status == "LOST" || it.status == "FOUND" }
    
    var selectedPetId by remember { mutableStateOf(initialPetId ?: activePets.firstOrNull()?.id ?: 1) }
    val currentPet = pets.find { it.id == selectedPetId }
    
    val messages by viewModel.getMessagesForPet(selectedPetId).collectAsState(initial = emptyList())
    var textValue by remember { mutableStateOf("") }
    
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    
    // Auto Scroll to last chat message
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        // Left Column: Active Rescue Chats List
        Column(
            modifier = Modifier
                .width(100.dp)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(0.dp))
                .padding(vertical = AuraSpacing.Medium),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AuraSpacing.Medium)
        ) {
            Text(
                text = "🐾 Chats",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
            
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AuraSpacing.Compact)
            ) {
                items(activePets) { pet ->
                    val isSelected = pet.id == selectedPetId
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                else MaterialTheme.colorScheme.background
                            )
                            .border(
                                2.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.encuentrameColors.disabledSurface.copy(alpha = 0.2f),
                                CircleShape
                            )
                            .clickable {
                                selectedPetId = pet.id
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = pet.name.take(3).uppercase(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Right Column: Active Conversation
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            if (currentPet != null) {
                // Chat items
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = AuraSpacing.Medium, vertical = AuraSpacing.Tiny),
                    verticalArrangement = Arrangement.spacedBy(AuraSpacing.Compact)
                ) {
                    items(messages) { msg ->
                        val isMe = msg.senderName.contains("Andrea")
                        
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(0.85f),
                                horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
                            ) {
                                // Author details
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                                ) {
                                    Text(
                                        text = msg.senderName,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                    if (msg.senderVerified) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Default.Verified,
                                            contentDescription = "Identidad Verificada",
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(10.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(2.dp))

                                // Bubble
                                Box(
                                    modifier = Modifier
                                        .clip(
                                            RoundedCornerShape(
                                                topStart = if (isMe) AuraRadius.Large else 4.dp,
                                                topEnd = if (isMe) 4.dp else AuraRadius.Large,
                                                bottomStart = AuraRadius.Large,
                                                bottomEnd = AuraRadius.Large
                                            )
                                        )
                                        .background(
                                            if (isMe) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .border(
                                            1.dp,
                                            if (isMe) Color.Transparent else MaterialTheme.colorScheme.outlineVariant,
                                            RoundedCornerShape(
                                                topStart = if (isMe) AuraRadius.Large else 4.dp,
                                                topEnd = if (isMe) 4.dp else AuraRadius.Large,
                                                bottomStart = AuraRadius.Large,
                                                bottomEnd = AuraRadius.Large
                                            )
                                        )
                                        .padding(horizontal = AuraSpacing.Medium, vertical = AuraSpacing.Compact)
                                ) {
                                    Text(
                                        text = msg.message,
                                        color = if (isMe) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 13.sp,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }

                                // Encryption signature metadata label
                                Text(
                                    text = "Encriptado • AES-GCM",
                                    fontSize = 8.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }
                }

                // Chat input bar with secure aesthetics
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(start = AuraSpacing.Medium, end = AuraSpacing.Medium, top = AuraSpacing.Medium, bottom = AuraSpacing.Compact),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AuraSpacing.Compact)
                ) {
                    OutlinedTextField(
                        value = textValue,
                        onValueChange = { textValue = it },
                        placeholder = { Text("Escribe un mensaje", fontSize = 13.sp) },
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input_field"),
                        maxLines = 2,
                        shape = RoundedCornerShape(AuraRadius.Pill),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.onBackground,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onBackground,
                            focusedTextColor = MaterialTheme.colorScheme.onBackground,
                            unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                            focusedLeadingIconColor = MaterialTheme.colorScheme.onBackground,
                            unfocusedLeadingIconColor = MaterialTheme.colorScheme.onBackground,
                            focusedTrailingIconColor = MaterialTheme.colorScheme.onBackground,
                            unfocusedTrailingIconColor = MaterialTheme.colorScheme.onBackground,
                            focusedLabelColor = MaterialTheme.colorScheme.onBackground,
                            unfocusedLabelColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )

                    NeobrutalistButton(
                        onClick = {
                            if (textValue.isNotBlank()) {
                                viewModel.sendChatMessage(selectedPetId, textValue)
                                textValue = ""
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chat_send_button"),
                        backgroundColor = MaterialTheme.colorScheme.primary,
                        cornerRadius = 50.dp,
                        shadowOffset = 3.dp,
                        fillMaxSize = true,
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Send, contentDescription = "Enviar", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }

            } else {
                // Empty state if no pets exist for rescue
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.ChatBubbleOutline, contentDescription = "Sin chat", modifier = Modifier.size(48.dp), tint = MaterialTheme.encuentrameColors.mutedText)
                        Spacer(modifier = Modifier.height(AuraSpacing.Medium))
                        Text("No hay conversaciones activas", style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }
    }
}
