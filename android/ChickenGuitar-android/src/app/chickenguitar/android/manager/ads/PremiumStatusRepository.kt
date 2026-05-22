package app.chickenguitar.android.manager.ads

import android.content.Context
import android.content.SharedPreferences
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PremiumStatusRepository private constructor(context: Context) {
    private val appContext: Context = context.applicationContext
    private val prefs: SharedPreferences = context.getSharedPreferences("premium_cache", Context.MODE_PRIVATE)
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val _isPremium = MutableStateFlow(false) //// TODO " mặc định" là false khi build bảng Release
//    private val _isPremium = MutableStateFlow(true) //// TODO khi build để kiểm tra hiển thị quảng cáo thì đổi thành true
    val isPremium: StateFlow<Boolean> = _isPremium.asStateFlow()

    init {
        loadCachedStatus()
        CoroutineScope(Dispatchers.IO).launch {
            refreshFromFirestore()
        }
    }

    private fun loadCachedStatus() {
        val cached = prefs.getBoolean("isPremium", false)
        val expiry = prefs.getLong("expiry", 0)
        val now = System.currentTimeMillis()
        val valid = cached && expiry > now
        _isPremium.value = valid
    }

    suspend fun refreshFromFirestore(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val user = auth.currentUser ?: return@withContext false
                val doc = db.collection("users").document(user.uid).get().await()
                val expiry = doc.getTimestamp("premiumExpiry")
                val now = Timestamp.now()
                val premium = expiry != null && expiry > now
                val expiryMillis = expiry?.toDate()?.time ?: 0
                val oldPremium = _isPremium.value
                prefs.edit().putBoolean("isPremium", premium).putLong("expiry", expiryMillis).apply()
                _isPremium.value = premium
                // Nếu vừa chuyển từ false sang true (lên premium) thì reset bộ đếm lưu
                if (premium && !oldPremium) {
                    SaveLimitManager.getInstance(appContext).resetForPremium()
                }
                return@withContext premium
            } catch (e: Exception) {
                return@withContext _isPremium.value
            }
        }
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