package app.chickenguitar.android.activity

import androidx.appcompat.app.ActionBar

/**
 * Lớp điều khiển ActionBar cho TGActivity.
 * Quản lý các hiển thị như tiêu đề, logo, nút quay lại (HomeAsUp).
 */
class TGActivityActionBarController(private val activity: TGActivity) {

    /**
     * Lấy đối tượng ActionBar từ Activity hiện tại.
     * @return ActionBar hoặc null nếu không có.
     */
    val actionBar: ActionBar?
        get() = activity.supportActionBar

    /**
     * Bật hoặc tắt nút Home (biểu tượng ứng dụng trên thanh công cụ).
     */
    fun setHomeButtonEnabled(enabled: Boolean) {
        actionBar?.setHomeButtonEnabled(enabled)
    }

    /**
     * Hiển thị hoặc ẩn nút quay lại (hình mũi tên) trên ActionBar.
     */
    fun setDisplayHomeAsUpEnabled(showHomeAsUp: Boolean) {
        actionBar?.setDisplayHomeAsUpEnabled(showHomeAsUp)
    }

    /**
     * Hiển thị hoặc ẩn tiêu đề trên ActionBar.
     */
    fun setDisplayShowTitleEnabled(showTitle: Boolean) {
        actionBar?.setDisplayShowTitleEnabled(showTitle)
    }

    /**
     * Hiển thị hoặc ẩn biểu tượng Home.
     */
    fun setDisplayShowHomeEnabled(showHome: Boolean) {
        actionBar?.setDisplayShowHomeEnabled(showHome)
    }

    /**
     * Cho phép hoặc không cho phép sử dụng logo thay vì icon.
     */
    fun setDisplayUseLogoEnabled(useLogo: Boolean) {
        actionBar?.setDisplayUseLogoEnabled(useLogo)
    }

    /**
     * Thiết lập logo cho ActionBar từ Resource ID.
     */
    fun setLogo(resId: Int) {
        actionBar?.setLogo(resId)
    }

    /**
     * Thiết lập tiêu đề cho ActionBar từ Resource ID.
     */
    fun setTitle(resId: Int) {
        actionBar?.setTitle(resId)
    }

    /**
     * Thiết lập tiêu đề cho ActionBar từ một chuỗi văn bản.
     */
    fun setTitle(title: CharSequence?) {
        actionBar?.setTitle(title)
    }
}
