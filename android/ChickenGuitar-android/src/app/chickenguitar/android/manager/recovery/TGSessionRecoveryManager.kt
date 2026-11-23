package app.chickenguitar.android.manager.recovery

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.HandlerThread
import app.chickenguitar.action.TGActionEvent
import app.chickenguitar.action.TGActionPostExecutionEvent
import app.chickenguitar.android.action.TGActionAdapterManager
import app.chickenguitar.android.storage.TGStorageManager
import app.chickenguitar.android.storage.saf.TGSafProvider
import app.chickenguitar.document.TGDocumentManager
import app.chickenguitar.editor.TGEditorManager
import app.chickenguitar.editor.action.file.TGLoadSongAction
import app.chickenguitar.editor.action.file.TGWriteSongAction
import app.chickenguitar.event.TGEvent
import app.chickenguitar.event.TGEventListener
import app.chickenguitar.io.base.TGFileFormatManager
import app.chickenguitar.io.base.TGSongReaderHandle
import app.chickenguitar.io.base.TGSongStreamContext
import app.chickenguitar.io.base.TGSongWriterHandle
import app.chickenguitar.io.tg.TGStream
import app.chickenguitar.song.models.TGSong
import app.chickenguitar.util.TGContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.Properties

/**
 * T54 - KHOI PHUC BAI DANG SOAN.
 *
 * Van de: ban nhac dang soan chi song trong bo nho (`TGDocumentManager.song`).
 * Android giet tien trinh nen khi thieu bo nho, Play tu cap nhat app, nguoi dung
 * vuot tat app, hoac mot lan `install -r` - moi truong hop do deu lam mat sach
 * viec dang do. Mot trinh soan thao lam mat viec dang do la loi nghiem trong.
 *
 * Cach chua: ghi ban nhac dang lam ra MOT file `.cg` trong bo nho rieng cua app
 * (`filesDir/recovery/`). Dung dung bo ghi `.cg` san co cua du an
 * (`TGFileFormatManager` + `TGStream.TG_FORMAT`), khong tu nghi dinh dang moi -
 * nho the file khoi phuc mo lai duoc bang chinh duong doc binh thuong, va khong
 * co bo doc thu hai nao de lech ve sau.
 *
 * Vi sao `filesDir` chu khong phai `/sdcard`: khong lam ban thu muc cua nguoi
 * dung, khong can quyen, va duoc giu nguyen qua `install -r` (Android chi xoa
 * khi go app hoac xoa du lieu).
 *
 * ## Quy tac quan trong nhat: SU TON TAI cua file = CON VIEC CHUA LUU
 *
 * Khong so sanh moc thoi gian, khong bam noi dung. File khoi phuc duoc TAO khi
 * ban nhac bi sua, va bi XOA khi nguoi dung luu that (`action.song.write`) hoac
 * khi mot ban nhac khac duoc nap (`action.song.load`: mo file, bai moi, bai mau).
 * Nho vay "co file" dong nghia voi "con viec chua luu", nen lan mo app sau chi
 * can hoi mot cau: file con khong?
 *
 * Hau qua truc tiep: luu that roi mo lai app thi KHONG co thong bao khoi phuc
 * thua - vi file da bi xoa ngay luc luu.
 *
 * ## Danh sach lenh "co sua ban nhac" khong viet tay
 *
 * Theo luat cua du an (CLAUDE.md: "danh sach thu hai la nguon loi cam"), lenh nao
 * duoc coi la sua ban nhac thi suy ra tu chinh thuoc tinh da co -
 * `TGActionConfig.isDocumentModifier()`, cung cai sinh ra cong chan che do o
 * `TGModeEditGateInterceptor`. Day hoi thang interceptor do, nen them lenh moi
 * vao `TGActionConfigMap` la tu dong co luu tu dong, khong phai nho sua them cho
 * nao.
 *
 * ## GIOI HAN 3 LAN LUU/NGAY: tuyet doi khong lien quan
 *
 * Luu tu dong KHONG di qua `TGSaveDocumentAction` va KHONG goi
 * `SaveLimitManager.incrementSaveCount()`. Day khong phai nguoi dung bam Luu,
 * nen khong duoc an mot luot luu cua ho. Lop nay ghi file bang
 * `TGFileFormatManager` truc tiep, khong cham vao bat ky duong nao cua
 * Premium/mua hang.
 */
