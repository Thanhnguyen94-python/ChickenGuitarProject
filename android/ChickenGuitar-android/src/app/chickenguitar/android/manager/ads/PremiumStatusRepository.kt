package app.chickenguitar.android.manager.ads

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import app.chickenguitar.android.BuildConfig
import app.chickenguitar.android.util.constants.Constants
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesError
import com.revenuecat.purchases.interfaces.ReceiveCustomerInfoCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Date
import kotlin.coroutines.resume

class PremiumStatusRepository private constructor(context: Context) {
    private val appContext: Context = context.applicationContext
    private val prefs: SharedPreferences = context.getSharedPreferences("premium_cache", Context.MODE_PRIVATE)
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val _isPremium = MutableStateFlow(false) //// TODO " mặc định" là false khi build bảng Release
//    private val _isPremium = MutableStateFlow(true) //// TODO khi build để kiểm tra hiển thị quảng cáo thì đổi thành true

    /**
     * BAN DEBUG COI NHU DA CO PREMIUM (T43) - cung khuon voi T42 o SaveLimitManager.
     *
     * Vi sao: may lap trinh khong co goi Premium, nen moi cho hoi `isPremium` deu
     * nhan false. Hau qua khi kiem thu: cac hop thoai dinh kem banner quang cao
     * (Quan ly be, Loi bai hat, Chen chu, Tuy chon hien thi, Dan o nhip) luon bat
     * banner len, va moi cong Premium that tren duong do se chan.
     *
     * Loi kem theo, dang ke: Premium dong nghia KHONG QUANG CAO. Nen ban debug
     * cang an toan voi AdMob - AdManager cung hoi dung cho nay, nen khong con
     * duong nao nap banner/interstitial tren may lap trinh.
     *
     * Vi sao dung BuildConfig.DEBUG chu khong doi `_isPremium` thanh `true`:
     * (1) co bat tay thi phai NHO tat truoc khi xuat ban, va thu phai nho thi se
     * co ngay quen roi lot len Play; (2) doi gia tri khoi tao cua `_isPremium` thi
     * `loadCachedStatus()` / `refreshFromFirestore()` / `clearForSignedOutUser()`
     * ghi de ngay sau do - nen duong tranh phai nam o CHO PHAT RA ben ngoai.
     *
     * Khong xoa gi: toan bo logic Firestore/RevenueCat ben duoi van chay va van
     * ghi `_isPremium` nhu cu, khong dung toi logic mua hang. Ban release doc
     * dung gia tri that.
     */
    private val premiumUnlockedForDebugBuild = BuildConfig.DEBUG
    private val debugPremiumFlow = MutableStateFlow(true)

    val isPremium: StateFlow<Boolean> =
        if (premiumUnlockedForDebugBuild) debugPremiumFlow.asStateFlow() else _isPremium.asStateFlow()

    private val _isPremiumPurchased = MutableStateFlow(false)
    val isPremiumPurchased: StateFlow<Boolean> = _isPremiumPurchased.asStateFlow()

    init {
        loadCachedStatus()
        CoroutineScope(Dispatchers.IO).launch {
            refreshFromFirestore()
        }
    }

    private fun loadCachedStatus() {
        // T30: khach (chua dang nhap) KHONG duoc thua huong cache premium cua
        // tai khoan da dang xuat tren may nay. Khong co cho nay thi chi can dang
        // xuat la co premium mien phi toi ngay het han - dung cai lo hong ma viec
        // "cho dung khong can tai khoan" de bi nghi la mo ra.
        if (auth.currentUser == null) {
            clearForSignedOutUser()
            return
        }
        val cached = prefs.getBoolean("isPremium", false)
        val cachedPurchased = prefs.getBoolean("isPremiumPurchased", false)
        val expiry = prefs.getLong("expiry", 0)
        val now = System.currentTimeMillis()
        val valid = cached && expiry > now
        _isPremium.value = valid
        _isPremiumPurchased.value = cachedPurchased && expiry > now
    }

