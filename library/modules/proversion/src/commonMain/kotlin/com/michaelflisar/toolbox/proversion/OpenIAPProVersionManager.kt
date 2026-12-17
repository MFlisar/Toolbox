package com.michaelflisar.toolbox.proversion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import com.michaelflisar.composestyled.ui.state.VisibilityDialogState
import com.michaelflisar.kotpreferences.core.interfaces.StorageSetting
import com.michaelflisar.lumberjack.core.L
import com.michaelflisar.toolbox.core.resources.Res
import com.michaelflisar.toolbox.core.resources.dlg_pro_version_info
import com.michaelflisar.toolbox.features.proversion.BaseAppProVersionManager
import com.michaelflisar.toolbox.features.proversion.ProState
import com.michaelflisar.toolbox.proversion.classes.FullProduct
import com.michaelflisar.toolbox.proversion.classes.OpenIAPManager
import com.michaelflisar.toolbox.proversion.dialogs.ProVersionPaywallDialog
import io.github.hyochan.kmpiap.Purchase
import io.github.hyochan.kmpiap.kmpIapInstance
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.Clock
import org.jetbrains.compose.resources.StringResource

/**
 * @param isPromotionPurchaseAllowed App-specific eligibility for promotion products. Returning
 * false hides the promotion and makes its code unrecognized; already-owned products remain visible.
 */
class OpenIAPProVersionManager(
    private val appScope: CoroutineScope,
    private val products: List<Product>,
    private val forceIsProInDebug: StorageSetting<Boolean>,
    private val isDebug: Boolean,
    private val infoTextResource: StringResource = Res.string.dlg_pro_version_info,
    initialState: ProState = ProState.Unknown,
    private val log: Boolean = false,
    private val isPromotionPurchaseAllowed: (Product) -> Boolean = { true },
) : BaseAppProVersionManager {

    private val _proState = MutableStateFlow(initialState)
    override val proState: StateFlow<ProState> = _proState

    private val iapManager = OpenIAPManager(appScope, products, log, kmpIapInstance) {
        _proState.update { ProState.Yes }
    }

    init {
        require(products.map { it.id }.distinct().size == products.size) {
            "Product IDs must be unique"
        }
        val productsById = products.associateBy { it.id }
        products.forEach { product ->
            val replacedProductId = product.promotion?.replacesProductId ?: return@forEach
            val replacedProduct = requireNotNull(productsById[replacedProductId]) {
                "Promotion product ${product.id} replaces unknown product $replacedProductId"
            }
            require(replacedProduct.promotion == null) {
                "Promotion product ${product.id} cannot replace another promotion product"
            }
            require(replacedProduct.type == product.type) {
                "Promotion product ${product.id} must have the same type as $replacedProductId"
            }
        }
        if (isDebug) {
            appScope.launch {
                forceIsProInDebug.flow.collect {
                    checkProVersion()
                }
            }
        }
    }

    override fun configure() {
        iapManager.configure {
            checkProVersion()
        }
    }

    override suspend fun checkProVersion(): ProState {
        val newIsPro = withContext(Dispatchers.IO) {
            L.logIf { log }?.v { "checking pro state..." }
            if (isDebug && forceIsProInDebug.read()) {
                ProState.Yes
            } else {
                val result = try {
                    iapManager.checkIfIsPurchased(products)
                } catch (e: Exception) {
                    L.logIf { log }?.e(e) { "Error checking pro version: ${e.message}" }
                    ProState.Unknown
                }
                L.logIf { log }?.v { "Pro Version: $result" }
                result
            }
        }
        L.logIf { log }?.v { "checking pro state: $newIsPro" }
        _proState.update { newIsPro }
        return newIsPro
    }

    @Composable
    override fun PaywallScreen(
        dialogState: VisibilityDialogState,
    ) {
        val data = iapManager.data.collectAsState().value
        ProVersionPaywallDialog(
            dialogState = dialogState,
            data = data,
            purchaseError = iapManager.purchaseError.collectAsState().value,
            infoTextResource = infoTextResource,
            catalog = products,
            isPurchaseAllowed = ::isPurchaseAllowed,
            onPurchaseProduct = { product, offer ->
                if (isPurchaseAllowed(product)) {
                    appScope.launch {
                        iapManager.purchaseProduct(product, offer)
                    }
                    true
                } else {
                    false
                }
            },
            onRestorePurchases = {
                appScope.launch {
                    iapManager.restorePurchases()
                }
            },
            onRetry = {
                appScope.launch {
                    iapManager.refreshData()
                    checkProVersion()
                }
            }
        )
    }

    private fun isPurchaseAllowed(product: FullProduct): Boolean =
        isPromotionEligibleForPurchase(
            product = product.product,
            now = Clock.System.now(),
            validator = isPromotionPurchaseAllowed,
        )
}
