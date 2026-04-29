package app.chickenguitar.android.activity

import android.provider.Settings
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import app.chickenguitar.android.R
import java.util.*
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import android.text.InputType
import android.widget.ImageButton
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.GoogleAuthProvider

class LoginActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var passwordEdit: EditText
    private lateinit var togglePassword: ImageButton
    private lateinit var googleSignInClient: GoogleSignInClient
    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Tìm các view
        passwordEdit = findViewById(R.id.passwordEditText)
        togglePassword = findViewById(R.id.togglePasswordVisibility)

        togglePassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                // Hiện mật khẩu
                passwordEdit.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                togglePassword.setImageResource(R.drawable.eye_unhide_image)
            } else {
                // Ẩn mật khẩu
                passwordEdit.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                togglePassword.setImageResource(R.drawable.eye_hide_image)
            }
            // Đưa con trỏ về cuối văn bản
            passwordEdit.setSelection(passwordEdit.text.length)
        }
        
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()
        
        // Configure Google Sign-In
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)
        
        val statusTxt = findViewById<TextView>(R.id.statusTextView)

        // Nếu đã có user, thực hiện kiểm tra ngầm
        if (auth.currentUser != null) {
            statusTxt.text = "Đang xác thực tài khoản..."
            // Ẩn các nút để tránh bấm nhầm khi đang check
            findViewById<Button>(R.id.loginButton).visibility = View.INVISIBLE
            findViewById<TextView>(R.id.goToRegisterTextView).visibility = View.INVISIBLE
            
            checkUserStatusAndNavigate()
        }

        val emailEdit = findViewById<EditText>(R.id.emailEditText)
        val passwordEdit = findViewById<EditText>(R.id.passwordEditText)
        val loginBtn = findViewById<Button>(R.id.loginButton)
        val goToRegister = findViewById<TextView>(R.id.goToRegisterTextView)
        val googleSignInBtn = findViewById<com.google.android.gms.common.SignInButton>(R.id.googleSignInButton)

        loginBtn.setOnClickListener {
            val email = emailEdit.text.toString().trim()
            val pass = passwordEdit.text.toString().trim()

            if (email.isNotEmpty() && pass.isNotEmpty()) {
                loginBtn.isEnabled = false
                statusTxt.text = "Đang đăng nhập..."
                
                auth.signInWithEmailAndPassword(email, pass)
                    .addOnCompleteListener(this) { task ->
                        if (task.isSuccessful) {
                            checkUserStatusAndNavigate()
                        } else {
                            loginBtn.isEnabled = true
                            statusTxt.text = "Lỗi: " + task.exception?.message
                        }
                    }
            } else {
                statusTxt.text = "Vui lòng nhập đầy đủ!"
            }
        }

        goToRegister.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }

        googleSignInBtn.setOnClickListener {
            signInWithGoogle()
        }
    }

    private fun signInWithGoogle() {
        val signInIntent = googleSignInClient.signInIntent
        startActivityForResult(signInIntent, RC_SIGN_IN)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == RC_SIGN_IN) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(ApiException::class.java)
                firebaseAuthWithGoogle(account)
            } catch (e: ApiException) {
                findViewById<TextView>(R.id.statusTextView).text = "Google Sign-In failed: ${e.message}"
            }
        }
    }

    private fun firebaseAuthWithGoogle(account: GoogleSignInAccount?) {
        val statusTxt = findViewById<TextView>(R.id.statusTextView)
        statusTxt.text = "Đang xác thực với Google..."

        val credential = GoogleAuthProvider.getCredential(account?.idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // Check if this is a new user or existing
                    val isNewUser = task.result?.additionalUserInfo?.isNewUser ?: false
                    if (isNewUser) {
                        // New user from Google Sign-In, create profile
                        createGoogleUserProfile()
                    } else {
                        // Existing user, proceed with normal check
                        checkUserStatusAndNavigate()
                    }
                } else {
                    statusTxt.text = "Firebase auth failed: ${task.exception?.message}"
                }
            }
    }

    private fun createGoogleUserProfile() {
        val user = auth.currentUser
        val statusTxt = findViewById<TextView>(R.id.statusTextView)

        if (user != null) {
            val deviceId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
            val deviceName = "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}"

            lifecycleScope.launch {
                val result = DeviceManager.registerDeviceForUser(user.uid, deviceId, deviceName)
                when (result) {
                    is RegistrationResult.SUCCESS -> {
                        // Create user document for Google user
                        val userData = hashMapOf(
                            "email" to (user.email ?: ""),
                            "startDate" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                            "isPremium" to false,
                            "devices" to listOf(
                                mapOf(
                                    "deviceId" to deviceId,
                                    "name" to deviceName,
                                    "lastActive" to System.currentTimeMillis()
                                )
                            )
                        )

                        db.collection("users").document(user.uid).set(userData)
                            .addOnSuccessListener {
                                navigateToMain()
                            }
                            .addOnFailureListener { e ->
                                statusTxt.text = "Lỗi tạo hồ sơ: ${e.message}"
                                auth.signOut()
                            }
                    }
                    is RegistrationResult.DEVICE_LIMIT_REACHED -> {
                        statusTxt.text = "Bạn đã đăng nhập trên ${result.max} thiết bị. Hãy quản lý thiết bị trong ứng dụng."
                        auth.signOut()
                    }
                    is RegistrationResult.FAILURE -> {
                        statusTxt.text = "Lỗi xác thực thiết bị: ${result.message}"
                        auth.signOut()
                    }
                }
            }
        }
    }

    private fun checkUserStatusAndNavigate() {
        val user = auth.currentUser
        val statusTxt = findViewById<TextView>(R.id.statusTextView)

        if (user != null) {
            user.reload().addOnCompleteListener { reloadTask ->
                if (reloadTask.isSuccessful) {
                    val uid = user.uid
                    val deviceId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
                    val deviceName = "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}"

                    lifecycleScope.launch {
                        // Kiểm tra xem thiết bị có được phép không
                        val isAuthorized = DeviceManager.isDeviceAuthorized(uid, deviceId)
                        if (!isAuthorized) {
                            // Thử đăng ký thiết bị mới
                            val result = DeviceManager.registerDeviceForUser(uid, deviceId, deviceName)
                            when (result) {
                                is RegistrationResult.SUCCESS -> {
                                    // Đăng ký thành công, tiếp tục lấy thông tin user
                                    proceedToFetchUserData(uid, statusTxt)
                                }
                                is RegistrationResult.DEVICE_LIMIT_REACHED -> {
                                    handleLogout("Bạn đã đăng nhập trên ${result.max} thiết bị. Hãy quản lý thiết bị trong ứng dụng (tính năng sắp có) hoặc liên hệ hỗ trợ.")
                                }
                                is RegistrationResult.FAILURE -> {
                                    handleLogout("Lỗi xác thực thiết bị: ${result.message}")
                                }
                            }
                        } else {
                            // Thiết bị đã được cấp quyền
                            proceedToFetchUserData(uid, statusTxt)
                        }
                    }
                } else {
                    handleLogout("Tài khoản của bạn đã bị xóa hoặc vô hiệu hóa!")
                }
            }
        }
    }

    private suspend fun proceedToFetchUserData(uid: String, statusTxt: TextView) {
        val db = FirebaseFirestore.getInstance()
        val document = db.collection("users").document(uid).get().await()
        if (document != null && document.exists()) {
            val isPremium = document.getBoolean("isPremium") ?: false
            val startDate = document.getDate("startDate")

            if (isPremium) {
                navigateToMain()
            } else if (startDate != null) {
                val calendar = Calendar.getInstance()
                calendar.time = startDate
                calendar.add(Calendar.DAY_OF_YEAR, 30)
                val expiryDate = calendar.time

                if (Date().before(expiryDate)) {
                    navigateToMain()
                } else {
                    handleLogout("Tài khoản dùng thử đã hết hạn!")
                }
            } else {
                handleLogout("Thiếu thông tin ngày bắt đầu!")
            }
        } else {
            handleLogout("Tài khoản không tồn tại trên hệ thống!")
        }
    }

    private fun handleLogout(message: String) {
        auth.signOut()
        val statusTxt = findViewById<TextView>(R.id.statusTextView)
        statusTxt?.text = message
        showLoginFields()
    }

    private fun showLoginFields() {
        findViewById<Button>(R.id.loginButton).visibility = View.VISIBLE
        findViewById<Button>(R.id.loginButton).isEnabled = true
        findViewById<TextView>(R.id.goToRegisterTextView).visibility = View.VISIBLE
    }

    private fun navigateToMain() {
        val intent = Intent(this, TGActivity::class.java)
        startActivity(intent)
        finish()
    }
}

private const val RC_SIGN_IN = 9001
