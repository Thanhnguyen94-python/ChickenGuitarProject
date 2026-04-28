package app.chickenguitar.android.activity

import android.content.pm.PackageManager
import android.os.AsyncTask
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import app.chickenguitar.android.action.impl.gui.TGOpenDialogAction
import app.chickenguitar.android.action.impl.gui.TGRequestPermissionsAction
import app.chickenguitar.editor.action.TGActionProcessor

/**
 * Lớp xử lý yêu cầu quyền (Permission Request) cho Activity.
 * Quản lý việc kiểm tra quyền, hiển thị hộp thoại giải thích và thực hiện hành động sau khi được cấp/từ chối quyền.
 */
class TGActivityPermissionRequest(
    private val activity: TGActivity,
    private val permissions: Array<String>,
    private val permissionRationale: String?,
    private val onPermissionGranted: Runnable?,
    private val onPermissionDenied: Runnable?
) {
    private val resultHandler: TGActivityPermissionResultHandler
    private val requestCode: Int = this.activity.permissionResultManager.createRequestCode()

    init {
        this.resultHandler = createPermissionRequestResultHandler()
    }

    /**
     * Thêm trình xử lý kết quả vào quản lý kết quả của Activity.
     */
    private fun addResultHandlers() {
        this.activity.permissionResultManager.addHandler(this.requestCode, this.resultHandler)
    }

    /**
     * Xóa trình xử lý kết quả.
     */
    private fun removeResultHandlers() {
        this.activity.permissionResultManager.removeHandler(this.requestCode, this.resultHandler)
    }

    /**
     * Bắt đầu tiến trình kiểm tra và yêu cầu quyền.
     */
    fun process() {
        this.addResultHandlers()
        CheckPermissionsTask(false).execute()
    }

    private fun handlePermissionGranted() {
        this.removeResultHandlers()
        this.onPermissionGranted?.let {
            createThreadRunnable(it).run()
        }
    }

    private fun handlePermissionDenied() {
        this.removeResultHandlers()
        this.onPermissionDenied?.let {
            createThreadRunnable(it).run()
        }
    }

    /**
     * Kiểm tra danh sách các quyền xem đã được cấp chưa.
     */
    private fun checkPermissions(ignoreRationale: Boolean) {
        val missingPermissions = mutableListOf<String>()
        for (permission in this.permissions) {
            if (ContextCompat.checkSelfPermission(this.activity, permission) != PackageManager.PERMISSION_GRANTED) {
                missingPermissions.add(permission)
            }
        }

        if (missingPermissions.isEmpty()) {
            this.handlePermissionGranted()
        } else {
            val requiredPermissions = missingPermissions.toTypedArray()
            if (ignoreRationale || !this.isShowingRequestPermissionRationale(requiredPermissions)) {
                this.callRequestPermissions(requiredPermissions)
            }
        }
    }

    /**
     * Xử lý kết quả trả về sau khi người dùng tương tác với hộp thoại xin quyền của hệ thống.
     */
    private fun processPermissionRequestResult(permissions: Array<String>, grantResults: IntArray) {
        var permissionsGranted = true
        for (grantResult in grantResults) {
            if (grantResult != PackageManager.PERMISSION_GRANTED) {
                permissionsGranted = false
            }
        }

        if (permissionsGranted) {
            this.handlePermissionGranted()
        } else if (!this.isShowingRequestPermissionRationale(permissions)) {
            this.handlePermissionDenied()
        }
    }

    /**
     * Kiểm tra xem có cần hiển thị giải thích tại sao ứng dụng cần quyền này không.
     */
    private fun isShowingRequestPermissionRationale(permissions: Array<out String>): Boolean {
        if (this.permissionRationale != null) {
            for (permission in permissions) {
                if (ActivityCompat.shouldShowRequestPermissionRationale(this.activity, permission)) {
                    showRequestPermissionRationale()
                    return true
                }
            }
        }
        return false
    }

    /**
     * Thực hiện hành động yêu cầu quyền thông qua ActionProcessor.
     */
    private fun callRequestPermissions(requiredPermissions: Array<String>) {
        val tgActionProcessor = TGActionProcessor(this.activity.findContext(), TGRequestPermissionsAction.NAME)
        tgActionProcessor.setAttribute(TGRequestPermissionsAction.ATTRIBUTE_ACTIVITY, this.activity)
        tgActionProcessor.setAttribute(TGRequestPermissionsAction.ATTRIBUTE_PERMISSIONS, requiredPermissions)
        tgActionProcessor.setAttribute(TGRequestPermissionsAction.ATTRIBUTE_REQUEST_CODE, this.requestCode)
        tgActionProcessor.process()
    }

    /**
     * Hiển thị hộp thoại xác nhận giải thích lý do cần quyền.
     */
    private fun showRequestPermissionRationale() {
        val tgActionProcessor = TGActionProcessor(this.activity.findContext(), TGOpenDialogAction.NAME)
        tgActionProcessor.setAttribute(TGOpenDialogAction.ATTRIBUTE_DIALOG_CONTROLLER, app.chickenguitar.android.view.dialog.confirm.TGConfirmDialogController())
        tgActionProcessor.setAttribute(TGOpenDialogAction.ATTRIBUTE_DIALOG_ACTIVITY, this.activity)
        tgActionProcessor.setAttribute(app.chickenguitar.android.view.dialog.confirm.TGConfirmDialogController.ATTRIBUTE_MESSAGE, this.permissionRationale)
        tgActionProcessor.setAttribute(app.chickenguitar.android.view.dialog.confirm.TGConfirmDialogController.ATTRIBUTE_RUNNABLE, Runnable {
            CheckPermissionsTask(true).execute()
        })
        tgActionProcessor.setAttribute(app.chickenguitar.android.view.dialog.confirm.TGConfirmDialogController.ATTRIBUTE_CANCEL_RUNNABLE, Runnable {
            handlePermissionDenied()
        })
        tgActionProcessor.process()
    }

    /**
     * Tạo một Runnable để chạy nhiệm vụ trên một luồng mới.
     */
    private fun createThreadRunnable(target: Runnable): Runnable {
        return Runnable {
            Thread(target).start()
        }
    }

    /**
     * Lớp AsyncTask để kiểm tra quyền ở luồng nền.
     */
    private inner class CheckPermissionsTask(private val ignoreRationale: Boolean) : AsyncTask<Void, Void, Void>() {
        override fun doInBackground(vararg params: Void?): Void? {
            checkPermissions(ignoreRationale)
            return null
        }
    }

    /**
     * Tạo trình xử lý kết quả quyền.
     */
    private fun createPermissionRequestResultHandler(): TGActivityPermissionResultHandler {
        return object : TGActivityPermissionResultHandler {
            override fun onRequestPermissionsResult(permissions: Array<String>, grantResults: IntArray) {
                processPermissionRequestResult(permissions, grantResults)
            }
        }
    }
}