    suspend fun refreshFromFirestore(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val user = auth.currentUser ?: run {
                    // Khong con tai khoan nao -> tra ve trang thai mien phi, dung
                    // de nguyen gia tri cu dang treo trong bo nho.
                    clearForSignedOutUser()
                    return@withContext false
                }
                val doc = db.collection("users").document(user.uid).get().await()
                val expiry = doc.getTimestamp("premiumExpiry")
                val subscriptionType = doc.getString("subscriptionType")
                val isPremiumField = doc.getBoolean("isPremium")
                val now = Timestamp.now()
                
                Log.d("PremiumStatusRepo", "🔹 refreshFromFirestore:")
                Log.d("PremiumStatusRepo", "   - uid: ${user.uid}")
                Log.d("PremiumStatusRepo", "   - premiumExpiry: $expiry")
                Log.d("PremiumStatusRepo", "   - subscriptionType: $subscriptionType")
                Log.d("PremiumStatusRepo", "   - isPremium field: $isPremiumField")
                
                val hasActiveWindow = expiry != null && expiry > now
                val paidPremium = (isPremiumField == true) || (subscriptionType == Constants.SUBSCRIPTION_TYPE_PREMIUM)
                Log.d("PremiumStatusRepo", "   - hasActiveWindow: $hasActiveWindow")
                Log.d("PremiumStatusRepo", "   - paidPremium(field): $paidPremium")

                // ✅ FIX: Fallback check RevenueCat entitlement khi Firestore chưa cập nhật
                // Trường hợp: user mua xong nhưng Firestore chưa được ghi (mạng chậm, lần đầu)
                val revenueCatPremium = checkRevenueCatEntitlement()
                Log.d("PremiumStatusRepo", "   - revenueCatPremium: $revenueCatPremium")

                // isPremium = active subscription window for ad visibility (Trial/Premium deu tat ads)
                val premium = hasActiveWindow || revenueCatPremium
                // isPremiumPurchased = chi danh cho goi da mua (mo gioi han luu)
                val premiumPurchased = (hasActiveWindow && paidPremium) || revenueCatPremium
                Log.d("PremiumStatusRepo", "   - FINAL isPremium(active): $premium")
                Log.d("PremiumStatusRepo", "   - FINAL isPremiumPurchased: $premiumPurchased")

                // RevenueCat active nhung Firestore chua dung schema PREMIUM => tu dong chuan hoa lai.
                if (revenueCatPremium && (!hasActiveWindow || !paidPremium)) {
                    Log.w("PremiumStatusRepo", "MISMATCH: RevenueCat active but Firestore not normalized to PREMIUM. Resyncing.")
                    syncRevenueCatExpiryToFirestore(user.uid)
                }

                val expiryMillis = expiry?.toDate()?.time ?: 0
                val oldPremiumPurchased = _isPremiumPurchased.value
                prefs.edit()
                    .putBoolean("isPremium", premium)
                    .putBoolean("isPremiumPurchased", premiumPurchased)
                    .putLong("expiry", expiryMillis)
                    .apply()
                _isPremium.value = premium
                _isPremiumPurchased.value = premiumPurchased

                if (premiumPurchased && !oldPremiumPurchased) {
                    Log.d("PremiumStatusRepo", "✅ Status changed: Free → Premium. Resetting save limit.")
                    SaveLimitManager.getInstance(appContext).resetForPremium()
                } else if (!premiumPurchased && oldPremiumPurchased) {
                    Log.d("PremiumStatusRepo", "⚠️ Status changed: Premium → Free")
                }
                
                return@withContext premium
            } catch (e: Exception) {
                Log.e("PremiumStatusRepo", "refreshFromFirestore error", e)
                return@withContext _isPremium.value
            }
        }
    }

    /**
     * ✅ FIX: Kiểm tra trực tiếp entitlement từ RevenueCat SDK.
     * Dùng làm fallback khi Firestore chưa cập nhật ngay sau khi mua.
     * Includes detailed logging for subscription debugging.
     */
    private suspend fun checkRevenueCatEntitlement(): Boolean {
        return suspendCancellableCoroutine { cont ->
            try {
                Purchases.sharedInstance.getCustomerInfo(object : ReceiveCustomerInfoCallback {
                    override fun onReceived(customerInfo: com.revenuecat.purchases.CustomerInfo) {
                        val activeEntitlements = customerInfo.entitlements.active
                        val isActive = activeEntitlements.containsKey(Constants.ENTITLEMENT_PREMIUM)
                        
                        if (isActive) {
                            val entitlement = activeEntitlements[Constants.ENTITLEMENT_PREMIUM]
                            Log.d("PremiumStatusRepo", "✅ RevenueCat entitlement check - ACTIVE:")
                            Log.d("PremiumStatusRepo", "   - expirationDate: ${entitlement?.expirationDate}")
                            Log.d("PremiumStatusRepo", "   - isActive: ${entitlement?.isActive}")
                        } else {
                            Log.d("PremiumStatusRepo", "❌ RevenueCat entitlement check - NOT ACTIVE")
                            Log.d("PremiumStatusRepo", "   - available: ${activeEntitlements.keys.joinToString(", ")}")
                        }
                        
                        if (!cont.isCompleted) cont.resume(isActive)
                    }
                    override fun onError(error: PurchasesError) {
                        Log.w("PremiumStatusRepo", "❌ Error checking RevenueCat entitlement: ${error.message}")
                        if (!cont.isCompleted) cont.resume(false)
                    }
                })
            } catch (e: Exception) {
                Log.w("PremiumStatusRepo", "checkRevenueCatEntitlement: RevenueCat not ready", e)
                if (!cont.isCompleted) cont.resume(false)
            }
        }
    }

    /**
     * ✅ FIX: Khi RevenueCat xác nhận premium nhưng Firestore chưa có,
     * ghi lại ngày hết hạn ước tính cùng subscriptionType để các lần sau không phải double-check.
     */
    private fun syncRevenueCatExpiryToFirestore(uid: String) {
        try {
            Purchases.sharedInstance.getCustomerInfo(object : ReceiveCustomerInfoCallback {
                override fun onReceived(customerInfo: com.revenuecat.purchases.CustomerInfo) {
                    val entitlement = customerInfo.entitlements.active[Constants.ENTITLEMENT_PREMIUM]
                    val expiryDate = entitlement?.expirationDate

                    val newExpiry: Timestamp
                    val subscriptionType = Constants.SUBSCRIPTION_TYPE_PREMIUM
                    var daysEstimate: Long = 0

                    if (expiryDate != null) {
                        newExpiry = Timestamp(expiryDate)
                        val now = Date()
                        val daysLeft = (expiryDate.time - now.time) / (24L * 3600L * 1000L)
                        daysEstimate = daysLeft

                        Log.d("PremiumStatusRepo", "✅ RevenueCat sync: Using expiryDate")
                        Log.d("PremiumStatusRepo", "   - expiryDate: $expiryDate")
                        Log.d("PremiumStatusRepo", "   - daysLeft: $daysEstimate")
                        Log.d("PremiumStatusRepo", "   - subscriptionType: $subscriptionType")
                    } else {
                        // Fallback: RevenueCat da active => van danh dau PREMIUM.
                        newExpiry = Timestamp(Date(System.currentTimeMillis() + 90L * 24 * 3600 * 1000))
                        daysEstimate = 90L

                        Log.w("PremiumStatusRepo", "⚠️ RevenueCat sync: Using fallback (no expiryDate)")
                        Log.w("PremiumStatusRepo", "   - fallback expiry: $newExpiry")
                        Log.w("PremiumStatusRepo", "   - subscriptionType: $subscriptionType")
                    }

                    val dataToWrite = mapOf(
                        "premiumExpiry" to newExpiry,
                        "subscriptionType" to subscriptionType,
                        "isPremium" to (subscriptionType == Constants.SUBSCRIPTION_TYPE_PREMIUM),
                        "lastSubscriptionSync" to Timestamp.now()
                    )

                    db.collection("users").document(uid)
                        .set(dataToWrite, SetOptions.merge())
                        .addOnSuccessListener {
                            Log.d("PremiumStatusRepo", "✅ Synced from RevenueCat to Firestore:")
                            Log.d("PremiumStatusRepo", "   - premiumExpiry: $newExpiry")
                            Log.d("PremiumStatusRepo", "   - subscriptionType: $subscriptionType")
                            Log.d("PremiumStatusRepo", "   - daysEstimate: $daysEstimate days")
                        }
                        .addOnFailureListener { e ->
                            Log.w("PremiumStatusRepo", "Failed to sync premiumExpiry: ${e.message}", e)
                        }
                }
                override fun onError(error: PurchasesError) {
                    Log.w("PremiumStatusRepo", "Cannot sync: RevenueCat error ${error.message}")
                }
            })
        } catch (e: Exception) {
            Log.w("PremiumStatusRepo", "syncRevenueCatExpiryToFirestore error", e)
        }
    }

    /**
     * Dua may ve dung trang thai mien phi: xoa ca cache tren dia lan gia tri dang
     * giu trong bo nho. Goi khi dang xuat va khi mo app ma khong co tai khoan nao.
     */
    fun clearForSignedOutUser() {
        prefs.edit()
            .putBoolean("isPremium", false)
            .putBoolean("isPremiumPurchased", false)
            .putLong("expiry", 0)
            .apply()
        _isPremium.value = false
        _isPremiumPurchased.value = false
    }

    fun forceRefresh() {
        CoroutineScope(Dispatchers.IO).launch {
            refreshFromFirestore()
        }
    }

    companion object {
        @Volatile
        private var instance: PremiumStatusRepository? = null

        @JvmStatic   // ← Thêm dòng này
        fun getInstance(context: Context): PremiumStatusRepository {
            return instance ?: synchronized(this) {
                instance ?: PremiumStatusRepository(context.applicationContext).also { instance = it }
            }
        }
    }
}