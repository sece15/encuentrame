package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.encuentrameColors
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Pet
import com.example.ui.theme.AuraRadius
import com.example.ui.theme.AuraSpacing
import com.example.ui.viewmodel.PetViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.unit.Dp

@Composable
fun NeobrutalistContainer(
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    shadowColor: Color = MaterialTheme.colorScheme.onBackground,
    shadowOffset: Dp = 6.dp,
    cornerRadius: Dp = AuraRadius.Card,
    borderWidth: Dp = 3.dp,
    fillMaxSize: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .padding(bottom = shadowOffset, end = shadowOffset)
    ) {
        // 3D Solid Shadow Layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset, y = shadowOffset)
                .background(shadowColor, RoundedCornerShape(cornerRadius))
        )
        // Foreground Content Container
        Box(
            modifier = Modifier
                .then(if (fillMaxSize) Modifier.fillMaxSize() else Modifier)
                .background(backgroundColor, RoundedCornerShape(cornerRadius))
                .border(borderWidth, shadowColor, RoundedCornerShape(cornerRadius))
                .clip(RoundedCornerShape(cornerRadius)),
            content = content
        )
    }
}

@Composable
fun NeobrutalistButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.primary,
    shadowColor: Color = MaterialTheme.colorScheme.onBackground,
    shadowOffset: Dp = 5.dp,
    cornerRadius: Dp = AuraRadius.Pill,
    borderWidth: Dp = 3.dp,
    enabled: Boolean = true,
    fillMaxSize: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val animatedOffsetX by animateDpAsState(
        targetValue = if (isPressed) shadowOffset else 0.dp,
        animationSpec = tween(80)
    )
    val animatedOffsetY by animateDpAsState(
        targetValue = if (isPressed) shadowOffset else 0.dp,
        animationSpec = tween(80)
    )

    Box(
        modifier = modifier
            .padding(bottom = shadowOffset, end = shadowOffset)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
    ) {
        // Static 3D Shadow Layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset, y = shadowOffset)
                .background(if (enabled) shadowColor else shadowColor.copy(alpha = 0.5f), RoundedCornerShape(cornerRadius))
        )
        // Bouncing/Translating Foreground Layer
        Box(
            modifier = Modifier
                .then(if (fillMaxSize) Modifier.fillMaxSize() else Modifier)
                .offset(x = animatedOffsetX, y = animatedOffsetY)
                .background(
                    color = if (enabled) backgroundColor else MaterialTheme.encuentrameColors.disabledSurface,
                    shape = RoundedCornerShape(cornerRadius)
                )
                .border(
                    width = borderWidth,
                    color = shadowColor,
                    shape = RoundedCornerShape(cornerRadius)
                )
                .clip(RoundedCornerShape(cornerRadius))
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                content()
            }
        }
    }
}

