package com.gasdelivery.app.feature.admin.presentation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.gasdelivery.app.core.common.util.asString
import com.gasdelivery.app.core.designsystem.components.AppButton
import com.gasdelivery.app.core.designsystem.components.AppButtonVariant
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.components.AppTopBar
import com.gasdelivery.app.core.designsystem.components.StateContent
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.SuccessGreen
import com.gasdelivery.app.feature.admin.domain.model.AdminBannerItem
import com.gasdelivery.app.feature.admin.domain.model.AdminBrandItem
import com.gasdelivery.app.feature.admin.domain.model.AdminCategoryItem
import com.gasdelivery.app.feature.admin.domain.model.AdminSaveBannerInput
import com.gasdelivery.app.feature.admin.domain.model.AdminSaveCategoryInput

// ============================================================================
// 1. GAS BRANDS SCREEN
// ============================================================================

@Composable
fun AdminBrandsScreen(
    state: AdminDashboardUiState,
    onEvent: (AdminDashboardEvent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<AdminBrandItem?>(null) }
    var deleteTarget by remember { mutableStateOf<AdminBrandItem?>(null) }
    var draftName by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        if (state.brandItems.isEmpty()) onEvent(AdminDashboardEvent.RefreshBrands)
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "গ্যাস ব্র্যান্ড (Gas Brands)",
                onNavigateBack = onNavigateBack,
                actions = {
                    IconButton(onClick = { onEvent(AdminDashboardEvent.RefreshBrands) }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = { draftName = ""; showAddDialog = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add Brand")
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        StateContent(
            isLoading = state.isLoadingBrands,
            errorMessage = if (state.brandItems.isEmpty()) state.brandsError?.asString() else null,
            isEmpty = state.brandItems.isEmpty(),
            emptyIcon = Icons.Rounded.LocalOffer,
            emptyTitle = "কোনো ব্র্যান্ড নেই",
            emptyMessage = "উপরের + বাটনে ট্যাপ করে নতুন এলপিজি ব্র্যান্ড যোগ করুন।",
            onRetry = { onEvent(AdminDashboardEvent.RefreshBrands) },
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(AppSpacing.md),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.brandItems, key = { it.id }) { brand ->
                    val busy = state.busyBrandId == brand.id
                    AppCard(contentPadding = PaddingValues(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = brand.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${brand.productsCount}টি পণ্য · ${brand.slug}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = brand.isActive,
                                enabled = !busy,
                                onCheckedChange = { onEvent(AdminDashboardEvent.ToggleBrand(brand.id)) }
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { draftName = brand.name; renameTarget = brand },
                                enabled = !busy,
                                shape = RoundedCornerShape(AppRadius.md)
                            ) {
                                Icon(Icons.Rounded.Edit, null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("নাম পরিবর্তন")
                            }
                            if (brand.productsCount == 0) {
                                OutlinedButton(
                                    onClick = { deleteTarget = brand },
                                    enabled = !busy,
                                    shape = RoundedCornerShape(AppRadius.md)
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("মুছুন", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("নতুন ব্র্যান্ড যোগ করুন") },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it },
                    label = { Text("ব্র্যান্ডের নাম") },
                    placeholder = { Text("যেমন: Petromax") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = draftName.trim().isNotBlank() && !state.isSavingBrand,
                    onClick = {
                        val n = draftName.trim()
                        showAddDialog = false
                        onEvent(AdminDashboardEvent.CreateBrand(n))
                    }
                ) { Text("যোগ করুন") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("বাতিল") } }
        )
    }

    val toRename = renameTarget
    if (toRename != null) {
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("ব্র্যান্ডের নাম পরিবর্তন") },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it },
                    label = { Text("নতুন নাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = draftName.trim().isNotBlank() && !state.isSavingBrand,
                    onClick = {
                        val id = toRename.id
                        val n = draftName.trim()
                        renameTarget = null
                        onEvent(AdminDashboardEvent.RenameBrand(id, n))
                    }
                ) { Text("সেভ করুন") }
            },
            dismissButton = { TextButton(onClick = { renameTarget = null }) { Text("বাতিল") } }
        )
    }

    val toDelete = deleteTarget
    if (toDelete != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("ব্র্যান্ড মুছে ফেলুন") },
            text = { Text("${toDelete.name} ব্র্যান্ডটি মুছে ফেলতে চান?") },
            confirmButton = {
                TextButton(onClick = {
                    val id = toDelete.id
                    deleteTarget = null
                    onEvent(AdminDashboardEvent.DeleteBrand(id))
                }) { Text("মুছে ফেলুন", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("বাতিল") } }
        )
    }
}

