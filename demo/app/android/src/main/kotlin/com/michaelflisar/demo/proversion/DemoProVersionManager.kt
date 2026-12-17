package com.michaelflisar.demo.proversion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import com.michaelflisar.composestyled.ui.state.VisibilityDialogState
import com.michaelflisar.toolbox.core.resources.Res
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_info
import com.michaelflisar.toolbox.features.proversion.BaseAppProVersionManager
import com.michaelflisar.toolbox.features.proversion.ProState
import com.michaelflisar.toolbox.proversion.Product
import com.michaelflisar.toolbox.proversion.classes.FullProduct
import com.michaelflisar.toolbox.proversion.classes.IAPData
import com.michaelflisar.toolbox.proversion.dialogs.ProVersionPaywallDialog
import io.github.hyochan.kmpiap.Purchase
import io.github.hyochan.kmpiap.openiap.DiscountOfferType
import io.github.hyochan.kmpiap.openiap.IapStore
import io.github.hyochan.kmpiap.openiap.PaymentMode
import io.github.hyochan.kmpiap.openiap.PricingPhaseAndroid
import io.github.hyochan.kmpiap.openiap.PricingPhasesAndroid
import io.github.hyochan.kmpiap.openiap.ProductAndroid
import io.github.hyochan.kmpiap.openiap.ProductSubscriptionAndroid
import io.github.hyochan.kmpiap.openiap.ProductType
import io.github.hyochan.kmpiap.openiap.PurchaseAndroid
import io.github.hyochan.kmpiap.openiap.PurchaseState
import io.github.hyochan.kmpiap.openiap.SubscriptionOffer
import io.github.hyochan.kmpiap.openiap.SubscriptionPeriod
import io.github.hyochan.kmpiap.openiap.SubscriptionPeriodUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * Fake billing manager for visually testing the paywall in the Android demo app.
 * Enter DEMO25 for a replacement discount. BETA_ONLY and EXPIRED are filtered from the paywall.
 * The subscription includes a sample seven-day free trial.
 * Purchases only update the demo entitlement and never contact a store.
 */
class DemoProVersionManager : BaseAppProVersionManager {

    private val _proState = MutableStateFlow(ProState.No)
    override val proState: StateFlow<ProState> = _proState
    private val _purchases = MutableStateFlow<List<Purchase>>(emptyList())

    private val catalog = listOf(
        Product(id = "demo_pro_lifetime"),
        Product(
            id = "demo_pro_lifetime_promo",
            promotion = Product.Promotion(
                code = "DEMO25",
                replacesProductId = "demo_pro_lifetime",
                label = "25% off"
            )
        ),
        Product(
            id = "demo_pro_subscription",
            type = Product.Type.Subscription
        ),
        Product(
            id = "demo_pro_beta",
            promotion = Product.Promotion(
                code = "BETA_ONLY",
                label = "Beta only"
            )
        ),
        Product(
            id = "demo_pro_expired",
            promotion = Product.Promotion(
                code = "EXPIRED",
                label = "Expired offer",
                redeemUntil = Instant.parse("2025-01-01T00:00:00Z")
            )
        )
    )

    override fun configure() = Unit

    override suspend fun checkProVersion(): ProState = proState.value

    @Composable
    override fun PaywallScreen(dialogState: VisibilityDialogState) {
        val purchases = _purchases.collectAsState().value
        ProVersionPaywallDialog(
            dialogState = dialogState,
            data = Result.success(
                IAPData(
                    products = catalog.map(::createFullProduct),
                    purchases = purchases
                )
            ),
            purchaseError = false,
            infoTextResource = Res.string.dlg_pro_version_info,
            catalog = catalog,
            isPurchaseAllowed = ::isPurchaseAllowed,
            onPurchaseProduct = { product, _ ->
                _proState.value = ProState.Yes
                _purchases.update { existing ->
                    if (existing.any { it.productId == product.id }) {
                        existing
                    } else {
                        existing + demoPurchase(product.id)
                    }
                }
                true
            },
            onRestorePurchases = {},
            onRetry = {}
        )
    }

    private fun demoPurchase(productId: String): Purchase = PurchaseAndroid(
        id = productId,
        isAutoRenewing = false,
        productId = productId,
        purchaseState = PurchaseState.Purchased,
        quantity = 1,
        store = IapStore.Google,
        storeId = "play",
        transactionDate = 0.0
    )

    private fun isPurchaseAllowed(product: FullProduct): Boolean {
        val promotion = product.promotion
        return promotion?.redeemUntil?.let { Clock.System.now() >= it } != true &&
            promotion?.code != "BETA_ONLY"
    }

    private fun createFullProduct(product: Product): FullProduct {
        val offer = if (product.id == "demo_pro_subscription") {
            listOf(
                SubscriptionOffer(
                    displayPrice = "$0.00",
                    id = "demo-free-trial",
                    offerTokenAndroid = "demo-offer-token",
                    paymentMode = PaymentMode.FreeTrial,
                    period = SubscriptionPeriod(
                        unit = SubscriptionPeriodUnit.Day,
                        value = 7
                    ),
                    periodCount = 1,
                    price = 0.0,
                    pricingPhasesAndroid = PricingPhasesAndroid(
                        pricingPhaseList = listOf(
                            PricingPhaseAndroid(
                                billingCycleCount = 1,
                                billingPeriod = "P7D",
                                formattedPrice = "$0.00",
                                priceAmountMicros = "0",
                                priceCurrencyCode = "USD",
                                recurrenceMode = 2
                            ),
                            PricingPhaseAndroid(
                                billingCycleCount = 0,
                                billingPeriod = "P1M",
                                formattedPrice = "$2.99",
                                priceAmountMicros = "2990000",
                                priceCurrencyCode = "USD",
                                recurrenceMode = 1
                            )
                        )
                    ),
                    type = DiscountOfferType.Introductory
                )
            )
        } else {
            emptyList()
        }

        val iapProduct = when (product.type) {
            Product.Type.InApp -> ProductAndroid(
                currency = "USD",
                description = productName(product.id),
                displayName = productName(product.id),
                displayPrice = productPrice(product.id),
                id = product.id,
                nameAndroid = product.id,
                title = productName(product.id),
                type = ProductType.InApp
            )

            Product.Type.Subscription -> ProductSubscriptionAndroid(
                currency = "USD",
                description = productName(product.id),
                displayName = productName(product.id),
                displayPrice = productPrice(product.id),
                id = product.id,
                nameAndroid = product.id,
                subscriptionOffers = offer,
                title = productName(product.id),
                type = ProductType.Subs
            )
        }

        return FullProduct(product = product, iapProduct = iapProduct)
    }

    private fun productName(productId: String): String = when (productId) {
        "demo_pro_lifetime",
        "demo_pro_lifetime_promo" -> "Pro Lifetime"
        "demo_pro_subscription" -> "Pro Subscription"
        "demo_pro_beta" -> "Beta promotion"
        "demo_pro_expired" -> "Expired promotion"
        else -> productId
    }

    private fun productPrice(productId: String): String = when (productId) {
        "demo_pro_lifetime" -> "$9.99"
        "demo_pro_lifetime_promo" -> "$7.49"
        "demo_pro_subscription" -> "$2.99"
        "demo_pro_beta" -> "$1.99"
        "demo_pro_expired" -> "$0.99"
        else -> "$0.00"
    }
}
