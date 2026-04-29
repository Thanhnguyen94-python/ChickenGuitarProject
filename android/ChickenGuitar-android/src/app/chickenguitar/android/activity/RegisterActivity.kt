package app.chickenguitar.android.activity

import android.annotation.SuppressLint
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import app.chickenguitar.android.R
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    
    private var isPasswordVisible = false
    private var isConfirmPasswordVisible = false
    private lateinit var registerProgressBar: ProgressBar
    private lateinit var statusTxt: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val emailEdit = findViewById<EditText>(R.id.emailRegisterEditText)
        val passwordEdit = findViewById<EditText>(R.id.passwordRegisterEditText)
        val confirmPasswordEdit = findViewById<EditText>(R.id.confirmPasswordEditText)
        val registerBtn = findViewById<Button>(R.id.registerButton)
        statusTxt = findViewById(R.id.statusRegisterTextView)
        registerProgressBar = findViewById(R.id.registerProgressBar)
        val backToLogin = findViewById<TextView>(R.id.backToLoginTextView)
        
        val togglePasswordMain = findViewById<ImageButton>(R.id.togglePasswordVisibilityMain)
        val toggleConfirmPassword = findViewById<ImageButton>(R.id.togglePasswordVisibility)

        // Xử lý ẩn hiện mật khẩu chính
        togglePasswordMain.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                passwordEdit.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                togglePasswordMain.setImageResource(R.drawable.eye_unhide_image)
            } else {
                passwordEdit.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                togglePasswordMain.setImageResource(R.drawable.eye_hide_image)
            }
            passwordEdit.setSelection(passwordEdit.text.length)
        }

        // Xử lý ẩn hiện mật khẩu xác nhận
        toggleConfirmPassword.setOnClickListener {
            isConfirmPasswordVisible = !isConfirmPasswordVisible
            if (isConfirmPasswordVisible) {
                confirmPasswordEdit.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                toggleConfirmPassword.setImageResource(R.drawable.eye_unhide_image)
            } else {
                confirmPasswordEdit.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                toggleConfirmPassword.setImageResource(R.drawable.eye_hide_image)
            }
            confirmPasswordEdit.setSelection(confirmPasswordEdit.text.length)
        }

        registerBtn.setOnClickListener {
            val email = emailEdit.text.toString().trim()
            val pass = passwordEdit.text.toString().trim()
            val confirmPass = confirmPasswordEdit.text.toString().trim()

            if (email.isNotEmpty() && pass.isNotEmpty() && confirmPass.isNotEmpty()) {
                if (pass == confirmPass) {
                    registerBtn.isEnabled = false
                    showLoading("Đang kiểm tra thiết bị...")
                    
                    checkDeviceAndRegister(email, pass, registerBtn)
                } else {
                    showError("Mật khẩu không khớp!")
                }
            } else {
                showError("Vui lòng nhập đầy đủ!")
            }
        }

        backToLogin.setOnClickListener {
            finish()
        }
    }

    private fun showLoading(message: String) {
        registerProgressBar.visibility = View.VISIBLE
        statusTxt.visibility = View.VISIBLE
        statusTxt.text = message
        statusTxt.setBackgroundResource(0)
        statusTxt.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray))
    }

    private fun showError(errorMessage: String) {
        registerProgressBar.visibility = View.GONE
        statusTxt.visibility = View.VISIBLE
        statusTxt.text = errorMessage
        statusTxt.setBackgroundResource(R.drawable.modern_error_bg)
        statusTxt.setTextColor(ContextCompat.getColor(this, R.color.dark_red))
    }

    // Kiểm tra thiết bị và đăng ký
    @SuppressLint("HardwareIds")
    private fun checkDeviceAndRegister(email: String, pass: String, btn: Button) {
        val deviceId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)

        lifecycleScope.launch {
            val canRegister = DeviceManager.canRegisterOnThisDevice(deviceId)
            if (!canRegister) {
                btn.isEnabled = true
                showError("Thiết bị này đã được sử dụng để đăng ký dùng thử trước đây.")
                Toast.makeText(this@RegisterActivity, "Mỗi thiết bị chỉ được đăng ký dùng thử một lần!", Toast.LENGTH_LONG).show()
                return@launch
            }
            showLoading("Thiết bị hợp lệ. Đang tạo tài khoản...")
            performFirebaseRegistration(email, pass, deviceId, btn)
        }
    }

    private fun performFirebaseRegistration(email: String, pass: String, deviceId: String, btn: Button) {
        auth.createUserWithEmailAndPassword(email, pass)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    showLoading("Đang hoàn tất hồ sơ...")
                    saveUserAndDevice(email, deviceId, btn)
                } else {
                    btn.isEnabled = true
                    showError("Lỗi Đăng ký: ${task.exception?.message}")
                }
            }
    }

    private fun saveUserAndDevice(email: String, deviceId: String, btn: Button) {
        val uid = auth.currentUser?.uid ?: return
        val deviceName = "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}"
        val currentTime = System.currentTimeMillis()

        val userData = hashMapOf(
            "email" to email,
            "startDate" to FieldValue.serverTimestamp(),
            "isPremium" to false,
            "devices" to listOf(
                mapOf(
                    "deviceId" to deviceId,
                    "name" to deviceName,
                    "lastActive" to currentTime
                )
            )
        )

        // 2. Lưu thông tin Device (Chỉ để đánh dấu máy này đã dùng rồi)
        val deviceData = hashMapOf(
            "registeredEmail" to email,
            "status" to "registered" 
        )

        val batch = db.batch()
        batch.set(db.collection("users").document(uid), userData)
        batch.set(db.collection("device_trials").document(deviceId), deviceData)

        batch.commit()
            .addOnSuccessListener {
                Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_LONG).show()
                auth.signOut()
                finish()
            }
            .addOnFailureListener { e ->
                btn.isEnabled = true
                showError("Lỗi lưu dữ liệu: ${e.message}")
            }
    }
}
