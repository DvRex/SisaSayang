package com.sisasayang.app.ui.inventory.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import com.sisasayang.app.ui.animation.tactileClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WarningAmber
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sisasayang.app.domain.model.FoodItem
import com.sisasayang.app.ui.components.FoodIllustration
import com.sisasayang.app.ui.theme.ButterYellow
import com.sisasayang.app.ui.theme.ButterYellowContainer
import com.sisasayang.app.ui.theme.FreshGreen
import com.sisasayang.app.ui.theme.FreshGreenContainer
import com.sisasayang.app.ui.theme.FreshGreenDark
import com.sisasayang.app.ui.theme.OnButterYellowContainer
import com.sisasayang.app.ui.theme.TomatoCoral
import com.sisasayang.app.ui.theme.TomatoCoralContainer
import com.sisasayang.app.ui.theme.TomatoCoralDark
import com.sisasayang.app.ui.util.DateUtils

private data class ExpiryBadgeInfo(
    val text: String,
    val containerColor: Color,
    val contentColor: Color,
    val isAlert: Boolean
)

@Composable
fun FoodCard(
    food: FoodItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val now = System.currentTimeMillis()
    val expiryDate = food.expiryDate

    val badgeInfo = when {
        expiryDate == null -> ExpiryBadgeInfo(
            text = "Tanpa exp",
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            isAlert = false
        )
        expiryDate < now -> ExpiryBadgeInfo(
            text = "Kedaluwarsa",
            containerColor = TomatoCoral,
            contentColor = Color.White,
            isAlert = true
        )
        else -> {
            val daysLeft = ((expiryDate - now) / (1000L * 60 * 60 * 24)).toInt()
            when {
                daysLeft <= 1 -> ExpiryBadgeInfo(
                    text = if (daysLeft <= 0) "Hari ini!" else "Sisa 1 hari!",
                    containerColor = TomatoCoralContainer,
                    contentColor = TomatoCoralDark,
                    isAlert = true
                )
                daysLeft <= 3 -> ExpiryBadgeInfo(
                    text = "Sisa $daysLeft hari",
                    containerColor = ButterYellowContainer,
                    contentColor = OnButterYellowContainer,
                    isAlert = false
                )
                else -> ExpiryBadgeInfo(
                    text = "Exp: ${DateUtils.formatDate(expiryDate)}",
                    containerColor = FreshGreenContainer,
                    contentColor = FreshGreenDark,
                    isAlert = false
                )
            }
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .tactileClickable(pressedScale = 0.95f) { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Main Top Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category Sticker Container
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    FoodIllustration(
                        category = food.category,
                        foodName = food.name,
                        size = 32.dp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Name & Location Info
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = food.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = food.displayLocation,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = food.category.displayName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Quantity Washi Pill
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ButterYellowContainer,
                    border = BorderStroke(1.dp, ButterYellow.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = food.formattedQuantity,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnButterYellowContainer,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bottom Metadata Strip: Expiry Status Badge, Opened Indicator & Price Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Expiry Badge
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = badgeInfo.containerColor
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            if (badgeInfo.isAlert) {
                                Icon(
                                    imageVector = Icons.Default.WarningAmber,
                                    contentDescription = null,
                                    tint = badgeInfo.contentColor,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Text(
                                text = badgeInfo.text,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = badgeInfo.contentColor
                            )
                        }
                    }

                    // Opened Package Indicator (if opened)
                    if (food.isOpened) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = FreshGreenContainer,
                            border = BorderStroke(1.dp, FreshGreen.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = if (food.openedDate != null) "Dibuka: ${DateUtils.formatDate(food.openedDate)}" else "Kemasan Terbuka",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = FreshGreenDark,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Price (if specified)
                if (food.purchasePrice != null) {
                    Text(
                        text = food.formattedPrice,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

