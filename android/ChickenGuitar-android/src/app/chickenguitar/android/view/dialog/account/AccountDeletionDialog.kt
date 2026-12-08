package app.chickenguitar.android.view.dialog.account

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import app.chickenguitar.android.R
import app.chickenguitar.android.activity.TGActivity
import app.chickenguitar.android.manager.account.AccountDeletionManager
import app.chickenguitar.android.repository.AuthRepository
import app.chickenguitar.android.view.util.TGDialogUIUtils
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch

/**
 * Hop "Xoa tai khoan" trong the Tai khoan cua ngan truot.
 *
 * ================= VI SAO DANG NHAP LAI NGAY TAI DAY =================
 * `FirebaseUser.delete()` nem `FirebaseAuthRecentLoginRequiredException` khi lan
 * dang nhap gan nhat da cu (cho 5 phut). Trong 47 tai khoan that, 40 dang nhap
 * bang Google, nen day la duong di THUONG GAP, khong phai truong hop hiem.
 *
 * Co hai cach xu ly. Cach khong chon: dang xuat, mo `LoginActivity` kem mot co
 * trong Intent, roi sau khi dang nhap thanh cong thi hien lai hop xac nhan. Cach
 * do hong o ba cho:
 *   1. Phai dang XUAT truoc khi dang NHAP lai, nen neu nguoi dung bo giua duong
 *      ho mat phien ma khong xoa duoc gi - vua mat vua khong duoc viec.
 *   2. Co nam trong Intent khong song qua viec he dieu hanh huy tien trinh, nen
 *      "quay ve hien lai hop xac nhan" khong chac chan.
 *   3. Co them mot duong vao `LoginActivity` chi de phuc vu viec xoa, tuc la mot
 *      man hinh von da phuc tap nay phai mang thong tin cua mot viec khac.
 *
 * Cach chon: dang nhap lai NGAY TAI CHO. `DialogFragment` tu dang ky mot
 * `ActivityResultLauncher`, tu mo man chon tai khoan Google, va tu goi
 * `user.reauthenticate(credential)`. Nguoi dung khong roi khoi app, khong bi dang
 * xuat, va khoang cach giua luc chung minh danh tinh va luc `user.delete()` chay
 * chi vai giay.
 *
 * ============== VI SAO DANG NHAP LAI TRUOC KHI XOA GI CA ==============
 * Dang nhap lai chay TRUOC buoc dau tien cua `AccountDeletionManager`, khong phai
 * sau khi bi tu choi. Ly do: Firestore bi xoa truoc, Auth xoa sau. Neu de
 * `user.delete()` that bai o cuoi thi du lieu Firestore da bien mat trong khi tai
 * khoan dang nhap van con - dung cai trang thai nua voi phai tranh. Dang nhap lai
 * truoc thi den luc goi `delete()` ta da biet no se chay duoc.
 *
 * Ngoai le: tai khoan khong co Google lan mat khau (truong hop khong co trong du
 * lieu that nhung van co the xay ra) thi khong co cach nao dang nhap lai tai cho.
 * Voi chung ta xoa luon, va `AccountDeletionManager` van bat ngoai le do lam luoi
 * an toan, bao `ReauthRequired` ra ngoai thay vi bao thanh cong gia.
 */
class AccountDeletionDialog : DialogFragment() {

	private lateinit var manager: AccountDeletionManager
	private lateinit var authRepository: AuthRepository

	private lateinit var confirmButton: Button
	private lateinit var keepButton: Button
	private lateinit var passwordContainer: LinearLayout
	private lateinit var passwordInput: EditText
	private lateinit var statusContainer: LinearLayout
	private lateinit var statusText: TextView
	private lateinit var progressBar: ProgressBar

	private var busy = false

	private lateinit var googleReauthLauncher: ActivityResultLauncher<Intent>

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		manager = AccountDeletionManager(requireContext().applicationContext)
		authRepository = AuthRepository(requireContext().applicationContext)

