package com.sisasayang.app.ui.inventory

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sisasayang.app.R
import com.sisasayang.app.domain.model.ExpiryStatusFilter
import com.sisasayang.app.domain.model.FoodCategory
import com.sisasayang.app.domain.model.InventorySortOption
import com.sisasayang.app.domain.model.StorageLocation
import com.sisasayang.app.ui.animation.MotionTokens
import com.sisasayang.app.ui.animation.tactilePressOnly
import com.sisasayang.app.ui.components.AppEmptyState
import com.sisasayang.app.ui.components.JournalSectionHeader
import com.sisasayang.app.ui.inventory.components.FoodCard
import com.sisasayang.app.ui.inventory.components.InventoryFilterSortRow
import com.sisasayang.app.ui.inventory.components.InventorySearchBar
import com.sisasayang.app.ui.inventory.components.StorageLocationFilter

@Composable
fun InventoryScreen(
    uiState: InventoryUiState,
    selectedLocation: StorageLocation?,
    onLocationSelected: (StorageLocation?) -> Unit,
    onFilterSelected: (StorageLocation?, String?) -> Unit = { loc, _ -> onLocationSelected(loc) },
    onSearchQueryChange: (String) -> Unit = {},
    onClearSearch: () -> Unit = {},
    onCategorySelected: (FoodCategory?) -> Unit = {},
    onStatusSelected: (ExpiryStatusFilter) -> Unit = {},
    onSortSelected: (InventorySortOption) -> Unit = {},
    onResetFilters: () -> Unit = {},
    onAddFoodClick: () -> Unit,
    onFoodClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            val fabInteractionSource = remember { MutableInteractionSource() }
            ExtendedFloatingActionButton(
                onClick = onAddFoodClick,
                icon = { Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary) },
                text = {
                    Text(
                        text = "Catat Bahan",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                containerColor = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(16.dp),
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 3.dp),
                interactionSource = fabInteractionSource,
                modifier = Modifier.tactilePressOnly(fabInteractionSource, pressedScale = 0.93f)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Editorial Masthead / Header
            JournalSectionHeader(
                title = "Koleksi Dapur",
                subtitle = "Pantau & rawat persediaan bahanmu",
                badgeText = "📦 ${uiState.totalCount} Bahan",
                modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 4.dp)
            )

            // Search Bar
            InventorySearchBar(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange,
                onClearQuery = onClearSearch
            )

            // Filter & Sort Controls Row (Sort Dropdown, Status Chips, Category Chips)
            InventoryFilterSortRow(
                selectedCategory = uiState.selectedCategory,
                selectedStatus = uiState.selectedStatus,
                selectedSort = uiState.selectedSort,
                isFilterActive = uiState.isFilterOrSearchActive,
                onCategorySelected = onCategorySelected,
                onStatusSelected = onStatusSelected,
                onSortSelected = onSortSelected,
                onResetFilters = onResetFilters
            )

            // Washi Tape Storage Location Filters (Standard & Custom)
            StorageLocationFilter(
                selectedLocation = selectedLocation,
                selectedCustomLocation = uiState.selectedCustomLocation,
                availableCustomLocations = uiState.availableCustomLocations,
                onFilterSelected = onFilterSelected
            )

            // Content Area with smooth state crossfade
            Crossfade(
                targetState = when {
                    uiState.isLoading -> "loading"
                    uiState.foodList.isEmpty() -> "empty"
                    else -> "content"
                },
                animationSpec = MotionTokens.interactionTween(),
                label = "inventoryContentCrossfade"
            ) { state ->
                when (state) {
                    "loading" -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    "empty" -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                // State A: The inventory is genuinely empty
                                uiState.totalCount == 0 -> {
                                    AppEmptyState(
                                        title = "Dapur Kos Masih Kosong Nih!",
                                        body = "Yuk catat belanjaan atau sisa masakanmu biar nggak lupa dan terbuang sia-sia!",
                                        illustrationRes = R.drawable.ic_sticker_fridge,
                                        ctaText = "Catat Bahan Pertama",
                                        ctaIcon = Icons.Default.Add,
                                        onCtaClick = onAddFoodClick
                                    )
                                }

                                // State D: Search and filters together produce no results
                                uiState.isSearchAndFilterActive -> {
                                    AppEmptyState(
                                        title = "Pencarian & Filter Nihil",
                                        body = "Tidak ada bahan \"${uiState.searchQuery.trim()}\" pada filter yang sedang dipilih.",
                                        illustrationRes = R.drawable.ic_sticker_tomato,
                                        ctaText = "Reset Semua Filter",
                                        ctaIcon = Icons.Default.Refresh,
                                        onCtaClick = onResetFilters
                                    )
                                }

                                // State B: No food matches search query only
                                uiState.isSearchOnlyActive -> {
                                    AppEmptyState(
                                        title = "Bahan Tidak Ditemukan",
                                        body = "Tidak ada bahan makanan dengan nama \"${uiState.searchQuery.trim()}\". Coba periksa ejaan atau gunakan kata kunci lain.",
                                        illustrationRes = R.drawable.ic_sticker_carrot,
                                        ctaText = "Hapus Pencarian",
                                        ctaIcon = Icons.Default.Close,
                                        onCtaClick = onClearSearch
                                    )
                                }

                                // State C: No food matches selected filters
                                else -> {
                                    val filterContext = when {
                                        uiState.selectedCategory != null -> "Kategori ${uiState.selectedCategory.displayName}"
                                        uiState.selectedStatus != ExpiryStatusFilter.ALL -> "Status ${uiState.selectedStatus.displayName}"
                                        selectedLocation != null -> "Lokasi ${selectedLocation.displayName}"
                                        !uiState.selectedCustomLocation.isNullOrBlank() -> "Lokasi ${uiState.selectedCustomLocation}"
                                        else -> "Filter Ini"
                                    }
                                    AppEmptyState(
                                        title = "Belum Ada Bahan di $filterContext",
                                        body = "Coba pilih filter lain atau tambahkan bahan baru ke dalam daftar ini.",
                                        illustrationRes = R.drawable.ic_food_pot_soup,
                                        ctaText = "Reset Filter",
                                        ctaIcon = Icons.Default.Refresh,
                                        onCtaClick = onResetFilters
                                    )
                                }
                            }
                        }
                    }
                    else -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // List count and active filter summary metadata
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val countText = if (uiState.isFilterOrSearchActive) {
                                    "Menampilkan ${uiState.foodList.size} dari ${uiState.totalCount} bahan"
                                } else {
                                    "Menampilkan ${uiState.foodList.size} bahan tersimpan"
                                }
                                Text(
                                    text = countText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            // Food Cards List with smooth item animations
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 120.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(
                                    items = uiState.foodList,
                                    key = { it.id },
                                    contentType = { "food_card" }
                                ) { food ->
                                    FoodCard(
                                        food = food,
                                        onClick = { onFoodClick(food.id) },
                                        modifier = Modifier.animateItem(
                                            fadeInSpec = MotionTokens.mediumTween(),
                                            placementSpec = MotionTokens.tactileSpring(
                                                dampingRatio = 0.8f,
                                                stiffness = 380f
                                            ),
                                            fadeOutSpec = MotionTokens.fastTween()
                                        )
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
