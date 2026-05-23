package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Pet
import com.example.ui.theme.AuraRadius
import com.example.ui.theme.AuraSpacing
import com.example.ui.viewmodel.PetViewModel

@Composable
fun AdminScreen(
    viewModel: PetViewModel,
    modifier: Modifier = Modifier
) {
    val pets by viewModel.petsState.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(AuraSpacing.Medium),
        verticalArrangement = Arrangement.spacedBy(AuraSpacing.Medium)
    ) {
        // Core Admin Info banner
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Modulo Administrativo",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Moderación central y soporte de la red",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = "Admin Area",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }

        // Active database count metrics
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AuraSpacing.Medium)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(AuraRadius.Card),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(AuraSpacing.Medium)) {
                        Text("Mascotas Registradas", fontSize = 11.sp, color = MaterialTheme.encuentrameColors.mutedText)
                        Text(pets.size.toString(), style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Bold)
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(AuraRadius.Card),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(AuraSpacing.Medium)) {
                        Text("Casos Urgentes", fontSize = 11.sp, color = MaterialTheme.encuentrameColors.mutedText)
                        Text(
                            pets.count { it.isUrgent }.toString(),
                            style = MaterialTheme.typography.displayLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.encuentrameColors.urgentRed
                        )
                    }
                }
            }
        }

        // List Header
        item {
            Text(
                text = "Moderación de Reportes de Mascotas",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Interactive listed pets
        items(pets) { pet ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(AuraRadius.Card)),
                shape = RoundedCornerShape(AuraRadius.Card),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(AuraSpacing.Medium)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Caso #${pet.id}: ${pet.name}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Raza: ${pet.breed} • Estado: ${pet.status}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.encuentrameColors.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Danger delete button
                        IconButton(
                            onClick = { viewModel.adminDeletePet(pet) },
                            modifier = Modifier
                                .background(MaterialTheme.encuentrameColors.urgentRed.copy(alpha = 0.1f), CircleShape)
                                .testTag("admin_delete_pet_${pet.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Borrar caso",
                                tint = MaterialTheme.encuentrameColors.urgentRed,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(AuraSpacing.Compact))

                    // Moderative interaction switches
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AuraSpacing.Compact)
                    ) {
                        // Toggle Verify Switch button
                        Button(
                            onClick = { viewModel.adminToggleVerifyPet(pet) },
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .testTag("admin_toggle_verify_${pet.id}"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (pet.isVerified) MaterialTheme.colorScheme.secondary
                                else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (pet.isVerified) MaterialTheme.colorScheme.onSecondary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(AuraRadius.Pill),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(
                                imageVector = if (pet.isVerified) Icons.Default.Shield else Icons.Default.ShieldMoon,
                                contentDescription = "",
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (pet.isVerified) "Verificado" else "Verificar",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Toggle Urgent Switch button
                        Button(
                            onClick = { viewModel.adminToggleUrgentPet(pet) },
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .testTag("admin_toggle_urgent_${pet.id}"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (pet.isUrgent) MaterialTheme.encuentrameColors.urgentRed
                                else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (pet.isUrgent) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(AuraRadius.Pill),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(
                                imageVector = if (pet.isUrgent) Icons.Default.Warning else Icons.Default.ErrorOutline,
                                contentDescription = "",
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (pet.isUrgent) "🚨 Urgente" else "Priorizar",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
