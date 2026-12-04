package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Nightlife
import androidx.compose.material.icons.filled.PedalBike
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Toys
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold

@Composable
fun UserAvatar(
    avatarUrl: String,
    displayName: String,
    size: Dp = 48.dp,
    online: Boolean? = null,
    frameId: String = "",
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(size)) {
        val (borderWidth, borderBrush) = when (frameId) {
            "frame_royal_gold" -> 3.dp to Brush.linearGradient(
                listOf(StarGold, Color(0xFFFFF3B0), Color(0xFFFF9F1C), StarGold)
            )
            "frame_flame_host" -> 3.dp to Brush.linearGradient(
                listOf(CoralPulse, Color(0xFFFF7B00), StarGold, CoralPulse)
            )
            "frame_neon_cyber" -> 3.dp to Brush.linearGradient(
                listOf(CyanGlow, ElectricViolet, CyanGlow)
            )
            "frame_crown_vip" -> 3.dp to Brush.linearGradient(
                listOf(StarGold, CoralPulse, ElectricViolet, StarGold)
            )
            else -> 2.dp to Brush.linearGradient(listOf(CoralPulse, StarGold, ElectricViolet))
        }
        val contentPadding = if (frameId.isNotBlank()) 2.dp else 0.dp
        if (avatarUrl.isNotBlank()) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = "$displayName avatar",
                contentScale = ContentScale.Crop,
                error = painterResource(id = R.drawable.img_avatar_star),
                placeholder = painterResource(id = R.drawable.img_avatar_star),
                modifier = Modifier
                    .fillMaxSize()
                    .border(borderWidth, borderBrush, CircleShape)
                    .padding(contentPadding)
                    .clip(CircleShape)
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.img_avatar_star),
                contentDescription = "$displayName avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .border(borderWidth, borderBrush, CircleShape)
                    .padding(contentPadding)
                    .clip(CircleShape)
            )
        }
        if (frameId.isNotBlank()) {
            val (crestIcon, crestColor, badgeBg) = when (frameId) {
                "frame_flame_host" -> Triple(Icons.Filled.LocalFireDepartment, StarGold, CoralPulse)
                "frame_neon_cyber" -> Triple(Icons.Filled.AutoAwesome, Color(0xFF041C24), CyanGlow)
                "frame_crown_vip" -> Triple(Icons.Filled.EmojiEvents, Color(0xFF231100), StarGold)
                else -> Triple(Icons.Filled.Star, Color(0xFF231100), StarGold)
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size((size * 0.34f).coerceIn(12.dp, 22.dp))
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(badgeBg)
                    .border(1.dp, Color(0xFF140B24), CircleShape)
            ) {
                Icon(
                    imageVector = crestIcon,
                    contentDescription = "VIP Frame",
                    tint = crestColor,
                    modifier = Modifier.size((size * 0.2f).coerceIn(8.dp, 14.dp))
                )
            }
        }
        if (online != null) {
            Box(
                modifier = Modifier
                    .size((size * 0.28f).coerceAtLeast(10.dp))
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(if (online) EmeraldLive else Color.Gray)
                    .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
            )
        }
    }
}

fun shopIconForKey(iconKey: String): Pair<ImageVector, Color> = when (iconKey.lowercase()) {
    "lion" -> Icons.Filled.Pets to StarGold
    "car" -> Icons.Filled.DirectionsCar to CyanGlow
    "motorcycle" -> Icons.Filled.TwoWheeler to CoralPulse
    "cycle" -> Icons.Filled.PedalBike to EmeraldLive
    "frame_gold" -> Icons.Filled.Star to StarGold
    "frame_flame" -> Icons.Filled.LocalFireDepartment to CoralPulse
    "frame_neon" -> Icons.Filled.AutoAwesome to CyanGlow
    "frame_crown" -> Icons.Filled.EmojiEvents to Color(0xFFFFD54F)
    else -> Icons.Filled.AutoAwesome to StarGold
}

@Composable
fun ShopItemBadge(
    iconKey: String,
    category: String,
    size: Dp = 48.dp
) {
    val (icon, tint) = shopIconForKey(iconKey)
    val shape = if (category.equals("FRAME", ignoreCase = true)) CircleShape else RoundedCornerShape(14.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(tint.copy(alpha = 0.28f), ElectricViolet.copy(alpha = 0.24f))
                )
            )
            .border(1.5.dp, tint.copy(alpha = 0.7f), shape)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = iconKey,
            tint = tint,
            modifier = Modifier.size(size * 0.56f)
        )
    }
}

@Composable
fun RoomCoverImage(
    coverKey: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val resId = when (coverKey) {
        "music" -> R.drawable.img_room_music
        "party" -> R.drawable.img_room_party
        else -> R.drawable.img_hero_stage
    }
    Image(
        painter = painterResource(id = resId),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}

fun giftIconForKey(iconKey: String): Pair<ImageVector, Color> = when (iconKey.lowercase()) {
    "pop_pass" -> Icons.Filled.ConfirmationNumber to Color(0xFF9E8CFF)
    "crown" -> Icons.Filled.EmojiEvents to StarGold
    "hippo" -> Icons.Filled.Pets to Color(0xFF7FA6FF)
    "bear" -> Icons.Filled.Toys to Color(0xFFFFA8B8)
    "diamond" -> Icons.Filled.Diamond to CyanGlow
    "swan" -> Icons.Filled.Nightlife to Color(0xFFB388FF)
    "grapes" -> Icons.Filled.Eco to Color(0xFFA46BFF)
    "cherry" -> Icons.Filled.Spa to Color(0xFFFF3B6B)
    "kiss" -> Icons.Filled.Favorite to Color(0xFFFF3D5A)
    "rose" -> Icons.Filled.LocalFlorist to CoralPulse
    "clap" -> Icons.Filled.ThumbUp to Color(0xFFFFC168)
    "lollipop" -> Icons.Filled.Cake to Color(0xFFE066FF)
    "heart" -> Icons.Filled.Favorite to Color(0xFFFF4081)
    "rocket" -> Icons.Filled.RocketLaunch to CyanGlow
    "castle" -> Icons.Filled.Castle to ElectricViolet
    "coin" -> Icons.Filled.MonetizationOn to StarGold
    else -> Icons.Filled.AutoAwesome to StarGold
}

@Composable
fun GiftBadge(
    iconKey: String,
    size: Dp = 44.dp
) {
    val (icon, tint) = giftIconForKey(iconKey)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    listOf(tint.copy(alpha = 0.28f), ElectricViolet.copy(alpha = 0.18f))
                )
            )
            .border(1.dp, tint.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
    ) {
        Icon(
            imageVector = icon,
            contentDescription = iconKey,
            tint = tint,
            modifier = Modifier.size(size * 0.58f)
        )
    }
}

@Composable
fun MetricChip(
    icon: ImageVector,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = tint.copy(alpha = 0.14f),
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Filled.Star,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(CoralPulse.copy(alpha = 0.15f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = CoralPulse,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
