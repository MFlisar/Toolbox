package com.michaelflisar.toolbox.proversion

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.ui.graphics.vector.ImageVector
import com.michaelflisar.toolbox.icons.Crown
import com.michaelflisar.toolbox.icons.MyIcons
import io.github.hyochan.kmpiap.ProductQueryType
import kotlin.time.Instant

/**
 * A store product configured for the Pro paywall. Promotion product IDs must also be listed here;
 * the store API does not provide a complete catalog to discover dynamically.
 */
class Product(
    val id: String,
    val isConsumable: Boolean = false,
    val type: Type = Type.InApp,
    val iosAmount: Int = 1,
    val icon: ImageVector = MyIcons.Crown,
) {
    private var _promotion: Promotion? = null
    val promotion: Promotion?
        get() = _promotion

    constructor(
        id: String,
        isConsumable: Boolean = false,
        type: Type = Type.InApp,
        iosAmount: Int = 1,
        icon: ImageVector = MyIcons.Crown,
        promotion: Promotion,
    ) : this(id, isConsumable, type, iosAmount, icon) {
        require(promotion.replacesProductId != id) {
            "A promotion product cannot replace itself"
        }
        _promotion = promotion
    }

    enum class Type {
        InApp,
        Subscription
        ;

        internal val productQueryType: ProductQueryType
            get() = when (this) {
                InApp -> ProductQueryType.InApp
                Subscription -> ProductQueryType.Subs
            }
    }

    /**
     * App-side code metadata for a separately configured store product.
     *
     * A null [replacesProductId] adds this product alongside regular products; otherwise it
     * replaces the matching regular product. [redeemUntil] is exclusive: the promotion is hidden
     * and its code is not recognized at and after that instant.
     */
    class Promotion(
        val code: String,
        val replacesProductId: String? = null,
        val label: String? = null,
        val redeemUntil: Instant? = null,
    ) {
        init {
            require(code.isNotBlank()) { "Promotion code must not be blank" }
        }
    }

    companion object {

        val ANDROID_TEST_PRODUCTS = listOf(
            "android.test.purchased", // Always succeeds
            "android.test.canceled",   // Always cancelled
            "android.test.refunded",   // Always refunded
            "android.test.item_unavailable" // Always unavailable
        ).map {
            Product(
                id = it,
                isConsumable = false,
                type = Type.InApp,
                icon = Icons.Default.BugReport
            )
        }
    }
}