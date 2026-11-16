package app.chickenguitar.android.activity

import android.content.Intent
import app.chickenguitar.android.R
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

/**
 * T30 buoc 1 - man hinh mo dau KHONG con la cong chan.
 *
 * Ban cu hoi `currentUser != null && isEmailVerified`, chua dat thi day sang
 * `LoginActivity`. Nghia la nguoi vua tai app tu CH Play phai: tao tai khoan ->
 * thoat app -> mo hop thu -> bam link xac minh -> quay lai, roi moi nhin thay
 * mot not nhac. Do la cho mat nguoi dung nang nhat cua san pham, va khong he
 * dem duoc vi ho chua kip tro thanh nguoi dung.
 *
 * Bay gio ai cung vao thang ban nhac. Dang nhap van con nguyen, chi bi doi khi
 * cham vao thu that su can danh tinh (mua goi, quan ly thiet bi) - xem
 * `PremiumFeatureManager.requireSignedInUser`.
 *
 * Viec dang ky thiet bi cho nguoi DA dang nhap da chuyen sang `TGActivity`:
 * ban cu chay coroutine do trong `lifecycleScope` cua chinh Activity nay trong
 * khi `finish()` duoc goi ca o cuoi ham lan trong tung nhanh - tac vu nen bi
 * huy giua chung tuy may nhanh hay cham. Dung kieu loi im lang.
 */
class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Giu 1 giay de logo kip hien. Khong con viec gi phai cho o day nua.
        Handler(Looper.getMainLooper()).postDelayed({
            openMainScreen()
        }, 1000)
    }

    private fun openMainScreen() {
        if (isFinishing || isDestroyed) {
            return
        }
        startActivity(Intent(this, TGActivity::class.java))
        finish()
    }
}
