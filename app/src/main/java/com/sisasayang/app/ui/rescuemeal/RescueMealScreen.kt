package com.sisasayang.app.ui.rescuemeal

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.sisasayang.app.ui.animation.MotionTokens
import com.sisasayang.app.ui.animation.staggeredEntrance
import com.sisasayang.app.ui.animation.tactileClickable
import com.sisasayang.app.ui.animation.tactilePressOnly
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sisasayang.app.R
import com.sisasayang.app.domain.model.FoodCategory
import com.sisasayang.app.domain.model.FoodItem
import com.sisasayang.app.domain.model.FoodUnit
import com.sisasayang.app.domain.model.RecipeExecutionDeduction
import com.sisasayang.app.domain.model.RecipeExecutionResult
import com.sisasayang.app.ui.AppViewModelProvider
import com.sisasayang.app.ui.components.AppEmptyState
import com.sisasayang.app.ui.components.FoodIllustration
import com.sisasayang.app.ui.components.JournalSectionHeader
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.round

/**
 * Structured recipe ingredient specification for inventory deduction & matching
 */
data class RecipeIngredient(
    val name: String,
    val defaultQuantity: Double = 1.0,
    val unit: FoodUnit = FoodUnit.BUAH,
    val isPrimary: Boolean = true
)

/**
 * Domain-friendly representation of a curated Rescue Meal recipe for college living
 */
data class RescueRecipe(
    val id: String,
    val name: String,
    val description: String,
    val estimatedTimeMinutes: Int,
    val portions: Int,
    val category: FoodCategory,
    val ingredients: List<RecipeIngredient>,
    val steps: List<String>
) {
    val requiredIngredients: List<String>
        get() = ingredients.map { it.name }
}

