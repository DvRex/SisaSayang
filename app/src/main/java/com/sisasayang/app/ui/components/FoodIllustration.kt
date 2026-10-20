package com.sisasayang.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sisasayang.app.domain.model.FoodCategory

/**
 * Reusable Compose component that renders a playful food sticker illustration.
 *
 * Resolves illustrations dynamically based on the food's specific name (e.g. Tempe, Ayam, Cabe),
 * falling back gracefully to the FoodCategory sticker when no specific illustration matches.
 */
@Composable
fun FoodIllustration(
    category: FoodCategory,
    foodName: String? = null,
    size: Dp = 32.dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val drawableRes = FoodIllustrationResolver.resolve(
        foodName = foodName,
        category = category
    )

    Image(
        painter = painterResource(id = drawableRes),
        contentDescription = contentDescription ?: foodName ?: category.displayName,
        modifier = modifier.size(size)
    )
}
