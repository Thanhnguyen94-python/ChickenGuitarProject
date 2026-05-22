package app.chickenguitar.android.manager.ads

import android.content.Context
import android.content.SharedPreferences
import java.util.Calendar

class SaveLimitManager private constructor(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("save_limit", Context.MODE_PRIVATE)

    companion object {
        @Volatile
        private var instance: SaveLimitManager? = null
        private const val MAX_SAVES_PER_DAY = 3
        private const val KEY_LAST_DATE = "last_date"
        private const val KEY_TODAY_COUNT = "today_count"

        @JvmStatic
        fun getInstance(context: Context): SaveLimitManager {
            return instance ?: synchronized(this) {
                instance ?: SaveLimitManager(context.applicationContext).also { instance = it }
            }
        }
    }

    /** Kiểm tra ngày hiện tại, nếu khác ngày đã lưu thì reset bộ đếm */
    private fun resetIfNewDay() {
        val today = getTodayDate()
        val lastDate = prefs.getString(KEY_LAST_DATE, "")
        if (today != lastDate) {
            prefs.edit()
                .putString(KEY_LAST_DATE, today)
                .putInt(KEY_TODAY_COUNT, 0)
                .apply()
        }
    }

    /** Lấy số lần đã lưu trong ngày hôm nay */
    private fun getTodaySaveCount(): Int {
        resetIfNewDay()
        return prefs.getInt(KEY_TODAY_COUNT, 0)
    }

    /** Kiểm tra xem còn được lưu thêm trong ngày không */
    fun canSaveNonPremium(): Boolean {
        return getTodaySaveCount() < MAX_SAVES_PER_DAY
    }

    /** Tăng số lần lưu của ngày hôm nay (gọi khi lưu thành công) */
    fun incrementSaveCount() {
        val current = getTodaySaveCount()
        if (current < MAX_SAVES_PER_DAY) {
            prefs.edit().putInt(KEY_TODAY_COUNT, current + 1).apply()
        }
    }

    /** Reset hoàn toàn bộ đếm (khi người dùng nâng cấp Premium) */
    fun resetForPremium() {
        prefs.edit().putInt(KEY_TODAY_COUNT, 0).apply()
    }

    private fun getTodayDate(): String {
        val cal = Calendar.getInstance()
        return String.format("%04d%02d%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
    }
}