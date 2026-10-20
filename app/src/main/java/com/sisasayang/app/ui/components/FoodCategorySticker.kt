package com.sisasayang.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sisasayang.app.domain.model.FoodCategory

/**
 * Backwards-compatible sticker component that delegates to [FoodIllustration].
 */
@Composable
fun FoodCategorySticker(
    category: FoodCategory,
    size: Int = 32,
    modifier: Modifier = Modifier
) {
    FoodIllustration(
        category = category,
        foodName = null,
        size = size.dp,
        modifier = modifier,
        contentDescription = category.displayName
    )
}