// Curated kos-friendly rescue recipes (compliant with PRD FR-RES-001, FR-RES-002, R-03, and BR-07)
val CuratedRescueRecipes = listOf(
    RescueRecipe(
        id = "recipe_nasgor",
        name = "Nasi Goreng Penyelamat",
        description = "Menu sakti anak kos untuk olah sisa nasi, telur, dan aneka bumbu sebelum layu.",
        estimatedTimeMinutes = 15,
        portions = 1,
        category = FoodCategory.COOKED_LEFTOVER,
        ingredients = listOf(
            RecipeIngredient(name = "Nasi", defaultQuantity = 1.0, unit = FoodUnit.PORSI, isPrimary = true),
            RecipeIngredient(name = "Telur", defaultQuantity = 1.0, unit = FoodUnit.BUTIR, isPrimary = true),
            RecipeIngredient(name = "Bawang", defaultQuantity = 2.0, unit = FoodUnit.BUAH, isPrimary = false),
            RecipeIngredient(name = "Cabai", defaultQuantity = 2.0, unit = FoodUnit.BUAH, isPrimary = false),
            RecipeIngredient(name = "Kecap", defaultQuantity = 1.0, unit = FoodUnit.BUNGKUS, isPrimary = false)
        ),
        steps = listOf(
            "Cincang halus bawang merah, bawang putih, dan cabai.",
            "Panaskan sedikit minyak, tumis bumbu cincang hingga harum.",
            "Orak-arik telur di tepi wajan, lalu masukkan sayuran sisa yang dipotong kecil.",
            "Masukkan nasi, tambahkan kecap manis dan garam secukupnya.",
            "Aduk merata dengan api sedang hingga matang meresap. Siap disajikan!"
        )
    ),
    RescueRecipe(
        id = "recipe_omelet",
        name = "Omelet Sayur Kos",
        description = "Perpaduan telur kocok dengan sisa sayur kulkas yang renyah dan bergizi.",
        estimatedTimeMinutes = 10,
        portions = 1,
        category = FoodCategory.FRESH_PROTEIN,
        ingredients = listOf(
            RecipeIngredient(name = "Telur", defaultQuantity = 2.0, unit = FoodUnit.BUTIR, isPrimary = true),
            RecipeIngredient(name = "Bayam", defaultQuantity = 1.0, unit = FoodUnit.IKAT, isPrimary = true),
            RecipeIngredient(name = "Wortel", defaultQuantity = 1.0, unit = FoodUnit.BUAH, isPrimary = false),
            RecipeIngredient(name = "Bawang", defaultQuantity = 1.0, unit = FoodUnit.BUAH, isPrimary = false)
        ),
        steps = listOf(
            "Iris tipis sayur (bayam/wortel) dan bawang.",
            "Kocok telur bersama garam, lada, dan irisan sayuran.",
            "Tuang ke wajan panas dengan sedikit minyak.",
            "Masak dengan api kecil hingga kedua sisi matang kecokelatan."
        )
    ),
    RescueRecipe(
        id = "recipe_tumis_sawi",
        name = "Tumis Sayur Bawang Gurih",
        description = "Tumisan kilat wangi bawang putih untuk menyelamatkan sayuran daun sebelum rusak.",
        estimatedTimeMinutes = 10,
        portions = 1,
        category = FoodCategory.VEGETABLES,
        ingredients = listOf(
            RecipeIngredient(name = "Sawi", defaultQuantity = 1.0, unit = FoodUnit.IKAT, isPrimary = true),
            RecipeIngredient(name = "Bawang", defaultQuantity = 2.0, unit = FoodUnit.BUAH, isPrimary = false),
            RecipeIngredient(name = "Cabai", defaultQuantity = 2.0, unit = FoodUnit.BUAH, isPrimary = false)
        ),
        steps = listOf(
            "Potong sayuran daun dan bersihkan dengan air mengalir.",
            "Geprek bawang putih dan iris cabai.",
            "Tumis bawang dan cabai hingga wangi semerbak.",
            "Masukkan sayur, beri sedikit air, garam, dan kaldu bubuk.",
            "Masak cepat selama 2-3 menit agar sayur tetap segar dan renyah."
        )
    ),
    RescueRecipe(
        id = "recipe_sop_bening",
        name = "Sop Bening Campur",
        description = "Kuah bening hangat yang fleksibel untuk segala jenis sayur potong di dapur kos.",
        estimatedTimeMinutes = 20,
        portions = 2,
        category = FoodCategory.VEGETABLES,
        ingredients = listOf(
            RecipeIngredient(name = "Wortel", defaultQuantity = 1.0, unit = FoodUnit.BUAH, isPrimary = true),
            RecipeIngredient(name = "Kentang", defaultQuantity = 1.0, unit = FoodUnit.BUAH, isPrimary = true),
            RecipeIngredient(name = "Buncis", defaultQuantity = 1.0, unit = FoodUnit.BUNGKUS, isPrimary = false),
            RecipeIngredient(name = "Bawang", defaultQuantity = 2.0, unit = FoodUnit.BUAH, isPrimary = false)
        ),
        steps = listOf(
            "Potong dadu wortel dan kentang.",
            "Didihkan air di panci, tumis bawang halus secara terpisah lalu masukkan ke air mendidih.",
            "Masukkan kentang dan wortel hingga setengah empuk.",
            "Tambahkan buncis/daun seledri, bumbui garam, merica, dan kaldu.",
            "Sajikan selagi hangat."
        )
    ),
    RescueRecipe(
        id = "recipe_tumis_tahu_tempe",
        name = "Tumis Tahu Tempe Kecap",
        description = "Lauk berprotein tinggi, manis gurih meresap, dan awet disimpan.",
        estimatedTimeMinutes = 15,
        portions = 2,
        category = FoodCategory.FRESH_PROTEIN,
        ingredients = listOf(
            RecipeIngredient(name = "Tempe", defaultQuantity = 1.0, unit = FoodUnit.BUAH, isPrimary = true),
            RecipeIngredient(name = "Tahu", defaultQuantity = 2.0, unit = FoodUnit.BUAH, isPrimary = true),
            RecipeIngredient(name = "Kecap", defaultQuantity = 1.0, unit = FoodUnit.BUNGKUS, isPrimary = false),
            RecipeIngredient(name = "Bawang", defaultQuantity = 2.0, unit = FoodUnit.BUAH, isPrimary = false)
        ),
        steps = listOf(
            "Potong dadu tahu dan tempe, goreng setengah matang.",
            "Tumis bawang putih, bawang merah, dan cabai hingga harum.",
            "Masukkan tahu dan tempe goreng.",
            "Tambahkan kecap manis, sedikit air, dan garam.",
            "Aduk hingga kuah menyusut dan bumbu meresap sempurna."
        )
    ),
    RescueRecipe(
        id = "recipe_mie_nyemek",
        name = "Mie Nyemek Sayur Telur",
        description = "Kreasi mi instan gurih kaya gizi dengan limpahan sisa sayuran dan telur.",
        estimatedTimeMinutes = 12,
        portions = 1,
        category = FoodCategory.COOKED_LEFTOVER,
        ingredients = listOf(
            RecipeIngredient(name = "Mi", defaultQuantity = 1.0, unit = FoodUnit.BUNGKUS, isPrimary = true),
            RecipeIngredient(name = "Telur", defaultQuantity = 1.0, unit = FoodUnit.BUTIR, isPrimary = true),
            RecipeIngredient(name = "Sawi", defaultQuantity = 1.0, unit = FoodUnit.IKAT, isPrimary = false),
            RecipeIngredient(name = "Cabai", defaultQuantity = 2.0, unit = FoodUnit.BUAH, isPrimary = false),
            RecipeIngredient(name = "Bawang", defaultQuantity = 1.0, unit = FoodUnit.BUAH, isPrimary = false)
        ),
        steps = listOf(
            "Iris cabai dan bawang putih, tumis dengan sedikit minyak hingga harum.",
            "Tuang air sekitar 300 ml, biarkan hingga mulai mendidih.",
            "Masukkan mi instan beserta bumbunya.",
            "Pecahkan telur langsung ke kuah, aduk pelan agar kuah sedikit kental (nyemek).",
            "Masukkan sayuran sawi sesaat sebelum matang agar tetap renyah."
        )
    ),
    RescueRecipe(
        id = "recipe_perkedel_tahu",
        name = "Perkedel Tahu Goreng Gurih",
        description = "Camilan atau lauk renyah untuk memanfaatkan tahu sisa di kulkas kos.",
        estimatedTimeMinutes = 15,
        portions = 2,
        category = FoodCategory.FRESH_PROTEIN,
        ingredients = listOf(
            RecipeIngredient(name = "Tahu", defaultQuantity = 3.0, unit = FoodUnit.BUAH, isPrimary = true),
            RecipeIngredient(name = "Telur", defaultQuantity = 1.0, unit = FoodUnit.BUTIR, isPrimary = true),
            RecipeIngredient(name = "Bawang", defaultQuantity = 2.0, unit = FoodUnit.BUAH, isPrimary = false)
        ),
        steps = listOf(
            "Hancurkan tahu menggunakan garpu sampai lembut.",
            "Haluskan bawang putih, campurkan ke adonan tahu bersama garam dan lada.",
            "Bentuk bulat pipih, celupkan ke kocokan telur.",
            "Goreng dalam minyak panas sedang hingga kuning keemasan."
        )
    ),
    RescueRecipe(
        id = "recipe_balado_telur",
        name = "Balado Telur Kilat",
        description = "Lauk pedas manis nikmat yang mudah dibuat untuk stok makan seharian.",
        estimatedTimeMinutes = 15,
        portions = 2,
        category = FoodCategory.FRESH_PROTEIN,
        ingredients = listOf(
            RecipeIngredient(name = "Telur", defaultQuantity = 2.0, unit = FoodUnit.BUTIR, isPrimary = true),
            RecipeIngredient(name = "Cabai", defaultQuantity = 3.0, unit = FoodUnit.BUAH, isPrimary = true),
            RecipeIngredient(name = "Tomat", defaultQuantity = 1.0, unit = FoodUnit.BUAH, isPrimary = false),
            RecipeIngredient(name = "Bawang", defaultQuantity = 2.0, unit = FoodUnit.BUAH, isPrimary = false)
        ),
        steps = listOf(
            "Rebus atau ceplok telur sesuai selera, tiriskan.",
            "Haluskan atau ulek kasar cabai, bawang merah, dan tomat.",
            "Tumis sambal balado dengan sedikit minyak hingga matang dan tidak langu.",
            "Tambahkan garam dan gula secukupnya, masukkan telur.",
            "Aduk perlahan hingga telur terbalut bumbu sambal merata."
        )
    )
)

