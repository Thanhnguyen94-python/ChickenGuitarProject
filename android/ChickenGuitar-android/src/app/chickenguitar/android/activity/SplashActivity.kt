package app.chickenguitar.android.activity

import android.content.Intent
import app.chickenguitar.android.R
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import app.chickenguitar.android.repository.AuthRepository
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {

    private lateinit var authRepo: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        authRepo = AuthRepository(application)

        // Chờ 1 giây để splash hiển thị (tuỳ chọn, có thể bỏ)
        Handler(Looper.getMainLooper()).postDelayed({
            checkUserAndNavigate()
        }, 1000)
    }

    private fun checkUserAndNavigate() {
        val currentUser = authRepo.currentUser
        val isLoggedIn = currentUser != null && currentUser.isEmailVerified

        if (isLoggedIn) {
            val deviceId = android.provider.Settings.Secure.getString(contentResolver, android.provider.Settings.Secure.ANDROID_ID)
            val deviceName = android.os.Build.MODEL ?: "Unknown Device"

            // mục đích: nếu thiết bị bị chặn/không thể đăng ký thì signOut và đưa về Login
            lifecycleScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                val result = app.chickenguitar.android.manager.device.DeviceManager.registerDeviceForUser(
                    applicationContext, currentUser!!.uid, deviceId, deviceName
                )
                when (result) {
                    is app.chickenguitar.android.manager.device.RegistrationResult.SUCCESS -> {
                        // vào màn hình chính
                        startActivity(Intent(this@SplashActivity, TGActivity::class.java))
                        finish()
                    }
                    is app.chickenguitar.android.manager.device.RegistrationResult.DEVICE_LIMIT_REACHED,
                    is app.chickenguitar.android.manager.device.RegistrationResult.FAILURE -> {
                        // Nếu bị chặn vì thiết bị đã từng nhận trial hoặc bị disabled -> sign out và về login
                        authRepo.signOut()
                        startActivity(Intent(this@SplashActivity, LoginActivity::class.java))
                        finish()
                    }
                }
            }
        } else {
            // Chưa đăng nhập hoặc chưa xác thực -> vào màn hình login
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
        finish()
    }
}