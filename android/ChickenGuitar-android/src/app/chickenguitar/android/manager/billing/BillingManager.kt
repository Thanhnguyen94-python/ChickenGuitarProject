package app.chickenguitar.android.manager.billing

import android.app.Activity
import android.content.Context
import app.chickenguitar.android.R
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Date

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
                initialize()
            }
        })
    }

    fun launchBillingFlow(activity: Activity, productId: String) {
        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(productId)
                .setProductType(BillingClient.ProductType.INAPP) // 🔁 SỬA: từ SUBS thành INAPP
                .build()
        )
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && productDetailsList.isNotEmpty()) {
                val productDetails = productDetailsList[0]
                // Với INAPP không cần offerToken
                val productDetailsParamsList = listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(productDetails)
                        .build()  // 🔁 Bỏ .setOfferToken
                )
                val billingFlowParams = BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(productDetailsParamsList)
                    .build()
                billingClient.launchBillingFlow(activity, billingFlowParams)
            } else {
                callback.onPurchaseError("Không tìm thấy sản phẩm: ${billingResult.debugMessage}")
            }
        }
    }

    private fun checkExistingPurchases() {
        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP) // 🔁 SỬA: từ SUBS thành INAPP
                .build()
        ) { billingResult, purchases ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                for (purchase in purchases) {
                    if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                        handlePurchase(purchase)
                    }
                }
            }
        }
    }

    // 🔁 THAY THẾ acknowledgePurchase bằng handlePurchase (có consume)
    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            // Acknowledge nếu chưa được xác nhận
            if (!purchase.isAcknowledged) {
                val ackParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
                billingClient.acknowledgePurchase(ackParams) { billingResult ->
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        consumePurchase(purchase)
                    } else {
                        callback.onPurchaseError("Acknowledge failed: ${billingResult.debugMessage}")
                    }
                }
            } else {
                consumePurchase(purchase)
            }
        }
    }

    private fun consumePurchase(purchase: Purchase) {
        val consumeParams = ConsumeParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        billingClient.consumeAsync(consumeParams) { billingResult, _ ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                updatePremiumExpiry()
                callback.onPurchaseSuccess(purchase.products[0])
            } else {
                callback.onPurchaseError("Consume failed: ${billingResult.debugMessage}")
            }
        }
    }

    private fun updatePremiumExpiry() {
        val user = auth.currentUser ?: return
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val userDoc = db.collection("users").document(user.uid).get().await()
                val currentExpiry = userDoc.getTimestamp("premiumExpiry")
                val now = Timestamp.Companion.now()
                val newExpiry = if (currentExpiry != null && currentExpiry > now) {
                    Timestamp(Date(currentExpiry.toDate().time + 90L * 24 * 3600 * 1000))
                } else {
                    Timestamp(Date(System.currentTimeMillis() + 90L * 24 * 3600 * 1000))
                }
                db.collection("users").document(user.uid)
                    .update("premiumExpiry", newExpiry)
                    .await()
            } catch (e: Exception) { }
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (purchase in purchases) {
                handlePurchase(purchase)
            }
        } else if (billingResult.responseCode == BillingClient.BillingResponseCode.USER_CANCELED) {
            callback.onPurchaseError(context.getString(R.string.premium_purchase_cancel))
        } else {
            callback.onPurchaseError(context.getString(R.string.premium_purchase_error, billingResult.debugMessage))
        }
    }

}