data class RecipeMatchResult(
    val recipe: RescueRecipe,
    val matchedFoods: List<FoodItem>,
    val missingIngredients: List<String>,
    val urgentFoods: List<FoodItem>,
    val tier: MatchTier
)

enum class MatchTier(val title: String, val sortOrder: Int) {
    TIER_1_READY("Bisa Dimasak!", 1),
    TIER_2_ALMOST("Kurang 1-2 Bahan", 2),
    TIER_3_SHOPPING("Perlu Belanja", 3)
}

/**
 * Intelligent word-token ingredient matcher (avoids substring false positives like "Bayam" matching "Ayam")
 */
fun isIngredientMatch(foodName: String, ingredientName: String): Boolean {
    val fName = foodName.trim().lowercase()
    val iName = ingredientName.trim().lowercase()

    // 1. Exact match
    if (fName == iName) return true

    // 2. Tokenized word-boundary matching
    val foodWords = fName.split("\\s+".toRegex())
        .map { it.trim().trim(',', '.', '-', '(', ')') }
        .filter { it.isNotBlank() }
    val ingredientWords = iName.split("\\s+".toRegex())
        .map { it.trim().trim(',', '.', '-', '(', ')') }
        .filter { it.isNotBlank() }

    if (foodWords.any { it == iName } || ingredientWords.any { it == fName }) return true
    if (foodWords.any { fw -> ingredientWords.any { iw -> fw == iw } }) return true

    return false
}