		googleReauthLauncher = registerForActivityResult(
			ActivityResultContracts.StartActivityForResult()
		) { result ->
			val idToken = try {
				GoogleSignIn.getSignedInAccountFromIntent(result.data).result?.idToken
			} catch (e: Throwable) {
				Log.w(TAG, "Google re-auth returned no account", e)
				null
			}
			if (idToken == null) {
				// Nguoi dung bam Back, hoac Google khong tra ve token. Chua xoa gi.
				setIdle(getString(R.string.delete_account_reauth_cancelled))
				return@registerForActivityResult
			}
			reauthenticateThenDelete(GoogleAuthProvider.getCredential(idToken, null))
		}
	}

	override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
		val view = LayoutInflater.from(requireActivity())
			.inflate(R.layout.dialog_delete_account_confirmation, null)

		confirmButton = view.findViewById(R.id.btn_delete_account_confirm)
		keepButton = view.findViewById(R.id.btn_delete_account_keep)
		passwordContainer = view.findViewById(R.id.delete_account_password_container)
		passwordInput = view.findViewById(R.id.delete_account_password)
		statusContainer = view.findViewById(R.id.delete_account_status_container)
		statusText = view.findViewById(R.id.delete_account_status)
		progressBar = view.findViewById(R.id.delete_account_progress)

		val dialog = AlertDialog.Builder(requireActivity(), R.style.MyCustomAlertDialogTheme)
			.setView(view)
			.create()

		dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

		keepButton.setOnClickListener { if (!busy) dismissAllowingStateLoss() }
		confirmButton.setOnClickListener { onConfirmPressed() }

		// Nut an toan la nut duoc lay tieu diem, va Back cung la "giu tai khoan".
		keepButton.post { keepButton.requestFocus() }

		return dialog
	}

	override fun onStart() {
		super.onStart()
		val host = activity
		val shown = dialog as? AlertDialog
		if (host != null && shown != null) TGDialogUIUtils.applyStandardSize(host, shown)
	}

	// ---------------------------------------------------------------- luong chinh

	private fun onConfirmPressed() {
		if (busy) return

		when {
			// Google: mo man chon tai khoan de lay mot ID token moi.
			manager.isGoogleAccount() -> {
				setBusy(getString(R.string.delete_account_reauth_google_prompt))
				googleReauthLauncher.launch(authRepository.getGoogleSignInIntent())
			}

			// Email/mat khau: hien o nhap mat khau ngay trong hop nay.
			manager.hasPasswordAccount() -> {
				if (passwordContainer.visibility != View.VISIBLE) {
					passwordContainer.visibility = View.VISIBLE
					setIdle(getString(R.string.delete_account_reauth_password_label))
					passwordInput.requestFocus()
					return
				}
				val password = passwordInput.text?.toString().orEmpty()
				if (password.isEmpty()) {
					setIdle(getString(R.string.delete_account_reauth_password_empty))
					return
				}
				val credential = manager.passwordCredential(password)
				if (credential == null) {
					setIdle(getString(R.string.delete_account_error_not_signed_in))
					return
				}
				reauthenticateThenDelete(credential)
			}

			// Khong co cach dang nhap lai nao: xoa thang, luoi an toan nam trong
			// AccountDeletionManager.
			else -> runDeletion()
		}
	}

	private fun reauthenticateThenDelete(credential: com.google.firebase.auth.AuthCredential) {
		setBusy(getString(R.string.delete_account_reauth_running))
		lifecycleScope.launch {
			when (val result = manager.reauthenticate(credential)) {
				is AccountDeletionManager.Result.Success -> runDeletion()
				is AccountDeletionManager.Result.ReauthRequired ->
					setIdle(getString(R.string.delete_account_reauth_cancelled))
				is AccountDeletionManager.Result.Error ->
					setIdle(messageFor(result))
			}
		}
	}

	private fun runDeletion() {
		setBusy(getString(R.string.delete_account_deleting))
		lifecycleScope.launch {
			when (val result = manager.deleteEverything()) {
				is AccountDeletionManager.Result.Success -> onDeleted()

				is AccountDeletionManager.Result.ReauthRequired ->
					// Luoi an toan da bat. Noi that, dung bao thanh cong. Nguoi dung
					// bam lai la chay lai tu dau - cac buoc xoa deu chay lai duoc.
					setIdle(getString(R.string.delete_account_reauth_google_prompt))

				is AccountDeletionManager.Result.Error -> setIdle(messageFor(result))
			}
		}
	}

	/**
	 * Xoa xong. Dong hop, dong ngan truot, va mo lai `TGActivity` tu dau - dung
	 * cach ma `TGLogoutDialogController` dua app ve trang thai khach. App dung
	 * tiep binh thuong, khong can tai khoan.
	 */
	private fun onDeleted() {
		val host = activity
		Toast.makeText(
			requireContext().applicationContext,
			getString(R.string.delete_account_success),
			Toast.LENGTH_LONG
		).show()
		dismissAllowingStateLoss()
		if (host != null) {
			val intent = Intent(host, TGActivity::class.java)
			intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
			host.startActivity(intent)
			host.finish()
		}
	}

	// ---------------------------------------------------------------- trang thai

	private fun setBusy(message: String) {
		busy = true
		isCancelable = false
		confirmButton.isEnabled = false
		keepButton.isEnabled = false
		progressBar.visibility = View.VISIBLE
		statusContainer.visibility = View.VISIBLE
		statusText.text = message
	}

	private fun setIdle(message: String?) {
		busy = false
		isCancelable = true
		confirmButton.isEnabled = true
		keepButton.isEnabled = true
		progressBar.visibility = View.GONE
		if (message.isNullOrEmpty()) {
			statusContainer.visibility = View.GONE
		} else {
			statusContainer.visibility = View.VISIBLE
			statusText.text = message
		}
	}

	private fun messageFor(error: AccountDeletionManager.Result.Error): String = when (error.reason) {
		AccountDeletionManager.Failure.NOT_SIGNED_IN ->
			getString(R.string.delete_account_error_not_signed_in)
		AccountDeletionManager.Failure.NETWORK ->
			getString(R.string.delete_account_error_network)
		AccountDeletionManager.Failure.PERMISSION_DENIED ->
			getString(R.string.delete_account_error_permission)
		AccountDeletionManager.Failure.WRONG_ACCOUNT ->
			getString(R.string.delete_account_error_wrong_account)
		AccountDeletionManager.Failure.WRONG_PASSWORD ->
			getString(R.string.delete_account_error_wrong_password)
		AccountDeletionManager.Failure.UNKNOWN ->
			getString(
				R.string.delete_account_error_unknown,
				error.cause?.localizedMessage ?: error.cause?.javaClass?.simpleName ?: "?"
			)
	}

	companion object {
		private const val TAG = "AccountDeletionDialog"
		const val FRAGMENT_TAG = "AccountDeletion"
	}
}
