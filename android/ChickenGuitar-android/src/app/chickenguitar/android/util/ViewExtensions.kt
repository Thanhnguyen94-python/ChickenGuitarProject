package app.chickenguitar.android.util

import android.annotation.SuppressLint
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.SoundEffectConstants
import android.view.View

/**
 * Tích hợp hiệu ứng nhấn hiện đại: Thu nhỏ + Rung phản hồi + Âm thanh click
 */
@SuppressLint("ClickableViewAccessibility")
fun View.addClickEffect() {
    // Đảm bảo View được phép phản hồi âm thanh và rung
    this.isHapticFeedbackEnabled = true
    this.isSoundEffectsEnabled = true

    this.setOnTouchListener { v, event ->
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                // 1. Hiệu ứng thị giác: Thu nhỏ nút 15%
                v.animate().scaleX(0.85f).scaleY(0.85f).setDuration(100).start()

                // 2. Hiệu ứng xúc giác: Rung phản hồi nhẹ (giống tiếng click bàn phím)
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)

                // 3. Hiệu ứng thính giác: Phát âm thanh click mặc định của hệ thống Android
                v.playSoundEffect(SoundEffectConstants.CLICK)
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                // Phục hồi lại kích thước ban đầu khi nhả tay ra
                v.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
            }
        }
        // Trả về false để không chiếm quyền xử lý sự kiện onClick cũ trong TGActivity
        false
    }
}