@Composable
fun RescueMealScreen(
    foodList: List<FoodItem>,
    onAddFoodClick: () -> Unit,
    onFoodClick: (Long) -> Unit,
    onNavigateToHistory: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: RescueMealViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val now = System.currentTimeMillis()
    val threeDaysMillis = 3 * 86_400_000L

    var selectedRecipeForDetails by remember { mutableStateOf<RescueRecipe?>(null) }
    val executionState by viewModel.executionState.collectAsState()

    // Algorithm: Evaluate recipe match against current active inventory (PRD BR-07)
    val recipeResults = remember(foodList) {
        CuratedRescueRecipes.map { recipe ->
            val matched = mutableListOf<FoodItem>()
            val missing = mutableListOf<String>()

            recipe.ingredients.forEach { ingredient ->
                val foundFood = foodList.firstOrNull { food ->
                    isIngredientMatch(food.name, ingredient.name)
                }
                if (foundFood != null) {
                    matched.add(foundFood)
                } else {
                    missing.add(ingredient.name)
                }
            }

            val urgent = matched.filter { food ->
                food.expiryDate != null && (food.expiryDate - now) <= threeDaysMillis
            }

            val tier = when {
                missing.isEmpty() -> MatchTier.TIER_1_READY
                missing.size <= 2 -> MatchTier.TIER_2_ALMOST
                else -> MatchTier.TIER_3_SHOPPING
            }

            RecipeMatchResult(
                recipe = recipe,
                matchedFoods = matched,
                missingIngredients = missing,
                urgentFoods = urgent,
                tier = tier
            )
        }.sortedWith(
            compareBy(
                { it.urgentFoods.isEmpty() }, // Urgent rescue recipes first!
                { it.tier.sortOrder },
                { it.missingIngredients.size }
            )
        )
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Masthead
            JournalSectionHeader(
                title = "Rescue Meal",
                subtitle = "Ide olahan cerdas dari stok dapur kosmu",
                badgeText = "🍳 ${recipeResults.count { it.tier == MatchTier.TIER_1_READY }} Siap Masak",
                badgeContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                badgeContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier
                    .staggeredEntrance(index = 0, baseDelayMs = 45)
                    .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 8.dp)
            )

            if (foodList.isEmpty()) {
                // Empty State when inventory is blank (PRD BR-08)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AppEmptyState(
                        title = "Dapur Kos Masih Kosong",
                        body = "Tambahkan minimal 1-2 bahan di inventaris untuk melihat ide masakan penyelamat!",
                        illustrationRes = R.drawable.ic_sticker_pot,
                        ctaText = "Catat Bahan Dapur",
                        ctaIcon = Icons.Default.Add,
                        onCtaClick = onAddFoodClick
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(
                        items = recipeResults,
                        key = { it.recipe.id },
                        contentType = { "recipe_card" }
                    ) { result ->
                        RecipeMatchCard(
                            result = result,
                            onClick = { selectedRecipeForDetails = result.recipe },
                            modifier = Modifier.animateItem(
                                fadeInSpec = MotionTokens.mediumTween(),
                                placementSpec = MotionTokens.tactileSpring(0.8f, 380f),
                                fadeOutSpec = MotionTokens.fastTween()
                            )
                        )
                    }
                }
            }
        }
    }

    // Recipe Detail & Execution Dialog (PRD FR-RES-006)
    selectedRecipeForDetails?.let { recipe ->
        RecipeDetailAndExecutionDialog(
            recipe = recipe,
            availableInventory = foodList,
            isExecuting = executionState is RecipeExecutionUiState.Executing,
            onDismiss = { selectedRecipeForDetails = null },
            onExecute = { recipeName, deductions ->
                viewModel.executeRecipe(recipeName, deductions)
            }
        )
    }

    // Success Celebration Dialog
    (executionState as? RecipeExecutionUiState.Success)?.let { successState ->
        RecipeExecutionSuccessDialog(
            result = successState.result,
            onDismiss = {
                viewModel.dismissExecutionDialog()
                selectedRecipeForDetails = null
            },
            onNavigateToHistory = {
                viewModel.dismissExecutionDialog()
                selectedRecipeForDetails = null
                onNavigateToHistory()
            }
        )
    }

    // Error Alert Dialog
    (executionState as? RecipeExecutionUiState.Error)?.let { errorState ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissExecutionDialog() },
            shape = RoundedCornerShape(20.dp),
            icon = {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "Gagal Memasak Menu",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = errorState.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.dismissExecutionDialog() },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Mengerti", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

