package app.chickenguitar.android.activity

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import app.chickenguitar.android.R
import app.chickenguitar.android.view.dialog.TGDialogController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar
import java.util.Date
import java.util.concurrent.TimeUnit

/**
 * PremiumFeatureManager quản lý quyền lợi Premium.
 */
class PremiumFeatureManager(private val activity: Activity) {

    private var isPremiumCache: Boolean = false
    private val TAG = "PremiumCheck"

    /**
     * Khởi tạo trạng thái Premium ban đầu.
     */
    fun checkAndNotifySubscriptionStatus() {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val db = FirebaseFirestore.getInstance()
        
        db.collection("users").document(user.uid).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val firestorePremium = document.getBoolean("isPremium") ?: false
                    val startDate = document.getDate("startDate")
                    
                    var isTrialValid = false
                    if (!firestorePremium && startDate != null) {
                        val now = Date()
                        val calendar = Calendar.getInstance()
                        calendar.time = startDate
                        calendar.add(Calendar.DAY_OF_YEAR, 30)
                        val expiryDate = calendar.time
                        
                        val diffInMillies = expiryDate.time - now.time
                        val daysLeft = TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS)
                        
                        if (daysLeft >= 0) {
                            isTrialValid = true
                            Log.d(TAG, "Firebase: Đang trong hạn dùng thử ($daysLeft ngày)")
                        }
                    }

                    if (firestorePremium || isTrialValid) {
                        isPremiumCache = true
                        Log.d(TAG, "Firebase: Xác nhận có quyền Premium (Paid: $firestorePremium, Trial: $isTrialValid)")
                    } else {
                        Log.d(TAG, "Firebase: Không có quyền Premium")
                    }
                }
            }
        
        checkGoogleBillingStatus()
    }

    private fun checkGoogleBillingStatus() {
        val callback = object : BillingManager.BillingCallback {
            override fun onPurchaseSuccess(productId: String) {
                isPremiumCache = true
            }
            override fun onPurchaseError(error: String) {}
            override fun onBillingSetupFinished() {
                val billingManager = BillingManager(activity, this)
                billingManager.checkPremiumStatus { isGooglePremium ->
                    if (isGooglePremium) {
                        isPremiumCache = true
                        Log.d(TAG, "Google Billing: Xác nhận đã mua hàng")
                    } else {
                        Log.d(TAG, "Google Billing: Chưa mua hàng")
                    }
                }
            }
        }
        BillingManager(activity, callback).initialize()
    }

    /**
     * Yêu cầu tính năng Premium.
     */
    fun requirePremiumFeature(featureName: String, onPremium: () -> Unit) {
        Log.d(TAG, "Yêu cầu: $featureName. Trạng thái Cache: $isPremiumCache")
        
        if (isPremiumCache) {
            onPremium()
            return
        }

        val callback = object : BillingManager.BillingCallback {
            override fun onPurchaseSuccess(productId: String) {
                isPremiumCache = true
                onPremium()
            }
            override fun onPurchaseError(error: String) {
                showPremiumPromptDialog(featureName)
            }
            override fun onBillingSetupFinished() {
                val billingManager = BillingManager(activity, this)
                billingManager.checkPremiumStatus { isGooglePremium ->
                    activity.runOnUiThread {
                        Log.d(TAG, "Kiểm tra Google lần cuối: $isGooglePremium")
                        if (isGooglePremium) {
                            isPremiumCache = true
                            onPremium()
                        } else {
                            showPremiumPromptDialog(featureName)
                        }
                    }
                }
            }
        }
        BillingManager(activity, callback).initialize()
    }
    fun requirePremiumFeature(featureName: String, onPremium: Runnable) {
        requirePremiumFeature(featureName) { onPremium.run() }
    }

//    fun openLyricsDialog() {
//        requirePremiumFeature("Lyrics") {
//            if (activity is TGActivity) {
//                activity.openDialog(TGLyricsDialogController())
//            }
//        }
//    }

    fun openPremiumDialog(controller: TGDialogController, featureName: String) {
        requirePremiumFeature(featureName) {
            if (activity is TGActivity) {
                activity.openDialog(controller)
            }
        }
    }

    private fun showPremiumPromptDialog(featureName: String) {
        val dialog = AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme)
            .setTitle("Tính năng Premium")
            .setMessage("Tính năng '$featureName' chỉ dành cho thành viên Premium.\n\nHãy nâng cấp để trải nghiệm đầy đủ các tính năng cao cấp.")
            .setPositiveButton("Nâng cấp ngay") { _, _ ->
                launchPremiumUpgrade()
            }
            .setNegativeButton("Để sau", null)
            .create()

        // Thiết lập nền cửa sổ thành trong suốt để thấy được góc bo của drawable
        if (dialog.getWindow() != null) {
            dialog.getWindow()!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }

        dialog.show()
    }

    private fun launchPremiumUpgrade() {
        val callback = object : BillingManager.BillingCallback {
            override fun onPurchaseSuccess(productId: String) {
                isPremiumCache = true
                Toast.makeText(activity, "Chào mừng bạn đến với Premium!", Toast.LENGTH_SHORT).show()
            }
            override fun onPurchaseError(error: String) {
                Toast.makeText(activity, "Mua hàng thất bại: $error", Toast.LENGTH_SHORT).show()
            }
            override fun onBillingSetupFinished() {
                val billingManager = BillingManager(activity, this)
                billingManager.launchBillingFlow(activity, "premium_monthly")
            }
        }
        BillingManager(activity, callback).initialize()
    }
}
