package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.encuentrameColors
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AuraRadius
import com.example.ui.theme.AuraSpacing

@Composable
fun ApiCredentialsDialog(
    showDialog: Boolean,
    onDismiss: () -> Unit
) {
    if (!showDialog) return

    val hasSupabase = com.example.data.supabase.SupabaseClientProvider.hasValidCredentials
    val hasMaps = com.example.data.supabase.SupabaseClientProvider.hasValidMapsKey

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(AuraRadius.Card),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(AuraSpacing.Compact))
                Text(
                    text = "Configuración de APIs",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(AuraSpacing.Medium)) {
                Text(
                    text = "Valores de conexión actuales detectados por la aplicación Encuéntrame en AI Studio:",
                    style = MaterialTheme.typography.bodyMedium
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(AuraSpacing.Compact),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(AuraRadius.Medium))
                        .padding(AuraSpacing.Medium)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (hasMaps) Icons.Default.CheckCircle else Icons.Default.Cancel,
                            contentDescription = null,
                            tint = if (hasMaps) MaterialTheme.encuentrameColors.successGreen else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(AuraSpacing.Compact))
                        Text(
                            text = "Google Maps API: " + (if (hasMaps) "CONECTADO (Llave activa)" else "SANDBOX SIMULADO"),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (hasMaps) MaterialTheme.encuentrameColors.successGreen else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (hasSupabase) Icons.Default.CheckCircle else Icons.Default.Cancel,
                            contentDescription = null,
                            tint = if (hasSupabase) MaterialTheme.encuentrameColors.successGreen else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(AuraSpacing.Compact))
                        Text(
                            text = "Supabase DB: " + (if (hasSupabase) "CONECTADO (Sustrato Nube)" else "SQLITE LOCAL"),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (hasSupabase) MaterialTheme.encuentrameColors.successGreen else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Text(
                    text = "Para activar la geolocalización de Google Maps en vivo y la persistencia de Supabase DB:",
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "1. Abre el panel de Secretos en el lateral izquierdo de AI Studio.\n" +
                           "2. Agrega las siguientes variables:\n" +
                           "   • SUPABASE_URL: Tu URL de proyecto\n" +
                           "   • SUPABASE_ANON_KEY: Tu clave anónima de API\n" +
                           "   • MAPS_API_KEY: Tu clave de Google Maps API\n" +
                           "3. El entorno recompilará automáticamente para sincronizar y energizar los datos en tiempo real.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(AuraRadius.Pill)
            ) {
                Text("Cerrar", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun ApiStatusBadges(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasSupabase = com.example.data.supabase.SupabaseClientProvider.hasValidCredentials
    val hasMaps = com.example.data.supabase.SupabaseClientProvider.hasValidMapsKey

    Row(
        modifier = modifier.clickable { onClick() },
        horizontalArrangement = Arrangement.spacedBy(AuraSpacing.Tiny),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(AuraRadius.Pill),
            color = if (hasMaps) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
            border = BorderStroke(1.dp, if (hasMaps) MaterialTheme.encuentrameColors.successGreen else MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = AuraSpacing.Compact, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (hasMaps) Icons.Default.Map else Icons.Default.CompassCalibration,
                    contentDescription = null,
                    tint = if (hasMaps) MaterialTheme.encuentrameColors.successGreen else MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(11.dp)
                )
                Text(
                    text = if (hasMaps) "Maps Live" else "Geomapa",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(AuraRadius.Pill),
            color = if (hasSupabase) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, if (hasSupabase) MaterialTheme.encuentrameColors.successGreen else MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = AuraSpacing.Compact, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (hasSupabase) Icons.Default.CloudQueue else Icons.Default.CloudOff,
                    contentDescription = null,
                    tint = if (hasSupabase) MaterialTheme.encuentrameColors.successGreen else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(11.dp)
                )
                Text(
                    text = if (hasSupabase) "Supabase" else "SQLite",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}