/**
 * Tactile Recipe Card with stickers, matching labels, and urgent rescue highlight
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecipeMatchCard(
    result: RecipeMatchResult,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val recipe = result.recipe

    val (tierBg, tierFg) = when (result.tier) {
        MatchTier.TIER_1_READY -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        MatchTier.TIER_2_ALMOST -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        MatchTier.TIER_3_SHOPPING -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .tactileClickable(pressedScale = 0.95f, onClick = onClick)
            .animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header: Category Sticker + Title + Time + Tier Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Sticker Tile
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    FoodIllustration(
                        category = recipe.category,
                        foodName = recipe.name,
                        size = 36.dp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recipe.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${recipe.estimatedTimeMinutes} mnt • ${recipe.portions} porsi",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Tier Pill
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = tierBg,
                    border = BorderStroke(1.dp, tierFg.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = result.tier.title,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = tierFg,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = recipe.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Urgent Rescue Banner (if using expiring ingredients!)
            if (result.urgentFoods.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Selamatkan: ${result.urgentFoods.joinToString { it.name }} (Mendekati exp!)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Ingredients Status Row
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Matched ingredients
                result.matchedFoods.forEach { food ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            FoodIllustration(
                                category = food.category,
                                foodName = food.name,
                                size = 14.dp
                            )
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = food.name,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // Missing ingredients
                result.missingIngredients.forEach { missingName ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = missingName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Interactive Recipe Detail & Execution Modal Dialog (PRD FR-RES-006 & BR-11)
 * Displays preparation steps, maps required ingredients to actual inventory items,
 * allows quantity adjustments, displays estimated financial savings, and triggers
 * atomic deduction upon confirmation.
 */
