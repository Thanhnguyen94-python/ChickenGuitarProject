package app.chickenguitar.android.activity

/**
 * Interface định nghĩa trình xử lý kết quả yêu cầu quyền (Permission Result).
 */
interface TGActivityPermissionResultHandler {

    /**
     * Được gọi khi hệ thống trả về kết quả yêu cầu quyền từ người dùng.
     * @param permissions Danh sách các quyền được yêu cầu.
     * @param grantResults Kết quả cấp quyền tương ứng (GRANTED hoặc DENIED).
     */
    fun onRequestPermissionsResult(permissions: Array<String>, grantResults: IntArray)
}
