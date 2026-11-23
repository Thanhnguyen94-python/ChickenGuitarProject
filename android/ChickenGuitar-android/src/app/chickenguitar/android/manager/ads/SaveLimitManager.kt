package app.chickenguitar.android.manager.ads

import android.content.Context
import android.content.SharedPreferences
import app.chickenguitar.android.BuildConfig
import java.util.Calendar

class SaveLimitManager private constructor(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("save_limit", Context.MODE_PRIVATE)

    /**
     * BAN DEBUG BO GIOI HAN LUU (T42).
     *
     * Vi sao chi noi o debug: gioi han 3 lan luu moi ngay chan chinh viec kiem thu
     * (mot lan thu la het luot, phai doi sang ngay mai). Ban phat hanh PHAI giu
     * nguyen gioi han vi do la cho ban goi Premium.
     *
     * Vi sao dung BuildConfig.DEBUG chu khong dung mot co rieng: co bat tay la thu
     * phai NHO tat truoc khi xuat ban, va thu phai nho thi se co ngay quen roi lot
     * len Play. BuildConfig.DEBUG sinh ra tu loai ban dung, khong ai phai nho gi:
     * `assembleDebug`/`installDebug` -> true, `bundleRelease` -> false.
     */
    private val unlimitedSavesForDebugBuild = BuildConfig.DEBUG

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
        // Duong tranh cua ban debug (xem unlimitedSavesForDebugBuild o tren).
        // Khong xoa gi ben duoi: ban release van di tiep xuong doan dem cu.
        if (unlimitedSavesForDebugBuild) return true
        return getTodaySaveCount() < MAX_SAVES_PER_DAY
    }

    /** Tăng số lần lưu của ngày hôm nay (gọi khi lưu thành công) */
    fun incrementSaveCount() {
        // Ban debug khong ghi vao bo dem that, de so lan luu cua may chu du an
        // khong bi cac lan luu thu lam ban.
        if (unlimitedSavesForDebugBuild) return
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