@Composable
fun DetailChip(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(backgroundColor, RoundedCornerShape(12.dp))
            .border(2.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .background(Color.White.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                    .border(1.5.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = label,
                    fontSize = 8.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = value,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun DetailChipMini(
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(backgroundColor, RoundedCornerShape(8.dp))
            .border(1.5.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(10.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = value,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SwipePetCard(
    pet: Pet,
    viewModel: PetViewModel,
    offsetX: Float,
    onOffsetXChange: (Float) -> Unit,
    coroutineScope: CoroutineScope,
    onNavigateToChat: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentOffsetX by rememberUpdatedState(offsetX)

    NeobrutalistContainer(
        modifier = modifier
            .fillMaxWidth(0.95f)
            .offset { IntOffset(offsetX.roundToInt(), 0) }
            .graphicsLayer {
                rotationZ = offsetX / 25f
                alpha = (1f - (kotlin.math.abs(offsetX) / 1000f)).coerceIn(0.5f, 1f)
            }
            .pointerInput(pet.id) {
                detectDragGestures(
                    onDragEnd = {
                        val activeOffset = currentOffsetX
                        if (activeOffset > 250f) {
                            coroutineScope.launch {
                                val anim = Animatable(activeOffset)
                                anim.animateTo(1000f, tween(200))
                                onOffsetXChange(0f)
                                viewModel.addPoints(30)
                                viewModel.triggerSimulatedPush("🚨 ALERTA GEOCERCANA: Has reportado avistamiento de '${pet.name}'. Se notificó a la comunidad en un radio de 3 km. +30 pts!")
                                viewModel.currentSwipeIndex.value += 1
                            }
                        } else if (activeOffset < -250f) {
                            coroutineScope.launch {
                                val anim = Animatable(activeOffset)
                                anim.animateTo(-1000f, tween(200))
                                onOffsetXChange(0f)
                                viewModel.currentSwipeIndex.value += 1
                            }
                        } else {
                            coroutineScope.launch {
                                val anim = Animatable(activeOffset)
                                anim.animateTo(0f, tween(200))
                                onOffsetXChange(0f)
                            }
                        }
                    },
                    onDragCancel = {
                        coroutineScope.launch {
                            onOffsetXChange(0f)
                        }
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        onOffsetXChange(currentOffsetX + dragAmount.x)
                    }
                )
            },
        cornerRadius = AuraRadius.Card,
        borderWidth = 3.dp,
        shadowColor = MaterialTheme.colorScheme.primary, // Naranja del botón Coordinar
        shadowOffset = 6.dp,
        fillMaxSize = true
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Background Image covering 100% of the card
            PetAvatar(
                species = pet.species,
                breed = pet.breed,
                imageType = pet.imageType,
                modifier = Modifier.fillMaxSize()
            )

            // Dark underlay gradient for readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.5f)
                            ),
                            startY = 300f
                        )
                    )
            )

            // Floating Badges at the top
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AuraSpacing.Medium),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (pet.isUrgent) {
                    NeobrutalistContainer(
                        cornerRadius = AuraRadius.Pill,
                        borderWidth = 2.dp,
                        shadowOffset = 2.dp,
                        backgroundColor = MaterialTheme.encuentrameColors.urgentRed
                    ) {
                        Text(
                            text = "🚨 URGENTE",
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = AuraSpacing.Medium, vertical = AuraSpacing.Tiny)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                if (pet.isVerified) {
                    NeobrutalistContainer(
                        cornerRadius = AuraRadius.Pill,
                        borderWidth = 2.dp,
                        shadowOffset = 2.dp,
                        backgroundColor = MaterialTheme.colorScheme.secondary
                    ) {
                        Text(
                            text = "✅ VERIFICADO",
                            color = MaterialTheme.colorScheme.onSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = AuraSpacing.Medium, vertical = AuraSpacing.Tiny)
                        )
                    }
                }
            }

            // Bottom Floating Details Container
            NeobrutalistContainer(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(AuraSpacing.Medium)
                    .fillMaxWidth(),
                backgroundColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                shadowOffset = 4.dp,
                borderWidth = 2.5.dp,
                cornerRadius = AuraRadius.Card
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AuraSpacing.Medium)
                ) {
                    // First Row: Name and Date
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = pet.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = pet.dateLost,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    // Second Row: Location
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Ubicación",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = pet.lostLocation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(AuraSpacing.Compact))

                    // Third Row: DetailChipsMini (Edad, Raza, Recompensa)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AuraSpacing.Tiny)
                    ) {
                        DetailChipMini(
                            value = pet.age,
                            icon = Icons.Default.CalendarToday,
                            backgroundColor = Color(0xFFFFF2F2),
                            modifier = Modifier.weight(1f)
                        )
                        DetailChipMini(
                            value = pet.breed,
                            icon = Icons.Default.Pets,
                            backgroundColor = Color(0xFFFFF9F2),
                            modifier = Modifier.weight(1.2f)
                        )
                        DetailChipMini(
                            value = "$${pet.rewardPoints}",
                            icon = Icons.Default.AttachMoney,
                            backgroundColor = Color(0xFFF9F2FF),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(AuraSpacing.Compact))

                    // Action Row: PDF and Share
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NeobrutalistButton(
                            onClick = { viewModel.generatePdfReport(pet) },
                            backgroundColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                            cornerRadius = AuraRadius.Pill,
                            borderWidth = 1.5.dp,
                            shadowOffset = 2.dp,
                            contentPadding = PaddingValues(horizontal = AuraSpacing.Medium, vertical = AuraSpacing.Tiny)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = "Descargar PDF",
                                modifier = Modifier.size(12.dp),
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Folleto PDF",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(AuraSpacing.Compact),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Compartir:",
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Compartir redes",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable {
                                        viewModel.addPoints(10)
                                        viewModel.triggerSimulatedPush("Difusión compartida en Instagram y WhatsApp. ¡Suma +10 pts!")
                                    }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyDeckView(
    viewModel: PetViewModel,
    onReportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    NeobrutalistContainer(
        modifier = modifier.fillMaxWidth(0.95f),
        cornerRadius = AuraRadius.Card,
        shadowOffset = 6.dp,
        fillMaxSize = true
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(AuraSpacing.ExtraLarge)
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                    .border(2.dp, MaterialTheme.colorScheme.onBackground, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🐕‍🦺",
                    fontSize = 40.sp
                )
            }

            Spacer(modifier = Modifier.height(AuraSpacing.Medium))

            Text(
                text = "¡Al día, detective! 🕵️‍♂️",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(AuraSpacing.Compact))

            Text(
                text = "Has revisado todas las alertas de patitas perdidas a tu alrededor. ¡Eres un héroe increíble!",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(AuraSpacing.Large))

            NeobrutalistButton(
                onClick = { viewModel.currentSwipeIndex.value = 0 },
                backgroundColor = MaterialTheme.colorScheme.secondary,
                cornerRadius = AuraRadius.Pill,
                shadowOffset = 4.dp
            ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reiniciar", tint = MaterialTheme.colorScheme.onSecondary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Revisar de nuevo", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondary)
            }

            Spacer(modifier = Modifier.height(AuraSpacing.Compact))

            NeobrutalistButton(
                onClick = onReportClick,
                backgroundColor = MaterialTheme.colorScheme.primary,
                cornerRadius = AuraRadius.Pill,
                shadowOffset = 4.dp
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Reportar", tint = MaterialTheme.colorScheme.onPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Reportar Mascota 📢", fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}

@Composable
fun ReportLostPetDialog(
    showDialog: Boolean,
    onDismiss: () -> Unit,
    viewModel: PetViewModel
) {
    if (!showDialog) return

    var name by remember { mutableStateOf("") }
    var species by remember { mutableStateOf("Perro") }
    var breed by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Macho") }
    var age by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var reward by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(AuraRadius.Card),
        title = {
            Text(
                text = "Reportar Mascota 📢",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.6f)
                    .imePadding()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(AuraSpacing.Medium)
            ) {
                Text(
                    text = "Su reporte activará alertas geocercanas 🚨 en tiempo real y coordinará con rescatistas encriptadamente 🔐.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre de la mascota 🐾") },
                    shape = RoundedCornerShape(AuraRadius.Medium),
                    modifier = Modifier.fillMaxWidth().testTag("input_name")
                )

                // Species toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Especie: ", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    RadioButton(selected = species == "Perro", onClick = { species = "Perro" })
                    Text("Perro 🐶 ")
                    RadioButton(selected = species == "Gato", onClick = { species = "Gato" })
                    Text("Gato 🐱 ")
                }

                OutlinedTextField(
                    value = breed,
                    onValueChange = { breed = it },
                    label = { Text("Raza (ej: Husky, Siamés, Mestizo)") },
                    shape = RoundedCornerShape(AuraRadius.Medium),
                    modifier = Modifier.fillMaxWidth().testTag("input_breed")
                )

                OutlinedTextField(
                    value = age,
                    onValueChange = { age = it },
                    label = { Text("Edad aproximada (ej: 2 años, 6 meses)") },
                    shape = RoundedCornerShape(AuraRadius.Medium),
                    modifier = Modifier.fillMaxWidth().testTag("input_age")
                )

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Lugar de extravío 📍") },
                    shape = RoundedCornerShape(AuraRadius.Medium),
                    modifier = Modifier.fillMaxWidth().testTag("input_location")
                )

                OutlinedTextField(
                    value = reward,
                    onValueChange = { reward = it },
                    label = { Text("Recompensa en USD ($) 🎁") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(AuraRadius.Medium),
                    modifier = Modifier.fillMaxWidth().testTag("input_reward")
                )

                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("Detalles / Características especiales ✨") },
                    minLines = 3,
                    shape = RoundedCornerShape(AuraRadius.Medium),
                    modifier = Modifier.fillMaxWidth().testTag("input_details")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalReward = reward.toIntOrNull() ?: 100
                    val finalBreed = if (breed.isBlank()) "Mestizo" else breed
                    val finalAge = if (age.isBlank()) "Desconocida" else age
                    val finalLocation = if (location.isBlank()) "Parque Kennedy" else location
                    viewModel.reportLostPet(
                        name = if (name.isBlank()) "Desconocido" else name,
                        species = species,
                        breed = finalBreed,
                        gender = gender,
                        age = finalAge,
                        location = finalLocation,
                        reward = finalReward,
                        details = details,
                        imageUrl = if (species == "Perro") "husky" else "persian"
                    )
                    onDismiss()
                },
                shape = RoundedCornerShape(AuraRadius.Pill),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Publicar Alerta 🚨", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(AuraRadius.Pill)
            ) {
                Text("Cancelar", fontWeight = FontWeight.Bold)
            }
        }
    )
}
