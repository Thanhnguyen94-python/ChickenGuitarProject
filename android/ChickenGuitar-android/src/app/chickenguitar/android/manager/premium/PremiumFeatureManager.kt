package app.chickenguitar.android.manager.premium

import android.app.Activity
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import app.chickenguitar.android.R
import app.chickenguitar.android.util.constants.Constants
import app.chickenguitar.android.activity.LoginActivity
import app.chickenguitar.android.activity.TGActivity
import app.chickenguitar.android.manager.billing.RevenueCatManager
import app.chickenguitar.android.view.dialog.subscription.SubscriptionDialogController
import app.chickenguitar.android.view.dialog.TGDialogController
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import android.provider.Settings
import app.chickenguitar.android.manager.ads.PremiumStatusRepository
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.SetOptions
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
                val hasActiveSubscription = expiry != null && expiry > now
                Log.d(TAG, "Subscription active: $hasActiveSubscription, expiry=$expiry")

                if (expiry == null) {
                    val deviceId = Settings.Secure.getString(activity.contentResolver, Settings.Secure.ANDROID_ID)
                    grantTrialIfEligible(deviceId, userRef)
                }
            } else {
                val deviceId = Settings.Secure.getString(activity.contentResolver, Settings.Secure.ANDROID_ID)
                grantTrialIfEligible(deviceId, userRef)
            }
        }
    }

    private fun grantTrialIfEligible(
        deviceId: String,
        userRef: com.google.firebase.firestore.DocumentReference,
        onGranted: (() -> Unit)? = null,
        onNotEligible: (() -> Unit)? = null,
        onError: (() -> Unit)? = null
    ) {
        val db = FirebaseFirestore.getInstance()
        val deviceTrialRef = db.collection("device_trials").document(deviceId)

        deviceTrialRef.get()
            .addOnSuccessListener { deviceDoc ->
                val trialGrantedAt = deviceDoc.getTimestamp("trialGrantedAt")
                if (trialGrantedAt != null) {
                    Log.d(TAG, "Device $deviceId already used trial at $trialGrantedAt")
                    onNotEligible?.invoke()
                    return@addOnSuccessListener
                }

                val trialExpiry = Timestamp(Date(System.currentTimeMillis() + Constants.PREMIUM_TRIAL_DAYS * 24L * 3600L * 1000L))
                val trialData = mapOf(
                    "premiumExpiry" to trialExpiry,
                    "subscriptionType" to Constants.SUBSCRIPTION_TYPE_TRIAL,
                    "isPremium" to false,
                    "lastSubscriptionSync" to Timestamp.now()
                )

                userRef.set(trialData, SetOptions.merge())
                    .addOnSuccessListener {
                        deviceTrialRef.set(
                            mapOf(
                                "trialGrantedAt" to FieldValue.serverTimestamp(),
                                "trialStatus" to "granted"
                            ),
                            SetOptions.merge()
                        )
                        Log.d(TAG, "Trial granted for device $deviceId, expiry=$trialExpiry")
                        PremiumStatusRepository.getInstance(activity).forceRefresh()
                        onGranted?.invoke()
                    }
                    .addOnFailureListener { e ->
                        Log.e(TAG, "Failed to create trial", e)
                        onError?.invoke()
                    }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to check device_trials", e)
                onError?.invoke()
            }
    }

    fun requirePremiumFeature(featureName: String, onPremium: () -> Unit) {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            // T30: khach chua co danh tinh nao de gan goi vao. Moi ho dang nhap va
            // NOI RO duoc gi, thay vi dua thang hop thoai ban hang cho mot nguoi
            // chua co tai khoan de mua.
            showSignInPromptDialog()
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
                        val deviceId = Settings.Secure.getString(activity.contentResolver, Settings.Secure.ANDROID_ID)
                        grantTrialIfEligible(
                            deviceId = deviceId,
                            userRef = document.reference,
                            onGranted = { onPremium() },
                            onNotEligible = { showPremiumPromptDialog(featureName) },
                            onError = {
                                showPremiumPromptDialog(featureName)
                            }
                        )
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

    /**
     * Cua duy nhat cho nhung viec THAT SU can danh tinh: mua goi, quan ly thiet
     * bi, doi mat khau. Khach bam vao thi duoc moi dang nhap kem ly do, khong bi
     * chan cut.
     */
    fun requireSignedInUser(onSignedIn: () -> Unit) {
        if (FirebaseAuth.getInstance().currentUser == null) {
            showSignInPromptDialog()
            return
        }
        onSignedIn()
    }

    /** Ban cho Java goi cho gon (xem `TGMainDrawer`). */
    fun requireSignedInUser(onSignedIn: Runnable) {
        requireSignedInUser { onSignedIn.run() }
    }

    private fun showSignInPromptDialog() {
        AlertDialog.Builder(activity, R.style.PremiumUpgradeDialogTheme)
            .setTitle(activity.getString(R.string.signin_prompt_title))
            .setMessage(activity.getString(R.string.signin_prompt_message))
            .setPositiveButton(activity.getString(R.string.signin_prompt_button)) { _, _ ->
                activity.startActivity(android.content.Intent(activity, LoginActivity::class.java))
            }
            .setNegativeButton(activity.getString(R.string.premium_later_button), null)
            .show()
    }

    fun launchPremiumUpgrade(onSuccessUpdateUI: Runnable? = null) {
        // Khong de khach mua: RevenueCat se gan don hang vao mot danh tinh an danh,
        // Firestore khong co ho so nao de ghi premiumExpiry vao -> tra tien that ma
        // khong nhan duoc gi. Phai co tai khoan truoc.
        if (FirebaseAuth.getInstance().currentUser == null) {
            showSignInPromptDialog()
            return
        }
        // Show subscription plan selection dialog from RevenueCat
        // User can choose between goithuebao_3_thang or goithuebao_6_thang
        if (activity is TGActivity) {
            (activity as TGActivity).openDialog(SubscriptionDialogController())
        }

        // ✅ FIX: Không gọi onSuccessUpdateUI ngay tại đây vì purchase chưa hoàn thành.
        // UI sẽ tự động cập nhật khi PremiumStatusRepository.isPremium thay đổi.
        // (RevenueCatManager.syncPremiumExpiryToFirestore → forceRefresh → Firestore snapshot listener → updateUserInfo)
        //
        // onSuccessUpdateUI chỉ cần gọi nếu có logic UI đặc biệt không phụ thuộc vào Firestore listener.
        // Đặt lịch gọi sau 3 giây để đảm bảo purchase đã được xử lý.
        if (onSuccessUpdateUI != null) {
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                val premiumRepo = PremiumStatusRepository.getInstance(activity)
                premiumRepo.forceRefresh()
                // Callback sau khi refresh để UI có dữ liệu mới nhất
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    onSuccessUpdateUI.run()
                }, 1500)
            }, 3000)
        }
    }
}