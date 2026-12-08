package app.chickenguitar.android.manager.account

import android.content.Context
import android.util.Log
import app.chickenguitar.android.manager.ads.PremiumStatusRepository
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

/**
 * Xoa han mot tai khoan ChickenGuitar: du lieu tren Firestore truoc, roi tai
 * khoan Firebase Authentication sau cung.
 *
 * ================== VI SAO THU TU LA NHU VAY ==================
 * Quy tac bao mat cua Firestore chi cho mot nguoi xoa du lieu CUA CHINH HO,
 * nghia la chung kiem `request.auth.uid`. Khi `FirebaseUser.delete()` chay xong
 * thi `request.auth` khong con, nen MOI lenh xoa Firestore sau do bi tu choi.
 * Vi vay Auth phai la buoc CUOI CUNG.
 *
 * ================== VI SAO KHONG XOA `device_trials` ==================
 * `device_trials/{deviceId}` ghi lai ngay mot THIET BI duoc cap ban dung thu.
 * Moi thiet bi chi duoc dung thu mot lan. Neu xoa ban ghi nay khi xoa tai khoan,
 * bat ky ai cung co the: dung thu -> xoa tai khoan -> tao lai -> dung thu tiep,
 * mai mai. Do la mot lo hong tinh tien, khong phai mot muc "don dep con sot".
 *
 * Trang chinh sach da cong bo (chickenguitar-app.web.app/xoa-tai-khoan.html,
 * muc "Chung toi giu lai nhung gi") NOI RO ban ghi nay duoc giu vo thoi han, va
 * giai thich rang no gan voi may chu khong gan voi nguoi: khong chua email,
 * khong chua ma tai khoan.
 *
 * NGUOI DOC SAU DAY: dung them `device_trials` vao danh sach xoa duoi day.
 * Lam vay la vua pha mo hinh kinh doanh vua noi sai so voi trang chinh sach.
 *
 * ========== LOP NAY PHU THUOC VAO QUY TAC BAO MAT FIRESTORE ==========
 * Quy tac khong nam trong repo (chi co tren Firebase Console), nen ghi lai o day
 * dung hai dong ma lop nay CAN, cho `/feedbacks/{id}`:
 *
 *   allow list:   if request.auth != null && resource.data.uid == request.auth.uid;
 *   allow delete: if request.auth != null && resource.data.uid == request.auth.uid;
 *
 * `list` la bat buoc, khong phai de cho tien: gop y duoc ghi bang `.add()` nen id
 * tu sinh va app khong bao gio luu lai id nao. Khong doc duoc thi khong co cach
 * nao biet phai xoa document nao. Dat `list` thay vi `read` de mot document le van
 * khong ai doc duoc: ta chi can liet ke theo dung dieu kien `uid`.
 *
 * Quy tac dang chay (08/12/2026) la `read: if false` va `delete: if false`, nen
 * voi quy tac do ham [deleteEverything] dung ngay o buoc 1 va tra ve
 * [Failure.PERMISSION_DENIED] - KHONG xoa `users`, KHONG xoa tai khoan Auth. Do
 * la co y: trang chinh sach da hua "xoa moi gop y ban da gui", nen bo qua buoc do
 * va bao thanh cong la noi sai. Thieu quyen thi khong xoa gi ca va bao loi that.
 */
class AccountDeletionManager(private val context: Context) {

	private val auth = FirebaseAuth.getInstance()
	private val firestore = FirebaseFirestore.getInstance()

	/** Vi sao that bai - de tang giao dien chon dung cau chu cho nguoi dung. */
	enum class Failure {
		/** Dang la khach, khong co gi de xoa. */
		NOT_SIGNED_IN,
		/** Mat mang, hoac may chu khong tra loi kip. KHONG co gi bi xoa nua vat. */
		NETWORK,
		/** Quy tac bao mat Firestore tu choi. Can sua quy tac tren Console. */
		PERMISSION_DENIED,
		/** Dang nhap lai sai tai khoan (chon Google khac voi tai khoan dang mo). */
		WRONG_ACCOUNT,
		/** Sai mat khau khi dang nhap lai. */
		WRONG_PASSWORD,
		UNKNOWN
	}

