package app.chickenguitar.android.manager.billing

import android.app.Activity
import android.content.Context
import android.util.Log
import app.chickenguitar.android.R
import app.chickenguitar.android.manager.ads.PremiumStatusRepository
import app.chickenguitar.android.util.constants.Constants
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.Offerings
import com.revenuecat.purchases.Package
import com.revenuecat.purchases.PurchaseParams
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration
import com.revenuecat.purchases.PurchasesError
import com.revenuecat.purchases.interfaces.LogInCallback
import com.revenuecat.purchases.interfaces.PurchaseCallback
import com.revenuecat.purchases.interfaces.ReceiveCustomerInfoCallback
import com.revenuecat.purchases.interfaces.ReceiveOfferingsCallback
import com.revenuecat.purchases.models.StoreTransaction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Date

/**
 * Central manager for RevenueCat subscription lifecycle.
 *
 * KEY NOTE about package lookup:
 *   RevenueCat Package Identifiers (e.g. "$rc_three_month") are NOT the same as
 *   Google Play Product IDs (e.g. "goithuebao_3_thang").
 *   We always match by product.id (Google Play Product ID) via availablePackages iteration.
 */
class RevenueCatManager private constructor(private val context: Context) {

    private val TAG = "RevenueCatManager"

    interface SubscriptionCallback {
        fun onPurchaseSuccess(productId: String)
        fun onPurchaseError(error: String)
        fun onPaywallDismissed()
    }

    companion object {
        @Volatile
        private var instance: RevenueCatManager? = null

        @JvmStatic
        fun getInstance(context: Context): RevenueCatManager {
            return instance ?: synchronized(this) {
                instance ?: RevenueCatManager(context.applicationContext).also { instance = it }
            }
        }

        /**
         * Initialize RevenueCat SDK – call this once in Application.onCreate().
         */
        @JvmStatic
        fun initialize(context: Context) {
            try {
                val apiKey = context.getString(R.string.revenuecat_api_key)
                val config = PurchasesConfiguration.Builder(context, apiKey).build()
                Purchases.configure(config)
                Log.d("RevenueCatManager", "RevenueCat SDK initialized successfully")
            } catch (e: Exception) {
                Log.e("RevenueCatManager", "Failed to initialize RevenueCat", e)
            }
        }

        /**
         * Link the logged-in Firebase user UID with RevenueCat.
         * MUST be called immediately after a successful login so that purchases
         * and entitlements are correctly attributed to this user.
         *
         * From LoginActivity after NavigateToMain event fires.
         */
        @JvmStatic
        fun logIn(userId: String) {
            Purchases.sharedInstance.logIn(userId, object : LogInCallback {
                override fun onReceived(customerInfo: CustomerInfo, created: Boolean) {
                    Log.d("RevenueCatManager", "RevenueCat linked to user: $userId (newUser=$created)")
                }
                override fun onError(error: PurchasesError) {
                    Log.e("RevenueCatManager", "RevenueCat logIn failed for $userId: ${error.message}")
                }
            })
        }
    }

    /**
     * Find a RevenueCat Package by matching Google Play product ID.
     *
     * IMPORTANT: offering.getPackage(id) matches by RevenueCat PACKAGE IDENTIFIER
     * (e.g. "$rc_three_month"), NOT the Google Play Product ID. We must iterate
     * availablePackages and compare product.id instead.
     */
    private fun findPackageByProductId(offering: com.revenuecat.purchases.Offering, productId: String): Package? {
        val pkg = offering.availablePackages.firstOrNull { it.product.id == productId }
        if (pkg == null) {
            val available = offering.availablePackages.map { "${it.identifier}→${it.product.id}" }
            Log.w(TAG, "Product '$productId' not found. Available: $available")
        } else {
            Log.d(TAG, "Matched product '$productId' → package '${pkg.identifier}'")
        }
        return pkg
    }

