package com.michaelflisar.toolbox.proversion.classes

import com.michaelflisar.toolbox.proversion.Product
import io.github.hyochan.kmpiap.openiap.DiscountOfferType
import io.github.hyochan.kmpiap.openiap.PaymentModeIOS
import io.github.hyochan.kmpiap.openiap.PricingPhaseAndroid
import io.github.hyochan.kmpiap.openiap.PricingPhasesAndroid
import io.github.hyochan.kmpiap.openiap.ProductSubscriptionAndroid
import io.github.hyochan.kmpiap.openiap.ProductSubscriptionIOS
import io.github.hyochan.kmpiap.openiap.ProductType
import io.github.hyochan.kmpiap.openiap.ProductTypeIOS
import io.github.hyochan.kmpiap.openiap.SubscriptionOffer
import io.github.hyochan.kmpiap.openiap.SubscriptionPeriod
import io.github.hyochan.kmpiap.openiap.SubscriptionPeriodIOS
import io.github.hyochan.kmpiap.openiap.SubscriptionPeriodUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FullProductTest {

    @Test
    fun androidRecurringPeriodComesFromStorePricingPhases() {
        val product = androidProduct("P1M")

        assertEquals(
            SubscriptionPeriod(SubscriptionPeriodUnit.Month, 1),
            product.subscriptionPeriod
        )
    }

    @Test
    fun androidPeriodIsUnavailableWhenPlansHaveDifferentIntervals() {
        val product = androidProduct("P1M", "P1Y")

        assertNull(product.subscriptionPeriod)
    }

    @Test
    fun iosRecurringPeriodComesFromStoreSubscriptionMetadata() {
        val product = FullProduct(
            product = Product("pro_subscription", type = Product.Type.Subscription),
            iapProduct = ProductSubscriptionIOS(
                currency = "USD",
                description = "Subscription",
                displayNameIOS = "Pro",
                displayPrice = "$2.99",
                id = "pro_subscription",
                introductoryPricePaymentModeIOS = PaymentModeIOS.Empty,
                isFamilyShareableIOS = false,
                jsonRepresentationIOS = "",
                subscriptionPeriodNumberIOS = "3",
                subscriptionPeriodUnitIOS = SubscriptionPeriodIOS.Month,
                title = "Pro Subscription",
                type = ProductType.Subs,
                typeIOS = ProductTypeIOS.AutoRenewableSubscription
            )
        )

        assertEquals(
            SubscriptionPeriod(SubscriptionPeriodUnit.Month, 3),
            product.subscriptionPeriod
        )
    }

    private fun androidProduct(vararg recurringPeriods: String): FullProduct {
        val offer = SubscriptionOffer(
            displayPrice = "$2.99",
            id = "subscription-base-plan",
            price = 2.99,
            pricingPhasesAndroid = PricingPhasesAndroid(
                pricingPhaseList = recurringPeriods.map { period ->
                    PricingPhaseAndroid(
                        billingCycleCount = 0,
                        billingPeriod = period,
                        formattedPrice = "$2.99",
                        priceAmountMicros = "2990000",
                        priceCurrencyCode = "USD",
                        recurrenceMode = 1
                    )
                }
            ),
            type = DiscountOfferType.Introductory
        )
        return FullProduct(
            product = Product("pro_subscription", type = Product.Type.Subscription),
            iapProduct = ProductSubscriptionAndroid(
                currency = "USD",
                description = "Subscription",
                displayName = "Pro",
                displayPrice = "$2.99",
                id = "pro_subscription",
                nameAndroid = "pro_subscription",
                subscriptionOffers = listOf(offer),
                title = "Pro Subscription",
                type = ProductType.Subs
            )
        )
    }
}
