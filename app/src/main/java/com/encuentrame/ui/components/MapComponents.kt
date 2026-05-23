package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.encuentrameColors
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Pet
import com.example.ui.theme.AuraRadius
import com.example.ui.theme.AuraSpacing
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraPositionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun MapCameraControls(
    hasMaps: Boolean,
    scale: Float,
    onScaleChange: (Float) -> Unit,
    panOffset: Offset,
    onPanOffsetChange: (Offset) -> Unit,
    userLat: Double,
    userLon: Double,
    cameraPositionState: CameraPositionState,
    coroutineScope: CoroutineScope,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f), RoundedCornerShape(AuraRadius.Medium))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(AuraRadius.Medium))
            .padding(AuraSpacing.Compact),
        verticalArrangement = Arrangement.spacedBy(AuraSpacing.Compact),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Zoom In
        IconButton(
            onClick = {
                if (hasMaps) {
                    coroutineScope.launch {
                        cameraPositionState.animate(
                            com.google.android.gms.maps.CameraUpdateFactory.zoomTo(cameraPositionState.position.zoom + 1f)
                        )
                    }
                } else {
                    onScaleChange((scale * 1.25f).coerceIn(0.4f, 6.0f))
                }
            },
            modifier = Modifier.size(36.dp)
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Acercar", tint = MaterialTheme.colorScheme.primary)
        }
        
        Spacer(modifier = Modifier.height(1.dp).width(24.dp).background(MaterialTheme.colorScheme.outline))
        
        // Zoom Out
        IconButton(
            onClick = {
                if (hasMaps) {
                    coroutineScope.launch {
                        cameraPositionState.animate(
                            com.google.android.gms.maps.CameraUpdateFactory.zoomTo(cameraPositionState.position.zoom - 1f)
                        )
                    }
                } else {
                    onScaleChange((scale / 1.25f).coerceIn(0.4f, 6.0f))
                }
            },
            modifier = Modifier.size(36.dp)
        ) {
            Icon(imageVector = Icons.Default.Remove, contentDescription = "Alejar", tint = MaterialTheme.colorScheme.primary)
        }
        
        Spacer(modifier = Modifier.height(1.dp).width(24.dp).background(MaterialTheme.colorScheme.outline))
        
        // Recenter
        IconButton(
            onClick = {
                if (hasMaps) {
                    coroutineScope.launch {
                        cameraPositionState.animate(
                            com.google.android.gms.maps.CameraUpdateFactory.newLatLngZoom(LatLng(userLat, userLon), 15f)
                        )
                    }
                } else {
                    onScaleChange(1.0f)
                    onPanOffsetChange(Offset.Zero)
                }
            },
            modifier = Modifier.size(36.dp)
        ) {
            Icon(imageVector = Icons.Default.MyLocation, contentDescription = "Recalibrar Centro", tint = MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
fun MapPetDetailCard(
    pet: Pet,
    onDismiss: () -> Unit,
    onRelocateClick: () -> Unit,
    onAlertClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = pet.name,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(AuraSpacing.Compact))
                        if (pet.isUrgent) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(AuraRadius.Pill))
                                    .background(MaterialTheme.encuentrameColors.urgentRed)
                                    .padding(horizontal = AuraSpacing.Medium, vertical = 2.dp)
                            ) {
                                Text("🚨 URGENTE", color = MaterialTheme.colorScheme.onPrimary, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text(
                        text = "${pet.breed} • ${pet.lostLocation}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar")
                }
            }

            Spacer(modifier = Modifier.height(AuraSpacing.Compact))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AuraSpacing.Compact),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Recompensa Comunitaria",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                    Text(
                        text = "$${pet.rewardPoints} USD",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "GPS: ${String.format("%.4f", pet.lat)}, ${String.format("%.4f", pet.lon)}",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                Button(
                    onClick = onRelocateClick,
                    shape = RoundedCornerShape(AuraRadius.Pill),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(horizontal = AuraSpacing.Medium)
                ) {
                    Icon(imageVector = Icons.Default.MyLocation, contentDescription = "Reubicar", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reubicar", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                Button(
                    onClick = onAlertClick,
                    shape = RoundedCornerShape(AuraRadius.Pill),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    contentPadding = PaddingValues(horizontal = AuraSpacing.Medium)
                ) {
                    Icon(imageVector = Icons.Default.SpatialAudioOff, contentDescription = "Pulsar emergencia", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Alertar", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}
