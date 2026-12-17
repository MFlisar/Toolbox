package com.michaelflisar.toolbox.proversion.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.michaelflisar.composestyled.StyledTheme
import com.michaelflisar.composestyled.classes.CustomColors
import com.michaelflisar.composestyled.classes.toIconComposable
import com.michaelflisar.composestyled.ui.components.StyledButton
import com.michaelflisar.composestyled.ui.components.StyledCard
import com.michaelflisar.composestyled.ui.components.StyledCardDefaults
import com.michaelflisar.composestyled.ui.components.StyledCircularProgressIndicator
import com.michaelflisar.composestyled.ui.components.StyledIcon
import com.michaelflisar.composestyled.ui.components.StyledIconButton
import com.michaelflisar.composestyled.ui.components.StyledInput
import com.michaelflisar.composestyled.ui.components.StyledOutlinedButton
import com.michaelflisar.composestyled.ui.components.StyledPopupIconButtonMenu
import com.michaelflisar.composestyled.ui.components.StyledSurface
import com.michaelflisar.composestyled.ui.components.StyledTextButton
import com.michaelflisar.composestyled.ui.layout.StyledDialog
import com.michaelflisar.composestyled.ui.primitives.StyledText
import com.michaelflisar.composestyled.ui.state.VisibilityDialogState
import com.michaelflisar.toolbox.core.resources.Res
import com.michaelflisar.toolbox.core.resources.dlg_getting_pro_error_info
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_apply_promo_code
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_cancel_promo_code
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_free_trial
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_free_trial_period
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_free_trial_duration_free
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_get_pro
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_invalid_promo_code
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_item_owned
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_lifetime_description
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_no_products
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_period_day
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_period_days
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_period_month
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_period_months
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_period_unit_day
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_period_unit_month
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_period_unit_week
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_period_unit_year
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_period_week
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_period_weeks
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_period_year
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_period_years
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_promo_applied_to_products
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_promo_label_applied_to_products
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_promo_code_placeholder
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_remove_promo_code
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_promo_product_unavailable
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_promo_purchase_unavailable
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_promotion_badge
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_redeem_promo_code
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_purchase_action
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_purchase_error
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_restore_purchases
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_retry_loading_data
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_start_free_trial
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_subscribe
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_subscription_period_suffix
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_subscription_then_price
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_subscription_then_price_with_period
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_subscription_offer
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_subscription_renewal_note
import com.michaelflisar.toolbox.core.resources.settings_pro_version_title
import com.michaelflisar.toolbox.core.resources.menu_more
import com.michaelflisar.toolbox.proversion.Product as ProductConfig
import com.michaelflisar.toolbox.proversion.selectProducts
import com.michaelflisar.toolbox.proversion.classes.FullProduct
import com.michaelflisar.toolbox.proversion.classes.IAPData
import io.github.hyochan.kmpiap.Purchase
import io.github.hyochan.kmpiap.openiap.DiscountOfferType
import io.github.hyochan.kmpiap.openiap.PaymentMode
import io.github.hyochan.kmpiap.openiap.SubscriptionOffer
import io.github.hyochan.kmpiap.openiap.SubscriptionPeriod
import io.github.hyochan.kmpiap.openiap.SubscriptionPeriodUnit
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Renders the Pro paywall from store-loaded products. Custom
 * [com.michaelflisar.toolbox.features.proversion.BaseAppProVersionManager] implementations can
 * reuse this UI by providing their own product data and purchase callbacks.
 */
