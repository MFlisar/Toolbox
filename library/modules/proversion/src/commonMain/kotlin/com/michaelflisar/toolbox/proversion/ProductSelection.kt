package com.michaelflisar.toolbox.proversion

import kotlin.time.Instant

internal data class ProductSelection(
    val products: List<Product>,
    val hasPromotions: Boolean,
    val codeRecognized: Boolean,
)

internal fun selectProducts(
    products: List<Product>,
    promoCode: String?,
    excludedProductIds: Set<String> = emptySet(),
): ProductSelection {
    val visibleProducts = products.filterNot { it.id in excludedProductIds }
    val configuredPromotions = visibleProducts.filter { it.promotion != null }
    val normalizedCode = promoCode?.trim().orEmpty()
    val matchingPromotions = if (normalizedCode.isEmpty()) {
        emptyList()
    } else {
        configuredPromotions.filter {
            it.promotion?.code.equals(normalizedCode, ignoreCase = true)
        }
    }

    if (matchingPromotions.isEmpty()) {
        return ProductSelection(
            products = visibleProducts.filter { it.promotion == null },
            hasPromotions = configuredPromotions.isNotEmpty(),
            codeRecognized = false,
        )
    }

    val replacedProductIds = matchingPromotions.mapNotNull {
        it.promotion?.replacesProductId
    }.toSet()
    val matchingIds = matchingPromotions.map { it.id }.toSet()
    val selectedProducts = visibleProducts.filter { product ->
        if (product.promotion == null) {
            product.id !in replacedProductIds
        } else {
            product.id in matchingIds
        }
    }

    return ProductSelection(
        products = selectedProducts,
        hasPromotions = true,
        codeRecognized = true,
    )
}

internal fun isPromotionEligibleForPurchase(
    product: Product,
    now: Instant,
    validator: (Product) -> Boolean,
): Boolean {
    val promotion = product.promotion ?: return true
    if (promotion.redeemUntil?.let { now >= it } == true) {
        return false
    }
    return validator(product)
}
