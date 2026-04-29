package app.chickenguitar.android.activity

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class BillingManager(private val context: Context, private val callback: BillingCallback) :
    PurchasesUpdatedListener {

    private lateinit var billingClient: BillingClient
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    interface BillingCallback {
        fun onPurchaseSuccess(productId: String)
        fun onPurchaseError(error: String)
        fun onBillingSetupFinished()
    }

    fun initialize() {
        billingClient = BillingClient.newBuilder(context)
            .setListener(this)
            .enablePendingPurchases()
            .build()

        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    callback.onBillingSetupFinished()
                    checkExistingPurchases()
                }
            }

            override fun onBillingServiceDisconnected() {
                // Try to restart the connection
                initialize()
            }
        })
    }

    fun launchBillingFlow(activity: Activity, productId: String) {
        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(productId)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        )

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && productDetailsList.isNotEmpty()) {
                val productDetails = productDetailsList[0]
                val offerToken = productDetails.subscriptionOfferDetails?.get(0)?.offerToken ?: return@queryProductDetailsAsync

                val productDetailsParamsList = listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(productDetails)
                        .setOfferToken(offerToken)
                        .build()
                )

                val billingFlowParams = BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(productDetailsParamsList)
                    .build()

                billingClient.launchBillingFlow(activity, billingFlowParams)
            }
        }
    }

    private fun checkExistingPurchases() {
        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        ) { billingResult, purchases ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                for (purchase in purchases) {
                    if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                        acknowledgePurchase(purchase)
                        updateUserPremiumStatus(true)
                    }
                }
            }
        }
    }

    private fun acknowledgePurchase(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED && !purchase.isAcknowledged) {
            val acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()

            billingClient.acknowledgePurchase(acknowledgePurchaseParams) { billingResult ->
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    updateUserPremiumStatus(true)
                }
            }
        }
    }

    private fun updateUserPremiumStatus(isPremium: Boolean) {
        val user = auth.currentUser ?: return
        CoroutineScope(Dispatchers.IO).launch {
            try {
                db.collection("users").document(user.uid)
                    .update("isPremium", isPremium)
                    .await()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (purchase in purchases) {
                acknowledgePurchase(purchase)
                callback.onPurchaseSuccess(purchase.products[0])
            }
        } else if (billingResult.responseCode == BillingClient.BillingResponseCode.USER_CANCELED) {
            callback.onPurchaseError("Purchase cancelled by user")
        } else {
            callback.onPurchaseError("Purchase failed: ${billingResult.debugMessage}")
        }
    }

    fun checkPremiumStatus(callback: (Boolean) -> Unit) {
        val user = auth.currentUser
        if (user == null) {
            callback(false)
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val document = db.collection("users").document(user.uid).get().await()
                val isPremium = document.getBoolean("isPremium") ?: false
                callback(isPremium)
            } catch (e: Exception) {
                callback(false)
            }
        }
    }
}