@Composable
fun ProVersionPaywallDialog(
    dialogState: VisibilityDialogState,
    data: Result<IAPData>?,
    purchaseError: Boolean,
    infoTextResource: StringResource,
    catalog: List<ProductConfig>,
    isPurchaseAllowed: (FullProduct) -> Boolean,
    onPurchaseProduct: (FullProduct, SubscriptionOffer?) -> Boolean,
    onRestorePurchases: () -> Unit,
    onRetry: () -> Unit,
) {
    var promoCodeEntryExpanded by rememberSaveable { mutableStateOf(false) }
    var promoCodeInput by rememberSaveable { mutableStateOf("") }
    var appliedPromoCode by rememberSaveable { mutableStateOf<String?>(null) }
    var promoCodeError by rememberSaveable { mutableStateOf(false) }
    var purchaseUnavailable by rememberSaveable { mutableStateOf(false) }

    StyledDialog(
        state = dialogState,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StyledText(
                    modifier = Modifier.weight(1f),
                    text = stringResource(Res.string.settings_pro_version_title)
                )
                if (catalog.any { it.promotion != null }) {
                    StyledPopupIconButtonMenu(
                        icon = Icons.Default.MoreVert.toIconComposable(),
                        contentDescription = stringResource(Res.string.menu_more)
                    ) {
                        item(
                            text = stringResource(Res.string.dlg_pro_version_redeem_promo_code),
                            onClick = {
                                appliedPromoCode = null
                                promoCodeInput = ""
                                promoCodeError = false
                                promoCodeEntryExpanded = true
                                purchaseUnavailable = false
                            },
                            leadingIcon = {
                                StyledIcon(
                                    icon = Icons.Outlined.ConfirmationNumber.toIconComposable(),
                                    contentDescription = null
                                )
                            }
                        )
                    }
                }
            }
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxWidth()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when {
                data == null -> LoadingProducts()
                data.isFailure -> {
                    LoadingProductsError(data.exceptionOrNull()?.message.orEmpty())
                    Retry(onRetry)
                }

                else -> {
                    val iapData = data.getOrThrow()
                    val availableProducts = iapData.products.associateBy { it.id }
                    val purchasedProductIds = iapData.purchases.mapTo(mutableSetOf()) {
                        it.productId
                    }
                    val excludedProductIds = catalog.mapNotNull { configured ->
                        val product = availableProducts[configured.id]
                        if (
                            configured.promotion != null &&
                            configured.id !in purchasedProductIds &&
                            product != null &&
                            !isPurchaseAllowed(product)
                        ) {
                            configured.id
                        } else {
                            null
                        }
                    }.toSet()
                    val selection = selectProducts(
                        products = catalog,
                        promoCode = appliedPromoCode,
                        excludedProductIds = excludedProductIds
                    )
                    val appliedPromotionLabel = selection.products
                        .mapNotNull { it.promotion?.label }
                        .distinct()
                        .singleOrNull()
                    val matchingPromotionsMissingFromStore =
                        selection.codeRecognized && selection.products.any {
                            it.promotion != null && it.id !in availableProducts
                        }
                    val selectionForDisplay = if (matchingPromotionsMissingFromStore) {
                        selectProducts(
                            products = catalog,
                            promoCode = null,
                            excludedProductIds = excludedProductIds
                        )
                    } else {
                        selection
                    }
                    val configuredProductsForDisplay = (
                        selectionForDisplay.products +
                            catalog.filter { it.id in purchasedProductIds }
                        ).distinctBy { it.id }
                    val displayedProducts = configuredProductsForDisplay.mapNotNull { configured ->
                        availableProducts[configured.id]?.let { product ->
                            PaywallProduct(
                                product = product,
                                originalPrice = configured.promotion?.replacesProductId
                                    ?.let { availableProducts[it]?.displayPrice }
                            )
                        }
                    }

                    ProVersionHeroGraphic()
                    StyledText(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                        text = stringResource(infoTextResource),
                        color = StyledTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        style = StyledTheme.typography.bodyMedium
                    )
                    if (purchaseError) {
                        StyledText(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                            text = stringResource(Res.string.dlg_pro_version_purchase_error),
                            color = StyledTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                            style = StyledTheme.typography.bodySmall
                        )
                    }
                    if (purchaseUnavailable) {
                        StyledText(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                            text = stringResource(Res.string.dlg_pro_version_promo_purchase_unavailable),
                            color = StyledTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                            style = StyledTheme.typography.bodySmall
                        )
                    }

                    if (catalog.any { it.promotion != null }) {
                        PromoCodeEntry(
                            expanded = promoCodeEntryExpanded,
                            input = promoCodeInput,
                            appliedCode = appliedPromoCode,
                            appliedDescription = appliedPromotionLabel,
                            hasCodeError = promoCodeError,
                            onInputChange = {
                                promoCodeInput = it
                                promoCodeError = false
                            },
                            onApply = {
                                val code = promoCodeInput.trim()
                                if (code.isEmpty()) {
                                    appliedPromoCode = null
                                    promoCodeError = false
                                    promoCodeEntryExpanded = false
                                } else {
                                    val result = selectProducts(
                                        products = catalog,
                                        promoCode = code,
                                        excludedProductIds = excludedProductIds
                                    )
                                    if (result.codeRecognized) {
                                        appliedPromoCode = code
                                        promoCodeError = false
                                        promoCodeEntryExpanded = false
                                    } else {
                                        promoCodeError = true
                                        promoCodeEntryExpanded = true
                                    }
                                }
                                purchaseUnavailable = false
                            },
                            onCancel = {
                                promoCodeInput = appliedPromoCode.orEmpty()
                                promoCodeError = false
                                promoCodeEntryExpanded = false
                            },
                            onRemove = {
                                appliedPromoCode = null
                                promoCodeInput = ""
                                promoCodeError = false
                                promoCodeEntryExpanded = false
                                purchaseUnavailable = false
                            }
                        )
                    }
                    if (promoCodeError) {
                        StyledText(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                            text = stringResource(Res.string.dlg_pro_version_invalid_promo_code),
                            color = StyledTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                            style = StyledTheme.typography.bodySmall
                        )
                    }
                    if (matchingPromotionsMissingFromStore) {
                        StyledText(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                            text = stringResource(Res.string.dlg_pro_version_promo_product_unavailable),
                            color = StyledTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                            style = StyledTheme.typography.bodySmall
                        )
                    }

                    val purchase: (FullProduct, SubscriptionOffer?) -> Unit = { product, offer ->
                        if (onPurchaseProduct(product, offer)) {
                            purchaseUnavailable = false
                        } else {
                            purchaseUnavailable = true
                        }
                    }
                    if (displayedProducts.isEmpty()) {
                        StyledText(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            text = stringResource(Res.string.dlg_pro_version_no_products),
                            color = StyledTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            style = StyledTheme.typography.bodyMedium
                        )
                    } else {
                        Products(
                            products = displayedProducts,
                            purchases = iapData.purchases,
                            isPurchaseAllowed = isPurchaseAllowed,
                            onPurchaseProduct = purchase
                        )
                    }
                    RestorePurchase(onRestorePurchases)
                }
            }
        }
    }
}