    /**
     * Launch the Google Play native purchase sheet for the given [productId].
     */
    fun launchSubscriptionFlow(
        activity: Activity,
        productId: String,
        callback: SubscriptionCallback
    ) {
        Log.d(TAG, "Fetching offerings for product: $productId")

        Purchases.sharedInstance.getOfferings(object : ReceiveOfferingsCallback {
            override fun onReceived(offerings: Offerings) {
                val offering = offerings.current
                if (offering == null) {
                    Log.w(TAG, "No current offering in RevenueCat")
                    callback.onPurchaseError("No subscription plans available. Please try again later.")
                    return
                }

                // Use product ID matching, NOT getPackage(id) which matches package identifier
                val pkg: Package? = findPackageByProductId(offering, productId)
                if (pkg == null) {
                    callback.onPurchaseError("Product '$productId' not found. Check RevenueCat dashboard.")
                    return
                }

                Log.d(TAG, "Launching Google Play sheet for package: ${pkg.identifier}")
                Purchases.sharedInstance.purchase(
                    PurchaseParams.Builder(activity, pkg).build(),
                    object : PurchaseCallback {
                        override fun onCompleted(
                            storeTransaction: StoreTransaction,
                            customerInfo: CustomerInfo
                        ) {
                            Log.d(TAG, "Purchase successful for: $productId")
                            CoroutineScope(Dispatchers.IO).launch {
                                try {
                                    // ✅ FIX CRITICAL: Ghi premiumExpiry vào Firestore sau khi mua thành công
                                    // RevenueCat cung cấp expiry date chính xác qua CustomerInfo
                                    syncPremiumExpiryToFirestore(customerInfo, productId)
                                    Log.d(TAG, "Premium status refreshed after purchase")
                                } catch (e: Exception) {
                                    Log.w(TAG, "Error refreshing premium status", e)
                                    // Fallback: vẫn cố refresh từ Firestore
                                    PremiumStatusRepository.getInstance(context).forceRefresh()
                                }
                            }
                            callback.onPurchaseSuccess(productId)
                        }

                        override fun onError(error: PurchasesError, userCancelled: Boolean) {
                            if (userCancelled) {
                                Log.i(TAG, "User cancelled purchase")
                                callback.onPaywallDismissed()
                            } else {
                                Log.e(TAG, "Purchase error: ${error.message}")
                                callback.onPurchaseError(error.message)
                            }
                        }
                    }
                )
            }

            override fun onError(error: PurchasesError) {
                Log.e(TAG, "Failed to fetch offerings: ${error.message}")
                callback.onPurchaseError("Failed to load plans: ${error.message}")
            }
        })
    }

