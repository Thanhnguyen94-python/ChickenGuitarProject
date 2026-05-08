package app.chickenguitar.android.activity

import android.provider.Settings
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.ProgressBar
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import app.chickenguitar.android.R
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import android.text.InputType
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
    private lateinit var loginProgressBar: ProgressBar
    private lateinit var statusTxt: TextView
    private var isPasswordVisible = false
    private lateinit var loginBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        passwordEdit = findViewById(R.id.passwordEditText)
        togglePassword = findViewById(R.id.togglePasswordVisibility)
        loginProgressBar = findViewById(R.id.loginProgressBar)
        statusTxt = findViewById(R.id.statusTextView)
        loginBtn = findViewById(R.id.loginButton)

        togglePassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                passwordEdit.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                togglePassword.setImageResource(R.drawable.eye_unhide_image)
            } else {
                passwordEdit.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                togglePassword.setImageResource(R.drawable.eye_hide_image)
            }
            passwordEdit.setSelection(passwordEdit.text.length)
        }

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)

        if (auth.currentUser != null) {
            showLoading("Đang xác thực tài khoản...")
            loginBtn.visibility = View.INVISIBLE
            findViewById<TextView>(R.id.goToRegisterTextView).visibility = View.INVISIBLE

            // Kiểm tra lại trạng thái xác thực email khi app mở lại
            checkEmailVerifiedAndNavigate(auth.currentUser!!)
        }

        val emailEdit = findViewById<EditText>(R.id.emailEditText)
        val goToRegister = findViewById<TextView>(R.id.goToRegisterTextView)
        val googleSignInBtn = findViewById<com.google.android.gms.common.SignInButton>(R.id.googleSignInButton)

        loginBtn.setOnClickListener {
            val email = emailEdit.text.toString().trim()
            val pass = passwordEdit.text.toString().trim()

            if (email.isNotEmpty() && pass.isNotEmpty()) {
                loginBtn.isEnabled = false
                showLoading("Đang đăng nhập...")

                auth.signInWithEmailAndPassword(email, pass)
                    .addOnCompleteListener(this) { task ->
                        if (task.isSuccessful) {
                            val user = auth.currentUser
                            if (user != null && !user.isEmailVerified) {
                                // Email chưa xác thực: gửi lại email và thông báo
                                user.sendEmailVerification()
                                hideLoading("Tài khoản chưa xác thực email. Vui lòng kiểm tra hộp thư và xác nhận trước khi đăng nhập.")
                                auth.signOut()
                                loginBtn.isEnabled = true
                            } else {
                                checkUserStatusAndNavigate()
                            }
                        } else {
                            loginBtn.isEnabled = true
                            hideLoading("Lỗi: " + task.exception?.message)
                        }
                    }
            } else {
                statusTxt.visibility = View.VISIBLE
                statusTxt.text = "Vui lòng nhập đầy đủ!"
                statusTxt.setBackgroundResource(R.drawable.modern_error_bg)
                statusTxt.setTextColor(ContextCompat.getColor(this, R.color.dark_red))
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

    private fun checkEmailVerifiedAndNavigate(user: FirebaseUser) {
        // Chỉ kiểm tra nếu tài khoản không phải Google Sign-In
        val isGoogleUser = user.providerData.any { it.providerId == GoogleAuthProvider.PROVIDER_ID }
        if (!isGoogleUser && !user.isEmailVerified) {
            // Email chưa xác thực
            user.sendEmailVerification()
            hideLoading("Tài khoản chưa xác thực email. Vui lòng kiểm tra hộp thư và xác nhận.")
            auth.signOut()
            loginBtn.visibility = View.VISIBLE
            findViewById<TextView>(R.id.goToRegisterTextView).visibility = View.VISIBLE
            loginBtn.isEnabled = true
            return
        }
        // Đã xác thực hoặc là Google user -> tiếp tục
        checkUserStatusAndNavigate()
    }

    private fun showLoading(message: String) {
        loginProgressBar.visibility = View.VISIBLE
        statusTxt.visibility = View.VISIBLE
        statusTxt.text = message
        statusTxt.setBackgroundResource(0)
        statusTxt.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray))
    }

    private fun hideLoading(errorMessage: String? = null) {
        loginProgressBar.visibility = View.GONE
        if (errorMessage != null) {
            statusTxt.visibility = View.VISIBLE
            statusTxt.text = errorMessage
            statusTxt.setBackgroundResource(R.drawable.modern_error_bg)
            statusTxt.setTextColor(ContextCompat.getColor(this, R.color.dark_red))
        } else {
            statusTxt.visibility = View.GONE
        }
    }

    private fun signInWithGoogle() {
        showLoading("Đang khởi động đăng nhập Google...")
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
                hideLoading("Google Sign-In failed: ${e.message}")
            }
        }
    }

    private fun firebaseAuthWithGoogle(account: GoogleSignInAccount?) {
        showLoading("Đang xác thực với Google...")

        val credential = GoogleAuthProvider.getCredential(account?.idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val isNewUser = task.result?.additionalUserInfo?.isNewUser ?: false
                    if (isNewUser) {
                        createGoogleUserProfile()
                    } else {
                        checkUserStatusAndNavigate()
                    }
                } else {
                    hideLoading("Firebase auth failed: ${task.exception?.message}")
                }
            }
    }

    private fun createGoogleUserProfile() {
        val user = auth.currentUser
        if (user != null) {
            showLoading("Đang khởi tạo hồ sơ người dùng...")
            val deviceId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
            val deviceName = "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}"

            lifecycleScope.launch {
                val result = DeviceManager.createNewUserWithDevice(
                    this@LoginActivity,
                    user.uid,
                    user.email ?: "",
                    deviceId,
                    deviceName
                )
                when (result) {
                    is RegistrationResult.SUCCESS -> {
                        navigateToMain()
                    }
                    is RegistrationResult.DEVICE_LIMIT_REACHED -> {
                        hideLoading("Bạn đã đăng nhập trên ${result.max} thiết bị.")
                        auth.signOut()
                    }
                    is RegistrationResult.FAILURE -> {
                        hideLoading("Lỗi: ${result.message}")
                        auth.signOut()
                    }
                }
            }
        }
    }

    private fun checkUserStatusAndNavigate() {
        val user = auth.currentUser
        if (user != null) {
            showLoading("Đang kiểm tra trạng thái tài khoản...")
            user.reload().addOnCompleteListener { reloadTask ->
                if (reloadTask.isSuccessful) {
                    // Sau khi reload, kiểm tra lại email verified nếu không phải Google
                    val isGoogleUser = user.providerData.any { it.providerId == GoogleAuthProvider.PROVIDER_ID }
                    if (!isGoogleUser && !user.isEmailVerified) {
                        user.sendEmailVerification()
                        hideLoading("Tài khoản chưa xác thực email. Vui lòng kiểm tra hộp thư và xác nhận.")
                        auth.signOut()
                        loginBtn.visibility = View.VISIBLE
                        findViewById<TextView>(R.id.goToRegisterTextView).visibility = View.VISIBLE
                        loginBtn.isEnabled = true
                        return@addOnCompleteListener
                    }
                    // Tiếp tục kiểm tra thiết bị
                    val uid = user.uid
                    val deviceId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
                    val deviceName = "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}"

                    lifecycleScope.launch {
                        val isAuthorized = DeviceManager.isDeviceAuthorized(uid, deviceId)
                        if (!isAuthorized) {
                            showLoading("Đang đăng ký thiết bị...")
                            val result = DeviceManager.registerDeviceForUser(this@LoginActivity, uid, deviceId, deviceName)
                            when (result) {
                                is RegistrationResult.SUCCESS -> {
                                    proceedToFetchUserData(uid)
                                }
                                is RegistrationResult.DEVICE_LIMIT_REACHED -> {
                                    handleLogout("Bạn đã đăng nhập trên ${result.max} thiết bị.")
                                }
                                is RegistrationResult.FAILURE -> {
                                    handleLogout("Lỗi xác thực thiết bị: ${result.message}")
                                }
                            }
                        } else {
                            proceedToFetchUserData(uid)
                        }
                    }
                } else {
                    handleLogout("Tài khoản của bạn không khả dụng!")
                }
            }
        }
    }

    private suspend fun proceedToFetchUserData(uid: String) {
        showLoading("Đang tải dữ liệu...")
        val db = FirebaseFirestore.getInstance()
        val document = db.collection("users").document(uid).get().await()

        if (document != null && document.exists()) {
            navigateToMain()
        } else {
            val currentUser = auth.currentUser
            if (currentUser != null && currentUser.providerData.any { it.providerId == GoogleAuthProvider.PROVIDER_ID }) {
                createGoogleUserProfile()
            } else {
                handleLogout("Tài khoản không tồn tại trên hệ thống!")
            }
        }
    }

    private fun handleLogout(message: String) {
        auth.signOut()
        hideLoading(message)
        showLoginFields()
    }

    private fun showLoginFields() {
        loginBtn.visibility = View.VISIBLE
        loginBtn.isEnabled = true
        findViewById<TextView>(R.id.goToRegisterTextView).visibility = View.VISIBLE
    }

    private fun navigateToMain() {
        val intent = Intent(this, TGActivity::class.java)
        startActivity(intent)
        finish()
    }
}

private const val RC_SIGN_IN = 9001