private data class PaywallProduct(
    val product: FullProduct,
    val originalPrice: String?,
)

@Composable
private fun PromoCodeEntry(
    expanded: Boolean,
    input: String,
    appliedCode: String?,
    appliedDescription: String?,
    hasCodeError: Boolean,
    onInputChange: (String) -> Unit,
    onApply: () -> Unit,
    onCancel: () -> Unit,
    onRemove: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (appliedCode != null && !hasCodeError) {
            StyledCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                customization = StyledCardDefaults.customize(
                    colors = CustomColors.SurfaceVariant,
                    border = StyledTheme.colorScheme.outlineVariant
                ),
                variant = StyledCard.Variant.Filled
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StyledIcon(
                        icon = Icons.Outlined.ConfirmationNumber.toIconComposable(),
                        modifier = Modifier.size(24.dp),
                        contentDescription = null,
                        tint = StyledTheme.colorScheme.primary
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        StyledText(
                            text = appliedCode,
                            style = StyledTheme.typography.titleSmall
                        )
                        StyledText(
                            text = appliedDescription?.let {
                                stringResource(
                                    Res.string.dlg_pro_version_promo_label_applied_to_products,
                                    it
                                )
                            } ?: stringResource(
                                Res.string.dlg_pro_version_promo_applied_to_products
                            ),
                            color = StyledTheme.colorScheme.primary,
                            style = StyledTheme.typography.bodySmall
                        )
                    }
                    StyledIconButton(
                        onClick = onRemove,
                        icon = Icons.Default.Close.toIconComposable(),
                        contentDescription = stringResource(
                            Res.string.dlg_pro_version_remove_promo_code
                        ),
                        iconSize = 20.dp
                    )
                }
            }
        }

        if (expanded) {
            StyledInput(
                value = input,
                onValueChange = onInputChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = hasCodeError,
                placeholder = {
                    StyledText(stringResource(Res.string.dlg_pro_version_promo_code_placeholder))
                }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StyledTextButton(onClick = onCancel) {
                    StyledText(stringResource(Res.string.dlg_pro_version_cancel_promo_code))
                }
                StyledTextButton(
                    enabled = input.isNotBlank() || appliedCode != null,
                    onClick = onApply
                ) {
                    StyledText(stringResource(Res.string.dlg_pro_version_apply_promo_code))
                }
            }
        }
    }
}

