package com.sisasayang.app.ui.inventory

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import com.sisasayang.app.ui.animation.MotionTokens
import com.sisasayang.app.ui.animation.tactileClickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sisasayang.app.R
import com.sisasayang.app.domain.model.FoodActionType
import com.sisasayang.app.domain.model.FoodItem
import com.sisasayang.app.ui.components.FoodIllustration
import com.sisasayang.app.ui.util.DateUtils
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

private data class DetailExpiryBadgeInfo(
    val text: String,
    val subtext: String,
    val containerColor: Color,
    val contentColor: Color,
    val borderColor: Color,
    val isAlert: Boolean
)

@Composable
fun FoodDetailScreen(
    foodId: Long,
    viewModel: FoodDetailViewModel,
    onNavigateBack: () -> Unit,
    onEditClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(foodId) {
        viewModel.loadFood(foodId)
    }

    FoodDetailContent(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onEditClick = onEditClick,
        onDeleteClick = { id ->
            viewModel.deleteFood(id, onSuccess = onNavigateBack)
        },
        onActionSubmit = { actionType, qty, notes ->
            viewModel.recordFoodAction(actionType, qty, notes)
        },
        onDismissFeedback = {
            viewModel.clearActionFeedback()
        },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodDetailContent(
    uiState: FoodDetailUiState,
    onNavigateBack: () -> Unit,
    onEditClick: (Long) -> Unit,
    onDeleteClick: (Long) -> Unit,
    onActionSubmit: (actionType: FoodActionType, quantity: Double, notes: String?) -> Unit,
    onDismissFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var activeActionType by remember { mutableStateOf<FoodActionType?>(null) }
    var showDepletedArchivedDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val food = uiState.foodItem

    // Observe feedback events
    LaunchedEffect(uiState.actionSuccessMessage) {
        uiState.actionSuccessMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            onDismissFeedback()
        }
    }

    LaunchedEffect(uiState.actionErrorMessage) {
        uiState.actionErrorMessage?.let { err ->
            snackbarHostState.showSnackbar(err)
            onDismissFeedback()
        }
    }

    LaunchedEffect(uiState.isArchivedAfterAction) {
        if (uiState.isArchivedAfterAction) {
            showDepletedArchivedDialog = true
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Detail Catatan",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                actions = {
                    if (food != null && !food.isArchived) {
                        IconButton(onClick = { onEditClick(food.id) }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Bahan",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else if (food == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                com.sisasayang.app.ui.components.AppEmptyState(
                    title = "Data Bahan Tidak Ditemukan",
                    body = "Bahan makanan ini mungkin sudah dihapus dari inventaris kosmu.",
                    ctaText = "Kembali ke Inventaris",
                    onCtaClick = onNavigateBack
                )
            }
        } else {
            val now = System.currentTimeMillis()
            val expiryDate = food.expiryDate

            val badgeInfo = when {
                food.isArchived -> DetailExpiryBadgeInfo(
                    text = "Bahan Telah Habis & Terarsip",
                    subtext = "Seluruh stok telah dikonsumsi atau diselesaikan di Buku Riwayat.",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    isAlert = false
                )
                expiryDate == null -> DetailExpiryBadgeInfo(
                    text = "Tanpa Tanggal Kedaluwarsa",
                    subtext = "Perhatikan aroma, tekstur, dan warna sebelum dikonsumsi.",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                    isAlert = false
                )
                expiryDate < now -> DetailExpiryBadgeInfo(
                    text = "Sudah Kedaluwarsa",
                    subtext = "Telah lewat dari tanggal ${DateUtils.formatDate(expiryDate)}. Jangan dikonsumsi jika ragu!",
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                    borderColor = MaterialTheme.colorScheme.error,
                    isAlert = true
                )
                else -> {
                    val daysLeft = ((expiryDate - now) / (1000L * 60 * 60 * 24)).toInt()
                    when {
                        daysLeft <= 1 -> DetailExpiryBadgeInfo(
                            text = if (daysLeft <= 0) "Kedaluwarsa Hari Ini!" else "Sisa 1 Hari Lagi!",
                            subtext = "Prioritas tinggi! Segera gunakan atau olah bahan ini.",
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                            borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.6f),
                            isAlert = true
                        )
                        daysLeft <= 3 -> DetailExpiryBadgeInfo(
                            text = "Perlu Perhatian (Sisa $daysLeft Hari)",
                            subtext = "Mendekati batas simpan (${DateUtils.formatDate(expiryDate)}). Prioritaskan untuk dimasak.",
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f),
                            isAlert = false
                        )
                        else -> DetailExpiryBadgeInfo(
                            text = "Kondisi Masih Aman (${daysLeft} Hari Lagi)",
                            subtext = "Batas kedaluwarsa: ${DateUtils.formatDate(expiryDate)}",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                            isAlert = false
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Card: Illustration + Name + Stock Callout
                FoodDetailHeroCard(food = food)

                // Expiry Status Banner
                ExpiryStatusBanner(badgeInfo = badgeInfo)

                // Action Hub Section (Konsumsi, Buang, Donasikan)
                if (!food.isArchived) {
                    FoodDetailActionHub(
                        food = food,
                        onRecordActionClick = { actionType ->
                            activeActionType = actionType
                        }
                    )
                }

                // Storage & Timeline Bento Card
                FoodDetailBentoCard(food = food)

                // Notes Card (Sticky Note Style)
                if (!food.notes.isNullOrBlank()) {
                    FoodDetailNotesCard(notes = food.notes)
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Bottom Action Buttons (Edit & Delete)
                FoodDetailActionButtons(
                    isArchived = food.isArchived,
                    onEditClick = { onEditClick(food.id) },
                    onDeleteClick = { showDeleteDialog = true }
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Food Action Input Bottom Sheet
    activeActionType?.let { actionType ->
        if (food != null) {
            FoodActionBottomSheet(
                food = food,
                actionType = actionType,
                isSubmitting = uiState.isSubmittingAction,
                onDismiss = { activeActionType = null },
                onSubmit = { qty, notes ->
                    onActionSubmit(actionType, qty, notes)
                    activeActionType = null
                }
            )
        }
    }

    // Depleted / Archived Notification Dialog
    if (showDepletedArchivedDialog && food != null) {
        AlertDialog(
            onDismissRequest = {
                showDepletedArchivedDialog = false
                onNavigateBack()
            },
            shape = RoundedCornerShape(22.dp),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Archive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Stok Telah Habis!",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Text(
                    text = "Bahan makanan \"${food.name}\" telah selesai diproses dan secara otomatis dipindahkan ke arsip Buku Riwayat.",
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDepletedArchivedDialog = false
                        onNavigateBack()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Kembali ke Inventaris", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Delete Confirmation Dialog
    if (showDeleteDialog && food != null) {
        com.sisasayang.app.ui.components.AppConfirmDialog(
            title = "Hapus ${food.name}?",
            message = "Data bahan \"${food.name}\" dan seluruh catatan riwayatnya akan dihapus permanen dari inventaris. Tindakan ini tidak dapat dibatalkan.",
            confirmText = "Ya, Hapus",
            dismissText = "Batal",
            isDestructive = true,
            onConfirm = {
                onDeleteClick(food.id)
                showDeleteDialog = false
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

/**
 * Interactive Action Hub offering 1-tap access to Consume, Waste, and Donate
 */
@Composable
private fun FoodDetailActionHub(
    food: FoodItem,
    onRecordActionClick: (FoodActionType) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.PlaylistAddCheck,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Catat Aksi Bahan",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "Pilih aksi untuk memperbarui persediaan bahan ini:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 1. Konsumsi
                FoodActionTile(
                    title = "Konsumsi",
                    subtitle = "Dimakan",
                    icon = Icons.Default.CheckCircle,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                    onClick = { onRecordActionClick(FoodActionType.CONSUMED) },
                    modifier = Modifier.weight(1f)
                )

                // 2. Buang
                FoodActionTile(
                    title = "Buang",
                    subtitle = "Basi / rusak",
                    icon = Icons.Default.Delete,
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.5f),
                    onClick = { onRecordActionClick(FoodActionType.WASTED) },
                    modifier = Modifier.weight(1f)
                )

                // 3. Donasi
                FoodActionTile(
                    title = "Donasi",
                    subtitle = "Bagi teman",
                    icon = Icons.Default.CardGiftcard,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f),
                    onClick = { onRecordActionClick(FoodActionType.DONATED) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun FoodActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.2.dp, borderColor),
        modifier = modifier
            .height(74.dp)
            .clip(RoundedCornerShape(14.dp))
            .tactileClickable(pressedScale = 0.92f) { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "$title ($subtitle)",
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor.copy(alpha = 0.85f),
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private data class ActionVisualConfig(
    val title: String,
    val icon: ImageVector,
    val iconBgColor: Color,
    val iconFgColor: Color,
    val primaryButtonColor: Color,
    val primaryButtonTextColor: Color
)

/**
 * Modal Bottom Sheet for capturing action details (Quantity, Unit, Notes, Financial impact preview)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodActionBottomSheet(
    food: FoodItem,
    actionType: FoodActionType,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (quantity: Double, notes: String?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()

    val initialQtyString = remember(food.id, food.quantity) {
        if (food.quantity % 1.0 == 0.0) {
            food.quantity.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", food.quantity).trimEnd('0').trimEnd('.')
        }
    }

    var quantityInput by remember(actionType, food.id) { mutableStateOf(initialQtyString) }
    var notesInput by remember(actionType, food.id) { mutableStateOf("") }

    val parsedQty = quantityInput.toDoubleOrNull()
    val isQtyValid = parsedQty != null && parsedQty > 0.0 && parsedQty <= food.quantity + 0.00001

    val qtyError = when {
        quantityInput.isBlank() -> "Jumlah wajib diisi"
        parsedQty == null -> "Format jumlah tidak valid"
        parsedQty <= 0.0 -> "Jumlah harus lebih besar dari 0"
        parsedQty > food.quantity + 0.00001 -> "Jumlah melebihi stok yang ada (${food.formattedQuantity})"
        else -> null
    }

    val estimatedFinancial = if (isQtyValid && parsedQty != null) {
        FoodDetailViewModel.calculateEstimatedValue(food, parsedQty)
    } else null

    val visualConfig = when (actionType) {
        FoodActionType.CONSUMED -> ActionVisualConfig(
            title = "Catat Konsumsi",
            icon = Icons.Default.CheckCircle,
            iconBgColor = MaterialTheme.colorScheme.primaryContainer,
            iconFgColor = MaterialTheme.colorScheme.onPrimaryContainer,
            primaryButtonColor = MaterialTheme.colorScheme.primary,
            primaryButtonTextColor = MaterialTheme.colorScheme.onPrimary
        )
        FoodActionType.WASTED -> ActionVisualConfig(
            title = "Catat Terbuang",
            icon = Icons.Default.Delete,
            iconBgColor = MaterialTheme.colorScheme.errorContainer,
            iconFgColor = MaterialTheme.colorScheme.onErrorContainer,
            primaryButtonColor = MaterialTheme.colorScheme.error,
            primaryButtonTextColor = MaterialTheme.colorScheme.onError
        )
        FoodActionType.DONATED -> ActionVisualConfig(
            title = "Donasikan Bahan",
            icon = Icons.Default.CardGiftcard,
            iconBgColor = MaterialTheme.colorScheme.secondaryContainer,
            iconFgColor = MaterialTheme.colorScheme.onSecondaryContainer,
            primaryButtonColor = MaterialTheme.colorScheme.primary,
            primaryButtonTextColor = MaterialTheme.colorScheme.onPrimary
        )
        FoodActionType.RESCUED -> ActionVisualConfig(
            title = "Catat Resep Penyelamat",
            icon = Icons.AutoMirrored.Filled.PlaylistAddCheck,
            iconBgColor = MaterialTheme.colorScheme.primaryContainer,
            iconFgColor = MaterialTheme.colorScheme.onPrimaryContainer,
            primaryButtonColor = MaterialTheme.colorScheme.primary,
            primaryButtonTextColor = MaterialTheme.colorScheme.onPrimary
        )
    }

    ModalBottomSheet(
        onDismissRequest = {
            if (!isSubmitting) onDismiss()
        },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = MaterialTheme.colorScheme.outlineVariant,
                width = 36.dp,
                height = 4.dp
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header: Action Icon + Title + Supporting Food Name and Stock
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(visualConfig.iconBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = visualConfig.icon,
                        contentDescription = null,
                        tint = visualConfig.iconFgColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = visualConfig.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${food.name} • Stok saat ini: ${food.formattedQuantity}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                thickness = 1.dp
            )

            // Quantity Input
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Jumlah Diproses",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedTextField(
                    value = quantityInput,
                    onValueChange = { quantityInput = it },
                    placeholder = { Text("0") },
                    trailingIcon = {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text(
                                text = food.unit.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    },
                    isError = qtyError != null,
                    supportingText = {
                        if (qtyError != null) {
                            Text(text = qtyError, color = MaterialTheme.colorScheme.error)
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Compact Quick-Quantity Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Habiskan Semua
                QuickQuantityChip(
                    text = "Semua (${food.formattedQuantity})",
                    onClick = { quantityInput = initialQtyString },
                    isSelected = quantityInput == initialQtyString,
                    modifier = Modifier.weight(1f)
                )

                // Setengah (if > 1.0)
                if (food.quantity > 1.0) {
                    val halfQty = food.quantity / 2.0
                    val halfStr = if (halfQty % 1.0 == 0.0) halfQty.toLong().toString() else String.format(Locale.US, "%.2f", halfQty).trimEnd('0').trimEnd('.')
                    QuickQuantityChip(
                        text = "Setengah ($halfStr)",
                        onClick = { quantityInput = halfStr },
                        isSelected = quantityInput == halfStr,
                        modifier = Modifier.weight(1f)
                    )
                }

                // 1 unit (if total > 1.0 and total != 1.0)
                if (food.quantity > 1.0) {
                    QuickQuantityChip(
                        text = "1 ${food.unit.displayName}",
                        onClick = { quantityInput = "1" },
                        isSelected = quantityInput == "1",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Stock & Financial Information Area
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Preview Sisa Stok
                    if (isQtyValid && parsedQty != null) {
                        val remaining = food.quantity - parsedQty
                        val isExhausted = remaining <= 0.00001
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isExhausted) "📦" else "📊",
                                fontSize = 13.sp
                            )
                            Text(
                                text = if (isExhausted) {
                                    "Stok akan habis (0 ${food.unit.displayName}) dan otomatis diarsipkan ke Riwayat."
                                } else {
                                    val remStr = if (remaining % 1.0 == 0.0) remaining.toLong().toString() else String.format(Locale.US, "%.2f", remaining).trimEnd('0').trimEnd('.')
                                    "Sisa stok nanti: $remStr ${food.unit.displayName}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (isExhausted) FontWeight.SemiBold else FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Nilai Finansial
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        when {
                            food.purchasePrice == null -> {
                                Text(text = "ℹ️", fontSize = 13.sp)
                                Text(
                                    text = "Tanpa catatan harga — nilai finansial tidak dihitung",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp
                                )
                            }
                            food.purchasePrice == 0L -> {
                                Text(text = "🎁", fontSize = 13.sp)
                                Text(
                                    text = "Gratis (Rp 0)",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            estimatedFinancial != null -> {
                                val isPositive = actionType.isPositiveImpact
                                val format = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
                                val rupiahStr = "Rp ${format.format(estimatedFinancial)}"
                                Text(text = if (isPositive) "💰" else "⚠️", fontSize = 13.sp)
                                Text(
                                    text = if (isPositive) "Estimasi Terselamatkan: $rupiahStr" else "Estimasi Terbuang: $rupiahStr",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPositive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            // Optional Notes Field (Max 100 characters)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Catatan Tambahan (Opsional)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedTextField(
                    value = notesInput,
                    onValueChange = { if (it.length <= 100) notesInput = it },
                    placeholder = {
                        Text(
                            when (actionType) {
                                FoodActionType.WASTED -> "Alasan pembuangan (cth: basi / berjamur)"
                                FoodActionType.DONATED -> "Keterangan donasi (cth: bagi teman kos)"
                                else -> "Catatan tambahan (cth: sarapan pagi)"
                            }
                        )
                    },
                    supportingText = {
                        Text(
                            text = "${notesInput.length}/100",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.End
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Bottom Action Controls (Batal & Simpan Aksi)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (!isSubmitting) {
                            coroutineScope.launch {
                                sheetState.hide()
                                onDismiss()
                            }
                        }
                    },
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Batal", fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = {
                        if (isQtyValid && parsedQty != null && !isSubmitting) {
                            coroutineScope.launch {
                                sheetState.hide()
                                onSubmit(parsedQty, notesInput.trim().ifBlank { null })
                            }
                        }
                    },
                    enabled = isQtyValid && !isSubmitting,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = visualConfig.primaryButtonColor,
                        contentColor = visualConfig.primaryButtonTextColor
                    ),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = visualConfig.primaryButtonTextColor,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Simpan Aksi", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickQuantityChip(
    text: String,
    onClick: () -> Unit,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val containerColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = MotionTokens.interactionTween(),
        label = "quickChipContainer"
    )
    val contentColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = MotionTokens.interactionTween(),
        label = "quickChipContent"
    )
    val borderColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
        animationSpec = MotionTokens.interactionTween(),
        label = "quickChipBorder"
    )

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .tactileClickable(pressedScale = 0.92f) { onClick() }
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp)
        )
    }
}

/**
 * Hero Card highlighting the food category sticker, title, and bold stock quantity pill
 */
@Composable
private fun FoodDetailHeroCard(
    food: FoodItem,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header Row: Illustration + Category Tag + Name
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Sticker Illustration Box
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    FoodIllustration(
                        category = food.category,
                        foodName = food.name,
                        size = 46.dp
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = food.category.displayName.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = food.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Stock Quantity Callout Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Sisa Persediaan",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    AnimatedContent(
                        targetState = food.formattedQuantity,
                        transitionSpec = {
                            (fadeIn(animationSpec = MotionTokens.mediumTween()) +
                                    slideInVertically(animationSpec = MotionTokens.mediumTween()) { it / 2 })
                                .togetherWith(
                                    fadeOut(animationSpec = MotionTokens.fastTween()) +
                                            slideOutVertically(animationSpec = MotionTokens.fastTween()) { -it / 2 }
                                )
                        },
                        label = "detailQuantityAnimation"
                    ) { targetQty ->
                        Text(
                            text = targetQty,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Washi pill badge for storage location
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = food.displayLocation,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }
    }
}

/**
 * Expiry status banner with high contrast background and informative description
 */
@Composable
private fun ExpiryStatusBanner(
    badgeInfo: DetailExpiryBadgeInfo,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = badgeInfo.containerColor,
        border = BorderStroke(1.dp, badgeInfo.borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(badgeInfo.contentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (badgeInfo.isAlert) Icons.Default.WarningAmber else Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = badgeInfo.contentColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = badgeInfo.text,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = badgeInfo.contentColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = badgeInfo.subtext,
                    style = MaterialTheme.typography.bodySmall,
                    color = badgeInfo.contentColor.copy(alpha = 0.9f),
                    lineHeight = 17.sp
                )
            }
        }
    }
}

/**
 * Bento card organizing storage location, dates, prices, and opened package status
 */
@Composable
private fun FoodDetailBentoCard(
    food: FoodItem,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Informasi Bahan",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Row 1: Lokasi Penyimpanan & Kategori
            FoodDetailInfoRow(
                icon = Icons.Default.Kitchen,
                title = "Lokasi Penyimpanan",
                value = food.displayLocation
            )

            FoodDetailInfoRow(
                icon = Icons.Default.Category,
                title = "Kategori Makanan",
                value = food.category.displayName
            )

            // Row 2: Tanggal Masuk
            FoodDetailInfoRow(
                icon = Icons.Default.CalendarToday,
                title = "Tanggal Masuk / Beli",
                value = DateUtils.formatDate(food.entryDate)
            )

            // Row 3: Tanggal Kedaluwarsa
            if (food.expiryDate != null) {
                FoodDetailInfoRow(
                    icon = Icons.Default.CalendarToday,
                    title = "Batas Kedaluwarsa",
                    value = DateUtils.formatDate(food.expiryDate)
                )
            }

            // Row 4: Status Kemasan Dibuka
            if (food.isOpened) {
                FoodDetailInfoRow(
                    icon = Icons.Default.LockOpen,
                    title = "Status Kemasan",
                    value = if (food.openedDate != null) {
                        "Dibuka sejak ${DateUtils.formatDate(food.openedDate)}"
                    } else {
                        "Kemasan sudah dibuka"
                    }
                )

                if (food.openedExpiryDate != null) {
                    FoodDetailInfoRow(
                        icon = Icons.Default.WarningAmber,
                        title = "Batas Setelah Dibuka",
                        value = DateUtils.formatDate(food.openedExpiryDate)
                    )
                }
            }

            // Row 5: Harga Pembelian
            FoodDetailInfoRow(
                icon = Icons.Default.Payments,
                title = "Harga Pembelian",
                value = food.formattedPrice
            )
        }
    }
}

@Composable
private fun FoodDetailInfoRow(
    icon: ImageVector,
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * Sticky note style card for notes
 */
@Composable
private fun FoodDetailNotesCard(
    notes: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Catatan Khusus",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = notes,
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 20.sp
            )
        }
    }
}

/**
 * Tactile Edit and Delete action buttons
 */
@Composable
private fun FoodDetailActionButtons(
    isArchived: Boolean,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!isArchived) {
            // Edit Button (Primary Action)
            Button(
                onClick = onEditClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .tactileClickable(pressedScale = 0.94f) { onEditClick() }
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Edit Bahan",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        // Delete Button (Destructive Action)
        OutlinedButton(
            onClick = onDeleteClick,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.75f)),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            modifier = (if (isArchived) Modifier.fillMaxWidth().height(48.dp) else Modifier.height(48.dp))
                .tactileClickable(pressedScale = 0.94f) { onDeleteClick() }
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isArchived) "Hapus Data Terarsip" else "Hapus",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
