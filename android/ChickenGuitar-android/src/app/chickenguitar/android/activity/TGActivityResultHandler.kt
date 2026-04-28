package app.chickenguitar.android.activity

import android.content.Intent

/**
 * Interface định nghĩa trình xử lý kết quả trả về từ một Activity (ActivityResult).
 */
interface TGActivityResultHandler {

    /**
     * Được gọi khi một Activity con kết thúc và trả về kết quả.
     * @param resultCode Mã kết quả (ví dụ: RESULT_OK, RESULT_CANCELED).
     * @param data Dữ liệu đi kèm trong Intent (nếu có).
     */
    fun onActivityResult(resultCode: Int, data: Intent?)
}
