package app.chickenguitar.android.manager.premium

import android.app.Activity
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import app.chickenguitar.android.R
import app.chickenguitar.android.util.constants.Constants
import app.chickenguitar.android.activity.TGActivity
import app.chickenguitar.android.manager.billing.BillingManager
import app.chickenguitar.android.view.dialog.TGDialogController
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Date

class PremiumFeatureManager(private val activity: Activity) {

    private val TAG = "PremiumCheck"

    fun checkAndNotifySubscriptionStatus() {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val db = FirebaseFirestore.getInstance()
        val userRef = db.collection("users").document(user.uid)

        userRef.get().addOnSuccessListener { document ->
            if (document.exists()) {
                val expiry = document.getTimestamp("premiumExpiry")
                val now = Timestamp.now()
                val isPremium = expiry != null && expiry > now
                Log.d(TAG, "Premium status: $isPremium, expiry=$expiry")
            } else {
                val trialExpiry =
                    Timestamp(Date(System.currentTimeMillis() + Constants.PREMIUM_TRIAL_DAYS * 24 * 3600 * 1000))
                userRef.set(mapOf("premiumExpiry" to trialExpiry))
                    .addOnSuccessListener {
                        Log.d(TAG, "Trial created, expiry=$trialExpiry")
                    }
                    .addOnFailureListener { e ->
                        Log.e(TAG, "Failed to create trial", e)
                    }
            }
        }
    }

    fun requirePremiumFeature(featureName: String, onPremium: () -> Unit) {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            showPremiumPromptDialog(featureName)
            return
        }
        val db = FirebaseFirestore.getInstance()
        db.collection("users").document(user.uid).get()
            .addOnSuccessListener { document ->
                val expiry = document.getTimestamp("premiumExpiry")
                val now = Timestamp.now()
                val isPremium = expiry != null && expiry > now
                if (isPremium) {
                    onPremium()
                } else {
                    if (expiry == null) {
                        val trialExpiry =
                            Timestamp(Date(System.currentTimeMillis() + Constants.PREMIUM_TRIAL_DAYS * 24 * 3600 * 1000))
                        document.reference.set(mapOf("premiumExpiry" to trialExpiry))
                            .addOnSuccessListener {
                                requirePremiumFeature(featureName, onPremium)
                            }
                            .addOnFailureListener {
                                showPremiumPromptDialog(featureName)
                            }
                    } else {
                        showPremiumPromptDialog(featureName)
                    }
                }
            }
            .addOnFailureListener {
                showPremiumPromptDialog(featureName)
            }
    }

    fun requirePremiumFeature(featureName: String, onPremium: Runnable) {
        requirePremiumFeature(featureName) { onPremium.run() }
    }

    fun openPremiumDialog(controller: TGDialogController, featureName: String) {
        requirePremiumFeature(featureName) {
            if (activity is TGActivity) {
                activity.openDialog(controller)
            }
        }
    }

    private fun showPremiumPromptDialog(featureName: String) {
        AlertDialog.Builder(activity, R.style.PremiumUpgradeDialogTheme)
            .setTitle(activity.getString(R.string.premium_feature_title))
            .setMessage(activity.getString(R.string.premium_feature_message, featureName))
            .setPositiveButton(activity.getString(R.string.premium_upgrade_button)) { _, _ ->
                launchPremiumUpgrade()
            }
            .setNegativeButton(activity.getString(R.string.premium_later_button), null)
            .show()
    }

    fun launchPremiumUpgrade(onSuccessUpdateUI: Runnable? = null) {
        lateinit var billingManager: BillingManager
        val callback = object : BillingManager.BillingCallback {
            override fun onPurchaseSuccess(productId: String) {
                // BillingManager đã gánh việc cộng dồn Data, ở đây chỉ thông báo UI
                Toast.makeText(activity, activity.getString(R.string.premium_welcome_toast), Toast.LENGTH_SHORT).show()

                // GỌI LỆNH UPDATE GIAO DIỆN NGAY LẬP TỨC
                onSuccessUpdateUI?.run()
            }

            override fun onPurchaseError(error: String) {
                Toast.makeText(activity, activity.getString(R.string.premium_purchase_error, error), Toast.LENGTH_SHORT).show()
            }

            override fun onBillingSetupFinished() {
                billingManager.launchBillingFlow(activity, Constants.PRODUCT_PREMIUM_3_MONTH)
            }
        }
        billingManager = BillingManager(activity, callback)
        billingManager.initialize()
    }
}