class TGSessionRecoveryManager(
	private val tgContext: TGContext,
	appContext: Context
) : TGEventListener {

	private val appContext: Context = appContext.applicationContext

	private val folder: File by lazy { File(this.appContext.filesDir, FOLDER_NAME) }
	private val songFile: File by lazy { File(folder, SONG_FILE_NAME) }
	private val tempFile: File by lazy { File(folder, SONG_FILE_NAME + ".tmp") }
	private val metaFile: File by lazy { File(folder, META_FILE_NAME) }

	/** Luong rieng de ghi: khong bao gio ghi file tren luong giao dien khi dang soan. */
	private val writerThread = HandlerThread("tg-recovery-writer").apply { start() }
	private val writerHandler = Handler(writerThread.looper)

	/**
	 * Dang khoi phuc. Chinh viec khoi phuc chay qua `action.song.load`, ma
	 * `action.song.load` la tin hieu "xoa file khoi phuc" - khong chan thi no tu
	 * xoa cai vua doc len. Viec sau khi khoi phuc VAN chua luu, nen file phai o lai.
	 */
	@Volatile
	private var restoring = false

	@Volatile
	private var dirty = false

	/** Luc ban nhac bat dau "ban" ma chua ghi duoc lan nao. */
	@Volatile
	private var dirtySince = 0L

	private val writeTask = Runnable { this.writeIfDirty() }

	// ------------------------------------------------------------------ nghe lenh

	override fun processEvent(event: TGEvent) {
		if (TGActionPostExecutionEvent.EVENT_TYPE != event.eventType) {
			return
		}
		val actionId: String? = event.getAttribute(TGActionEvent.ATTRIBUTE_ACTION_ID)
		when {
			actionId == null -> return
			// Luu that: viec khong con do nua.
			TGWriteSongAction.NAME == actionId -> clear()
			// Mot ban nhac khac duoc nap: viec dang do bi chinh nguoi dung bo.
			TGLoadSongAction.NAME == actionId -> if (!restoring) clear()
			isDocumentModifier(actionId) -> markDirty()
		}
	}

	private fun isDocumentModifier(actionId: String): Boolean {
		return try {
			TGActionAdapterManager.getInstance(tgContext).modeEditGateInterceptor.containsActionId(actionId)
		} catch (t: Throwable) {
			false
		}
	}

	// ------------------------------------------------------------------ ghi

	/**
	 * Hen ghi. Gop cac cu sua lien tiep lai (de khong ghi file 10 lan/giay khi
	 * nguoi dung go nhanh), nhung khong bao gio hen qua [MAX_DELAY_MS] ke tu cu
	 * sua dau tien - neu khong, ai go lien tay se khong bao gio duoc ghi lan nao.
	 */
	fun markDirty() {
		val now = System.currentTimeMillis()
		if (!dirty) {
			dirty = true
			dirtySince = now
		}
		val overdue = (now - dirtySince) >= MAX_DELAY_MS
		writerHandler.removeCallbacks(writeTask)
		writerHandler.postDelayed(writeTask, if (overdue) 0L else DEBOUNCE_MS)
	}

	/** Ghi ngay, dong bo, tren luong goi. Dung o `onPause` - luc chac chan duoc chay. */
	fun flushNow() {
		writerHandler.removeCallbacks(writeTask)
		writeIfDirty()
	}

	private fun writeIfDirty() {
		if (!dirty) {
			return
		}
		synchronized(this) {
			if (!dirty) {
				return
			}
			try {
				val document = TGDocumentManager.getInstance(tgContext)
				val song = document.song ?: return
				// Khoa cua bo soan thao: cung cai khoa ma moi lenh "lockable" dung.
				// Ghi khi dang co mot lenh sua chay giua duong la doc phai mo hinh
				// nua vo nua chin.
				val editorManager = TGEditorManager.getInstance(tgContext)
				editorManager.lock()
				try {
					folder.mkdirs()
					FileOutputStream(tempFile).use { out ->
						val handle = TGSongWriterHandle()
						handle.factory = document.songManager.factory
						handle.song = song
						handle.format = TGStream.TG_FORMAT
						handle.outputStream = out
						handle.context = TGSongStreamContext()
						TGFileFormatManager.getInstance(tgContext).write(handle)
					}
					writeMeta(song)
				} finally {
					editorManager.unlock()
				}
				// Ghi vao file tam roi doi ten: file chinh khong bao gio o trang
				// thai ghi nua doi, nen khong bao gio khoi phuc ra mot file hong.
				if (songFile.exists()) {
					songFile.delete()
				}
				if (tempFile.renameTo(songFile)) {
					dirty = false
				}
			} catch (t: Throwable) {
				// Luu tu dong that bai thi KHONG duoc lam app chet: nguoi dung van
				// con bai tren man hinh. Chi bo qua va thu lai o cu sua sau.
				t.printStackTrace()
			}
		}
	}

	private fun writeMeta(song: TGSong) {
		val properties = Properties()
		properties.setProperty(KEY_SONG_NAME, song.name ?: "")
		properties.setProperty(KEY_SAVED_AT, System.currentTimeMillis().toString())
		val uri = findCurrentUri()
		if (uri != null) {
			properties.setProperty(KEY_SOURCE_URI, uri.toString())
			properties.setProperty(KEY_SOURCE_NAME, fileNameOf(uri))
		}
		FileOutputStream(metaFile).use { out ->
			properties.store(out, "ChickenGuitar recovery (T54)")
		}
	}

	/**
	 * Duong dan file goc, de nguoi dung biet dang mo lai cai gi.
	 *
	 * Day CHI la thong tin hien thi. Khong dat lai Uri nay vao `TGSafSession`:
	 * du an khong goi `takePersistableUriPermission`, nen quyen ghi vao Uri do
	 * mat theo tien trinh - dat lai la bay `SecurityException` luc nguoi dung
	 * bam Luu. Sau khi khoi phuc, bam Luu se ra hop thoai "Luu thanh", dung va
	 * an toan.
	 */
	private fun findCurrentUri(): Uri? {
		return try {
			val provider = TGStorageManager.getInstance(tgContext).provider
			if (provider is TGSafProvider) provider.session.uri else null
		} catch (t: Throwable) {
			null
		}
	}

	private fun fileNameOf(uri: Uri): String {
		val last = uri.lastPathSegment ?: return ""
		return last.substringAfterLast('/')
	}

	// ------------------------------------------------------------------ doc / xoa

	fun hasRecovery(): Boolean {
		return songFile.isFile && songFile.length() > 0L
	}

	fun readMeta(): Properties {
		val properties = Properties()
		try {
			if (metaFile.isFile) {
				FileInputStream(metaFile).use { properties.load(it) }
			}
		} catch (t: Throwable) {
			t.printStackTrace()
		}
		return properties
	}

	fun readRecoveredSongName(): String {
		val meta = readMeta()
		val name = meta.getProperty(KEY_SONG_NAME, "")
		if (name != null && name.isNotBlank()) {
			return name
		}
		return meta.getProperty(KEY_SOURCE_NAME, "") ?: ""
	}

	/**
	 * Doc file khoi phuc thanh mot `TGSong`. Tra null neu khong co hoac doc loi
	 * (file hong thi coi nhu khong co - khong bao gio de app chet vi no).
	 */
	fun readRecoveredSong(): TGSong? {
		if (!hasRecovery()) {
			return null
		}
		return try {
			val document = TGDocumentManager.getInstance(tgContext)
			val handle = TGSongReaderHandle()
			handle.factory = document.songManager.factory
			handle.format = TGStream.TG_FORMAT
			handle.context = TGSongStreamContext()
			FileInputStream(songFile).use { input ->
				handle.inputStream = input
				TGFileFormatManager.getInstance(tgContext).read(handle)
			}
			handle.song
		} catch (t: Throwable) {
			t.printStackTrace()
			clear()
			null
		}
	}

	fun setRestoring(value: Boolean) {
		this.restoring = value
	}

	fun clear() {
		dirty = false
		dirtySince = 0L
		writerHandler.removeCallbacks(writeTask)
		try {
			if (songFile.exists()) songFile.delete()
			if (tempFile.exists()) tempFile.delete()
			if (metaFile.exists()) metaFile.delete()
		} catch (t: Throwable) {
			t.printStackTrace()
		}
	}

	fun dispose() {
		writerHandler.removeCallbacks(writeTask)
		writerThread.quitSafely()
	}

	companion object {
		private const val FOLDER_NAME = "recovery"
		private const val SONG_FILE_NAME = "session.cg"
		private const val META_FILE_NAME = "session.properties"

		private const val KEY_SONG_NAME = "song.name"
		private const val KEY_SOURCE_URI = "source.uri"
		private const val KEY_SOURCE_NAME = "source.name"
		private const val KEY_SAVED_AT = "saved.at"

		/** Gop cac cu sua lien tiep trong khoang nay thanh mot lan ghi. */
		private const val DEBOUNCE_MS = 1200L

		/** Han tren: ban nhac khong bao gio "ban" lau hon khoang nay ma chua duoc ghi. */
		private const val MAX_DELAY_MS = 5000L
	}
}