@Composable
private fun LoadingProducts() {
    Box(
        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        StyledCircularProgressIndicator()
    }
}

@Composable
private fun LoadingProductsError(
    error: String,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StyledIcon(
            icon = Icons.Default.Warning.toIconComposable(),
            modifier = Modifier.size(48.dp),
            contentDescription = null
        )
        StyledText(stringResource(Res.string.dlg_getting_pro_error_info))
    }
    if (error.isNotEmpty()) {
        StyledText(
            text = error,
            color = StyledTheme.colorScheme.error
        )
    }
}

@Composable
private fun Products(
    products: List<PaywallProduct>,
    purchases: List<Purchase>,
    isPurchaseAllowed: (FullProduct) -> Boolean,
    onPurchaseProduct: (FullProduct, SubscriptionOffer?) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        products.forEach { item ->
            ProductCard(
                item = item,
                owned = purchases.any { it.productId == item.product.id },
                isPurchaseAllowed = isPurchaseAllowed,
                onPurchaseProduct = onPurchaseProduct
            )
        }
    }
}

@Composable
private fun ProductCard(
    item: PaywallProduct,
    owned: Boolean,
    isPurchaseAllowed: (FullProduct) -> Boolean,
    onPurchaseProduct: (FullProduct, SubscriptionOffer?) -> Unit,
) {
    val product = item.product
    val purchaseAllowed = isPurchaseAllowed(product)
    val isLifetimeOption =
        product.type == ProductConfig.Type.InApp && !product.product.isConsumable
    val trialOffer = product.subscriptionOffers.firstOrNull { offer ->
        offer.paymentMode == PaymentMode.FreeTrial && product.canPurchaseOffer(offer)
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StyledCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            customization = StyledCardDefaults.customize(
                colors = CustomColors.SurfaceVariant,
                border = StyledTheme.colorScheme.outlineVariant
            ),
            variant = StyledCard.Variant.Filled
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StyledIcon(
                        icon = product.icon.toIconComposable(),
                        modifier = Modifier.size(32.dp),
                        contentDescription = null
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        StyledText(
                            text = product.displayName,
                            style = StyledTheme.typography.titleMedium
                        )
                        if (!owned && product.promotion != null) {
                            PromotionLabel(product)
                        }
                    }
                    if (!owned) {
                        Price(
                            currentPrice = product.displayPrice,
                            originalPrice = item.originalPrice,
                            prominent = true,
                            subscriptionPeriod = product.subscriptionPeriod
                        )
                    }
                }
                if (owned) {
                    StyledText(
                        text = stringResource(Res.string.dlg_pro_version_item_owned),
                        color = StyledTheme.colorScheme.onSurfaceVariant,
                        style = StyledTheme.typography.bodySmall
                    )
                } else {
                    when {
                        isLifetimeOption -> {
                            StyledText(
                                text = stringResource(Res.string.dlg_pro_version_lifetime_description),
                                style = StyledTheme.typography.bodyMedium
                            )
                        }

                        product.type == ProductConfig.Type.Subscription -> {
                            if (trialOffer != null) {
                                val trialDuration = trialPeriod(trialOffer)
                                val storeSubscriptionPeriod = product.subscriptionPeriod
                                val subscriptionPeriod = if (storeSubscriptionPeriod != null) {
                                    subscriptionPeriodLabel(storeSubscriptionPeriod)
                                } else {
                                    null
                                }
                                val thenPrice = if (subscriptionPeriod != null) {
                                    stringResource(
                                        Res.string.dlg_pro_version_subscription_then_price_with_period,
                                        product.displayPrice,
                                        subscriptionPeriod
                                    )
                                } else {
                                    stringResource(
                                        Res.string.dlg_pro_version_subscription_then_price,
                                        product.displayPrice
                                    )
                                }
                                StyledSurface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = StyledTheme.shapes.small,
                                    color = StyledTheme.colorScheme.surfaceLow
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            StyledText(
                                                modifier = Modifier.weight(1f),
                                                text = if (trialDuration != null) {
                                                    stringResource(
                                                        Res.string.dlg_pro_version_free_trial_duration_free,
                                                        trialDuration
                                                    )
                                                } else {
                                                    stringResource(Res.string.dlg_pro_version_free_trial)
                                                },
                                                style = StyledTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            )
                                            StyledText(
                                                text = trialOffer.displayPrice,
                                                style = StyledTheme.typography.titleMedium
                                            )
                                        }
                                        StyledText(
                                            text = thenPrice,
                                            style = StyledTheme.typography.bodyMedium
                                        )
                                        StyledText(
                                            text = stringResource(Res.string.dlg_pro_version_subscription_renewal_note),
                                            color = StyledTheme.colorScheme.onSurfaceVariant,
                                            style = StyledTheme.typography.bodySmall
                                        )
                                    }
                                }
                            } else {
                                StyledText(
                                    text = stringResource(Res.string.dlg_pro_version_subscription_renewal_note),
                                    color = StyledTheme.colorScheme.onSurfaceVariant,
                                    style = StyledTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                    StyledButton(
                        modifier = Modifier.fillMaxWidth(),
                        enabled = purchaseAllowed,
                        onClick = { onPurchaseProduct(product, trialOffer) }
                    ) {
                        StyledText(
                            text = stringResource(
                                when {
                                    isLifetimeOption ->
                                        Res.string.dlg_pro_version_get_pro

                                    trialOffer != null ->
                                        Res.string.dlg_pro_version_start_free_trial

                                    product.type == ProductConfig.Type.Subscription ->
                                        Res.string.dlg_pro_version_subscribe

                                    else -> Res.string.dlg_pro_version_purchase_action
                                }
                            )
                        )
                    }
                }
            }
        }
        if (!owned && trialOffer == null) {
            product.subscriptionOffers
                .filter { it.paymentMode != PaymentMode.FreeTrial }
                .forEach { offer ->
                    OfferPurchaseButton(item, offer, purchaseAllowed, onPurchaseProduct)
                }
        }
        if (!purchaseAllowed && !owned) {
            PurchaseUnavailable()
        }
    }
}