@Composable
private fun RecipeDetailAndExecutionDialog(
    recipe: RescueRecipe,
    availableInventory: List<FoodItem>,
    isExecuting: Boolean,
    onDismiss: () -> Unit,
    onExecute: (String, List<RecipeExecutionDeduction>) -> Unit
) {
    // Map each recipe ingredient to matching inventory candidates
    val ingredientCandidates = remember(recipe, availableInventory) {
        recipe.ingredients.associateWith { ingredient ->
            availableInventory.filter { food ->
                isIngredientMatch(food.name, ingredient.name)
            }
        }
    }

    // Selected food ID for each ingredient
    val selectedFoodIds = remember(recipe, availableInventory) {
        mutableStateMapOf<String, Long?>().apply {
            recipe.ingredients.forEach { ingredient ->
                val firstMatch = ingredientCandidates[ingredient]?.firstOrNull()
                put(ingredient.name, firstMatch?.id)
            }
        }
    }

    // Deduction quantities for each ingredient
    val deductionQuantities = remember(recipe, availableInventory) {
        mutableStateMapOf<String, Double>().apply {
            recipe.ingredients.forEach { ingredient ->
                val firstMatch = ingredientCandidates[ingredient]?.firstOrNull()
                val initialQty = if (firstMatch != null) {
                    minOf(ingredient.defaultQuantity, firstMatch.quantity)
                } else {
                    ingredient.defaultQuantity
                }
                put(ingredient.name, initialQty)
            }
        }
    }

    // Checkbox toggles: whether to include each ingredient in execution
    val includedToggles = remember(recipe, availableInventory) {
        mutableStateMapOf<String, Boolean>().apply {
            recipe.ingredients.forEach { ingredient ->
                val hasMatch = !ingredientCandidates[ingredient].isNullOrEmpty()
                put(ingredient.name, hasMatch)
            }
        }
    }

    // Calculate deductions list based on current UI state
    val validDeductions = remember(selectedFoodIds.toMap(), deductionQuantities.toMap(), includedToggles.toMap()) {
        recipe.ingredients.mapNotNull { ingredient ->
            val isIncluded = includedToggles[ingredient.name] ?: false
            val foodId = selectedFoodIds[ingredient.name]
            val qty = deductionQuantities[ingredient.name] ?: 0.0
            if (isIncluded && foodId != null && qty > 0.0) {
                RecipeExecutionDeduction(foodId = foodId, quantity = qty)
            } else {
                null
            }
        }
    }

    // Calculate estimated total financial rescue value
    val estimatedSavedRupiah = remember(validDeductions, availableInventory) {
        validDeductions.sumOf { deduction ->
            val food = availableInventory.find { it.id == deduction.foodId }
            if (food?.purchasePrice != null && food.purchasePrice > 0L) {
                val maxAvail = maxOf(0L, food.purchasePrice - food.allocatedPrice)
                val effectiveInit = maxOf(food.initialQuantity, food.quantity)
                val prop = if (effectiveInit > 0.0) deduction.quantity / effectiveInit else 1.0
                minOf(round(prop * food.purchasePrice).toLong(), maxAvail)
            } else {
                0L
            }
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isExecuting) onDismiss() },
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        FoodIllustration(
                            category = recipe.category,
                            foodName = recipe.name,
                            size = 30.dp
                        )
                    }
                    Column {
                        Text(
                            text = recipe.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "⏱️ ${recipe.estimatedTimeMinutes} Menit • 👤 ${recipe.portions} Porsi",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    enabled = !isExecuting,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tutup",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Description banner
                Text(
                    text = recipe.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Section 1: Ingredients & Stock Usage
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Bahan & Pemotongan Stok:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Centang bahan yang ingin kamu gunakan dan kurangi dari stok kulkas kos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )

                    recipe.ingredients.forEach { ingredient ->
                        val candidates = ingredientCandidates[ingredient].orEmpty()
                        val currentSelectedId = selectedFoodIds[ingredient.name]
                        val matchedFood = candidates.find { it.id == currentSelectedId } ?: candidates.firstOrNull()
                        val isIncluded = includedToggles[ingredient.name] ?: false
                        val currentQty = deductionQuantities[ingredient.name] ?: ingredient.defaultQuantity

                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (matchedFood != null && isIncluded) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                }
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (matchedFood != null && isIncluded) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = isIncluded,
                                        onCheckedChange = { checked ->
                                            if (matchedFood != null) {
                                                includedToggles[ingredient.name] = checked
                                            }
                                        },
                                        enabled = matchedFood != null && !isExecuting,
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = MaterialTheme.colorScheme.primary,
                                            uncheckedColor = MaterialTheme.colorScheme.outline,
                                            checkmarkColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier.size(24.dp)
                                    )

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${ingredient.name} (${formatQty(ingredient.defaultQuantity)} ${ingredient.unit.displayName})",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (matchedFood != null) {
                                            Text(
                                                text = "Stok: ${matchedFood.name} (${matchedFood.formattedQuantity}) di ${matchedFood.displayLocation}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 11.sp
                                            )
                                        } else {
                                            Text(
                                                text = "Belum ada di inventaris",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }

                                // Stepper row for quantity adjustment
                                if (matchedFood != null && isIncluded) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Gunakan:",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            val step = if (matchedFood.unit.isDecimalAllowed) 0.5 else 1.0

                                            // Decrement button
                                            IconButton(
                                                onClick = {
                                                    val newQty = maxOf(step, currentQty - step)
                                                    deductionQuantities[ingredient.name] = newQty
                                                },
                                                enabled = !isExecuting && currentQty > step,
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = MaterialTheme.colorScheme.surface,
                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            imageVector = Icons.Default.Remove,
                                                            contentDescription = "Kurang",
                                                            tint = if (currentQty > step) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                    }
                                                }
                                            }

                                            Text(
                                                text = "${formatQty(currentQty)} ${matchedFood.unit.displayName}",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 4.dp)
                                            )

                                            // Increment button
                                            IconButton(
                                                onClick = {
                                                    val newQty = minOf(matchedFood.quantity, currentQty + step)
                                                    deductionQuantities[ingredient.name] = newQty
                                                },
                                                enabled = !isExecuting && currentQty < matchedFood.quantity,
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = MaterialTheme.colorScheme.surface,
                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            imageVector = Icons.Default.Add,
                                                            contentDescription = "Tambah",
                                                            tint = if (currentQty < matchedFood.quantity) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Section 2: Cooking Steps
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Langkah Memasak:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    recipe.steps.forEachIndexed { index, step ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontSize = 10.sp
                                )
                            }
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 18.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Section 3: Rescue Impact Summary
                if (validDeductions.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "✨ Ringkasan Aksi Penyelamatan:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "• ${validDeductions.size} bahan akan dipotong langsung dari inventaris.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            if (estimatedSavedRupiah > 0L) {
                                val format = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
                                Text(
                                    text = "• Estimasi nilai terselamatkan: Rp ${format.format(estimatedSavedRupiah)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !isExecuting,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Tutup", fontWeight = FontWeight.Medium)
            }
        },
        confirmButton = {
            val interactionSource = remember { MutableInteractionSource() }
            Button(
                onClick = { onExecute(recipe.name, validDeductions) },
                enabled = validDeductions.isNotEmpty() && !isExecuting,
                interactionSource = interactionSource,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.tactilePressOnly(interactionSource, pressedScale = 0.94f)
            ) {
                if (isExecuting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Memasak...", fontWeight = FontWeight.Bold)
                } else {
                    Icon(
                        imageVector = Icons.Default.Restaurant,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Masak Menu Ini", fontWeight = FontWeight.Bold)
                }
            }
        }
    )
}

/**
 * Celebratory Success Dialog after cooking a recipe
 */
@Composable
private fun RecipeExecutionSuccessDialog(
    result: RecipeExecutionResult.Success,
    onDismiss: () -> Unit,
    onNavigateToHistory: () -> Unit
) {
    val rupiahFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        icon = {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
            }
        },
        title = {
            Text(
                text = "Menu Berhasil Dimasak! 🍳",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Selamat! Resep \"${result.recipeName}\" telah selesai dimasak dan bahan dapur berhasil diselamatkan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Bahan yang dipotong:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        result.executedActions.forEach { action ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "• ${action.foodName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = action.formattedQuantity,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (result.totalSavedValue > 0L) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Dana Terselamatkan:",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "Rp ${rupiahFormat.format(result.totalSavedValue)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Selesai")
            }
        },
        confirmButton = {
            Button(
                onClick = onNavigateToHistory,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Lihat di Riwayat", fontWeight = FontWeight.Bold)
            }
        }
    )
}

private fun formatQty(qty: Double): String {
    return if (qty % 1.0 == 0.0) {
        qty.toLong().toString()
    } else {
        String.format(Locale.US, "%.1f", qty)
    }
}
