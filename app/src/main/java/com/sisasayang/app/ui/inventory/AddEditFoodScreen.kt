package com.sisasayang.app.ui.inventory

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import com.sisasayang.app.ui.animation.MotionTokens
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sisasayang.app.domain.model.FoodCategory
import com.sisasayang.app.domain.model.FoodUnit
import com.sisasayang.app.domain.model.StorageLocation
import com.sisasayang.app.ui.components.FoodCategorySticker
import com.sisasayang.app.ui.components.WashiBadge
import com.sisasayang.app.ui.util.DateUtils
import com.sisasayang.app.ui.util.RupiahVisualTransformation

@Composable
fun AddEditFoodScreen(
    foodId: Long,
    viewModel: AddEditFoodViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(foodId) {
        if (foodId > 0L) {
            viewModel.loadFood(foodId)
        }
    }

    AddEditFoodContent(
        uiState = uiState,
        onNameChange = { viewModel.updateName(it) },
        onCategoryChange = { viewModel.updateCategory(it) },
        onQuantityChange = { viewModel.updateQuantity(it) },
        onUnitChange = { viewModel.updateUnit(it) },
        onStorageLocationChange = { loc, custom -> viewModel.updateStorageLocation(loc, custom) },
        onCustomLocationChange = { viewModel.updateCustomLocation(it) },
        onEntryDateChange = { viewModel.updateEntryDate(it) },
        onHasExpiryDateChange = { viewModel.updateHasExpiryDate(it) },
        onExpiryDateChange = { viewModel.updateExpiryDate(it) },
        onIsOpenedChange = { viewModel.updateIsOpened(it) },
        onOpenedDateChange = { viewModel.updateOpenedDate(it) },
        onHasOpenedExpiryDateChange = { viewModel.updateHasOpenedExpiryDate(it) },
        onOpenedExpiryDateChange = { viewModel.updateOpenedExpiryDate(it) },
        onHasPurchasePriceChange = { viewModel.updateHasPurchasePrice(it) },
        onIsFreePriceChange = { viewModel.updateIsFreePrice(it) },
        onPurchasePriceTextChange = { viewModel.updatePurchasePriceText(it) },
        onNotesChange = { viewModel.updateNotes(it) },
        onSaveClick = { viewModel.saveFood(onSuccess = onNavigateBack) },
        onNavigateBack = onNavigateBack,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditFoodContent(
    uiState: AddEditFoodUiState,
    onNameChange: (String) -> Unit,
    onCategoryChange: (FoodCategory) -> Unit,
    onQuantityChange: (String) -> Unit,
    onUnitChange: (FoodUnit) -> Unit,
    onStorageLocationChange: (StorageLocation, String) -> Unit,
    onCustomLocationChange: (String) -> Unit,
    onEntryDateChange: (Long) -> Unit,
    onHasExpiryDateChange: (Boolean) -> Unit,
    onExpiryDateChange: (Long?) -> Unit,
    onIsOpenedChange: (Boolean) -> Unit,
    onOpenedDateChange: (Long) -> Unit,
    onHasOpenedExpiryDateChange: (Boolean) -> Unit,
    onOpenedExpiryDateChange: (Long?) -> Unit,
    onHasPurchasePriceChange: (Boolean) -> Unit,
    onIsFreePriceChange: (Boolean) -> Unit,
    onPurchasePriceTextChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }

    var categoryExpanded by remember { mutableStateOf(false) }
    var unitExpanded by remember { mutableStateOf(false) }
    var locationExpanded by remember { mutableStateOf(false) }

    var showEntryDatePicker by remember { mutableStateOf(false) }
    var showExpiryDatePicker by remember { mutableStateOf(false) }
    var showOpenedDatePicker by remember { mutableStateOf(false) }
    var showOpenedExpiryDatePicker by remember { mutableStateOf(false) }

    val commonFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface
    )

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (uiState.isEditMode) "Edit Catatan Bahan" else "Catat Bahan Baru",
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Section 1: Identitas Bahan
                FormSectionCard(title = "1. Identitas Bahan") {
                    // Category Selector Dropdown with live food category sticker
                    ExposedDropdownMenuBox(
                        expanded = categoryExpanded,
                        onExpandedChange = { categoryExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = uiState.category.displayName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Kategori Bahan *") },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .padding(start = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    FoodCategorySticker(category = uiState.category, size = 22)
                                }
                            },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                            shape = RoundedCornerShape(12.dp),
                            colors = commonFieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = categoryExpanded,
                            onDismissRequest = { categoryExpanded = false }
                        ) {
                            FoodCategory.entries.forEach { cat ->
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            FoodCategorySticker(category = cat, size = 20)
                                            Text(cat.displayName)
                                        }
                                    },
                                    onClick = {
                                        onCategoryChange(cat)
                                        categoryExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Nama Bahan
                    OutlinedTextField(
                        value = uiState.name,
                        onValueChange = onNameChange,
                        label = { Text("Nama Makanan / Bahan *") },
                        placeholder = { Text("Contoh: Wortel Berastagi") },
                        isError = uiState.validationErrors.nameError != null,
                        supportingText = {
                            uiState.validationErrors.nameError?.let {
                                Text(text = it, color = MaterialTheme.colorScheme.error)
                            } ?: Text(text = "${uiState.name.length}/50")
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = commonFieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Section 2: Jumlah, Satuan & Penyimpanan
                FormSectionCard(title = "2. Jumlah & Lokasi Penyimpanan") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Jumlah (Quantity)
                        OutlinedTextField(
                            value = uiState.quantity,
                            onValueChange = onQuantityChange,
                            label = { Text("Jumlah *") },
                            placeholder = { Text("1") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Scale,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            isError = uiState.validationErrors.quantityError != null,
                            supportingText = {
                                uiState.validationErrors.quantityError?.let {
                                    Text(text = it, color = MaterialTheme.colorScheme.error)
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = commonFieldColors,
                            modifier = Modifier.weight(1.1f)
                        )

                        // Satuan (Unit) Dropdown
                        ExposedDropdownMenuBox(
                            expanded = unitExpanded,
                            onExpandedChange = { unitExpanded = it },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = uiState.unit.displayName,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Satuan *") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) },
                                shape = RoundedCornerShape(12.dp),
                                colors = commonFieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = unitExpanded,
                                onDismissRequest = { unitExpanded = false }
                            ) {
                                FoodUnit.entries.forEach { unit ->
                                    DropdownMenuItem(
                                        text = { Text(unit.displayName) },
                                        onClick = {
                                            onUnitChange(unit)
                                            unitExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Lokasi Penyimpanan Dropdown
                    val displayLocationText = if (uiState.storageLocation == StorageLocation.OTHER && uiState.customLocation.isNotBlank()) {
                        uiState.customLocation
                    } else {
                        uiState.storageLocation.displayName
                    }

                    ExposedDropdownMenuBox(
                        expanded = locationExpanded,
                        onExpandedChange = { locationExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = displayLocationText,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Lokasi Penyimpanan *") },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (uiState.storageLocation == StorageLocation.OTHER) Icons.Default.Place else Icons.Default.Kitchen,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = locationExpanded) },
                            shape = RoundedCornerShape(12.dp),
                            colors = commonFieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = locationExpanded,
                            onDismissRequest = { locationExpanded = false }
                        ) {
                            // Standard locations
                            StorageLocation.entries.filter { it != StorageLocation.OTHER }.forEach { location ->
                                DropdownMenuItem(
                                    text = { Text(location.displayName) },
                                    onClick = {
                                        onStorageLocationChange(location, "")
                                        locationExpanded = false
                                    }
                                )
                            }

                            // Saved Custom locations
                            if (uiState.availableCustomLocations.isNotEmpty()) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                uiState.availableCustomLocations.forEach { customName ->
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Place,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(customName)
                                            }
                                        },
                                        onClick = {
                                            onStorageLocationChange(StorageLocation.OTHER, customName)
                                            locationExpanded = false
                                        }
                                    )
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "+ Lokasi Lainnya...",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                },
                                onClick = {
                                    onStorageLocationChange(StorageLocation.OTHER, "")
                                    locationExpanded = false
                                }
                            )
                        }
                    }

                    // Custom Location Input Text Field (shown when OTHER is selected) with smooth animation
                    AnimatedVisibility(
                        visible = uiState.storageLocation == StorageLocation.OTHER,
                        enter = expandVertically(MotionTokens.mediumTween()) + fadeIn(MotionTokens.mediumTween()),
                        exit = shrinkVertically(MotionTokens.fastTween()) + fadeOut(MotionTokens.fastTween())
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = uiState.customLocation,
                                onValueChange = onCustomLocationChange,
                                label = { Text("Nama Lokasi Penyimpanan Kustom *") },
                                placeholder = { Text("Contoh: Kulkas Dapur Umum Lt. 1") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Place,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                isError = uiState.validationErrors.customLocationError != null,
                                supportingText = {
                                    uiState.validationErrors.customLocationError?.let {
                                        Text(text = it, color = MaterialTheme.colorScheme.error)
                                    } ?: Text("Tersimpan otomatis untuk dipilih kembali pada bahan lain", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = commonFieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Tanggal Masuk
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = DateUtils.formatDate(uiState.entryDate),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tanggal Masuk / Beli *") },
                            trailingIcon = {
                                Icon(Icons.Default.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            isError = uiState.validationErrors.entryDateError != null,
                            supportingText = {
                                uiState.validationErrors.entryDateError?.let {
                                    Text(text = it, color = MaterialTheme.colorScheme.error)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = commonFieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { showEntryDatePicker = true }
                        )
                    }
                }

                // Section 3: Batas Kedaluwarsa
                FormSectionCard(title = "3. Batas Kedaluwarsa") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Punya Tanggal Kedaluwarsa?",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Bantu SisaSayang mengingatkanmu sebelum bahan basi",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = uiState.hasExpiryDate,
                            onCheckedChange = onHasExpiryDateChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    AnimatedVisibility(
                        visible = uiState.hasExpiryDate,
                        enter = expandVertically(MotionTokens.mediumTween()) + fadeIn(MotionTokens.mediumTween()),
                        exit = shrinkVertically(MotionTokens.fastTween()) + fadeOut(MotionTokens.fastTween())
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = uiState.expiryDate?.let { DateUtils.formatDate(it) } ?: "Pilih tanggal kedaluwarsa",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Tanggal Kedaluwarsa") },
                                    trailingIcon = {
                                        Icon(Icons.Default.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    },
                                    isError = uiState.validationErrors.expiryDateError != null,
                                    supportingText = {
                                        uiState.validationErrors.expiryDateError?.let {
                                            Text(text = it, color = MaterialTheme.colorScheme.error)
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = commonFieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .clickable { showExpiryDatePicker = true }
                                )
                            }
                        }
                    }
                }

                // Section 4: Pelacakan Kemasan Terbuka (Opsional)
                FormSectionCard(title = "4. Pelacakan Kemasan Terbuka (Opsional)") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Kemasan Sudah Dibuka?",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Catat kapan segel dibuka untuk panduan kesegaran",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = uiState.isOpened,
                            onCheckedChange = onIsOpenedChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    AnimatedVisibility(
                        visible = uiState.isOpened,
                        enter = expandVertically(MotionTokens.mediumTween()) + fadeIn(MotionTokens.mediumTween()),
                        exit = shrinkVertically(MotionTokens.fastTween()) + fadeOut(MotionTokens.fastTween())
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(12.dp))
                            // Tanggal Pembukaan Field
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = uiState.openedDate?.let { DateUtils.formatDate(it) } ?: "Pilih tanggal pembukaan",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Tanggal Kemasan Dibuka *") },
                                    trailingIcon = {
                                        Icon(Icons.Default.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    },
                                    isError = uiState.validationErrors.openedDateError != null,
                                    supportingText = {
                                        uiState.validationErrors.openedDateError?.let {
                                            Text(text = it, color = MaterialTheme.colorScheme.error)
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = commonFieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .clickable { showOpenedDatePicker = true }
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            Spacer(modifier = Modifier.height(10.dp))

                            // Toggle Batas Konsumsi Setelah Dibuka
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Ada Batas Waktu Setelah Dibuka?",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Hanya jika tertera instruksi label kemasan (misal: 'habiskan dalam 3 hari')",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = uiState.hasOpenedExpiryDate,
                                    onCheckedChange = onHasOpenedExpiryDateChange,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }

                            AnimatedVisibility(
                                visible = uiState.hasOpenedExpiryDate,
                                enter = expandVertically(MotionTokens.mediumTween()) + fadeIn(MotionTokens.mediumTween()),
                                exit = shrinkVertically(MotionTokens.fastTween()) + fadeOut(MotionTokens.fastTween())
                            ) {
                                Column {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        OutlinedTextField(
                                            value = uiState.openedExpiryDate?.let { DateUtils.formatDate(it) } ?: "Pilih batas setelah dibuka",
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text("Batas Setelah Dibuka") },
                                            trailingIcon = {
                                                Icon(Icons.Default.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            },
                                            isError = uiState.validationErrors.openedExpiryDateError != null,
                                            supportingText = {
                                                uiState.validationErrors.openedExpiryDateError?.let {
                                                    Text(text = it, color = MaterialTheme.colorScheme.error)
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = commonFieldColors,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .matchParentSize()
                                                .clickable { showOpenedExpiryDatePicker = true }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            // Transparent journal disclaimer
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "💡 SisaSayang tidak mengarang masa simpan setelah dibuka. Jika label tidak memuat batas khusus, selalu cek aroma, rasa, dan tampilan fisik makanan.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }

                // Section 5: Harga Pembelian (Opsional)
                FormSectionCard(title = "5. Harga Pembelian (Opsional)") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Catat Harga Pembelian?",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Lacak estimasi nilai rupiah makanan yang tersimpan",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = uiState.hasPurchasePrice,
                            onCheckedChange = onHasPurchasePriceChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    AnimatedVisibility(
                        visible = uiState.hasPurchasePrice,
                        enter = expandVertically(MotionTokens.mediumTween()) + fadeIn(MotionTokens.mediumTween()),
                        exit = shrinkVertically(MotionTokens.fastTween()) + fadeOut(MotionTokens.fastTween())
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Bahan Didapat Gratis (Rp 0)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                Switch(
                                    checked = uiState.isFreePrice,
                                    onCheckedChange = onIsFreePriceChange,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = MaterialTheme.colorScheme.secondary
                                    )
                                )
                            }

                            AnimatedVisibility(
                                visible = !uiState.isFreePrice,
                                enter = expandVertically(MotionTokens.mediumTween()) + fadeIn(MotionTokens.mediumTween()),
                                exit = shrinkVertically(MotionTokens.fastTween()) + fadeOut(MotionTokens.fastTween())
                            ) {
                                Column {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedTextField(
                                        value = uiState.purchasePriceText,
                                        onValueChange = onPurchasePriceTextChange,
                                        label = { Text("Harga Total Pembelian") },
                                        prefix = { Text("Rp ", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Payments,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        },
                                        visualTransformation = RupiahVisualTransformation(),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        isError = uiState.validationErrors.purchasePriceError != null,
                                        supportingText = {
                                            uiState.validationErrors.purchasePriceError?.let {
                                                Text(text = it, color = MaterialTheme.colorScheme.error)
                                            } ?: Text("Nilai disimpan murni dalam Rupiah", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = commonFieldColors,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                // Section 6: Catatan Tambahan (Opsional)
                FormSectionCard(title = "6. Catatan Tambahan (Opsional)") {
                    OutlinedTextField(
                        value = uiState.notes,
                        onValueChange = onNotesChange,
                        placeholder = { Text("Contoh: Beli di pasar induk, simpan dalam wadah kedap udara") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        isError = uiState.validationErrors.notesError != null,
                        supportingText = {
                            uiState.validationErrors.notesError?.let {
                                Text(text = it, color = MaterialTheme.colorScheme.error)
                            } ?: Text(text = "${uiState.notes.length}/150")
                        },
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        colors = commonFieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // CTA Button: Simpan Makanan
                Button(
                    onClick = onSaveClick,
                    enabled = !uiState.isSaving,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (uiState.isEditMode) "Simpan Perubahan" else "Simpan ke Dapur",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    // DatePicker Dialog for Entry Date
    if (showEntryDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.entryDate
        )
        DatePickerDialog(
            onDismissRequest = { showEntryDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            onEntryDateChange(it)
                        }
                        showEntryDatePicker = false
                    }
                ) {
                    Text("Pilih", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEntryDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // DatePicker Dialog for Expiry Date
    if (showExpiryDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.expiryDate ?: (uiState.entryDate + 3 * 86_400_000L)
        )
        DatePickerDialog(
            onDismissRequest = { showExpiryDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            onExpiryDateChange(it)
                        }
                        showExpiryDatePicker = false
                    }
                ) {
                    Text("Pilih", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExpiryDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // DatePicker Dialog for Opened Date
    if (showOpenedDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.openedDate ?: uiState.entryDate
        )
        DatePickerDialog(
            onDismissRequest = { showOpenedDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            onOpenedDateChange(it)
                        }
                        showOpenedDatePicker = false
                    }
                ) {
                    Text("Pilih", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showOpenedDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // DatePicker Dialog for Opened Expiry Date
    if (showOpenedExpiryDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.openedExpiryDate ?: ((uiState.openedDate ?: uiState.entryDate) + 3 * 86_400_000L)
        )
        DatePickerDialog(
            onDismissRequest = { showOpenedExpiryDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            onOpenedExpiryDateChange(it)
                        }
                        showOpenedExpiryDatePicker = false
                    }
                ) {
                    Text("Pilih", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showOpenedExpiryDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

/**
 * Bento container card for a form section
 */
@Composable
private fun FormSectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}
