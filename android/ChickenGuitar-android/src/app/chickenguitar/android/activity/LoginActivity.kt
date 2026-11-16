package app.chickenguitar.android.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import androidx.core.widget.addTextChangedListener
import app.chickenguitar.android.databinding.ActivityLoginBinding
import app.chickenguitar.android.R
import app.chickenguitar.android.viewmodel.LoginViewModel
import app.chickenguitar.android.viewmodel.LoginUiEvent
import app.chickenguitar.android.manager.ads.AdManager
import app.chickenguitar.android.manager.billing.RevenueCatManager

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()
    private lateinit var adManager: AdManager


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeState()
        observeEvents()
        adManager = AdManager.getInstance(this)
        adManager.loadBanner(findViewById(R.id.adContainer))
    }

    private fun setupUI() {
        binding.emailEditText.setText(viewModel.uiState.value.email)
        binding.passwordEditText.setText(viewModel.uiState.value.password)

        binding.emailEditText.addTextChangedListener { text ->
            viewModel.updateEmail(text?.toString() ?: "")
        }
        binding.passwordEditText.addTextChangedListener { text ->
            viewModel.updatePassword(text?.toString() ?: "")
        }

        binding.loginButton.setOnClickListener {
            viewModel.loginWithEmail()
        }

        binding.googleSignInButton.setOnClickListener {
            startActivityForResult(viewModel.getGoogleSignInIntent(), RC_GOOGLE_SIGN_IN)
        }

        binding.goToRegisterTextView.setOnClickListener {
            viewModel.navigateToRegister()
        }

        // T30: duong ra khong can tai khoan. Dang nhap van o day nguyen ven - cai
        // bi go la CAI CONG, khong phai tinh nang.
        binding.continueAsGuestButton.setOnClickListener {
            startActivity(Intent(this, TGActivity::class.java))
            finish()
        }

        // Thêm xử lý "Quên mật khẩu?" -> hiển thị dialog nhập email
        // mục đích: cho phép user gửi yêu cầu đặt lại mật khẩu
        binding.forgotPasswordTextView.setOnClickListener {
            val prefill = binding.emailEditText.text?.toString() ?: ""
            val input = android.widget.EditText(this)
            input.setText(prefill)
            input.inputType = android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS

            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle(getString(R.string.forgot_password_title))
                .setMessage(getString(R.string.forgot_password_message))
                .setView(input)
                .setPositiveButton(getString(R.string.forgot_password_button_send)) { _, _ ->
                    val email = input.text?.toString() ?: ""
                    viewModel.requestPasswordReset(email)
                }
                .setNegativeButton(getString(R.string.global_button_cancel), null)
                .show()
        }
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    // Password visibility được xử lý tự động bởi TextInputLayout trong XML
                    
                    binding.loginProgressBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE
                    binding.loginButton.isEnabled = !state.isLoading
                    binding.googleSignInButton.isEnabled = !state.isLoading

                    if (state.errorMessage != null) {
                        binding.statusTextView.text = state.errorMessage
                        binding.statusTextView.visibility = View.VISIBLE
                    } else {
                        binding.statusTextView.visibility = View.GONE
                    }
                }
            }
        }
    }

    private fun observeEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                viewModel.event.collect { event ->
                    when (event) {
                        is LoginUiEvent.ShowToast -> Toast.makeText(this@LoginActivity, event.message, Toast.LENGTH_LONG).show()
                        LoginUiEvent.NavigateToMain -> {
                            val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
                            if (user != null) {
                                val deviceId = android.provider.Settings.Secure.getString(contentResolver, android.provider.Settings.Secure.ANDROID_ID)
                                val deviceName = android.os.Build.MODEL ?: "Unknown Device"

                                lifecycleScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                    app.chickenguitar.android.manager.device.DeviceManager.registerDeviceForUser(
                                        applicationContext, user.uid, deviceId, deviceName
                                    )
                                }

                                // Link Firebase UID with RevenueCat so purchases are correctly
                                // attributed to this user. Without this, RevenueCat runs anonymously
                                // and rejects purchases with "configuration" errors.
                                RevenueCatManager.logIn(user.uid)
                            }
                            // Chuyển sang màn hình chính của ứng dụng
                            val intent = Intent(this@LoginActivity, TGActivity::class.java)
                            startActivity(intent)
                            finish()
                        }
                        LoginUiEvent.NavigateToRegister -> {
                            startActivity(Intent(this@LoginActivity, RegisterActivity::class.java))
                        }
                    }
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == RC_GOOGLE_SIGN_IN) {
            viewModel.handleGoogleSignInIntent(data)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Phai goi, neu khong AdManager se giu mai Activity nay va man hinh
        // soan nhac se dung nham Activity da bi huy.
        if (::adManager.isInitialized) {
            adManager.onDestroy()
        }
    }

    companion object {
        private const val RC_GOOGLE_SIGN_IN = 9001
    }
}
