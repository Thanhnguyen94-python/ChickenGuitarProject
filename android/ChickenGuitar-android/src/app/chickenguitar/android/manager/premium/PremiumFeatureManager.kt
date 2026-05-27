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
import android.provider.Settings
import app.chickenguitar.android.manager.ads.PremiumStatusRepository
import com.google.firebase.firestore.FieldValue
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
                // mục đích: trước khi cấp trial mặc định, kiểm tra xem thiết bị này
                // đã từng nhận trial trước đó hay đã bị vô hiệu hoá hay chưa.
                val deviceId = Settings.Secure.getString(activity.contentResolver, Settings.Secure.ANDROID_ID)
                db.collection("device_trials").document(deviceId).get()
                    .addOnSuccessListener { deviceDoc ->
                        if (deviceDoc.exists()) {
                            // Nếu thiết bị đã tồn tại trong device_trials, không cấp trial
                            Log.d(TAG, "Device $deviceId has device_trials entry; not granting trial")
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
                    .addOnFailureListener { e ->
                        Log.e(TAG, "Failed to check device_trials", e)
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
                        // mục đích: trước khi cấp trial, kiểm tra device_trials để tránh lạm dụng
                        val deviceId = Settings.Secure.getString(activity.contentResolver, Settings.Secure.ANDROID_ID)
                        FirebaseFirestore.getInstance().collection("device_trials").document(deviceId).get()
                            .addOnSuccessListener { deviceDoc ->
                                if (deviceDoc.exists()) {
                                    // Thiết bị đã từng có trial/đã bị vô hiệu hoá -> yêu cầu nâng cấp
                                    showPremiumPromptDialog(featureName)
                                } else {
                                    val trialExpiry =
                                        Timestamp(Date(System.currentTimeMillis() + Constants.PREMIUM_TRIAL_DAYS * 24 * 3600 * 1000))
                                    document.reference.set(mapOf("premiumExpiry" to trialExpiry))
                                        .addOnSuccessListener {
                                            requirePremiumFeature(featureName, onPremium)
                                        }
                                        .addOnFailureListener {
                                            showPremiumPromptDialog(featureName)
                                        }
                                }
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
            .setMessage(activity.getString(R.string.premium_feature_message))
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
                Toast.makeText(activity, activity.getString(R.string.premium_welcome_toast), Toast.LENGTH_SHORT).show()

                // Cập nhật trạng thái ngay lập tức
                val premiumRepo = PremiumStatusRepository.getInstance(activity)
                premiumRepo.forceRefresh()

                // Gọi callback UI cũ nếu có
                onSuccessUpdateUI?.run()

                // Thông báo cho người dùng (nhẹ nhàng)
                Toast.makeText(activity, "Hãy đăng nhập lại ứng dụng để trải nghiệm được tốt nhất nhé.",
                    Toast.LENGTH_LONG).show()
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