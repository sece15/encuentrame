package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.encuentrameColors
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AuraRadius
import com.example.ui.theme.AuraSpacing
import com.example.ui.viewmodel.PetViewModel
import java.text.SimpleDateFormat
import java.util.*
import com.example.ui.components.NeobrutalistContainer
import com.example.ui.components.NeobrutalistButton

@Composable
fun ProductGraphicCard(
    emoji: String,
    backgroundGradient: Brush,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(backgroundGradient)
            .border(2.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(12.dp))
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = emoji,
            fontSize = 24.sp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RewardsScreen(
    viewModel: PetViewModel,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.profileState.collectAsState()
    val orders by viewModel.ordersState.collectAsState()
    val isDark by viewModel.isDarkTheme.collectAsState()

    // 0 = Tienda de Mascotas, 1 = Recompensas / Insignias
    var activeSubTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    // Dialog state for Card checkout
    var checkoutProduct by remember { mutableStateOf<StoreProduct?>(null) }
    var cardNumber by remember { mutableStateOf("") }
    var cardName by remember { mutableStateOf("") }
    var cardExpiry by remember { mutableStateOf("") }
    var cardCvv by remember { mutableStateOf("") }
    var creditCardError by remember { mutableStateOf<String?>(null) }

    // State, if we are viewing the order history receipts dialog
    var showOrderHistory by remember { mutableStateOf(false) }

    // Lazy list state to calculate parallax and tilts dynamically
    val lazyListState = rememberLazyListState()

    // 1. Animated background gradient cycling colors in a loop
    val infiniteTransition = rememberInfiniteTransition(label = "BgGradient")
    val animProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "progress"
    )

    val colorBgStart = androidx.compose.ui.graphics.lerp(
        MaterialTheme.colorScheme.background,
        MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
        animProgress
    )
    val colorBgEnd = androidx.compose.ui.graphics.lerp(
        MaterialTheme.colorScheme.background,
        MaterialTheme.colorScheme.secondary.copy(alpha = 0.05f),
        1f - animProgress
    )

    // 2. Ultra-soft rounded corners for cards (GoCompare & Activities inspired)
    val AsymmetricCardShape = RoundedCornerShape(AuraRadius.Card)

    // Store Products catalog
    val storeProducts = remember {
        listOf(
            StoreProduct("Collar GPS Localizador", "$29.99", 300, "Rastrea la geolocalización de tu mascota en tiempo real con geofencing integrado.", Icons.Default.CellTower),
            StoreProduct("Kit de Primeros Auxilios", "$18.50", 185, "Gasas, desinfectantes y vendajes especializados para curaciones rápidas en campo.", Icons.Default.LocalHospital),
            StoreProduct("Arnés Reforzado Antijaloneos", "$24.90", 250, "Soporte acolchado y ergonómico ideal para rescates y caminatas seguras.", Icons.Default.Shield),
            StoreProduct("Chaleco Térmico Impermeable", "$15.00", 150, "Corta vientos y repelente de líquidos para proteger del invierno crudo.", Icons.Default.AcUnit),
            StoreProduct("Suplemento Vitamínico", "$10.00", 100, "Suplemento alimenticio líquido para fortalecer el pelaje y defensas inmunes.", Icons.Default.LocalPharmacy)
        )
    }

    // Original badge claims
    val rewardOffers = remember {
        listOf(
            RewardItem("Insignia de Rescatista Certificado", 200, "Destaca tu perfil con la escarapela verde de confianza oficial en los chats.", "verified"),
            RewardItem("Sponsoreo de Pancarta PDF", 150, "Impulsa la Alerta de una mascota por 24h promocionándolo arriba de los resultados.", "picture_as_pdf"),
            RewardItem("Cupón de Alimento Premium (15% Desc)", 100, "Válido en las mejores veterinarias del país por cooperar con reportes.", "redeem"),
            RewardItem("Donación de 1 Vacuna Veterinaria", 400, "Canjea tus puntos para que Encuéntrame done una antirrábica a refugios aliados.", "volunteer_activism")
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            state = lazyListState,
            modifier = Modifier
                .fillMaxSize()
                .padding(AuraSpacing.Medium),
            verticalArrangement = Arrangement.spacedBy(AuraSpacing.Medium)
        ) {
            
            // 3. Playful Header with Massive Typography
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = AuraSpacing.Medium)
                ) {
                    Text(
                        text = "Tu Tienda de Mascotas",
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "¡Cambia tus puntos por equipamiento y premios! 🐾",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Points visual dashboard (Using soft rounded shape)
            item {
                NeobrutalistContainer(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                    cornerRadius = AuraRadius.Card,
                    shadowOffset = 6.dp
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .padding(AuraSpacing.Medium),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "MI BILLETERA OPERATIVA",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.5.sp
                        )

                        Spacer(modifier = Modifier.height(AuraSpacing.Tiny))

                        Text(
                            text = profile.name,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f))
                                .padding(horizontal = AuraSpacing.Medium, vertical = AuraSpacing.Tiny)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.MilitaryTech, contentDescription = "Rango", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = profile.rankTitle,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(AuraSpacing.Medium))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Points Display Circle
                            Box(
                                modifier = Modifier
                                    .size(110.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
                                    .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = profile.points.toString(),
                                        style = MaterialTheme.typography.displaySmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "PUNTOS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                }
                            }

                            // Interactive View Orders card button (Custom Box container)
                            NeobrutalistContainer(
                                modifier = Modifier.clickable { showOrderHistory = true },
                                backgroundColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                cornerRadius = AuraRadius.Medium,
                                borderWidth = 1.dp,
                                shadowOffset = 3.dp
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(AuraSpacing.Medium)
                                ) {
                                    Icon(imageVector = Icons.Default.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Mis Compras", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                                    Text("${orders.size} órdenes", fontSize = 10.sp, color = MaterialTheme.encuentrameColors.mutedText)
                                }
                            }
                        }
                    }
                }
            }

            // Aesthetic Sub-Tabs to toggle Shop and Badges
            item {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rewards_segmented_row")
                ) {
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        onClick = { activeSubTab = 0 },
                        selected = activeSubTab == 0,
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            activeContentColor = MaterialTheme.colorScheme.primary,
                            inactiveContainerColor = MaterialTheme.colorScheme.background,
                            inactiveContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        ),
                        icon = { Icon(Icons.Default.Storefront, contentDescription = null) },
                        modifier = Modifier.testTag("tab_product_shop")
                    ) {
                        Text("Tienda Accesorios", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        onClick = { activeSubTab = 1 },
                        selected = activeSubTab == 1,
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            activeContentColor = MaterialTheme.colorScheme.primary,
                            inactiveContainerColor = Color.Transparent,
                            inactiveContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        ),
                        icon = { Icon(Icons.Default.CardGiftcard, contentDescription = null) },
                        modifier = Modifier.testTag("tab_badges_catalog")
                    ) {
                        Text("Premios / Canjes", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            // Shop / Accessories Panel View
            if (activeSubTab == 0) {
                item {
                    Text(
                        text = "Productos de Cuidado y Rescate",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                item {
                    val textFieldColors = OutlinedTextFieldDefaults.colors(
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
                    
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Buscar collar, arnés, kit...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Limpiar")
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = AuraSpacing.Tiny)
                            .testTag("rewards_search_field"),
                        singleLine = true,
                        shape = RoundedCornerShape(AuraRadius.Pill),
                        colors = textFieldColors
                    )
                }

                // 4. Custom drawn containers with Parallax and tilt graphicsLayer
                val filteredProducts = storeProducts.filter {
                    it.title.contains(searchQuery, ignoreCase = true) ||
                    it.description.contains(searchQuery, ignoreCase = true)
                }

                items(filteredProducts, key = { it.title }) { product ->
                    val canAffordPoints = profile.points >= product.pointsCost
                    val cardBgColor = if (isDark) {
                        MaterialTheme.colorScheme.surfaceVariant
                    } else {
                        when (product.title) {
                            "Collar GPS Localizador" -> Color(0xFFE0F7FA)
                            "Kit de Primeros Auxilios" -> Color(0xFFFFEBEE)
                            "Arnés Reforzado Antijaloneos" -> Color(0xFFFFF8E1)
                            "Chaleco Térmico Impermeable" -> Color(0xFFE8F5E9)
                            "Suplemento Vitamínico" -> Color(0xFFF3E5F5)
                            else -> MaterialTheme.colorScheme.surface
                        }
                    }

                    NeobrutalistContainer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                val itemInfo = lazyListState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == product.title }
                                if (itemInfo != null) {
                                    val viewportHeight = lazyListState.layoutInfo.viewportEndOffset - lazyListState.layoutInfo.viewportStartOffset
                                    val itemCenterY = itemInfo.offset + itemInfo.size / 2f
                                    val centerDiff = itemCenterY - (viewportHeight / 2f)
                                    // Subtle parallax and tilt rotations
                                    translationY = centerDiff * 0.04f
                                    rotationZ = (centerDiff / viewportHeight) * 1.5f
                                }
                            },
                        backgroundColor = cardBgColor,
                        cornerRadius = AuraRadius.Card,
                        shadowOffset = 8.dp
                    ) {
                        Column(modifier = Modifier.padding(AuraSpacing.Medium)) {
                            Row(verticalAlignment = Alignment.Top) {
                                val productEmoji = when (product.title) {
                                    "Collar GPS Localizador" -> "📡"
                                    "Kit de Primeros Auxilios" -> "🩹"
                                    "Arnés Reforzado Antijaloneos" -> "🦺"
                                    "Chaleco Térmico Impermeable" -> "🧥"
                                    "Suplemento Vitamínico" -> "💊"
                                    else -> "🎁"
                                }
                                val productGradient = if (isDark) {
                                    Brush.linearGradient(listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primaryContainer))
                                } else {
                                    when (product.title) {
                                        "Collar GPS Localizador" -> Brush.linearGradient(listOf(Color(0xFFE0F7FA), Color(0xFF80DEEA)))
                                        "Kit de Primeros Auxilios" -> Brush.linearGradient(listOf(Color(0xFFFFEBEE), Color(0xFFFFCDD2)))
                                        "Arnés Reforzado Antijaloneos" -> Brush.linearGradient(listOf(Color(0xFFFFF8E1), Color(0xFFFFECB3)))
                                        "Chaleco Térmico Impermeable" -> Brush.linearGradient(listOf(Color(0xFFE8F5E9), Color(0xFFC8E6C9)))
                                        "Suplemento Vitamínico" -> Brush.linearGradient(listOf(Color(0xFFF3E5F5), Color(0xFFE1BEE7)))
                                        else -> Brush.linearGradient(listOf(Color(0xFFECEFF1), Color(0xFFCFD8DC)))
                                    }
                                }

                                ProductGraphicCard(
                                    emoji = productEmoji,
                                    backgroundGradient = productGradient,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )

                                Spacer(modifier = Modifier.width(AuraSpacing.Medium))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = product.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = product.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(AuraSpacing.Medium))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(AuraSpacing.Compact))

                            // Interactive Actions Container Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = product.priceText,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Text(
                                        text = "  ó  ",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.encuentrameColors.mutedText
                                    )
                                    Text(
                                        text = "${product.pointsCost} Pts",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (canAffordPoints) MaterialTheme.colorScheme.primary else MaterialTheme.encuentrameColors.mutedText
                                    )
                                }

                                // Interactive action tools
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    // Points purchase
                                    NeobrutalistButton(
                                        onClick = {
                                            viewModel.purchaseStoreProduct(product.title, product.priceText, product.pointsCost, "POINTS")
                                        },
                                        enabled = canAffordPoints,
                                        backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                                        cornerRadius = AuraRadius.Pill,
                                        borderWidth = 2.dp,
                                        shadowOffset = 3.dp,
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        modifier = Modifier.testTag("buy_points_${product.title.replace(" ", "_")}")
                                    ) {
                                        Icon(imageVector = Icons.Default.Paid, contentDescription = "", modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Puntos", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    }

                                    // Card purchase
                                    NeobrutalistButton(
                                        onClick = {
                                            checkoutProduct = product
                                            cardNumber = ""
                                            cardName = ""
                                            cardExpiry = ""
                                            cardCvv = ""
                                            creditCardError = null
                                        },
                                        backgroundColor = MaterialTheme.colorScheme.secondary,
                                        cornerRadius = AuraRadius.Pill,
                                        borderWidth = 2.dp,
                                        shadowOffset = 3.dp,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        modifier = Modifier.testTag("buy_card_${product.title.replace(" ", "_")}")
                                    ) {
                                        Icon(imageVector = Icons.Default.CreditCard, contentDescription = "", modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.onSecondary)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Tarjeta", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Render original awards catalogs
                item {
                    Text(
                        text = "Canjear Catálogo de Recompensas",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                item {
                    val textFieldColors = OutlinedTextFieldDefaults.colors(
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
                    
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Buscar cupón, insignia, vacuna...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Limpiar")
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = AuraSpacing.Tiny)
                            .testTag("rewards_search_field_awards"),
                        singleLine = true,
                        shape = RoundedCornerShape(AuraRadius.Pill),
                        colors = textFieldColors
                    )
                }

                val filteredOffers = rewardOffers.filter {
                    it.title.contains(searchQuery, ignoreCase = true) ||
                    it.description.contains(searchQuery, ignoreCase = true)
                }

                items(filteredOffers, key = { it.title }) { offer ->
                    val canAfford = profile.points >= offer.cost
                    val cardBgColor = if (isDark) {
                        MaterialTheme.colorScheme.surfaceVariant
                    } else {
                        when (offer.iconType) {
                            "verified" -> Color(0xFFE8F5E9)
                            "picture_as_pdf" -> Color(0xFFE3F2FD)
                            "redeem" -> Color(0xFFFFF3E0)
                            "volunteer_activism" -> Color(0xFFFCE4EC)
                            else -> MaterialTheme.colorScheme.surface
                        }
                    }

                    NeobrutalistContainer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                val itemInfo = lazyListState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == offer.title }
                                if (itemInfo != null) {
                                    val viewportHeight = lazyListState.layoutInfo.viewportEndOffset - lazyListState.layoutInfo.viewportStartOffset
                                    val itemCenterY = itemInfo.offset + itemInfo.size / 2f
                                    val centerDiff = itemCenterY - (viewportHeight / 2f)
                                    translationY = centerDiff * 0.04f
                                    rotationZ = (centerDiff / viewportHeight) * 1.5f
                                }
                            },
                        backgroundColor = if (canAfford) cardBgColor else MaterialTheme.encuentrameColors.disabledSurface,
                        shadowColor = if (canAfford) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                        cornerRadius = AuraRadius.Card,
                        shadowOffset = 8.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(AuraSpacing.Medium),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val offerEmoji = when (offer.iconType) {
                                "verified" -> "🏅"
                                "picture_as_pdf" -> "📢"
                                "redeem" -> "🍖"
                                "volunteer_activism" -> "💉"
                                else -> "🎁"
                            }
                            val offerGradient = if (isDark) {
                                Brush.linearGradient(listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primaryContainer))
                            } else {
                                when (offer.iconType) {
                                    "verified" -> Brush.linearGradient(listOf(Color(0xFFE8F5E9), Color(0xFFA5D6A7)))
                                    "picture_as_pdf" -> Brush.linearGradient(listOf(Color(0xFFE3F2FD), Color(0xFF90CAF9)))
                                    "redeem" -> Brush.linearGradient(listOf(Color(0xFFFFF3E0), Color(0xFFFFCC80)))
                                    "volunteer_activism" -> Brush.linearGradient(listOf(Color(0xFFFCE4EC), Color(0xFFF48FB1)))
                                    else -> Brush.linearGradient(listOf(Color(0xFFECEFF1), Color(0xFFB0BEC5)))
                                }
                            }

                            ProductGraphicCard(
                                emoji = offerEmoji,
                                backgroundGradient = offerGradient,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )

                            Spacer(modifier = Modifier.width(AuraSpacing.Medium))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = offer.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (canAfford) MaterialTheme.colorScheme.onSurface else MaterialTheme.encuentrameColors.mutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = offer.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.width(AuraSpacing.Compact))

                            NeobrutalistButton(
                                onClick = { viewModel.redeemRewardBadge(offer.cost, offer.title) },
                                enabled = canAfford,
                                backgroundColor = MaterialTheme.colorScheme.primary,
                                cornerRadius = AuraRadius.Pill,
                                borderWidth = 2.dp,
                                shadowOffset = 3.dp,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${offer.cost} Pts",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (canAfford) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                )
                            }
                        }
                    }
                }
            }
            item {
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        // --- SECTION DIALOG: CREDIT CARD SECURE GATEWAY WORKFLOWS ---
        if (checkoutProduct != null) {
            AlertDialog(
                onDismissRequest = { checkoutProduct = null },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Lock, contentDescription = "", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Pasarela Segura (Stripe Demo)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .imePadding()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(AuraSpacing.Compact)
                    ) {
                        Text(
                            text = "Estás adquiriendo: '${checkoutProduct!!.title}' por un valor de ${checkoutProduct!!.priceText}.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Por favor ingresa datos bancarios simulados seguros.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.encuentrameColors.mutedText
                        )

                        if (creditCardError != null) {
                            Text(
                                text = creditCardError!!,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedTextField(
                            value = cardNumber,
                            onValueChange = {
                                if (it.all { char -> char.isDigit() } && it.length <= 16) cardNumber = it
                            },
                            label = { Text("Número de Tarjeta (16 dígitos)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_card_number"),
                            singleLine = true
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = cardExpiry,
                                onValueChange = { cardExpiry = it },
                                label = { Text("Exp (MM/AA)") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("checkout_card_expiry"),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = cardCvv,
                                onValueChange = {
                                    if (it.all { char -> char.isDigit() } && it.length <= 3) cardCvv = it
                                },
                                label = { Text("CVV (3 dig)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("checkout_card_cvv"),
                                singleLine = true
                            )
                        }

                        OutlinedTextField(
                            value = cardName,
                            onValueChange = { cardName = it },
                            label = { Text("Titular de la Tarjeta") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_card_owner"),
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (cardNumber.length < 16) {
                                creditCardError = "La tarjeta debe tener exactamente 16 dígitos."
                            } else if (cardCvv.length < 3) {
                                creditCardError = "El CVV debe tener exactamente 3 dígitos."
                            } else if (cardName.isBlank() || cardExpiry.isBlank()) {
                                creditCardError = "Por favor, complete todos los campos bancarios."
                            } else {
                                viewModel.purchaseStoreProduct(checkoutProduct!!.title, checkoutProduct!!.priceText, null, "CARD")
                                checkoutProduct = null // close checkout sheet
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Text("Confirmar Pago", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { checkoutProduct = null }) {
                        Text("Cancelar")
                    }
                }
            )
        }

        // --- ORDER HISTORY DISPLAY MODAL ---
        if (showOrderHistory) {
            AlertDialog(
                onDismissRequest = { showOrderHistory = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.History, contentDescription = "", tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Historial de Compras", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    if (orders.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(imageVector = Icons.Default.ProductionQuantityLimits, contentDescription = null, sizeHorizontalDecorative = 42)
                                Spacer(modifier = Modifier.height(AuraSpacing.Compact))
                                Text("Aún no tienes compras o canjes registrados.", textAlign = TextAlign.Center, color = MaterialTheme.encuentrameColors.mutedText)
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(0.6f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(orders) { order ->
                                val dateStr = remember(order.timestamp) {
                                    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                                    sdf.format(Date(order.timestamp))
                                }

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                    border = borderLayoutDecorative(status = order.status)
                                ) {
                                    Column(modifier = Modifier.padding(AuraSpacing.Medium)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(order.productName, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.weight(1f))
                                            Text(order.pricePaid, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(dateStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.encuentrameColors.mutedText)
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                                    .padding(horizontal = AuraSpacing.Compact, vertical = 2.dp)
                                            ) {
                                                Text(order.status, color = MaterialTheme.colorScheme.primary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = { showOrderHistory = false }) {
                        Text("Salir", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

// Helper icons drawer
@Composable
fun Icon(imageVector: ImageVector, contentDescription: String?, sizeHorizontalDecorative: Int) {
    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
        modifier = Modifier.size(sizeHorizontalDecorative.dp)
    )
}

// Order receipt borders decorator
@Composable fun borderLayoutDecorative(status: String) =
    androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)

data class StoreProduct(
    val title: String,
    val priceText: String,
    val pointsCost: Int,
    val description: String,
    val icon: ImageVector
)

data class RewardItem(
    val title: String,
    val cost: Int,
    val description: String,
    val iconType: String
)
