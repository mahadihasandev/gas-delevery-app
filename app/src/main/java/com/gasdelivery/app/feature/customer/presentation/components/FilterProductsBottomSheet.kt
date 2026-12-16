package com.gasdelivery.app.feature.customer.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.gasdelivery.app.core.common.util.Formatters
import com.gasdelivery.app.core.designsystem.components.AccordionOption
import com.gasdelivery.app.core.designsystem.components.AppButton
import com.gasdelivery.app.core.designsystem.components.SearchableAccordionDropdownCard
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.feature.customer.domain.model.CatalogCategory
import com.gasdelivery.app.feature.customer.domain.model.GasBrand
import com.gasdelivery.app.feature.customer.presentation.shop.ShopCategoryFilter

/**
 * Filter Products bottom sheet using the shared clean searchable Accordion dropdowns
 * for backend-managed Categories (/admin/categories) and Gas Brands (/admin/brands).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterProductsBottomSheet(
    brands: List<GasBrand>,
    categories: List<CatalogCategory> = emptyList(),
    initialCategory: ShopCategoryFilter,
    initialCategoryId: Long? = null,
    initialBrandId: Long?,
    initialPriceRange: ClosedFloatingPointRange<Float>,
    minPrice: Float,
    maxPrice: Float,
    onApply: (ShopCategoryFilter, Long?, ClosedFloatingPointRange<Float>, Long?, String?) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    var category by remember { mutableStateOf(initialCategory) }
    var selectedCategoryId by remember { mutableStateOf(initialCategoryId) }
    var selectedKeyword by remember { mutableStateOf<String?>(null) }
    var brandId by remember { mutableStateOf(initialBrandId) }
    var priceRange by remember { mutableStateOf(initialPriceRange) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var brandExpanded by remember { mutableStateOf(false) }

    val categoryOptions = remember(categories) {
        if (categories.isNotEmpty()) {
            buildList {
                add(AccordionOption(id = "all", title = "All Categories", subtitle = "Show all products"))
                categories.forEach { cat ->
                    add(
                        AccordionOption(
                            id = cat.id.toString(),
                            title = cat.name,
                            subtitle = cat.subtitle
                        )
                    )
                }
            }
        } else {
            listOf(
                AccordionOption(id = "ALL", title = "All Categories", subtitle = "Show all products"),
                AccordionOption(id = "REFILLS", title = "Refill Cylinders", subtitle = "All 7 LPG brands"),
                AccordionOption(id = "PACKAGES", title = "New Packages", subtitle = "Cylinder + Regulator"),
                AccordionOption(id = "ACCESSORIES", title = "Stoves & Pipes", subtitle = "Kitchen accessories")
            )
        }
    }

    val selectedCatOptionId = if (categories.isNotEmpty()) {
        selectedCategoryId?.toString()
    } else {
        if (category == ShopCategoryFilter.ALL) null else category.name
    }

    val brandOptions = remember(brands) {
        buildList {
            add(AccordionOption(id = "any", title = "Any Brand", subtitle = "All ${brands.size} LPG brands"))
            brands.forEach { brand ->
                val shortName = brand.name.substringBefore(" (")
                val extra = brand.name.substringAfter("(", "").removeSuffix(")").takeIf { it.isNotBlank() }
                add(
                    AccordionOption(
                        id = brand.id.toString(),
                        title = shortName,
                        subtitle = extra ?: brand.slug
                    )
                )
            }
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.md, vertical = AppSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "পণ্য ফিল্টার (Filter Products)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = {
                            onReset()
                            onDismiss()
                        }
                    ) {
                        Text("রিসেট (Reset)")
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }
            }

            // Price range slider
            Column {
                Text(
                    text = "মূল্য সীমা (Price Range)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(AppSpacing.xxs))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = Formatters.formatCurrency(priceRange.start.toDouble()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = Formatters.formatCurrency(priceRange.endInclusive.toDouble()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                RangeSlider(
                    value = priceRange,
                    onValueChange = { priceRange = it },
                    valueRange = minPrice..maxPrice.coerceAtLeast(minPrice + 100f)
                )
            }

            // Clean Searchable Category Accordion
            SearchableAccordionDropdownCard(
                label = "ক্যাটাগরি (Category)",
                icon = Icons.Rounded.GridView,
                placeholder = "ক্যাটাগরি নির্বাচন করুন (Select category)",
                options = categoryOptions,
                selectedId = selectedCatOptionId,
                expanded = categoryExpanded,
                onToggleExpand = {
                    categoryExpanded = !categoryExpanded
                    if (categoryExpanded) brandExpanded = false
                },
                onSelect = { picked ->
                    categoryExpanded = false
                    if (categories.isNotEmpty()) {
                        if (picked.id == "all") {
                            selectedCategoryId = null
                            selectedKeyword = ""
                            category = ShopCategoryFilter.ALL
                        } else {
                            val match = categories.firstOrNull { it.id.toString() == picked.id }
                            if (match != null) {
                                selectedCategoryId = match.id
                                selectedKeyword = match.searchKeyword.orEmpty()
                                category = when (match.filterType.lowercase()) {
                                    "refill" -> ShopCategoryFilter.REFILLS
                                    "package" -> ShopCategoryFilter.PACKAGES
                                    "accessory" -> ShopCategoryFilter.ACCESSORIES
                                    else -> ShopCategoryFilter.ALL
                                }
                                if (match.brandId != null) {
                                    brandId = match.brandId
                                }
                            }
                        }
                    } else {
                        selectedCategoryId = null
                        category = runCatching { ShopCategoryFilter.valueOf(picked.id) }
                            .getOrDefault(ShopCategoryFilter.ALL)
                    }
                }
            )

            // Clean Searchable Gas Brand Accordion
            if (brands.isNotEmpty()) {
                SearchableAccordionDropdownCard(
                    label = "গ্যাস ব্র্যান্ড (Gas Brand)",
                    icon = Icons.Rounded.LocalFireDepartment,
                    placeholder = "গ্যাস ব্র্যান্ড নির্বাচন করুন (Select brand)",
                    options = brandOptions,
                    selectedId = brandId?.toString(),
                    expanded = brandExpanded,
                    onToggleExpand = {
                        brandExpanded = !brandExpanded
                        if (brandExpanded) categoryExpanded = false
                    },
                    onSelect = { picked ->
                        brandExpanded = false
                        brandId = if (picked.id == "any") null else picked.id.toLongOrNull()
                    }
                )
            }

            AppButton(
                text = "ফিল্টার প্রয়োগ করুন (Apply Filters)",
                onClick = {
                    onApply(category, brandId, priceRange, selectedCategoryId, selectedKeyword)
                    onDismiss()
                }
            )

            Spacer(modifier = Modifier.height(AppSpacing.md))
        }
    }
}