	sealed class Result {
		/** Xoa xong het: Firestore sach, tai khoan Auth bien mat, da dang xuat. */
		object Success : Result()

		/**
		 * Firebase doi dang nhap lai moi cho xoa tai khoan Auth
		 * (`FirebaseAuthRecentLoginRequiredException`).
		 */
		object ReauthRequired : Result()

		data class Error(val reason: Failure, val cause: Throwable? = null) : Result()
	}

	/** `true` khi tai khoan dang mo co dang nhap bang Google. */
	fun isGoogleAccount(): Boolean {
		val user = auth.currentUser ?: return false
		return user.providerData.any { it.providerId == GoogleAuthProvider.PROVIDER_ID }
	}

	/** `true` khi tai khoan dang mo co mat khau email. */
	fun hasPasswordAccount(): Boolean {
		val user = auth.currentUser ?: return false
		return user.providerData.any { it.providerId == EmailAuthProvider.PROVIDER_ID }
	}

	fun currentEmail(): String? = auth.currentUser?.email

	/**
	 * Dang nhap lai tai cho, KHONG roi khoi app.
	 *
	 * Day la buoc chay NGAY TRUOC khi xoa, nen khoang cach giua "chung minh con
	 * la chu tai khoan" va `user.delete()` chi vai giay - xa hon mot troi mot vuc
	 * so voi cach dua nguoi dung sang man dang nhap roi quay ve.
	 */
	suspend fun reauthenticate(credential: AuthCredential): Result = withContext(Dispatchers.IO) {
		val user = auth.currentUser ?: return@withContext Result.Error(Failure.NOT_SIGNED_IN)
		try {
			withTimeout(TIMEOUT_MS) { user.reauthenticate(credential).await() }
			Result.Success
		} catch (e: Throwable) {
			Log.w(TAG, "reauthenticate failed", e)
			Result.Error(classify(e), e)
		}
	}

	/**
	 * Tao credential tu mat khau, cho nguoi dung email. Tra `null` neu tai khoan
	 * khong co email (khong the dang nhap lai bang mat khau).
	 */
	fun passwordCredential(password: String): AuthCredential? {
		val email = auth.currentUser?.email ?: return null
		return EmailAuthProvider.getCredential(email, password)
	}

	/**
	 * Xoa tat ca. Chay duoc nhieu lan: moi buoc deu khong sao neu da xoa roi
	 * (xoa mot document khong ton tai la viec khong lam gi ca). Nho vay neu lan
	 * dau tra ve [Result.ReauthRequired], giao dien chi can cho dang nhap lai roi
	 * goi lai ham nay - khong de lai trang thai nua voi.
	 */
	suspend fun deleteEverything(): Result = withContext(Dispatchers.IO) {
		val user = auth.currentUser ?: return@withContext Result.Error(Failure.NOT_SIGNED_IN)
		val uid = user.uid

		// --- Buoc 1: moi gop y nguoi nay da gui ---
		// `Source.SERVER` la co y: khi mat mang, mot `get()` binh thuong tra ve ban
		// cache (co the rong) va chung ta se bao "da xoa xong" trong khi khong xoa
		// gi ca. Hoi thang may chu thi mat mang la bao loi ngay.
		try {
			withTimeout(TIMEOUT_MS) {
				val snapshot = firestore.collection(COLLECTION_FEEDBACKS)
					.whereEqualTo("uid", uid)
					.get(Source.SERVER)
					.await()

				// Mot batch Firestore toi da 500 phep ghi, nen chia nho cho chac.
				snapshot.documents.chunked(BATCH_LIMIT).forEach { chunk ->
					val batch = firestore.batch()
					chunk.forEach { batch.delete(it.reference) }
					batch.commit().await()
				}
				Log.i(TAG, "Deleted ${snapshot.size()} feedback document(s) for uid")
			}
		} catch (e: Throwable) {
			Log.e(TAG, "Failed to delete feedbacks", e)
			// Dung lai o day. Tai khoan Auth VAN CON, nguoi dung van dang nhap duoc,
			// va ho se thay mot bao loi that - khong phai mot man hinh "da xoa xong"
			// doi lap voi su that.
			return@withContext Result.Error(classify(e), e)
		}

		// --- Buoc 2: ban ghi tai khoan `users/{uid}` ---
		// `devices` la mot FIELD mang ben trong chinh document nay, khong phai
		// subcollection, nen xoa document la xoa luon danh sach thiet bi.
		try {
			withTimeout(TIMEOUT_MS) {
				firestore.collection(COLLECTION_USERS).document(uid).delete().await()
			}
		} catch (e: Throwable) {
			Log.e(TAG, "Failed to delete user document", e)
			return@withContext Result.Error(classify(e), e)
		}

		// --- Buoc 3: tai khoan Firebase Authentication. PHAI LA BUOC CUOI. ---
		try {
			withTimeout(TIMEOUT_MS) { user.delete().await() }
		} catch (e: FirebaseAuthRecentLoginRequiredException) {
			// Luoi an toan. Duong di binh thuong da dang nhap lai TRUOC khi vao
			// day, nhung neu Firebase van doi them (phien het han giua hai buoc)
			// thi ta noi that ra, chu khong bao thanh cong.
			Log.w(TAG, "Auth delete needs a fresher login", e)
			return@withContext Result.ReauthRequired
		} catch (e: Throwable) {
			Log.e(TAG, "Failed to delete auth user", e)
			return@withContext Result.Error(classify(e), e)
		}

		// --- Don dep tai may, sau khi may chu da xoa xong ---
		cleanUpLocalState()
		Result.Success
	}

