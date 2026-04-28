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

class LoginActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var passwordEdit: EditText
    private lateinit var togglePassword: ImageButton
    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // TODO bỏ qua đăng nhập tạm thời
        navigateToMain()
        return
        ///// kết thúc TODO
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
