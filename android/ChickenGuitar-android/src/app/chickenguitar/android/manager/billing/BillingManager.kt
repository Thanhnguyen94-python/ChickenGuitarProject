package app.chickenguitar.android.manager.billing

import android.app.Activity
import android.content.Context
import android.util.Log
import app.chickenguitar.android.R
import app.chickenguitar.android.manager.ads.PremiumStatusRepository
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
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
import kotlinx.coroutines.withContext
import java.util.Date

class BillingManager(private val context: Context, private val callback: BillingCallback) :
    PurchasesUpdatedListener {

    private val TAG = "BillingManager"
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
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .build()
            )
            .build()

        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    Log.d(TAG, "Billing setup successful")
                    callback.onBillingSetupFinished()
                    checkExistingPurchases()
                } else {
                    callback.onPurchaseError("Billing setup failed: ${billingResult.debugMessage}")
                }
            }

            override fun onBillingServiceDisconnected() {
                Log.w(TAG, "Billing service disconnected, retrying...")
                // Có thể thêm logic retry giới hạn số lần ở đây nếu cần
            }
        })
    }

    fun launchBillingFlow(activity: Activity, productId: String) {
        // Chỉ cần query INAPP vì gói tính phí một lần là loại này
        queryProduct(productId, BillingClient.ProductType.INAPP) { productDetails ->
            if (productDetails != null) {
                startFlow(activity, productDetails)
            } else {
                callback.onPurchaseError("Không tìm thấy sản phẩm '$productId' trên Google Play. Hãy kiểm tra lại Console.")
            }
        }
    }

    private fun queryProduct(productId: String, type: String, resultBlock: (ProductDetails?) -> Unit) {
        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(productId)
                .setProductType(type)
                .build()
        )
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, queryProductDetailsResult ->
            val productDetailsList = queryProductDetailsResult.productDetailsList
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && productDetailsList.isNotEmpty()) {
                resultBlock(productDetailsList.first())
            } else {
                Log.w(TAG, "Product $productId not found: ${billingResult.debugMessage}")
                resultBlock(null)
            }
        }
    }

    private fun startFlow(activity: Activity, productDetails: ProductDetails) {
        val productDetailsParamsList = listOf(
            BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(productDetails)
                .build()
        )
        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(productDetailsParamsList)
            .build()
        billingClient.launchBillingFlow(activity, billingFlowParams)
    }

    private fun checkExistingPurchases() {
        // Quét những gói INAPP người dùng đã thanh toán nhưng có thể do rớt mạng chưa consume
        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()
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

    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            if (!purchase.isAcknowledged) {
                val ackParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
                billingClient.acknowledgePurchase(ackParams) { billingResult ->
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        processGrantProduct(purchase)
                    } else {
                        callback.onPurchaseError("Acknowledge failed: ${billingResult.debugMessage}")
                    }
                }
            } else {
                processGrantProduct(purchase)
            }
        }
    }

    private fun processGrantProduct(purchase: Purchase) {
        val user = auth.currentUser ?: return

        CoroutineScope(Dispatchers.IO).launch {
            try {
                // 1. Lấy dữ liệu an toàn để cộng dồn
                val userDoc = db.collection("users").document(user.uid).get().await()
                val currentExpiry = userDoc.getTimestamp("premiumExpiry")
                val now = Timestamp.now()

                val baseTime = if (currentExpiry != null && currentExpiry > now) {
                    currentExpiry.toDate().time
                } else {
                    System.currentTimeMillis()
                }
                withContext(Dispatchers.Main) {
                    PremiumStatusRepository.getInstance(context).forceRefresh()
                }

                // Cộng dồn 90 ngày
                val newExpiry = Timestamp(Date(baseTime + 90L * 24 * 3600 * 1000))

                // 2. Ghi lên Firestore
                db.collection("users").document(user.uid)
                    .update("premiumExpiry", newExpiry)
                    .await()

                Log.d(TAG, "Cập nhật ngày hết hạn Premium thành công: $newExpiry")

                // 3. FIRESTORE GHI XONG MỚI GỌI CONSUME ĐỂ MUA ĐƯỢC LẦN NỮA
                val consumeParams = ConsumeParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()

                billingClient.consumeAsync(consumeParams) { consumeResult, _ ->
                    if (consumeResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        Log.d(TAG, "Tiêu thụ Token thành công.")
                    } else {
                        Log.w(TAG, "Tiêu thụ Token thất bại: ${consumeResult.debugMessage}")
                    }
                }

                // 4. Báo về giao diện
                withContext(Dispatchers.Main) {
                    callback.onPurchaseSuccess(purchase.products[0])
                }

            } catch (e: Exception) {
                Log.e(TAG, "Lỗi cập nhật Premium trên Firestore", e)
                // KHÔNG consume ở đây. Nếu gặp lỗi, lần mở app sau checkExistingPurchases() sẽ xử lý lại
                withContext(Dispatchers.Main) {
                    callback.onPurchaseError("Kết nối máy chủ bị gián đoạn. Giao dịch đang được xử lý ngầm.")
                }
            }
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (purchase in purchases) {
                handlePurchase(purchase)
            }
        } else if (billingResult.responseCode == BillingClient.BillingResponseCode.USER_CANCELED) {
            Log.i(TAG, "Người dùng đã hủy thanh toán.")
        } else {
            callback.onPurchaseError(context.getString(R.string.premium_purchase_error, billingResult.debugMessage))
        }
    }
}