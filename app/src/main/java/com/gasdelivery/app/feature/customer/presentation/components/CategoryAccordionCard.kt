package com.gasdelivery.app.feature.customer.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PropaneTank
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.gasdelivery.app.R
import com.gasdelivery.app.core.designsystem.components.AccordionOption
import com.gasdelivery.app.core.designsystem.components.SearchableAccordionDropdownCard
import com.gasdelivery.app.feature.customer.domain.model.CatalogCategory
import com.gasdelivery.app.feature.customer.domain.model.CatalogProduct
import com.gasdelivery.app.feature.customer.domain.model.ProductCategory

/**
 * Top-of-screen simple searchable Categories Accordion matching the clean reference layout.
 */
@Composable
fun TopCategoriesAccordionCard(
    categories: List<CatalogCategory>,
    allProducts: List<CatalogProduct>,
    selectedCategoryId: Long?,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onSelectAll: () -> Unit,
    onSelectCategory: (CatalogCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val options = remember(categories, allProducts) {
        buildList {
            add(
                AccordionOption(
                    id = "all",
                    title = "All Categories",
                    subtitle = "${allProducts.size} products available"
                )
            )
            categories.forEach { cat ->
                val count = countMatchingProducts(cat, allProducts)
                val sub = cat.subtitle?.takeIf { it.isNotBlank() }
                    ?: if (count > 0) "$count products" else null
                add(
                    AccordionOption(
                        id = cat.id.toString(),
                        title = cat.name,
                        subtitle = sub
                    )
                )
            }
        }
    }

    SearchableAccordionDropdownCard(
        label = "Category",
        icon = Icons.Rounded.GridView,
        placeholder = "Select a category",
        options = options,
        selectedId = selectedCategoryId?.toString(),
        expanded = expanded,
        onToggleExpand = onToggleExpand,
        onSelect = { picked ->
            if (picked.id == "all") {
                onSelectAll()
            } else {
                categories.firstOrNull { it.id.toString() == picked.id }?.let(onSelectCategory)
            }
        },
        modifier = modifier
    )
}

/**
 * Backend-driven Refill Accordion (e.g. "All Refill Cylinders") using the exact same
 * clean searchable list-view accordion component.
 */
@Composable
fun CategoryAccordionCard(
    category: CatalogCategory,
    allProducts: List<CatalogProduct>,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onSelectCategory: (CatalogCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val options = remember(category, allProducts) {
        buildList {
            val totalCount = countMatchingProducts(category, allProducts)
            add(
                AccordionOption(
                    id = "parent_${category.id}",
                    title = "All ${category.name}",
                    subtitle = "$totalCount products available"
                )
            )
            category.children.forEach { child ->
                val count = countMatchingProducts(child, allProducts)
                val sub = listOfNotNull(
                    child.subtitle?.takeIf { it.isNotBlank() },
                    if (count > 0) "$count items" else null
                ).joinToString(" • ").takeIf { it.isNotBlank() }

                add(
                    AccordionOption(
                        id = child.id.toString(),
                        title = child.name,
                        subtitle = sub
                    )
                )
            }
        }
    }

    SearchableAccordionDropdownCard(
        label = category.name,
        icon = Icons.Rounded.PropaneTank,
        placeholder = "Select a refill cylinder",
        options = options,
        selectedId = null,
        expanded = expanded,
        onToggleExpand = onToggleExpand,
        onSelect = { picked ->
            if (picked.id == "parent_${category.id}") {
                onSelectCategory(category)
            } else {
                category.children.firstOrNull { it.id.toString() == picked.id }?.let(onSelectCategory)
            }
        },
        modifier = modifier
    )
}

@DrawableRes
fun categoryFallbackDrawable(category: CatalogCategory): Int {
    val lower = "${category.name} ${category.searchKeyword.orEmpty()}".lowercase()
    return when {
        "stove" in lower -> R.drawable.prod_stove_double
        "regulator" in lower -> R.drawable.prod_regulator
        "pipe" in lower || "hose" in lower -> R.drawable.prod_hose_pipe
        "commercial" in lower || "jamuna" in lower -> R.drawable.prod_cylinder_blue
        "laugfs" in lower -> R.drawable.prod_cylinder_yellow
        "total" in lower -> R.drawable.prod_cylinder_red2
        "bm" in lower -> R.drawable.prod_cylinder_generic
        category.filterType.equals("package", ignoreCase = true) -> R.drawable.prod_omera_package
        else -> R.drawable.prod_bashundhara_refill
    }
}

private fun countMatchingProducts(category: CatalogCategory, products: List<CatalogProduct>): Int {
    val keyword = category.searchKeyword?.trim()?.lowercase().orEmpty()
    return products.count { p ->
        val matchesType = when (category.filterType.lowercase()) {
            "refill" -> p.category == ProductCategory.REFILL
            "package" -> p.category == ProductCategory.PACKAGE
            "accessory" -> p.category == ProductCategory.ACCESSORY
            else -> true
        }
        val matchesBrand = category.brandId == null || p.brandId == category.brandId
        val matchesKeyword = keyword.isEmpty() ||
            p.name.lowercase().contains(keyword) ||
            p.brandName.orEmpty().lowercase().contains(keyword) ||
            p.description.orEmpty().lowercase().contains(keyword)
        matchesType && matchesBrand && matchesKeyword
    }
}
