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
                val now = Timestamp.Companion.now()
                val isPremium = expiry != null && expiry > now
                Log.d(TAG, "Premium status: $isPremium, expiry=$expiry")
                // Không cần cache, chỉ log để debug
            } else {
                // Tạo trial 30 ngày
                val trialExpiry =
                    Timestamp(Date(System.currentTimeMillis() + 30L * 24 * 3600 * 1000))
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
        Log.d(TAG, "requirePremiumFeature: $featureName")
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            showPremiumPromptDialog(featureName)
            return
        }
        val db = FirebaseFirestore.getInstance()
        db.collection("users").document(user.uid).get()
            .addOnSuccessListener { document ->
                val expiry = document.getTimestamp("premiumExpiry")
                val now = Timestamp.Companion.now()
                val isPremium = expiry != null && expiry > now
                if (isPremium) {
                    onPremium()
                } else {
                    // Nếu chưa có expiry (user mới chưa được tạo) -> tạo trial rồi thử lại
                    if (expiry == null) {
                        val trialExpiry =
                            Timestamp(Date(System.currentTimeMillis() + Constants.PREMIUM_TRIAL_DAYS * 24 * 3600 * 1000))
                        document.reference.set(mapOf("premiumExpiry" to trialExpiry))
                            .addOnSuccessListener {
                                requirePremiumFeature(featureName, onPremium) // thử lại lần nữa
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
        // Dialog mời nâng cấp, giữ nguyên style
        AlertDialog.Builder(activity, R.style.PremiumUpgradeDialogTheme)
            .setTitle(activity.getString(R.string.premium_feature_title))
            .setMessage(activity.getString(R.string.premium_feature_message, featureName))
            .setPositiveButton(activity.getString(R.string.premium_upgrade_button)) { _, _ ->
                launchPremiumUpgrade()
            }
            .setNegativeButton(activity.getString(R.string.premium_later_button), null)
            .show()
    }

    fun launchPremiumUpgrade() {
        // Khởi tạo billing, mua hàng
        val callback = object : BillingManager.BillingCallback {
            override fun onPurchaseSuccess(productId: String) {
                // Sau khi mua thành công, cập nhật premiumExpiry lên +3 tháng
                val newExpiry = Timestamp(Date(System.currentTimeMillis() + 90L * 24 * 3600 * 1000))
                val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
                FirebaseFirestore.getInstance().collection("users").document(uid)
                    .update("premiumExpiry", newExpiry)
                    .addOnSuccessListener {
                        Toast.makeText(activity, activity.getString(R.string.premium_welcome_toast), Toast.LENGTH_SHORT).show()
                    }
            }
            override fun onPurchaseError(error: String) {
                Toast.makeText(activity, activity.getString(R.string.premium_purchase_error, error), Toast.LENGTH_SHORT).show()
            }
            override fun onBillingSetupFinished() {
                val billingManager = BillingManager(activity, this)
                billingManager.launchBillingFlow(activity, "premium_3_month_pack")
            }
        }
        BillingManager(activity, callback).initialize()
    }
}