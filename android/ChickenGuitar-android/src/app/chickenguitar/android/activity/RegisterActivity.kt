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
                showError(getString(R.string.register_device_already_used))
                Toast.makeText(this@RegisterActivity, getString(R.string.register_device_one_time), Toast.LENGTH_LONG).show()
                return@launch
            }
            showLoading(getString(R.string.register_device_valid_creating_account))
            performFirebaseRegistration(email, pass, deviceId, btn)
        }
    }

    private fun performFirebaseRegistration(email: String, pass: String, deviceId: String, btn: Button) {
        auth.createUserWithEmailAndPassword(email, pass)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    if (user != null) {
                        showLoading(getString(R.string.register_sending_verification_email))
                        user.sendEmailVerification()
                            .addOnSuccessListener {
                                showLoading(getString(R.string.register_verification_email_sent))
                                saveUserAndDevice(email, deviceId, btn)
                            }
                            .addOnFailureListener { e ->
                                btn.isEnabled = true
                                showError(getString(R.string.register_cannot_send_email, e.message ?: ""))
                            }
                    } else {
                        btn.isEnabled = true
                        showError(getString(R.string.register_cannot_get_user_info))
                    }
                } else {
                    btn.isEnabled = true
                    showError(getString(R.string.register_error_prefix, task.exception?.message ?: ""))
                }
            }
    }

    private fun saveUserAndDevice(email: String, deviceId: String, btn: Button) {
        val uid = auth.currentUser?.uid ?: run {
            btn.isEnabled = true
            showError(getString(R.string.register_uid_not_found))
            return
        }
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

        val deviceData = hashMapOf(
            "registeredEmail" to email,
            "status" to "registered"
        )

        val batch = db.batch()
        batch.set(db.collection("users").document(uid), userData)
        batch.set(db.collection("device_trials").document(deviceId), deviceData)

        batch.commit()
            .addOnSuccessListener {
                Toast.makeText(this, getString(R.string.register_success_verify_email), Toast.LENGTH_LONG).show()
                auth.signOut()
                finish()
            }
            .addOnFailureListener { e ->
                btn.isEnabled = true
                showError(getString(R.string.register_save_data_error, e.message ?: ""))
                auth.signOut()
            }
    }
}
