package com.michaelflisar.toolbox.proversion.classes

import androidx.compose.ui.graphics.vector.ImageVector
import com.michaelflisar.toolbox.proversion.Product
import io.github.hyochan.kmpiap.openiap.DiscountOfferType
import io.github.hyochan.kmpiap.openiap.IapPlatform
import io.github.hyochan.kmpiap.openiap.ProductAndroid
import io.github.hyochan.kmpiap.openiap.ProductCommon
import io.github.hyochan.kmpiap.openiap.ProductIOS
import io.github.hyochan.kmpiap.openiap.ProductSubscriptionAndroid
import io.github.hyochan.kmpiap.openiap.ProductSubscriptionIOS
import io.github.hyochan.kmpiap.openiap.SubscriptionOffer
import io.github.hyochan.kmpiap.openiap.SubscriptionPeriod
import io.github.hyochan.kmpiap.openiap.SubscriptionPeriodIOS
import io.github.hyochan.kmpiap.openiap.SubscriptionPeriodUnit

class FullProduct(
    internal val product: Product,
    private val iapProduct: ProductCommon,
) {
    val id: String
        get() = product.id
    val type: Product.Type
        get() = product.type
    val iosAmount: Int
        get() = product.iosAmount
    val displayName: String
        get() = iapProduct.displayName ?: iapProduct.title
    val displayPrice: String
        get() = iapProduct.displayPrice
    val promotion: Product.Promotion?
        get() = product.promotion
    val icon: ImageVector
        get() = product.icon

    val subscriptionOffers: List<SubscriptionOffer>
        get() = when (iapProduct) {
            is ProductAndroid -> iapProduct.subscriptionOffers.orEmpty()
            is ProductIOS -> iapProduct.subscriptionOffers.orEmpty()
            is ProductSubscriptionAndroid -> iapProduct.subscriptionOffers
            is ProductSubscriptionIOS -> iapProduct.subscriptionOffers.orEmpty()
            else -> emptyList()
        }

    val subscriptionPeriod: SubscriptionPeriod?
        get() = when (iapProduct) {
            is ProductSubscriptionAndroid -> iapProduct.subscriptionOffers.recurringPeriod()
            is ProductSubscriptionIOS -> iapProduct.storeSubscriptionPeriod()
            is ProductAndroid -> iapProduct.subscriptionOffers.orEmpty().recurringPeriod()
            else -> null
        }

    fun canPurchaseOffer(offer: SubscriptionOffer): Boolean =
        when (iapProduct.platform) {
            IapPlatform.Android -> offer.offerTokenAndroid != null
            IapPlatform.Ios -> offer.type != DiscountOfferType.Promotional ||
                (offer.keyIdentifierIOS != null &&
                    offer.nonceIOS != null &&
                    offer.signatureIOS != null &&
                    offer.timestampIOS != null)
        }
}

private fun ProductSubscriptionIOS.storeSubscriptionPeriod(): SubscriptionPeriod? {
    val value = subscriptionPeriodNumberIOS?.toIntOrNull()
    val unit = subscriptionPeriodUnitIOS?.toPeriodUnit()
    if (value != null && unit != null) {
        return SubscriptionPeriod(unit = unit, value = value)
    }

    return pricingTermsIOS.orEmpty()
        .mapNotNull { it.billingPeriod.toPeriodOrNull() }
        .distinct()
        .singleOrNull()
}

private fun SubscriptionPeriodIOS.toPeriodUnit(): SubscriptionPeriodUnit? =
    when (this) {
        SubscriptionPeriodIOS.Day -> SubscriptionPeriodUnit.Day
        SubscriptionPeriodIOS.Week -> SubscriptionPeriodUnit.Week
        SubscriptionPeriodIOS.Month -> SubscriptionPeriodUnit.Month
        SubscriptionPeriodIOS.Year -> SubscriptionPeriodUnit.Year
        SubscriptionPeriodIOS.Empty -> null
    }

private fun io.github.hyochan.kmpiap.openiap.SubscriptionPeriodValueIOS.toPeriodOrNull(): SubscriptionPeriod? {
    val unit = unit.toPeriodUnit() ?: return null
    return SubscriptionPeriod(unit = unit, value = value)
}

private fun List<SubscriptionOffer>.recurringPeriod(): SubscriptionPeriod? =
    flatMap { offer ->
        offer.pricingPhasesAndroid?.pricingPhaseList.orEmpty()
            .filter { it.recurrenceMode == INFINITE_RECURRING_MODE }
            .mapNotNull { it.billingPeriod.toPeriodOrNull() }
    }.distinct().singleOrNull()

private const val INFINITE_RECURRING_MODE = 1

private fun String.toPeriodOrNull(): SubscriptionPeriod? {
    val match = Regex("""^P(\d+)([DWMY])$""").matchEntire(this) ?: return null
    val value = match.groupValues[1].toIntOrNull() ?: return null
    val unit = when (match.groupValues[2]) {
        "D" -> SubscriptionPeriodUnit.Day
        "W" -> SubscriptionPeriodUnit.Week
        "M" -> SubscriptionPeriodUnit.Month
        "Y" -> SubscriptionPeriodUnit.Year
        else -> return null
    }
    return SubscriptionPeriod(unit = unit, value = value)
}