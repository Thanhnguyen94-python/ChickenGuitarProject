package app.chickenguitar.android.manager.billing

import android.app.Activity
import android.content.Context
import android.util.Log
import app.chickenguitar.android.R
import app.chickenguitar.android.manager.ads.PremiumStatusRepository
import app.chickenguitar.android.util.constants.Constants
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
                                    kotlinx.coroutines.delay(2000)
                                    PremiumStatusRepository.getInstance(context).forceRefresh()
                                    Log.d(TAG, "Premium status refreshed after purchase")
                                } catch (e: Exception) {
                                    Log.w(TAG, "Error refreshing premium status", e)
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
     * Quick check of the local cached RevenueCat entitlement state.
     */
    fun checkPremiumEntitlement(callback: (Boolean) -> Unit) {
        Purchases.sharedInstance.getCustomerInfo(object : ReceiveCustomerInfoCallback {
            override fun onReceived(customerInfo: CustomerInfo) {
                val hasEntitlement = customerInfo.entitlements.active
                    .containsKey(Constants.ENTITLEMENT_PREMIUM)
                Log.d(TAG, "RevenueCat entitlement active: $hasEntitlement")
                callback(hasEntitlement)
            }

            override fun onError(error: PurchasesError) {
                Log.e(TAG, "Error checking entitlement: ${error.message}")
                callback(false)
            }
        })
    }
}
