package app.chickenguitar.android.repository

import android.content.Intent
import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.TimeoutCancellationException
import android.util.Log
import com.google.firebase.firestore.SetOptions
import app.chickenguitar.android.R

class AuthRepository(private val context: Context) {

    companion object {
        /** Tag co dinh de loc logcat: adb logcat -s CGAuth */
        const val TAG = "CGAuth"
        /**
         * Han cho Firebase Auth tra loi. Het han thi coi nhu mat ket noi.
         *
         * 15 giay, khong phai 30: do tren may that, 30 giay dung yen lam nguoi
         * dung tuong app hong va tat di truoc khi thay bao loi.
         */
        const val AUTH_TIMEOUT_MS = 15_000L
    }

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    val currentUser: FirebaseUser?
        get() = auth.currentUser



    // Google Sign-In Client
    private val googleSignInClient: GoogleSignInClient by lazy {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(context.getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        GoogleSignIn.getClient(context, gso)
    }

    /**
     * Đăng nhập bằng email/password
     * @return Result<FirebaseUser>
     */
    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "signInWithEmail: truoc khi goi signInWithEmailAndPassword")
            val result = withTimeout(AUTH_TIMEOUT_MS) {
                auth.signInWithEmailAndPassword(email, password).await()
            }
            val user = result.user
            if (user != null) {
                Log.d(TAG, "signInWithEmail: thanh cong, uid=" + user.uid)
                Result.success(user)
            } else {
                Log.d(TAG, "signInWithEmail: that bai, Firebase tra ve user null")
                Result.failure(Exception("User is null after sign-in"))
            }
        } catch (e: TimeoutCancellationException) {
            Log.d(TAG, "signInWithEmail: HET GIO sau " + AUTH_TIMEOUT_MS + "ms, Firebase khong tra loi")
            Result.failure(Exception(context.getString(R.string.auth_error_timeout)))
        } catch (e: Exception) {
            Log.d(TAG, "signInWithEmail: that bai " + e.javaClass.simpleName + ": " + e.message)
            Result.failure(e)
        }
    }

    /**
     * Đăng nhập bằng Google (sau khi có ID token)
     */
    suspend fun signInWithGoogle(idToken: String): Result<FirebaseUser> = withContext(Dispatchers.IO) {
        try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            Log.d(TAG, "signInWithGoogle: truoc khi goi signInWithCredential")
            val result = withTimeout(AUTH_TIMEOUT_MS) {
                auth.signInWithCredential(credential).await()
            }
            val user = result.user
            if (user != null) {
                Log.d(TAG, "signInWithGoogle: thanh cong, uid=" + user.uid)
                Result.success(user)
            } else {
                Log.d(TAG, "signInWithGoogle: that bai, Firebase tra ve user null")
                Result.failure(Exception("User is null after Google sign-in"))
            }
        } catch (e: TimeoutCancellationException) {
            Log.d(TAG, "signInWithGoogle: HET GIO sau " + AUTH_TIMEOUT_MS + "ms, signInWithCredential khong tra loi")
            Result.failure(Exception(context.getString(R.string.auth_error_timeout)))
        } catch (e: Exception) {
            Log.d(TAG, "signInWithGoogle: that bai " + e.javaClass.simpleName + ": " + e.message)
            Result.failure(e)
        }
    }

    /**
     * Lấy Intent cho Google Sign-In
     */
//    fun getGoogleSignInIntent() = googleSignInClient.signInIntent
    fun getGoogleSignInIntent(): Intent = googleSignInClient.signInIntent

    /**
     * Sign out
     */
    suspend fun signOut() {
        auth.signOut()
        googleSignInClient.signOut().await()
    }

    /**
     * Kiểm tra xem thiết bị đã được dùng để đăng ký trial chưa (dùng cho register, nhưng có thể dùng chung)
     */
    suspend fun isDeviceRegisteredForTrial(deviceId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val doc = firestore.collection("device_trials").document(deviceId).get().await()
            doc.exists() && doc.getString("status") == "registered"
        } catch (e: Exception) {
            false
        }
    }


    /**
     * Đăng ký tài khoản mới bằng email/password
     */
    suspend fun registerWithEmail(email: String, password: String): Result<FirebaseUser> = withContext(Dispatchers.IO) {
        try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            result.user?.let {
                Result.success(it)
            } ?: Result.failure(Exception("User is null after registration"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Gửi email xác thực
     */
    suspend fun sendEmailVerification(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            auth.currentUser?.sendEmailVerification()?.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Gửi email reset mật khẩu (Forgot Password)
     * // mục đích: cung cấp API cho ViewModel/Activity để gửi mail đặt lại mật khẩu
     */
    suspend fun sendPasswordResetEmail(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Lưu thông tin user và device vào Firestore
     * @param email Email người dùng
     * @param deviceId Android ID
     * @param deviceName Tên thiết bị
     */
    suspend fun saveUserAndDevice(email: String, deviceId: String, deviceName: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = auth.currentUser?.uid ?: throw Exception("User UID not found")
            val currentTime = System.currentTimeMillis()

            val userData = hashMapOf(
                "email" to email,
                "startDate" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                "devices" to listOf(
                    mapOf(
                        "deviceId" to deviceId,
                        "name" to deviceName,
                        "lastActive" to currentTime
                    )
                )
            )

            val deviceData = hashMapOf(
                "registeredEmail" to email,
                "status" to "registered"
            )

            val batch = firestore.batch()
            // Use merge when setting user document so we don't accidentally overwrite
            // fields created by other flows (e.g. premiumExpiry created by PremiumFeatureManager).
            batch.set(firestore.collection("users").document(uid), userData, SetOptions.merge())
            batch.set(firestore.collection("device_trials").document(deviceId), deviceData)
            Log.d(TAG, "saveUserAndDevice: truoc khi commit batch Firestore cho uid=" + uid)
            batch.commit().await()
            Log.d(TAG, "saveUserAndDevice: commit xong")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.d(TAG, "saveUserAndDevice: that bai " + e.javaClass.simpleName + ": " + e.message)
            Result.failure(e)
        }
    }
}