	/**
	 * Tra app ve dung trang thai khach. Giong het duong dang xuat (xem
	 * `TGLogoutDialogController`): neu khong xoa cache premium thi "xoa tai khoan"
	 * tro thanh mot cach giu premium mien phi.
	 *
	 * KHONG cham toi cac tep `.cg` trong may: chung la cua nguoi dung, khong phai
	 * cua tai khoan, va trang chinh sach da hua giu nguyen.
	 */
	private fun cleanUpLocalState() {
		try {
			PremiumStatusRepository.getInstance(context).clearForSignedOutUser()
		} catch (e: Throwable) {
			Log.w(TAG, "clearForSignedOutUser failed", e)
		}
		try {
			// Cat lien ket voi RevenueCat o may nay, dung nhu trang chinh sach hua.
			// Boc trong try: neu SDK chua duoc khoi tao (cong tac thanh toan tat)
			// thi `sharedInstance` nem loi, va do khong phai ly do de bao that bai.
			com.revenuecat.purchases.Purchases.sharedInstance.logOut()
		} catch (e: Throwable) {
			Log.w(TAG, "RevenueCat logOut skipped", e)
		}
		// Tai khoan Auth da bien mat nen phien nay cung khong con, nhung goi
		// signOut() cho chac de bo nho dem trong may sach han.
		try {
			auth.signOut()
		} catch (e: Throwable) {
			Log.w(TAG, "signOut failed", e)
		}
	}

	private fun classify(e: Throwable): Failure = when {
		e is TimeoutCancellationException -> Failure.NETWORK
		e is FirebaseNetworkException -> Failure.NETWORK
		e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.UNAVAILABLE -> Failure.NETWORK
		e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED -> Failure.PERMISSION_DENIED
		e is com.google.firebase.auth.FirebaseAuthInvalidCredentialsException -> Failure.WRONG_PASSWORD
		e is com.google.firebase.auth.FirebaseAuthInvalidUserException -> Failure.WRONG_ACCOUNT
		e is com.google.firebase.auth.FirebaseAuthUserCollisionException -> Failure.WRONG_ACCOUNT
		e.message?.contains("ERROR_USER_MISMATCH", ignoreCase = true) == true -> Failure.WRONG_ACCOUNT
		else -> Failure.UNKNOWN
	}

	companion object {
		private const val TAG = "AccountDeletion"
		private const val COLLECTION_USERS = "users"
		private const val COLLECTION_FEEDBACKS = "feedbacks"
		private const val BATCH_LIMIT = 400

		/**
		 * Vi sao phai co han gio: khi mat mang, mot lenh ghi Firestore duoc xep
		 * hang o may va Task KHONG bao gio ket thuc - hop thoai se quay mai mai.
		 * Het gio thi ta bao "mat mang", dung nhu su that.
		 */
		private const val TIMEOUT_MS = 30_000L
	}
}
