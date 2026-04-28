package app.chickenguitar.android.activity

import app.chickenguitar.util.TGContext
import app.chickenguitar.util.singleton.TGSingletonFactory
import app.chickenguitar.util.singleton.TGSingletonUtil

/**
 * Lớp điều khiển Activity chính của ứng dụng.
 * Sử dụng mô hình Singleton để quản lý instance duy nhất trong ứng dụng.
 */
class TGActivityController {

    // Tham chiếu đến Activity hiện tại
    var activity: TGActivity? = null

    companion object {
        /**
         * Lấy instance duy nhất của TGActivityController.
         * @param context Ngữ cảnh ứng dụng.
         * @return Instance của TGActivityController.
         */
        @JvmStatic
        fun getInstance(context: TGContext): TGActivityController {
            return TGSingletonUtil.getInstance(context, TGActivityController::class.java.name, object : TGSingletonFactory<TGActivityController> {
                override fun createInstance(context: TGContext): TGActivityController {
                    return TGActivityController()
                }
            })
        }
    }
}
