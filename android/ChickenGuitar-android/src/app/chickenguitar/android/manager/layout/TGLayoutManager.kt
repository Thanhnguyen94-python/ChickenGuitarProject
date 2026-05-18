package app.chickenguitar.android.manager.layout

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageButton
import app.chickenguitar.android.R
import app.chickenguitar.android.activity.TGActivity
import app.chickenguitar.android.view.tablature.TGSongViewController
import app.chickenguitar.graphics.control.TGLayoutHorizontal
import app.chickenguitar.graphics.control.TGLayoutVertical

/**
 * Quản lý việc chuyển đổi giữa chế độ hiển thị dọc (Vertical) và ngang (Horizontal)
 * cho khuông nhạc (tablature).
 */
class TGLayoutManager(private val activity: TGActivity) {

    private var isHorizontal: Boolean = false
    private lateinit var toggleButton: ImageButton

    // Dùng delegated property để truy cập SharedPreferences một cách lazy
    private val prefs by lazy {
        activity.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    }

    /**
     * Gọi trong onCreate() của Activity sau khi setContentView.
     * Tìm nút toggle, đọc trạng thái đã lưu, áp dụng layout ban đầu và gán sự kiện click.
     */
    fun initialize() {
        toggleButton = activity.findViewById(R.id.action_toggle_layout)
        isHorizontal = prefs.getBoolean("layout_horizontal", false)

        updateIcon()
        applyInitialLayout()
        toggleButton.setOnClickListener { toggle() }
    }

    /**
     * Áp dụng layout ban đầu dựa trên giá trị isHorizontal.
     * Được gọi khi khởi tạo và khi cần reset layout.
     */
    private fun applyInitialLayout() {
        val context = activity.findContext()
        val controller = TGSongViewController.getInstance(context)
        val currentStyle = controller.layout.style

        val initialLayout = if (isHorizontal) {
            TGLayoutHorizontal(controller, currentStyle)
        } else {
            TGLayoutVertical(controller, currentStyle)
        }

        controller.setLayout(initialLayout)
        controller.setHorizontalScrollEnabled(isHorizontal)
        controller.updateTablature()
        controller.redraw()
    }

    /**
     * Cập nhật icon trên toolbar dựa vào chế độ hiện tại.
     */
    private fun updateIcon() {
        val resId = if (isHorizontal) {
            R.drawable.cg_split_horizontal
        } else {
            R.drawable.cg_split_vertical
        }
        toggleButton.setImageResource(resId)
    }

    /**
     * Chuyển đổi giữa chế độ ngang và dọc.
     * Lưu trạng thái, cập nhật giao diện, và force vẽ lại để tránh hiện tượng treo layout.
     */
    private fun toggle() {
        val context = activity.findContext()
        val controller = TGSongViewController.getInstance(context)
        val currentStyle = controller.layout.style

        // Đảo trạng thái và tạo layout mới
        val newLayout = if (isHorizontal) {
            isHorizontal = false
            TGLayoutVertical(controller, currentStyle)
        } else {
            isHorizontal = true
            TGLayoutHorizontal(controller, currentStyle)
        }

        controller.setLayout(newLayout)
        controller.setHorizontalScrollEnabled(isHorizontal)
        controller.updateTablature()
        controller.redraw()

        // Delay nhẹ để đảm bảo layout được vẽ lại hoàn toàn
        Handler(Looper.getMainLooper()).postDelayed({
            controller.redraw()
            // Force invalidate toàn bộ root view
            activity.window.decorView.findViewById<View>(android.R.id.content)?.invalidate()
        }, 30)

        // Lưu trạng thái
        prefs.edit().putBoolean("layout_horizontal", isHorizontal).apply()
        updateIcon()
    }
}