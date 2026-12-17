package com.michaelflisar.toolbox.proversion

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant

class ProductSelectionTest {

    @Test
    fun noCodeShowsOnlyRegularProducts() {
        val regular = Product("pro1")
        val promotion = Product(
            id = "pro1_early",
            promotion = Product.Promotion(
                code = "EARLY26",
                replacesProductId = regular.id
            )
        )

        val result = selectProducts(listOf(regular, promotion), null)

        assertEquals(listOf(regular), result.products)
        assertTrue(result.hasPromotions)
        assertFalse(result.codeRecognized)
    }

    @Test
    fun matchingCodeReplacesTheOriginalProduct() {
        val regular = Product("pro1")
        val anotherRegular = Product("pro2")
        val promotion = Product(
            id = "pro1_early",
            promotion = Product.Promotion(
                code = "EARLY26",
                replacesProductId = regular.id
            )
        )

        val result = selectProducts(
            listOf(regular, anotherRegular, promotion),
            "  early26 "
        )

        assertEquals(listOf(anotherRegular, promotion), result.products)
        assertTrue(result.codeRecognized)
    }

    @Test
    fun matchingCodeAddsPromotionWithoutReplacement() {
        val regular = Product("pro1")
        val addOn = Product(
            id = "supporter_pack",
            promotion = Product.Promotion(code = "SUPPORTER")
        )

        val result = selectProducts(listOf(regular, addOn), "supporter")

        assertEquals(listOf(regular, addOn), result.products)
        assertTrue(result.codeRecognized)
    }

    @Test
    fun unknownCodeKeepsRegularProducts() {
        val regular = Product("pro1")
        val promotion = Product(
            id = "pro1_early",
            promotion = Product.Promotion(
                code = "EARLY26",
                replacesProductId = regular.id
            )
        )

        val result = selectProducts(listOf(regular, promotion), "UNKNOWN")

        assertEquals(listOf(regular), result.products)
        assertFalse(result.codeRecognized)
    }

    @Test
    fun filteredExpiredPromotionCodeIsNotRecognized() {
        val deadline = Instant.parse("2026-12-01T00:00:00Z")
        val promotion = Product(
            id = "pro1_early",
            promotion = Product.Promotion(
                code = "EARLY26",
                redeemUntil = deadline
            )
        )
        var validatorCalled = false

        val selected = selectProducts(
            products = listOf(promotion),
            promoCode = "EARLY26",
            excludedProductIds = setOf(promotion.id)
        )
        val purchaseAllowed = isPromotionEligibleForPurchase(
            product = promotion,
            now = deadline,
            validator = {
                validatorCalled = true
                true
            }
        )

        assertFalse(selected.codeRecognized)
        assertFalse(purchaseAllowed)
        assertFalse(validatorCalled)
    }

    @Test
    fun filteredPromotionCodeIsNotRecognized() {
        val promotion = Product(
            id = "pro1_early",
            promotion = Product.Promotion(code = "EARLY26")
        )
        val selected = selectProducts(
            products = listOf(promotion),
            promoCode = "EARLY26",
            excludedProductIds = setOf(promotion.id)
        )

        val purchaseAllowed = isPromotionEligibleForPurchase(
            product = promotion,
            now = Instant.parse("2026-11-01T00:00:00Z"),
            validator = { false }
        )

        assertFalse(selected.codeRecognized)
        assertFalse(purchaseAllowed)
    }
}
