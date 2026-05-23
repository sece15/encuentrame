package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AuraRadius
import com.example.ui.theme.AuraSpacing
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale

@Composable
fun PetAvatar(
    species: String,
    breed: String,
    imageType: String,
    modifier: Modifier = Modifier
) {
    // Select warm emotional gradients matched to psychological response
    val gradientBrushes = when (imageType.lowercase()) {
        "golden" -> Brush.linearGradient(listOf(Color(0xFFFABE58), Color(0xFFF05A3E)))
        "husky" -> Brush.sweepGradient(listOf(Color(0xFF3A8E7D), Color(0xFF76C4D4), Color(0xFF386FA4)))
        "persian" -> Brush.radialGradient(listOf(Color(0xFFFFC0CB), Color(0xFFE08EBF)))
        "siamese" -> Brush.linearGradient(listOf(Color(0xFFECE4D6), Color(0xFF8B7765)))
        "pug" -> Brush.linearGradient(listOf(Color(0xFFE3DCC8), Color(0xFFAC9C86)))
        "beagle" -> Brush.sweepGradient(listOf(Color(0xFFD2691E), Color(0xFFCD853F), Color(0xFF5A4D41)))
        else -> Brush.sweepGradient(listOf(Color(0xFFF05A3E), Color(0xFFFABE58), Color(0xFF3A8E7D)))
    }

    val petEmoji = when {
        species.lowercase().contains("perro") -> "🐾🐶"
        species.lowercase().contains("gato") -> "🐾🐱"
        else -> "🐾🐰"
    }

    val imageUrl = when (imageType.lowercase()) {
        "golden" -> "https://images.unsplash.com/photo-1552053831-71594a27632d?auto=format&fit=crop&q=80&w=600"
        "husky" -> "https://images.unsplash.com/photo-1531804055935-76f44d7c3621?auto=format&fit=crop&q=80&w=600"
        "persian" -> "https://images.unsplash.com/photo-1614959107765-758064b36fd0?auto=format&fit=crop&q=80&w=600"
        "siamese" -> "https://images.unsplash.com/photo-1513245543132-31f507417b26?auto=format&fit=crop&q=80&w=600"
        "pug" -> "https://images.unsplash.com/photo-1517849845537-4d257902454a?auto=format&fit=crop&q=80&w=600"
        "beagle" -> "https://images.unsplash.com/photo-1505628346881-b72b27e84530?auto=format&fit=crop&q=80&w=600"
        "tabby" -> "https://images.unsplash.com/photo-1573865526739-10659fec78a5?auto=format&fit=crop&q=80&w=600"
        else -> "https://images.unsplash.com/photo-1543466835-00a7907e9de1?auto=format&fit=crop&q=80&w=600"
    }

    Box(
        modifier = modifier
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(AuraRadius.Large))
            .background(gradientBrushes),
        contentAlignment = Alignment.Center
    ) {
        // Aesthetic Background Circle patterns following Golden Ratio sizing (AuraSpacing) - offline fallback
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.15f),
                radius = size.minDimension / 1.618f,
                style = Stroke(width = 4.dp.toPx())
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = size.minDimension / (1.618f * 1.618f),
                style = Stroke(width = 2.dp.toPx())
            )
        }

        // Animated symbol and label - offline fallback
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(AuraSpacing.Medium)
        ) {
            Box(
                modifier = Modifier
                    .size(AuraSpacing.Huge)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f))
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = petEmoji,
                    fontSize = 40.sp,
                    textAlign = TextAlign.Center
                )
            }
            
            Spacer(modifier = Modifier.height(AuraSpacing.Medium))
            
            Text(
                text = breed.uppercase(),
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.4f), shape = CircleShape)
                    .padding(horizontal = AuraSpacing.Medium, vertical = AuraSpacing.Tiny)
            )
        }

        // Load dynamic real pet image on top
        AsyncImage(
            model = imageUrl,
            contentDescription = "Foto de $breed",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}