// ============================================================================
// 2. APP CATEGORIES SCREEN
// ============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminCategoriesScreen(
    state: AdminDashboardUiState,
    onEvent: (AdminDashboardEvent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showFormSheet by remember { mutableStateOf(false) }
    var editingCat by remember { mutableStateOf<AdminCategoryItem?>(null) }
    var deleteTarget by remember { mutableStateOf<AdminCategoryItem?>(null) }

    LaunchedEffect(Unit) {
        if (state.categoryItems.isEmpty()) onEvent(AdminDashboardEvent.RefreshCategories)
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "ক্যাটাগরি (Categories)",
                onNavigateBack = onNavigateBack,
                actions = {
                    IconButton(onClick = { onEvent(AdminDashboardEvent.RefreshCategories) }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = { editingCat = null; showFormSheet = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add Category")
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        StateContent(
            isLoading = state.isLoadingCategories,
            errorMessage = if (state.categoryItems.isEmpty()) state.categoriesError?.asString() else null,
            isEmpty = state.categoryItems.isEmpty(),
            emptyIcon = Icons.Rounded.Category,
            emptyTitle = "কোনো ক্যাটাগরি নেই",
            emptyMessage = "উপরের + বাটনে ট্যাপ করে নতুন ক্যাটাগরি যোগ করুন।",
            onRetry = { onEvent(AdminDashboardEvent.RefreshCategories) },
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val context = LocalContext.current
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(AppSpacing.md),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.categoryItems, key = { it.id }) { cat ->
                    val busy = state.busyCategoryId == cat.id
                    AppCard(contentPadding = PaddingValues(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!cat.imageUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context).data(cat.imageUrl).crossfade(true).build(),
                                    contentDescription = cat.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(AppRadius.sm))
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!cat.subtitle.isNullOrBlank()) {
                                    Text(
                                        text = cat.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "${cat.filterType} · ${if (cat.isAccordion) "Accordion" else "Card"} · Order #${cat.sortOrder}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Switch(
                                checked = cat.isActive,
                                enabled = !busy,
                                onCheckedChange = { onEvent(AdminDashboardEvent.ToggleCategory(cat.id)) }
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { editingCat = cat; showFormSheet = true },
                                enabled = !busy,
                                shape = RoundedCornerShape(AppRadius.md)
                            ) {
                                Icon(Icons.Rounded.Edit, null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("এডিট")
                            }
                            IconButton(onClick = { deleteTarget = cat }, enabled = !busy) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFormSheet) {
        CategoryFormBottomSheet(
            existing = editingCat,
            brands = state.categoryBrands,
            isSaving = state.isSavingCategory,
            onDismiss = { showFormSheet = false },
            onSubmit = { input ->
                val target = editingCat
                if (target == null) onEvent(AdminDashboardEvent.CreateCategory(input))
                else onEvent(AdminDashboardEvent.UpdateCategory(target.id, input))
                showFormSheet = false
            }
        )
    }

    val toDelete = deleteTarget
    if (toDelete != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("ক্যাটাগরি মুছে ফেলুন") },
            text = { Text("${toDelete.name} ক্যাটাগরিটি মুছে ফেলতে চান?") },
            confirmButton = {
                TextButton(onClick = {
                    val id = toDelete.id
                    deleteTarget = null
                    onEvent(AdminDashboardEvent.DeleteCategory(id))
                }) { Text("মুছে ফেলুন", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("বাতিল") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryFormBottomSheet(
    existing: AdminCategoryItem?,
    brands: List<com.gasdelivery.app.feature.admin.domain.model.AdminBrandOption>,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (AdminSaveCategoryInput) -> Unit
) {
    val context = LocalContext.current
    var name by remember(existing) { mutableStateOf(existing?.name.orEmpty()) }
    var subtitle by remember(existing) { mutableStateOf(existing?.subtitle.orEmpty()) }
    var filterType by remember(existing) { mutableStateOf(existing?.filterType ?: "refill") }
    var brandId by remember(existing) { mutableStateOf(existing?.brandId) }
    var isAccordion by remember(existing) { mutableStateOf(existing?.isAccordion ?: false) }
    var imageData by remember(existing) { mutableStateOf<String?>(null) }
    var encodedKb by remember(existing) { mutableStateOf<Int?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val encoded = AdminImageEncoder.encodeUriUnderKb(context, uri, 200)
            if (encoded != null) {
                imageData = encoded.dataUri
                encodedKb = encoded.sizeKb
                errorMsg = null
            } else {
                errorMsg = "ছবি পড়া যায়নি। অন্য একটি ছবি দিন।"
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.md, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (existing == null) "নতুন ক্যাটাগরি যোগ করুন" else "ক্যাটাগরি এডিট করুন",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; errorMsg = null },
                label = { Text("ক্যাটাগরির নাম *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = subtitle,
                onValueChange = { subtitle = it },
                label = { Text("সাবটাইটেল (Optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            val types = listOf("refill" to "রিফিল", "package" to "প্যাকেজ", "accessory" to "এক্সেসরিজ", "all" to "সব")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(types) { (k, l) ->
                    FilterChip(selected = filterType == k, onClick = { filterType = k }, label = { Text(l) })
                }
            }

            if (brands.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item { FilterChip(selected = brandId == null, onClick = { brandId = null }, label = { Text("যেকোনো ব্র্যান্ড") }) }
                    items(brands, key = { it.id }) { b ->
                        FilterChip(selected = brandId == b.id, onClick = { brandId = b.id }, label = { Text(b.name) })
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = isAccordion, onCheckedChange = { isAccordion = it })
                Text("অ্যাকর্ডিয়ন হিসেবে দেখান (Accordion)", style = MaterialTheme.typography.bodySmall)
            }

            AppButton(
                text = if (encodedKb != null) "ছবি নির্বাচিত (${encodedKb} KB / <200 KB)" else "গ্যালারি থেকে ছবি দিন (<200 KB)",
                onClick = { imagePicker.launch("image/*") },
                variant = AppButtonVariant.Outlined,
                leadingIcon = Icons.Rounded.Image
            )

            if (!errorMsg.isNullOrBlank()) {
                Text(errorMsg.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
            }

            AppButton(
                text = if (existing == null) "সেভ করুন" else "আপডেট করুন",
                isLoading = isSaving,
                onClick = {
                    if (name.trim().isBlank()) {
                        errorMsg = "ক্যাটাগরির নাম লিখুন।"
                    } else {
                        onSubmit(
                            AdminSaveCategoryInput(
                                name = name.trim(),
                                subtitle = subtitle.trim().takeIf { it.isNotBlank() },
                                isAccordion = isAccordion,
                                filterType = filterType,
                                brandId = brandId,
                                searchKeyword = existing?.searchKeyword,
                                imageData = imageData,
                                imageUrl = null,
                                sortOrder = existing?.sortOrder
                            )
                        )
                    }
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// ============================================================================
// 3. HOME BANNERS SCREEN
// ============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminBannersScreen(
    state: AdminDashboardUiState,
    onEvent: (AdminDashboardEvent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddSheet by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<AdminBannerItem?>(null) }

    LaunchedEffect(Unit) {
        if (state.bannerItems.isEmpty()) onEvent(AdminDashboardEvent.RefreshBanners)
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "হোম ব্যানার (Home Banners)",
                onNavigateBack = onNavigateBack,
                actions = {
                    IconButton(onClick = { onEvent(AdminDashboardEvent.RefreshBanners) }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = { showAddSheet = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add Banner")
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        StateContent(
            isLoading = state.isLoadingBanners,
            errorMessage = if (state.bannerItems.isEmpty()) state.bannersError?.asString() else null,
            isEmpty = state.bannerItems.isEmpty(),
            emptyIcon = Icons.Rounded.ViewCarousel,
            emptyTitle = "কোনো ব্যানার নেই",
            emptyMessage = "উপরের + বাটনে ট্যাপ করে নতুন হোম ব্যানার যোগ করুন।",
            onRetry = { onEvent(AdminDashboardEvent.RefreshBanners) },
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val context = LocalContext.current
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(AppSpacing.md),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.bannerItems, key = { it.id }) { banner ->
                    val busy = state.busyBannerId == banner.id
                    AppCard(contentPadding = PaddingValues(0.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            if (!banner.imageUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context).data(banner.imageUrl).crossfade(true).build(),
                                    contentDescription = banner.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        androidx.compose.ui.graphics.Brush.verticalGradient(
                                            listOf(
                                                androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.15f),
                                                androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.72f)
                                            )
                                        )
                                    )
                            )
                            // Top-right Live/Hidden pill + Switch + Delete right inside the banner
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(AppRadius.pill),
                                    color = if (banner.isActive) SuccessGreen.copy(alpha = 0.9f) else androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.6f)
                                ) {
                                    Text(
                                        text = if (banner.isActive) "Live" else "Hidden",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = androidx.compose.ui.graphics.Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            // Bottom overlay: Title + CTA pill button inside banner
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = banner.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = androidx.compose.ui.graphics.Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!banner.subtitle.isNullOrBlank()) {
                                        Text(
                                            text = banner.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (!banner.ctaLabel.isNullOrBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(AppRadius.pill),
                                        color = MaterialTheme.colorScheme.primary
                                    ) {
                                        Text(
                                            text = banner.ctaLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = androidx.compose.ui.graphics.Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Action: ${banner.actionType} · Order #${banner.sortOrder}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Switch(
                                    checked = banner.isActive,
                                    enabled = !busy,
                                    onCheckedChange = { onEvent(AdminDashboardEvent.ToggleBanner(banner.id)) }
                                )
                                IconButton(onClick = { deleteTarget = banner }, enabled = !busy) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        BannerFormBottomSheet(
            isSaving = state.isSavingBanner,
            onDismiss = { showAddSheet = false },
            onSubmit = { input ->
                onEvent(AdminDashboardEvent.CreateBanner(input))
                showAddSheet = false
            }
        )
    }

    val toDelete = deleteTarget
    if (toDelete != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("ব্যানার মুছে ফেলুন") },
            text = { Text("\"${toDelete.title}\" ব্যানারটি মুছে ফেলতে চান?") },
            confirmButton = {
                TextButton(onClick = {
                    val id = toDelete.id
                    deleteTarget = null
                    onEvent(AdminDashboardEvent.DeleteBanner(id))
                }) { Text("মুছে ফেলুন", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("বাতিল") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BannerFormBottomSheet(
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (AdminSaveBannerInput) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var ctaLabel by remember { mutableStateOf("") }
    var actionType by remember { mutableStateOf("refill") }
    var imageData by remember { mutableStateOf<String?>(null) }
    var encodedKb by remember { mutableStateOf<Int?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val encoded = AdminImageEncoder.encodeUriUnderKb(context, uri, 500)
            if (encoded != null) {
                imageData = encoded.dataUri
                encodedKb = encoded.sizeKb
                errorMsg = null
            } else {
                errorMsg = "ছবি পড়া যায়নি। অন্য একটি ছবি দিন।"
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.md, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "নতুন হোম ব্যানার যোগ করুন",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it; errorMsg = null },
                label = { Text("শিরোনাম (Headline) *") },
                placeholder = { Text("যেমন: ফ্রি হোম ডেলিভারি") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = tag,
                onValueChange = { tag = it },
                label = { Text("ট্যাগ (Optional — যেমন: TODAY'S OFFER)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = subtitle,
                onValueChange = { subtitle = it },
                label = { Text("সাবটাইটেল (Optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = ctaLabel,
                onValueChange = { ctaLabel = it },
                label = { Text("বাটন টেক্সট (Optional — যেমন: অর্ডার করুন)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            val actions = listOf("refill" to "রিফিল", "package" to "প্যাকেজ", "accessories" to "এক্সেসরিজ", "orders" to "অর্ডার", "none" to "কোনোটি নয়")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(actions) { (k, l) ->
                    FilterChip(selected = actionType == k, onClick = { actionType = k }, label = { Text(l) })
                }
            }

            AppButton(
                text = if (encodedKb != null) "ব্যানার ছবি নির্বাচিত (${encodedKb} KB / <500 KB)" else "গ্যালারি থেকে ব্যানার ছবি দিন (<500 KB)",
                onClick = { imagePicker.launch("image/*") },
                variant = AppButtonVariant.Outlined,
                leadingIcon = Icons.Rounded.Image
            )

            if (!errorMsg.isNullOrBlank()) {
                Text(errorMsg.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
            }

            AppButton(
                text = "ব্যানার পাবলিশ করুন (Publish)",
                isLoading = isSaving,
                onClick = {
                    when {
                        title.trim().isBlank() -> errorMsg = "ব্যানারের শিরোনাম লিখুন।"
                        imageData == null -> errorMsg = "গ্যালারি থেকে একটি ব্যানার ছবি নির্বাচন করুন।"
                        else -> onSubmit(
                            AdminSaveBannerInput(
                                title = title.trim(),
                                tag = tag.trim().takeIf { it.isNotBlank() },
                                subtitle = subtitle.trim().takeIf { it.isNotBlank() },
                                ctaLabel = ctaLabel.trim().takeIf { it.isNotBlank() },
                                actionType = actionType,
                                imageData = imageData,
                                imageUrl = null,
                                sortOrder = null
                            )
                        )
                    }
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
