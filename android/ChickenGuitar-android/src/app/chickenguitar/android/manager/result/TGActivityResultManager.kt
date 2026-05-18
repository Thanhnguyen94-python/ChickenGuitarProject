package app.chickenguitar.android.manager.result

import android.content.Intent
import app.chickenguitar.android.activity.TGActivityResultHandler
import java.util.ArrayList
import java.util.HashMap

/**
 * Lớp quản lý kết quả trả về từ Activity (ActivityResult Manager).
 * Giúp đăng ký và điều phối các trình xử lý (handlers) dựa trên mã yêu cầu (requestCode).
 */
class TGActivityResultManager {

    private var requestCode: Int = 0
    private val handlers: MutableMap<Int, MutableList<TGActivityResultHandler>>

    init {
        this.handlers = HashMap<Int, MutableList<TGActivityResultHandler>>()
    }

    /**
     * Khởi tạo trình quản lý, đặt mã yêu cầu về 1 và xóa sạch các trình xử lý cũ.
     */
    fun initialize() {
        this.requestCode = 1
        this.handlers.clear()
    }

    /**
     * Tạo một mã yêu cầu mới và tăng giá trị đếm.
     * Được đồng bộ hóa (synchronized) để đảm bảo an toàn trong môi trường đa luồng.
     */
    fun createRequestCode(): Int {
        synchronized(this) {
            return this.requestCode++
        }
    }

    /**
     * Lấy danh sách các trình xử lý cho một mã yêu cầu cụ thể.
     * Nếu chưa tồn tại, một danh sách mới sẽ được tạo.
     */
    fun getHandlers(requestCode: Int): MutableList<TGActivityResultHandler> {
        return this.handlers.getOrPut(requestCode) { ArrayList<TGActivityResultHandler>() }
    }

    /**
     * Thêm một trình xử lý cho mã yêu cầu cụ thể.
     */
    fun addHandler(requestCode: Int, handler: TGActivityResultHandler) {
        val handlersList = this.getHandlers(requestCode)
        if (!handlersList.contains(handler)) {
            handlersList.add(handler)
        }
    }

    /**
     * Xóa một trình xử lý cho mã yêu cầu cụ thể.
     */
    fun removeHandler(requestCode: Int, handler: TGActivityResultHandler) {
        val handlersList = this.getHandlers(requestCode)
        if (handlersList.contains(handler)) {
            handlersList.remove(handler)
        }
    }

    /**
     * Được gọi khi có kết quả trả về từ Activity.
     * Nó sẽ tìm các trình xử lý tương ứng với requestCode và thực thi chúng.
     */
    fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        // Tạo bản sao danh sách để tránh lỗi ConcurrentModificationException khi xử lý
        val handlersList = ArrayList(this.getHandlers(requestCode))
        for (handler in handlersList) {
            handler.onActivityResult(resultCode, data)
        }
    }
}