    /**
     * ✅ FIX: Đồng bộ ngày hết hạn premium từ RevenueCat sang Firestore.
     * Đây là mắt xích bị thiếu: RevenueCat xử lý billing nhưng app dùng Firestore làm
     * nguồn sự thật → cần ghi lại sau mỗi lần mua thành công.
     * 
     * IMPORTANT: Luôn ưu tiên entitlement.expirationDate từ RevenueCat!
     */
    private suspend fun syncPremiumExpiryToFirestore(customerInfo: CustomerInfo, productId: String) {
        val user = FirebaseAuth.getInstance().currentUser ?: run {
            Log.w(TAG, "syncPremiumExpiryToFirestore: no current user")
            return
        }

        // ✅ CRITICAL: Ưu tiên lấy ngày hết hạn chính xác từ RevenueCat entitlement
        val entitlement = customerInfo.entitlements.active[Constants.ENTITLEMENT_PREMIUM]
        val entitlementExpiryDate = entitlement?.expirationDate
        
        Log.d(TAG, "🔹 syncPremiumExpiryToFirestore called:")
        Log.d(TAG, "   - productId: $productId")
        Log.d(TAG, "   - entitlementActive: ${entitlement != null}")
        Log.d(TAG, "   - entitlementExpiryDate: $entitlementExpiryDate")
        
        val newExpiry: Timestamp
        val subscriptionType = Constants.SUBSCRIPTION_TYPE_PREMIUM
        var daysEstimate: Long = 0
        
        if (entitlementExpiryDate != null) {
            // ✅ Best case: RevenueCat provides exact expiry date
            newExpiry = Timestamp(entitlementExpiryDate)
            val now = Date()
            val daysLeft = (entitlementExpiryDate.time - now.time) / (24L * 3600L * 1000L)
            daysEstimate = daysLeft
            
            // Purchase callback da thanh cong => bat buoc PREMIUM.
            // Sandbox co the cho expiry rat ngan (va chi con 0 ngay), nhung khong duoc gan Trial.
            
            Log.d(TAG, "✅ Using RevenueCat expiryDate:")
            Log.d(TAG, "   - newExpiry: $newExpiry")
            Log.d(TAG, "   - daysLeft: $daysEstimate")
            Log.d(TAG, "   - subscriptionType: $subscriptionType")
        } else {
            // Fallback: ước tính dựa trên productId (3 hoặc 6 tháng)
            // Nếu không có entitlement.expirationDate, fallback phải set thời gian xa hơn rất nhiều
            val daysToAdd = if (productId.contains("6_thang") || productId.contains("6m")) 180L else 90L
            val db = FirebaseFirestore.getInstance()
            val userDoc = db.collection("users").document(user.uid).get().await()
            val currentExpiry = userDoc.getTimestamp("premiumExpiry")
            val now = Timestamp.now()
            val baseTimeMs = if (currentExpiry != null && currentExpiry > now) {
                currentExpiry.toDate().time
            } else {
                System.currentTimeMillis()
            }
            newExpiry = Timestamp(Date(baseTimeMs + daysToAdd * 24L * 3600L * 1000L))
            // Fallback van la PREMIUM vi day la luong mua goi thanh cong.
            daysEstimate = daysToAdd
            
            Log.w(TAG, "⚠️ No RevenueCat expiryDate, using fallback:")
            Log.w(TAG, "   - estimated daysToAdd: $daysToAdd")
            Log.w(TAG, "   - newExpiry: $newExpiry")
            Log.w(TAG, "   - subscriptionType: $subscriptionType (assumed PREMIUM)")
        }

        // Ghi lên Firestore (merge để không xóa các field khác)
        // ✅ IMPORTANT: Thêm subscriptionType và isPremium để dễ phân biệt
        val dataToWrite = mapOf(
            "premiumExpiry" to newExpiry,
            "subscriptionType" to subscriptionType,
            "isPremium" to (subscriptionType == Constants.SUBSCRIPTION_TYPE_PREMIUM),
            "lastSubscriptionSync" to Timestamp.now()
        )
        
        FirebaseFirestore.getInstance()
            .collection("users").document(user.uid)
            .set(dataToWrite, SetOptions.merge())
            .await()

        Log.d(TAG, "✅ SYNC COMPLETE - Firestore fields written:")
        Log.d(TAG, "   - premiumExpiry: $newExpiry")
        Log.d(TAG, "   - subscriptionType: $subscriptionType")
        Log.d(TAG, "   - isPremium: ${subscriptionType == Constants.SUBSCRIPTION_TYPE_PREMIUM}")
        Log.d(TAG, "   - daysEstimate: $daysEstimate days")

        // Sau khi Firestore cập nhật, refresh local cache
        PremiumStatusRepository.getInstance(context).forceRefresh()
    }

    /**
     * Quick check of the local cached RevenueCat entitlement state.
     * Includes detailed logging for debugging subscription issues.
     */
    fun checkPremiumEntitlement(callback: (Boolean) -> Unit) {
        Purchases.sharedInstance.getCustomerInfo(object : ReceiveCustomerInfoCallback {
            override fun onReceived(customerInfo: CustomerInfo) {
                val activeEntitlements = customerInfo.entitlements.active
                val hasEntitlement = activeEntitlements.containsKey(Constants.ENTITLEMENT_PREMIUM)
                
                if (hasEntitlement) {
                    val entitlement = activeEntitlements[Constants.ENTITLEMENT_PREMIUM]
                    val expiryDate = entitlement?.expirationDate
                    val isActive = entitlement?.isActive ?: false
                    Log.d(TAG, "✅ RevenueCat entitlement ACTIVE:")
                    Log.d(TAG, "   - expiryDate: $expiryDate")
                    Log.d(TAG, "   - isActive: $isActive")
                } else {
                    Log.d(TAG, "❌ No active RevenueCat entitlement")
                    Log.d(TAG, "   - available entitlements: ${activeEntitlements.keys}")
                }
                
                callback(hasEntitlement)
            }

            override fun onError(error: PurchasesError) {
                Log.e(TAG, "🚨 Error checking entitlement: ${error.message}")
                callback(false)
            }
        })
    }
}
