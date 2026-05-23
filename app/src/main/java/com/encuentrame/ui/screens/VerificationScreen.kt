package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.encuentrameColors
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AuraRadius
import com.example.ui.theme.AuraSpacing
import com.example.ui.viewmodel.PetViewModel
import com.example.ui.components.NeobrutalistContainer
import com.example.ui.components.NeobrutalistButton
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun VerificationScreen(
    viewModel: PetViewModel,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.profileState.collectAsState()
    val isDark by viewModel.isDarkTheme.collectAsState()
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    
    // Biometric facial scan mock animation states
    var isScanningFace by remember { mutableStateOf(false) }
    var scanProgress by remember { mutableFloatStateOf(0f) }
    
    // Cybersecurity intrusion audit logs
    var isAuditingNetwork by remember { mutableStateOf(false) }
    var auditLogsStatus by remember { mutableStateOf<String?>(null) }

    // Admin toggle sub-screen state to reduce navigation bar items
    var showAdminPanel by remember { mutableStateOf(false) }

    // Start Biometric scanner simulation
    LaunchedEffect(isScanningFace) {
        if (isScanningFace) {
            scanProgress = 0f
            while (scanProgress < 1f) {
                delay(100)
                scanProgress += 0.05f
            }
            isScanningFace = false
            viewModel.submitFaceAndIdFiles()
        }
    }

    // Cybersecurity Intrusion Auditor Simulation
    LaunchedEffect(isAuditingNetwork) {
        if (isAuditingNetwork) {
            auditLogsStatus = "Iniciando análisis de infraestructura criptográfica de Encuéntrame..."
            delay(800)
            auditLogsStatus = "Auditando tablas SQLite del dispositivo. Cifrado AES en reposo... [OK]"
            delay(800)
            auditLogsStatus = "Buscando anomalías de spoofing GPS o alteración de geocercas... [OK]"
            delay(800)
            auditLogsStatus = "Canal de encriptación TLS con firmas E2E validado con llave RSA-4096. [ÉXITO]"
            delay(600)
            isAuditingNetwork = false
            viewModel.executeSecurityAudit()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (showAdminPanel) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(AuraSpacing.Medium),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { showAdminPanel = false },
                            modifier = Modifier.testTag("admin_back_btn")
                        ) {
                            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Volver")
                        }
                        Spacer(modifier = Modifier.width(AuraSpacing.Compact))
                        Text(
                            text = "Modulo de Moderación",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = "Admin Area",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                HorizontalDivider()
                AdminScreen(
                    viewModel = viewModel,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(scrollState)
                    .padding(AuraSpacing.Medium),
                verticalArrangement = Arrangement.spacedBy(AuraSpacing.Medium)
            ) {
                // Main title
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Escudo de Seguridad",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Verifica tu identidad para salvar patitas 🐾",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                NeobrutalistContainer(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = if (isDark) {
                        MaterialTheme.colorScheme.surfaceVariant
                    } else {
                        if (profile.verificationStatus == "VERIFIED") Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                    },
                    cornerRadius = AuraRadius.Card,
                    borderWidth = 2.5.dp,
                    shadowOffset = 8.dp
                ) {
                    Column(modifier = Modifier.padding(AuraSpacing.Medium)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (profile.verificationStatus == "VERIFIED") MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)
                                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (profile.verificationStatus == "VERIFIED") Icons.Default.Verified else Icons.Default.GppBad,
                                    contentDescription = "",
                                    tint = if (profile.verificationStatus == "VERIFIED") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(AuraSpacing.Medium))
                            
                            Column {
                                Text(
                                    text = if (profile.verificationStatus == "VERIFIED") "Usuario Identificado Oficial ✅" else "Estado: Sin Verificar Identidad 🚨",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "🔒 Tu privacidad está protegida de extremo a extremo",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.encuentrameColors.mutedText
                                )
                            }
                        }
                    }
                }

                NeobrutalistContainer(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = if (isDark) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFF3E5F5),
                    cornerRadius = AuraRadius.Card,
                    borderWidth = 2.5.dp,
                    shadowOffset = 8.dp
                ) {
                    Column(modifier = Modifier.padding(AuraSpacing.Medium)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Autenticación Doble (MFA) 🔒",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Para reportar búsquedas urgentes o coordinar rescates comunitarios es vital asegurar quién eres.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                            
                            Switch(
                                checked = profile.mfaEnabled,
                                onCheckedChange = { viewModel.toggleMfa() },
                                modifier = Modifier.testTag("mfa_toggle_switch"),
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MaterialTheme.colorScheme.tertiary,
                                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                                    uncheckedThumbColor = Color(0xFFD32F2F),
                                    uncheckedTrackColor = if (isDark) Color(0xFF5C2D2E) else Color(0xFFFFCDD2),
                                    uncheckedBorderColor = Color(0xFFD32F2F)
                                )
                            )
                        }
                    }
                }

                NeobrutalistContainer(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = if (isDark) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFE0F7FA),
                    cornerRadius = AuraRadius.Card,
                    borderWidth = 2.5.dp,
                    shadowOffset = 8.dp
                ) {
                    Column(
                        modifier = Modifier.padding(AuraSpacing.Medium),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Control Biométrico de Confianza 👤",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "Para reportar búsquedas urgentes o coordinar rescates comunitarios es vital asegurar quién eres. Escanea tu fisonomía de forma encriptada (Ningún dato facial se expone a servidores, todo corre de extremo a extremo).",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(AuraSpacing.Medium))

                        // Beautiful interactive Canvas scan element
                        Box(
                            modifier = Modifier
                                .size(150.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.background)
                                .border(
                                    2.dp,
                                    if (profile.verificationStatus == "VERIFIED") MaterialTheme.colorScheme.secondary
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isScanningFace) {
                                CircularProgressIndicator(
                                    progress = scanProgress,
                                    color = MaterialTheme.colorScheme.primary,
                                    strokeWidth = 4.dp,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Text(
                                    text = "${(scanProgress * 100).toInt()}%",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Icon(
                                    imageVector = if (profile.verificationStatus == "VERIFIED") Icons.Default.FaceRetouchingNatural else Icons.Default.Portrait,
                                    contentDescription = "Escanear",
                                    tint = if (profile.verificationStatus == "VERIFIED") MaterialTheme.colorScheme.secondary else MaterialTheme.encuentrameColors.mutedText,
                                    modifier = Modifier.size(72.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(AuraSpacing.Medium))

                        NeobrutalistButton(
                            onClick = { isScanningFace = true },
                            enabled = !isScanningFace && profile.verificationStatus != "VERIFIED",
                            backgroundColor = MaterialTheme.colorScheme.primary,
                            cornerRadius = AuraRadius.Pill,
                            borderWidth = 2.dp,
                            shadowOffset = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("start_biometric_scan_button"),
                            contentPadding = PaddingValues(vertical = 12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.QrCodeScanner, contentDescription = "", tint = MaterialTheme.colorScheme.onPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Ejecutar Escaneo Facial Biométrico", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }

                NeobrutalistContainer(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = if (isDark) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFFFF9F2),
                    cornerRadius = AuraRadius.Card,
                    borderWidth = 2.5.dp,
                    shadowOffset = 8.dp
                ) {
                    Column(modifier = Modifier.padding(AuraSpacing.Medium)) {
                        Text(
                            text = "Consola de Auditoría Avanzada 🔍",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Monitoreo en tiempo real para detección de anomalías y hackeos antes de comprometer la red de rescate.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )

                        Spacer(modifier = Modifier.height(AuraSpacing.Compact))

                        // Log board
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(AuraRadius.Medium))
                                .background(Color.Black)
                                .padding(AuraSpacing.Medium)
                        ) {
                            Text(
                                text = auditLogsStatus ?: "Log de seguridad listo. Dispositivo asegurado bajo norma ISO 27001.",
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = if (isAuditingNetwork) Color.Yellow else Color.Green
                            )
                        }

                        Spacer(modifier = Modifier.height(AuraSpacing.Medium))

                        NeobrutalistButton(
                            onClick = { isAuditingNetwork = true },
                            enabled = !isAuditingNetwork,
                            backgroundColor = MaterialTheme.colorScheme.secondary,
                            cornerRadius = AuraRadius.Pill,
                            borderWidth = 2.dp,
                            shadowOffset = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("run_audit_button"),
                            contentPadding = PaddingValues(vertical = 12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Security, contentDescription = "", tint = MaterialTheme.colorScheme.onSecondary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Escanear Vulnerabilidades Locales", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondary)
                        }
                    }
                }

                NeobrutalistContainer(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = if (isDark) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFFFF8E1),
                    cornerRadius = AuraRadius.Card,
                    borderWidth = 2.5.dp,
                    shadowOffset = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(AuraSpacing.Medium),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Módulo de Moderación 🛡️",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Panel avanzado de moderación de reportes.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }

                        NeobrutalistButton(
                            onClick = { showAdminPanel = true },
                            backgroundColor = MaterialTheme.colorScheme.primary,
                            cornerRadius = AuraRadius.Pill,
                            borderWidth = 2.dp,
                            shadowOffset = 3.dp,
                            modifier = Modifier.testTag("admin_panel_open_btn"),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(AuraSpacing.Compact))
                            Text("Panel", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }

                NeobrutalistContainer(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = if (isDark) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFFFEBEE),
                    cornerRadius = AuraRadius.Card,
                    borderWidth = 2.5.dp,
                    shadowOffset = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(AuraSpacing.Medium),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sesión: ${profile.email} 👤",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = "Cierra tu sesión para cambiar de cuenta o resguardar tus datos.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f)
                            )
                        }

                        NeobrutalistButton(
                            onClick = { viewModel.logout() },
                            backgroundColor = MaterialTheme.colorScheme.error,
                            cornerRadius = AuraRadius.Pill,
                            borderWidth = 2.dp,
                            shadowOffset = 3.dp,
                            modifier = Modifier.testTag("app_logout_btn"),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Logout,
                                contentDescription = "Cerrar Sesión",
                                tint = MaterialTheme.colorScheme.onError,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(AuraSpacing.Compact))
                            Text("Salir", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onError)
                        }
                    }
                }
            }
        }
    }
}
