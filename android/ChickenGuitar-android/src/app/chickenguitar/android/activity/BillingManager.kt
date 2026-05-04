package app.chickenguitar.android.activity

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.*
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Date
import app.chickenguitar.android.R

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
                    // Xác nhận thành công, cập nhật premium expiry
                    updatePremiumExpiry()
                }
            }
        }
    }

    private fun updatePremiumExpiry() {
        val user = auth.currentUser ?: return
        // Gia hạn premium thêm 3 tháng (cộng dồn vào expiry hiện tại)
        val now = Timestamp.now()
        val threeMonthsLater = Timestamp(Date(System.currentTimeMillis() + 90L * 24 * 3600 * 1000))

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val userDoc = db.collection("users").document(user.uid).get().await()
                val currentExpiry = userDoc.getTimestamp("premiumExpiry")
                val newExpiry = if (currentExpiry != null && currentExpiry > now) {
                    // Nếu chưa hết hạn, cộng thêm 3 tháng
                    Timestamp(Date(currentExpiry.toDate().time + 90L * 24 * 3600 * 1000))
                } else {
                    threeMonthsLater
                }
                db.collection("users").document(user.uid)
                    .update("premiumExpiry", newExpiry)
                    .await()
            } catch (e: Exception) {
                // Xử lý lỗi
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
            callback.onPurchaseError(context.getString(R.string.premium_purchase_cancel))
        } else {
            callback.onPurchaseError(context.getString(R.string.premium_purchase_error, billingResult.debugMessage))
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
                val expiry = document.getTimestamp("premiumExpiry")
                val now = Timestamp.now()
                val isPremium = expiry != null && expiry > now
                callback(isPremium)
            } catch (e: Exception) {
                callback(false)
            }
        }
    }
}