@Composable
private fun PromotionLabel(
    product: FullProduct,
) {
    val label = product.promotion?.label
    StyledText(
        text = label ?: stringResource(Res.string.dlg_pro_version_promotion_badge),
        color = StyledTheme.colorScheme.primary,
        style = StyledTheme.typography.bodySmall
    )
}

@Composable
private fun OfferPurchaseButton(
    item: PaywallProduct,
    offer: SubscriptionOffer,
    isPromotionPurchaseAllowed: Boolean,
    onPurchaseProduct: (FullProduct, SubscriptionOffer?) -> Unit,
) {
    val offerCanBePurchased = item.product.canPurchaseOffer(offer)
    StyledOutlinedButton(
        modifier = Modifier.fillMaxWidth(),
        enabled = isPromotionPurchaseAllowed && offerCanBePurchased,
        onClick = { onPurchaseProduct(item.product, offer) }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                StyledText(
                    text = offerTitle(offer),
                    style = StyledTheme.typography.bodySmall
                )
                if (!offerCanBePurchased) {
                    StyledText(
                        text = stringResource(Res.string.dlg_pro_version_promo_purchase_unavailable),
                        color = StyledTheme.colorScheme.error,
                        style = StyledTheme.typography.bodySmall
                    )
                }
            }
            Price(
                currentPrice = offer.displayPrice,
                originalPrice = item.product.displayPrice.takeIf {
                    it != offer.displayPrice
                }
            )
        }
    }
}

@Composable
private fun offerTitle(
    offer: SubscriptionOffer,
): String {
    if (offer.paymentMode == PaymentMode.FreeTrial) {
        val period = trialPeriod(offer)
        return if (period != null) {
            stringResource(Res.string.dlg_pro_version_free_trial_period, period)
        } else {
            stringResource(Res.string.dlg_pro_version_free_trial)
        }
    }
    return stringResource(Res.string.dlg_pro_version_subscription_offer)
}

