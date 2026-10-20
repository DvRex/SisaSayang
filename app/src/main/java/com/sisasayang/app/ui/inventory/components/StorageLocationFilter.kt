package com.sisasayang.app.ui.inventory.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import com.sisasayang.app.ui.animation.MotionTokens
import com.sisasayang.app.ui.animation.tactileClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sisasayang.app.domain.model.StorageLocation

@Composable
fun StorageLocationFilter(
    selectedLocation: StorageLocation?,
    selectedCustomLocation: String? = null,
    availableCustomLocations: List<String> = emptyList(),
    onFilterSelected: (location: StorageLocation?, customLocation: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // "Semua Lokasi" Chip
        WashiFilterChip(
            title = "Semua Lokasi",
            isSelected = selectedLocation == null && selectedCustomLocation == null,
            onClick = { onFilterSelected(null, null) }
        )

        // Built-in Standard Locations
        StorageLocation.entries.filter { it != StorageLocation.OTHER }.forEach { location ->
            WashiFilterChip(
                title = location.displayName,
                isSelected = selectedLocation == location && selectedCustomLocation == null,
                onClick = { onFilterSelected(location, null) }
            )
        }

        // Custom Locations (if any created)
        availableCustomLocations.forEach { customName ->
            WashiFilterChip(
                title = customName,
                isCustom = true,
                isSelected = selectedLocation == StorageLocation.OTHER && selectedCustomLocation == customName,
                onClick = { onFilterSelected(StorageLocation.OTHER, customName) }
            )
        }
    }
}

/**
 * Backward compatibility overload
 */
@Composable
fun StorageLocationFilter(
    selectedLocation: StorageLocation?,
    onLocationSelected: (StorageLocation?) -> Unit,
    modifier: Modifier = Modifier
) {
    StorageLocationFilter(
        selectedLocation = selectedLocation,
        selectedCustomLocation = null,
        availableCustomLocations = emptyList(),
        onFilterSelected = { loc, _ -> onLocationSelected(loc) },
        modifier = modifier
    )
}

/**
 * Tactile Washi Tape Filter Chip with playful sticker aesthetics
 */
@Composable
private fun WashiFilterChip(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isCustom: Boolean = false
) {
    val targetContainerColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surface
    }

    val targetContentColor = if (isSelected) {
        Color.White
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    val targetBorderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
    }

    val containerColor by androidx.compose.animation.animateColorAsState(
        targetValue = targetContainerColor,
        animationSpec = com.sisasayang.app.ui.animation.MotionTokens.interactionTween(),
        label = "filterChipContainerColor"
    )

    val contentColor by androidx.compose.animation.animateColorAsState(
        targetValue = targetContentColor,
        animationSpec = com.sisasayang.app.ui.animation.MotionTokens.interactionTween(),
        label = "filterChipContentColor"
    )

    val borderColor by androidx.compose.animation.animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = com.sisasayang.app.ui.animation.MotionTokens.interactionTween(),
        label = "filterChipBorderColor"
    )

    val elevation by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (isSelected) 1.5.dp else 0.dp,
        animationSpec = com.sisasayang.app.ui.animation.MotionTokens.interactionTween(),
        label = "filterChipElevation"
    )

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = BorderStroke(1.2.dp, borderColor),
        shadowElevation = elevation,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .tactileClickable(pressedScale = 0.93f) { onClick() }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            if (isCustom && !isSelected) {
                Icon(
                    imageVector = Icons.Default.Place,
                    contentDescription = null,
                    tint = contentColor.copy(alpha = 0.7f),
                    modifier = Modifier.size(13.dp)
                )
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = isSelected,
                enter = androidx.compose.animation.scaleIn(com.sisasayang.app.ui.animation.MotionTokens.playfulPopSpring(0.7f, 500f)) +
                        androidx.compose.animation.fadeIn(com.sisasayang.app.ui.animation.MotionTokens.fastTween()),
                exit = androidx.compose.animation.scaleOut(com.sisasayang.app.ui.animation.MotionTokens.fastTween()) +
                        androidx.compose.animation.fadeOut(com.sisasayang.app.ui.animation.MotionTokens.fastTween())
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor
            )
        }
    }
}
