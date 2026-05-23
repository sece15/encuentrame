package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Pet
import com.example.ui.components.*
import com.example.ui.theme.AuraRadius
import com.example.ui.theme.AuraSpacing
import com.example.ui.viewmodel.PetViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import kotlinx.coroutines.launch
import kotlin.math.sqrt

@Composable
fun MapScreen(
    viewModel: PetViewModel,
    modifier: Modifier = Modifier
) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val pets by viewModel.petsState.collectAsState()
    val activePets = pets.filter { it.status == "LOST" }
    
    var selectedPet by remember { mutableStateOf<Pet?>(null) }
    var showCredentialsDialog by remember { mutableStateOf(false) }

    // Floating settings API configuration alert
    ApiCredentialsDialog(
        showDialog = showCredentialsDialog,
        onDismiss = { showCredentialsDialog = false }
    )
    
    // Pulse animation for radar Scanning geofences
    val infiniteTransition = rememberInfiniteTransition(label = "RadarSweep")
    val radarPulseRadius by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 200f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Pulse"
    )
    val radarAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Alpha"
    )

    // Zoom & Pan state
    var scale by remember { mutableStateOf(1.0f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var relocatingPet by remember { mutableStateOf<Pet?>(null) }

    // User active GPS coordinate state
    var userLat by remember { mutableStateOf(-12.115) }
    var userLon by remember { mutableStateOf(-77.03) }
    var hasCenteredOnUser by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(userLat, userLon), 15f)
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    val fusedLocationClient = remember {
        com.google.android.gms.location.LocationServices.getFusedLocationProviderClient(context)
    }
    val locationManager = remember {
        context.getSystemService(android.content.Context.LOCATION_SERVICE) as android.location.LocationManager
    }
    var isGpsEnabled by remember {
        mutableStateOf(
            locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER) ||
            locationManager.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER)
        )
    }

    val gpsReceiver = remember {
        object : android.content.BroadcastReceiver() {
            override fun onReceive(context: android.content.Context?, intent: android.content.Intent?) {
                isGpsEnabled = locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER) ||
                        locationManager.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER)
            }
        }
    }

    DisposableEffect(Unit) {
        val filter = android.content.IntentFilter(android.location.LocationManager.PROVIDERS_CHANGED_ACTION)
        context.registerReceiver(gpsReceiver, filter)
        onDispose {
            context.unregisterReceiver(gpsReceiver)
        }
    }

    var showGpsDialog by remember { mutableStateOf(false) }

    var locationPermissionGranted by remember {
        mutableStateOf(
            androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        locationPermissionGranted = permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    LaunchedEffect(Unit) {
        if (!locationPermissionGranted) {
            permissionLauncher.launch(
                arrayOf(
                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(locationPermissionGranted, isGpsEnabled) {
        if (locationPermissionGranted && !isGpsEnabled) {
            showGpsDialog = true
        } else {
            showGpsDialog = false
        }
    }

    // Active real-time GPS location requester (One-shot fetch & fast fallback)
    LaunchedEffect(locationPermissionGranted, isGpsEnabled) {
        if (locationPermissionGranted && isGpsEnabled) {
            try {
                // 1. First retrieve last known location as a fast fallback
                fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                    if (location != null) {
                        userLat = location.latitude
                        userLon = location.longitude
                        if (!hasCenteredOnUser) {
                            coroutineScope.launch {
                                cameraPositionState.animate(
                                    com.google.android.gms.maps.CameraUpdateFactory.newLatLngZoom(
                                        LatLng(location.latitude, location.longitude),
                                        15f
                                    )
                                )
                            }
                            hasCenteredOnUser = true
                        }
                    }
                }

                // 2. Force immediate high-accuracy location lookup
                fusedLocationClient.getCurrentLocation(
                    com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
                    null
                ).addOnSuccessListener { location ->
                    if (location != null) {
                        userLat = location.latitude
                        userLon = location.longitude
                        if (!hasCenteredOnUser) {
                            coroutineScope.launch {
                                cameraPositionState.animate(
                                    com.google.android.gms.maps.CameraUpdateFactory.newLatLngZoom(
                                        LatLng(location.latitude, location.longitude),
                                        15f
                                    )
                                )
                            }
                            hasCenteredOnUser = true
                        }
                    }
                }
            } catch (e: SecurityException) {
                // Ignore security exception
            }
        }
    }

    // Continuous location updates managing safe callbacks
    DisposableEffect(locationPermissionGranted, isGpsEnabled) {
        val locationCallback = object : com.google.android.gms.location.LocationCallback() {
            override fun onLocationResult(result: com.google.android.gms.location.LocationResult) {
                for (location in result.locations) {
                    userLat = location.latitude
                    userLon = location.longitude
                    if (!hasCenteredOnUser) {
                        coroutineScope.launch {
                            cameraPositionState.animate(
                                com.google.android.gms.maps.CameraUpdateFactory.newLatLngZoom(
                                    LatLng(location.latitude, location.longitude),
                                    15f
                                )
                            )
                        }
                        hasCenteredOnUser = true
                    }
                }
            }
        }

        if (locationPermissionGranted && isGpsEnabled) {
            try {
                val locationRequest = com.google.android.gms.location.LocationRequest.Builder(
                    com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
                    5000L // 5 seconds interval
                ).setMinUpdateDistanceMeters(2f).build()

                fusedLocationClient.requestLocationUpdates(
                    locationRequest,
                    locationCallback,
                    android.os.Looper.getMainLooper()
                )
            } catch (e: SecurityException) {
                // Ignore security exception
            }
        }

        onDispose {
            if (locationPermissionGranted) {
                try {
                    fusedLocationClient.removeLocationUpdates(locationCallback)
                } catch (e: Exception) {
                    // Ignore cleanup exceptions
                }
            }
        }
    }

    // Base Coordinate Definitions & Matrix Transformations
    val baseZoom = 14000f
    val centerX = 400f
    val centerY = 500f

    // Helper to translate GPS to Canvas Offset
    fun getOffset(lat: Double, lon: Double): Offset {
        val x = centerX + (lon - (-77.03)).toFloat() * baseZoom
        val y = centerY - (lat - (-12.115)).toFloat() * baseZoom
        return Offset(x * scale + panOffset.x, y * scale + panOffset.y)
    }

    // Helper to translate Surface click to GPS coordinate
    fun getCoords(offset: Offset): Pair<Double, Double> {
        val worldX = (offset.x - panOffset.x) / scale
        val worldY = (offset.y - panOffset.y) / scale
        val lon = -77.03 + (worldX - centerX) / baseZoom
        val lat = -12.115 - (worldY - centerY) / baseZoom
        return Pair(lat, lon)
    }

    // Real dynamic locations mapping (For Legacy Canvas fallback only)
    val petCanvasOffsets = remember(activePets, scale, panOffset) {
        activePets.map { pet ->
            Pair(pet, getOffset(pet.lat, pet.lon))
        }
    }

    // Simulated other active users location (For Legacy Canvas fallback only)
    val simulatedUsers = remember {
        listOf(
            Pair("Rescatista Carlos (Senior)", Pair(-12.1032, -77.0298)),
            Pair("Rescatista Sofía (Urgencias)", Pair(-12.1311, -77.0362)),
            Pair("Punto de Control Mascotas", Pair(-12.0880, -76.9902)),
            Pair("Brigada de Búsqueda de Max", Pair(-12.1112, -77.0425))
        )
    }

    val simulatedUserOffsets = remember(scale, panOffset) {
        simulatedUsers.map { user ->
            Pair(user.first, getOffset(user.second.first, user.second.second))
        }
    }

    // Active screen user offset inside dynamic map
    val userLocationOffset = getOffset(userLat, userLon)

    val hasMaps = com.example.data.supabase.SupabaseClientProvider.hasValidMapsKey

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (showGpsDialog) {
            AlertDialog(
                onDismissRequest = { showGpsDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(AuraSpacing.Compact))
                        Text("GPS Desactivado", fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Text(
                        "Los servicios de ubicación (GPS) de tu dispositivo están apagados. Por favor, actívalos para mostrar tu posición real en el mapa y poder rastrear geocercas de mascotas.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            try {
                                val intent = android.content.Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                // Fallback
                            }
                            showGpsDialog = false
                        }
                    ) {
                        Text("Activar GPS", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showGpsDialog = false }) {
                        Text("Omitir", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                },
                shape = RoundedCornerShape(AuraRadius.Large),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            )
        }

        Column(modifier = Modifier.fillMaxSize()) {
                   // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(AuraSpacing.Medium)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Radar de Geocercas Activo",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Text(
                            text = "Geolocalización",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(AuraSpacing.Compact))
                
                Text(
                    text = "Haz clic en el mapa para reportar un avistamiento o selecciona un marcador para evaluar coincidencias encriptadas.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            val isDarkMap = isSystemInDarkTheme()

            val mapModifier = if (hasMaps) {
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(AuraSpacing.Medium)
                    .clip(RoundedCornerShape(AuraRadius.Large))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(AuraRadius.Large))
                    .testTag("map_canvas_container")
            } else {
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(AuraSpacing.Medium)
                    .clip(RoundedCornerShape(AuraRadius.Large))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(AuraRadius.Large))
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(0.4f, 6.0f)
                            panOffset = panOffset + pan
                        }
                    }
                    .pointerInput(petCanvasOffsets, simulatedUserOffsets, scale, panOffset, relocatingPet) {
                        detectTapGestures { tapOffset ->
                            if (relocatingPet != null) {
                                val pet = relocatingPet!!
                                val (clickedLat, clickedLon) = getCoords(tapOffset)
                                val address = when {
                                    clickedLat > -12.105 && clickedLon > -77.03 -> "Parque El Olivar, San Isidro"
                                    clickedLat < -12.12 && clickedLon < -77.02 -> "Cerca al Parque del Amor, Miraflores"
                                    clickedLat < -12.14 -> "Barranco, Calle San Martín"
                                    clickedLon > -76.99 -> "Cerca al Jockey Plaza, San Borja"
                                    else -> "Avenida Central, Lima Metropolitana"
                                }
                                viewModel.updatePetLocation(pet, clickedLat, clickedLon, address)
                                relocatingPet = null
                                selectedPet = null
                            } else {
                                // Find click hits on pet markers
                                val hitPet = petCanvasOffsets.find { entry ->
                                    val dist = sqrt(
                                        (entry.second.x - tapOffset.x) * (entry.second.x - tapOffset.x) +
                                        (entry.second.y - tapOffset.y) * (entry.second.y - tapOffset.y)
                                    )
                                    dist < 40f
                                }?.first

                                val hitSimUser = simulatedUserOffsets.find { entry ->
                                    val dist = sqrt(
                                        (entry.second.x - tapOffset.x) * (entry.second.x - tapOffset.x) +
                                        (entry.second.y - tapOffset.y) * (entry.second.y - tapOffset.y)
                                    )
                                    dist < 30f
                                }?.first

                                if (hitPet != null) {
                                    selectedPet = hitPet
                                } else if (hitSimUser != null) {
                                    viewModel.triggerSimulatedPush("📡 Canal Encriptado con $hitSimUser: 'Ubicación patrullada y protegida.'")
                                } else {
                                    val (clickedLat, clickedLon) = getCoords(tapOffset)
                                    userLat = clickedLat
                                    userLon = clickedLon
                                    viewModel.addPoints(5)
                                    viewModel.triggerSimulatedPush("📍 Coordenadas de Andrea actualizadas a: (${String.format("%.4f", clickedLat)}, ${String.format("%.4f", clickedLon)}). +5 pts")
                                }
                            }
                        }
                    }
                    .testTag("map_canvas_container")
            }

            // Map Section Container (Box keeps layouts strictly framed within borders!)
            Box(
                modifier = mapModifier
            ) {
                if (hasMaps) {
                    val mapProperties = remember(isDarkMap) {
                        MapProperties(
                            isMyLocationEnabled = false,
                            mapStyleOptions = try {
                                if (isDarkMap) {
                                    MapStyleOptions.loadRawResourceStyle(context, com.example.R.raw.map_style_dark)
                                } else {
                                    MapStyleOptions.loadRawResourceStyle(context, com.example.R.raw.map_style_light)
                                }
                            } catch (e: Exception) {
                                null
                            }
                        )
                    }
                    val mapUiSettings = remember {
                        MapUiSettings(
                            zoomControlsEnabled = false,
                            myLocationButtonEnabled = false // Disabled to avoid overlapping with custom MapCameraControls!
                        )
                    }
                    val userLatLng = LatLng(userLat, userLon)

                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPositionState,
                        properties = mapProperties,
                        uiSettings = mapUiSettings,
                        onMapClick = { clickedLatLng ->
                            if (relocatingPet != null) {
                                val pet = relocatingPet!!
                                val address = when {
                                    clickedLatLng.latitude > -12.105 && clickedLatLng.longitude > -77.03 -> "Parque El Olivar, San Isidro"
                                    clickedLatLng.latitude < -12.12 && clickedLatLng.longitude < -77.02 -> "Cerca al Parque del Amor, Miraflores"
                                    clickedLatLng.latitude < -12.14 -> "Barranco, Calle San Martín"
                                    clickedLatLng.longitude > -76.99 -> "Cerca al Jockey Plaza, San Borja"
                                    else -> "Avenida Central, Lima Metropolitana"
                                }
                                viewModel.updatePetLocation(pet, clickedLatLng.latitude, clickedLatLng.longitude, address)
                                relocatingPet = null
                                selectedPet = null
                            } else {
                                userLat = clickedLatLng.latitude
                                userLon = clickedLatLng.longitude
                                viewModel.addPoints(5)
                                viewModel.triggerSimulatedPush("📍 Coordenadas de Andrea actualizadas a: (${String.format("%.4f", clickedLatLng.latitude)}, ${String.format("%.4f", clickedLatLng.longitude)}). +5 pts")
                            }
                        }
                    ) {
                        Circle(
                            center = userLatLng,
                            radius = radarPulseRadius.toDouble() * 3,
                            fillColor = Color(0xFF3A8E7D).copy(alpha = radarAlpha),
                            strokeColor = Color(0xFF3A8E7D).copy(alpha = 0.4f),
                            strokeWidth = 2f
                        )

                        val userMarkerState = rememberMarkerState(key = "user_location", position = userLatLng)
                        LaunchedEffect(userLat, userLon) {
                            userMarkerState.position = userLatLng
                        }

                        MarkerComposable(
                            state = userMarkerState,
                            title = "Tu Ubicación",
                            snippet = "Andrea"
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondary)
                                    .border(3.dp, Color.White, CircleShape)
                            )
                        }

                        activePets.forEach { pet ->
                            val petLatLng = LatLng(pet.lat, pet.lon)
                            Circle(
                                center = petLatLng,
                                radius = 300.0,
                                fillColor = Color(0xFFF05A3E).copy(alpha = 0.08f),
                                strokeColor = Color(0xFFF05A3E).copy(alpha = 0.25f),
                                strokeWidth = 1f
                            )

                            val petMarkerState = rememberMarkerState(key = pet.id.toString(), position = petLatLng)
                            LaunchedEffect(pet.lat, pet.lon) {
                                petMarkerState.position = petLatLng
                            }

                            MarkerComposable(
                                state = petMarkerState,
                                title = pet.name,
                                onClick = {
                                    selectedPet = pet
                                    true
                                }
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (pet.isUrgent) Color(0xFFD32F2F) else MaterialTheme.colorScheme.primary
                                            )
                                            .border(2.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Pets,
                                            contentDescription = pet.name,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "",
                                        tint = if (pet.isUrgent) Color(0xFFD32F2F) else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .offset(y = (-8).dp)
                                    )
                                }
                            }
                        }

                        simulatedUsers.forEach { user ->
                            val name = user.first
                            val coords = user.second
                            val simLatLng = LatLng(coords.first, coords.second)

                            val simMarkerState = rememberMarkerState(key = "sim_${name}", position = simLatLng)
                            LaunchedEffect(coords.first, coords.second) {
                                simMarkerState.position = simLatLng
                            }

                            MarkerComposable(
                                state = simMarkerState,
                                title = name,
                                onClick = {
                                    viewModel.triggerSimulatedPush("📡 Comunicación Encriptada con $name: 'Mi canal de búsqueda está en línea en este sector.'")
                                    true
                                }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF0288D1))
                                        .border(2.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = name,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Legacy simulated drawing fallback (Render Canvas mapstreets & overlay pins)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                         val isDark = isDarkMap

                         // 1. Theme Color Science Definitions
                         val waterColor = if (isDark) Color(0xFF14242D) else Color(0xFFD3EBF2)
                         val waterBorderColor = if (isDark) Color(0xFF223A44) else Color(0xFFB0D5E3)
                         val beachColor = if (isDark) Color(0xFF2E2219) else Color(0xFFF1E4C3)
                         val parkColor = if (isDark) Color(0xFF1B2E24) else Color(0xFFE8F3EB)
                         val blockColor = if (isDark) Color(0xFF271B19) else Color(0xFFFAF0EB)
                         val roadColor = if (isDark) Color(0xFF382C2A) else Color(0xFFFCF8F5)
                         val roadStrokeColor = if (isDark) Color(0xFF2D2321) else Color(0xFFF0E3DF)
                         val secondaryRoadColor = if (isDark) Color(0xFF2B1F1D) else Color(0xFFF9EDE7)

                         withTransform({
                             translate(left = panOffset.x, top = panOffset.y)
                             scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
                         }) {
                             // 2. Base Urban Residential Blocks Background Grid (Continuous range)
                             val blockSide = 120f
                             for (i in -15..35) {
                                 for (j in -15..35) {
                                     // Skip left-most columns where the ocean coast is drawn
                                     if (i * blockSide < 200f && j * blockSide > -600f) continue

                                     drawRect(
                                         color = blockColor,
                                         topLeft = Offset(i * blockSide + 12f, j * blockSide + 12f),
                                         size = androidx.compose.ui.geometry.Size(96f, 96f)
                                     )
                                 }
                             }

                             // 3. Rich Coastline & Pacific Ocean (Lima Costa Verde Map theme) - continuous
                             val coastPath = Path().apply {
                                 moveTo(-1500f, -1500f)
                                 lineTo(180f, -1500f)
                                 quadraticTo(220f, 600f, 160f, 1200f)
                                 quadraticTo(200f, 2200f, 150f, 4000f)
                                 lineTo(-1500f, 4000f)
                                 close()
                             }
                             drawPath(path = coastPath, color = waterColor)

                             // Sandy beach contour
                             val beachPath = Path().apply {
                                 moveTo(180f, -1500f)
                                 quadraticTo(220f, 600f, 160f, 1200f)
                                 quadraticTo(200f, 2200f, 150f, 4000f)
                             }
                             drawPath(
                                 path = beachPath,
                                 color = beachColor,
                                 style = Stroke(width = 10f)
                             )
                             drawPath(
                                 path = beachPath,
                                 color = waterBorderColor,
                                 style = Stroke(width = 2f)
                             )

                             // 4. Beautiful Green Areas & Parks
                             // Parque Reducto Miraflores
                             drawRoundRect(
                                 color = parkColor,
                                 topLeft = Offset(340f, 100f),
                                 size = androidx.compose.ui.geometry.Size(120f, 200f),
                                 cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f)
                             )
                             // Parque El Olivar
                             drawRoundRect(
                                 color = parkColor,
                                 topLeft = Offset(size.width - 240f, 450f),
                                 size = androidx.compose.ui.geometry.Size(200f, 150f),
                                 cornerRadius = androidx.compose.ui.geometry.CornerRadius(20f, 20f)
                             )
                             // Coastal Malecon Clifftop Park
                             val maleconPath = Path().apply {
                                 moveTo(175f, -1500f)
                                 quadraticTo(215f, 600f, 155f, 1200f)
                                 quadraticTo(195f, 2200f, 145f, 4000f)
                                 lineTo(155f, 4000f)
                                 quadraticTo(205f, 2200f, 165f, 1200f)
                                 quadraticTo(225f, 600f, 185f, -1500f)
                                 close()
                             }
                             drawPath(path = maleconPath, color = parkColor)

                             // 5. Stylized Streets and Highways
                             // Secondary streets as space gaps between residential blocks (continuous)
                             for (i in -15..35) {
                                 val x = i * blockSide + 114f
                                 if (x > 200f) {
                                     drawLine(
                                         color = secondaryRoadColor,
                                         start = Offset(x, -1500f),
                                         end = Offset(x, 4000f),
                                         strokeWidth = 12f
                                     )
                                 }
                             }
                             for (j in -15..35) {
                                 val y = j * blockSide + 114f
                                 drawLine(
                                     color = secondaryRoadColor,
                                     start = Offset(-1500f, y),
                                     end = Offset(4000f, y),
                                     strokeWidth = 12f
                                 )
                             }

                             // Principal Avenues & Road Crossings (Larco, Arequipa, Javier Prado, Benavides)
                             val principalAvenues = listOf(
                                 Pair(Offset(-1500f, -600f), Offset(4000f, 2400f)), // Avenida Larco diagonal
                                 Pair(Offset(-1500f, 320f), Offset(4000f, 320f)),   // Avenida Benavides
                                 Pair(Offset(320f, -1500f), Offset(320f, 4000f)),   // Avenida Arequipa
                                 Pair(Offset(-1500f, 720f), Offset(4000f, 720f))    // Avenida Javier Prado
                             )

                             principalAvenues.forEach { (start, end) ->
                                 drawLine(
                                     color = roadStrokeColor,
                                     start = start,
                                     end = end,
                                     strokeWidth = 26f
                                 )
                                 drawLine(
                                     color = roadColor,
                                     start = start,
                                     end = end,
                                     strokeWidth = 18f
                                 )
                             }

                             // 6. Coordinates Cartesian Grid (overlayed very lightly)
                             var currentX = -1500f
                             while (currentX < 4000f) {
                                 drawLine(
                                     color = if (isDark) Color.White.copy(alpha = 0.05f) else Color.DarkGray.copy(alpha = 0.04f),
                                     start = Offset(currentX, -1500f),
                                     end = Offset(currentX, 4000f),
                                     strokeWidth = 1.dp.toPx()
                                 )
                                 currentX += 120f
                             }
                             var currentY = -1500f
                             while (currentY < 4000f) {
                                 drawLine(
                                     color = if (isDark) Color.White.copy(alpha = 0.05f) else Color.DarkGray.copy(alpha = 0.04f),
                                     start = Offset(-1500f, currentY),
                                     end = Offset(4000f, currentY),
                                     strokeWidth = 1.dp.toPx()
                                 )
                                 currentY += 120f
                             }

                             // 7. Draw Geofence Radii alerts
                             petCanvasOffsets.forEach { entry ->
                                 val pet = entry.first
                                 val worldX = centerX + (pet.lon - (-77.03)).toFloat() * baseZoom
                                 val worldY = centerY - (pet.lat - (-12.115)).toFloat() * baseZoom
                                 val worldOffset = Offset(worldX, worldY)

                                 // 3km alert radius (simulated by circle)
                                 drawCircle(
                                     color = Color(0xFFF05A3E).copy(alpha = 0.08f),
                                     center = worldOffset,
                                     radius = 120f
                                 )
                                 drawCircle(
                                     color = Color(0xFFF05A3E).copy(alpha = 0.25f),
                                     center = worldOffset,
                                     radius = 120f,
                                     style = Stroke(width = 1.dp.toPx())
                                 )
                             }

                             // 8. Draw Radar scan sweep at user position
                             val worldUserX = centerX + (userLon - (-77.03)).toFloat() * baseZoom
                             val worldUserY = centerY - (userLat - (-12.115)).toFloat() * baseZoom
                             val worldUserOffset = Offset(worldUserX, worldUserY)

                             drawCircle(
                                 color = Color(0xFF3A8E7D).copy(alpha = radarAlpha),
                                 center = worldUserOffset,
                                 radius = radarPulseRadius
                             )
                             drawCircle(
                                 color = Color(0xFF3A8E7D).copy(alpha = 0.4f),
                                 center = worldUserOffset,
                                 radius = 20f
                             )
                         }
                    }

                    // Render custom Compose pins overlaying the Canvas map (Only in simulated Canvas mode!)
                    petCanvasOffsets.forEach { entry ->
                        val pet = entry.first
                        val offset = entry.second

                        Box(
                            modifier = Modifier
                                .offset {
                                    androidx.compose.ui.unit.IntOffset(
                                        (offset.x - 24 * density.density).toInt(),
                                        (offset.y - 48 * density.density).toInt()
                                    )
                                }
                                .size(48.dp)
                                .clickable {
                                    selectedPet = pet
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (pet.isUrgent) Color(0xFFD32F2F) else MaterialTheme.colorScheme.primary
                                        )
                                        .border(2.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Pets,
                                        contentDescription = pet.name,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                // Map Pin Marker Triangle mock
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "",
                                    tint = if (pet.isUrgent) Color(0xFFD32F2F) else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .offset(y = (-6).dp)
                                )
                            }
                        }
                    }

                    // Render other simulated user pins (Only in simulated Canvas mode!)
                    simulatedUserOffsets.forEach { entry ->
                        val name = entry.first
                        val offset = entry.second

                        Box(
                            modifier = Modifier
                                .offset {
                                    androidx.compose.ui.unit.IntOffset(
                                        (offset.x - 14 * density.density).toInt(),
                                        (offset.y - 14 * density.density).toInt()
                                    )
                                }
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0288D1))
                                .border(2.dp, Color.White, CircleShape)
                                .clickable {
                                    viewModel.triggerSimulatedPush("📡 Comunicación Encriptada con $name: 'Mi canal de búsqueda está en línea en este sector.'")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = name,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    // Pulsing user custom location pin (Only in simulated Canvas mode!)
                    Box(
                        modifier = Modifier
                            .offset {
                                androidx.compose.ui.unit.IntOffset(
                                    (userLocationOffset.x - 12 * density.density).toInt(),
                                    (userLocationOffset.y - 12 * density.density).toInt()
                                )
                            }
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary)
                            .border(3.dp, Color.White, CircleShape)
                    )
                }

                // Warning Overlay for relocation mode (Directly aligned inside the Map BoxScope!)
                if (relocatingPet != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(AuraRadius.Medium),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(AuraSpacing.Medium)
                            .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(AuraRadius.Medium))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = AuraSpacing.Medium, vertical = AuraSpacing.Compact),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(AuraSpacing.Compact))
                            Text(
                                text = "Modo Reubicación: Toca el mapa para posicionar a ${relocatingPet!!.name}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // Reusable atomic zoom/recenter controls (Aligned inside the Map BoxScope!)
                MapCameraControls(
                    hasMaps = hasMaps,
                    scale = scale,
                    onScaleChange = { scale = it },
                    panOffset = panOffset,
                    onPanOffsetChange = { panOffset = it },
                    userLat = userLat,
                    userLon = userLon,
                    cameraPositionState = cameraPositionState,
                    coroutineScope = coroutineScope,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(AuraSpacing.Medium)
                )

                // Reusable atomic detailed floating pet card (Aligned inside the Map BoxScope!)
                androidx.compose.animation.AnimatedVisibility(
                    visible = selectedPet != null,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(AuraSpacing.Medium)
                ) {
                    val pet = selectedPet
                    if (pet != null) {
                        MapPetDetailCard(
                            pet = pet,
                            onDismiss = { selectedPet = null },
                            onRelocateClick = { relocatingPet = pet },
                            onAlertClick = {
                                viewModel.addPoints(50)
                                viewModel.triggerSimulatedPush("🚨 ALARMA GEOLOCALIZADA: Se emitió alerta push general a 42 rescatistas en el cuadrante de 2km de ${pet.name}. +50 pts")
                            }
                        )
                    }
                }
            } // Close Map Container Box
        } // Close Column
    } // Close Outer Box
}
