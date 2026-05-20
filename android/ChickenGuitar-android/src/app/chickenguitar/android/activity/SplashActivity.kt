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

        val intent = if (isLoggedIn) {
            val deviceId = android.provider.Settings.Secure.getString(contentResolver, android.provider.Settings.Secure.ANDROID_ID)
            val deviceName = android.os.Build.MODEL ?: "Unknown Device"

            // Sử dụng lifecycleScope của AppCompatActivity để chạy Coroutine ngầm
            lifecycleScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                app.chickenguitar.android.manager.device.DeviceManager.registerDeviceForUser(
                    applicationContext, currentUser!!.uid, deviceId, deviceName
                )
            }
            // Đã đăng nhập và xác thực email -> vào màn hình chính
            Intent(this, TGActivity::class.java)
        } else {
            // Chưa đăng nhập hoặc chưa xác thực -> vào màn hình login
            Intent(this, LoginActivity::class.java)
        }
        startActivity(intent)
        finish()
    }
}