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

class TGLayoutManager(private val activity: TGActivity) {

    private var isHorizontal: Boolean = false
    private lateinit var toggleButton: ImageButton
    private val mainHandler = Handler(Looper.getMainLooper())

    private val prefs by lazy {
        activity.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    }

    fun initialize() {
        toggleButton = activity.findViewById(R.id.action_toggle_layout)
        isHorizontal = prefs.getBoolean("layout_horizontal", false)

        updateIcon()
        applyInitialLayout()
        toggleButton.setOnClickListener { toggle() }
    }

    private fun applyInitialLayout() {
        val context = activity.findContext()
        val controller = TGSongViewController.getInstance(context)
        val currentStyle = controller.layout.style

        val initialLayout = if (isHorizontal) {
            TGLayoutHorizontal(controller, currentStyle)
        } else {
            TGLayoutVertical(controller, currentStyle)
        }

        val songView = controller.songView
        songView?.let {
            initialLayout.loadStyles(it.defaultScale)
        }

        controller.setLayout(initialLayout)
        controller.setHorizontalScrollEnabled(isHorizontal)
        controller.resetScroll()
        controller.getCaret().setChanges(true)
        controller.updateTablature()
        controller.layoutPainter.refreshBuffer()  // ⭐ Xóa cache vẽ cũ

        forceRedraw(controller, songView)
    }

    private fun toggle() {
        val context = activity.findContext()
        val controller = TGSongViewController.getInstance(context)
        val currentStyle = controller.layout.style
        val songView = controller.songView ?: return

        val newLayout = if (isHorizontal) {
            isHorizontal = false
            TGLayoutVertical(controller, currentStyle)
        } else {
            isHorizontal = true
            TGLayoutHorizontal(controller, currentStyle)
        }

        newLayout.loadStyles(songView.defaultScale)

        controller.setLayout(newLayout)
        controller.setHorizontalScrollEnabled(isHorizontal)
        controller.resetScroll()
        controller.getCaret().setChanges(true)

        songView.recycleBuffer()
        songView.requestLayout()

        controller.updateTablature()
        controller.layoutPainter.refreshBuffer()  // ⭐ Xóa cache

        forceRedraw(controller, songView)

        prefs.edit().putBoolean("layout_horizontal", isHorizontal).apply()
        updateIcon()
    }

    private fun forceRedraw(controller: TGSongViewController, songView: View?) {
        if (songView == null) return

        // Hàm redraw mạnh
        fun redrawNow() {
            controller.redraw()
            songView.invalidate()
            activity.window.decorView.findViewById<View>(android.R.id.content)?.invalidate()
        }

        // Redraw ngay lập tức
        redrawNow()

        // Redraw nhiều lần trong 200ms để đảm bảo trên mọi refresh rate
        val delays = longArrayOf(16, 33, 66, 100, 150, 200)
        for (delay in delays) {
            mainHandler.postDelayed({ redrawNow() }, delay)
        }
    }

    private fun updateIcon() {
        val resId = if (isHorizontal) {
            R.drawable.cg_split_horizontal
        } else {
            R.drawable.cg_split_vertical
        }
        toggleButton.setImageResource(resId)
    }
}