@Composable
private fun trialPeriod(
    offer: SubscriptionOffer,
): String? {
    val period = offer.period ?: return null
    if (period.value <= 0) return null
    val count = period.value * (offer.periodCount?.takeIf { it > 0 } ?: 1)
    val resource = when (period.unit) {
        SubscriptionPeriodUnit.Day -> if (count == 1) Res.string.dlg_pro_version_period_day else Res.string.dlg_pro_version_period_days
        SubscriptionPeriodUnit.Week -> if (count == 1) Res.string.dlg_pro_version_period_week else Res.string.dlg_pro_version_period_weeks
        SubscriptionPeriodUnit.Month -> if (count == 1) Res.string.dlg_pro_version_period_month else Res.string.dlg_pro_version_period_months
        SubscriptionPeriodUnit.Year -> if (count == 1) Res.string.dlg_pro_version_period_year else Res.string.dlg_pro_version_period_years
        SubscriptionPeriodUnit.Unknown -> return null
    }
    return stringResource(resource, count)
}

@Composable
private fun Price(
    currentPrice: String,
    originalPrice: String?,
    prominent: Boolean = false,
    subscriptionPeriod: SubscriptionPeriod? = null,
) {
    val currentPeriodName = if (subscriptionPeriod != null) {
        subscriptionPeriodLabel(subscriptionPeriod)
    } else {
        null
    }
    val currentPeriod = if (currentPeriodName != null) {
        stringResource(Res.string.dlg_pro_version_subscription_period_suffix, currentPeriodName)
    } else {
        null
    }
    Column(
        horizontalAlignment = Alignment.End
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (originalPrice != null && originalPrice != currentPrice) {
                StyledText(
                    text = originalPrice,
                    color = StyledTheme.colorScheme.onSurfaceVariant,
                    style = StyledTheme.typography.bodySmall.copy(
                        textDecoration = TextDecoration.LineThrough
                    )
                )
            }
            StyledText(
                text = currentPrice,
                color = if (originalPrice != null && originalPrice != currentPrice) {
                    if (prominent) {
                        StyledTheme.colorScheme.onSurface
                    } else {
                        StyledTheme.colorScheme.primary
                    }
                } else {
                    StyledTheme.colorScheme.onSurface
                },
                style = if (prominent) {
                    StyledTheme.typography.titleLarge
                } else {
                    StyledTheme.typography.bodyMedium
                }
            )
        }
        if (currentPeriod != null) {
            StyledText(
                text = currentPeriod,
                color = StyledTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                style = StyledTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun subscriptionPeriodLabel(period: SubscriptionPeriod): String? {
    val value = period.value.takeIf { it > 0 } ?: return null
    val singularResource = when (period.unit) {
        SubscriptionPeriodUnit.Day -> Res.string.dlg_pro_version_period_unit_day
        SubscriptionPeriodUnit.Week -> Res.string.dlg_pro_version_period_unit_week
        SubscriptionPeriodUnit.Month -> Res.string.dlg_pro_version_period_unit_month
        SubscriptionPeriodUnit.Year -> Res.string.dlg_pro_version_period_unit_year
        SubscriptionPeriodUnit.Unknown -> return null
    }
    val pluralResource = when (period.unit) {
        SubscriptionPeriodUnit.Day -> Res.string.dlg_pro_version_period_days
        SubscriptionPeriodUnit.Week -> Res.string.dlg_pro_version_period_weeks
        SubscriptionPeriodUnit.Month -> Res.string.dlg_pro_version_period_months
        SubscriptionPeriodUnit.Year -> Res.string.dlg_pro_version_period_years
        SubscriptionPeriodUnit.Unknown -> return null
    }
    return if (value == 1) {
        stringResource(singularResource)
    } else {
        stringResource(pluralResource, value)
    }
}

@Composable
private fun PurchaseUnavailable() {
    StyledText(
        text = stringResource(Res.string.dlg_pro_version_promo_purchase_unavailable),
        color = StyledTheme.colorScheme.error,
        style = StyledTheme.typography.bodySmall
    )
}

@Composable
private fun RestorePurchase(
    onRestorePurchases: () -> Unit,
) {
    StyledTextButton(
        modifier = Modifier.fillMaxWidth(),
        onClick = onRestorePurchases
    ) {
        StyledText(stringResource(Res.string.dlg_pro_version_restore_purchases))
    }
}

@Composable
private fun Retry(
    onRetry: () -> Unit,
) {
    StyledOutlinedButton(
        modifier = Modifier.fillMaxWidth(),
        onClick = onRetry
    ) {
        StyledText(stringResource(Res.string.dlg_pro_version_retry_loading_data))
    }
}
