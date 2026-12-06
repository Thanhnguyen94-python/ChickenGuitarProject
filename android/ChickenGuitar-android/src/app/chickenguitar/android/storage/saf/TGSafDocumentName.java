package app.chickenguitar.android.storage.saf;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.provider.OpenableColumns;

import app.chickenguitar.io.base.TGFileFormat;
import app.chickenguitar.io.base.TGFileFormatUtils;

/**
 * T93 - Hop luu cua Android khong tu them duoi tep.
 *
 * `ACTION_CREATE_DOCUMENT` duoc goi voi kieu MIME `* / *` (xem TGSafProvider),
 * vi `.cg` khong phai mot kieu MIME Android biet. Voi kieu do Android khong suy
 * ra duoc duoi nao ca, nen nguoi dung go "bai cua toi" la ra dung mot tep ten
 * "bai cua toi", khong duoi.
 *
 * App KHONG thieu thong tin de sua: truoc buoc dat ten, app da hoi nguoi dung
 * muon luu dinh dang nao (`TGSafProvider.saveDocumentAs()` -> hop chon dinh
 * dang) va truyen dung `TGFileFormat` do xuong day. Lop nay chi lam mot viec:
 * doc TEN THAT ma nha cung cap da dat cho tai lieu, va neu thieu duoi cua dinh
 * dang do thi tu doi ten TRUOC KHI GHI.
 *
 * Khong hoi nguoi dung them mot cau nao.
 */
public class TGSafDocumentName {

	private TGSafDocumentName() {
		super();
	}

	/**
	 * Doc ten hien thi that su cua tai lieu, hoac null neu khong doc duoc.
	 */
	public static String findDisplayName(Context context, Uri uri) {
		if( context == null || uri == null ) {
			return null;
		}
		Cursor cursor = null;
		try {
			ContentResolver resolver = context.getContentResolver();
			cursor = resolver.query(uri, new String[]{ OpenableColumns.DISPLAY_NAME }, null, null, null);
			if( cursor != null && cursor.moveToFirst() ) {
				int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
				if( index >= 0 && !cursor.isNull(index) ) {
					String displayName = cursor.getString(index);
					if( displayName != null && displayName.trim().length() > 0 ) {
						return displayName;
					}
				}
			}
		} catch (Throwable throwable) {
			// Nha cung cap khong tra loi duoc: coi nhu khong biet ten.
		} finally {
			if( cursor != null ) {
				try {
					cursor.close();
				} catch (Throwable throwable) {
					// bo qua
				}
			}
		}
		return null;
	}

	/**
	 * Ten da mang dung duoi cua dinh dang nay chua?
	 * Chap nhan moi ma dinh dang ma `format` ho tro, khong phan biet hoa thuong.
	 * Day cung la cho chan loi ".cg.cg": go san ".cg" thi khong them gi nua.
	 */
	public static boolean hasFormatExtension(String displayName, TGFileFormat format) {
		if( displayName == null || format == null ) {
			return true;
		}
		String[] supportedFormats = format.getSupportedFormats();
		if( supportedFormats == null || supportedFormats.length == 0 ) {
			return true;
		}
		String lowerName = displayName.toLowerCase();
		for(String supportedFormat : supportedFormats) {
			if( supportedFormat != null && supportedFormat.length() > 0 ) {
				if( lowerName.endsWith("." + supportedFormat.toLowerCase()) ) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * Bao dam tai lieu o `uri` mang duoi cua `format`.
	 *
	 * Tra ve Uri DE GHI VAO:
	 *  - Ten da dung duoi, hoac khong doc duoc ten -> chinh `uri` ban dau.
	 *  - Doi ten thanh cong -> Uri cua tai lieu da doi ten (co the khac Uri cu).
	 *  - Doi ten khong duoc -> van tra ve `uri` ban dau; goi `isFixed(...)` de
	 *    biet con thieu duoi hay khong ma con bao cho nguoi dung.
	 *
	 * Khong bao gio nem loi ra ngoai: thieu duoi van con cuu duoc, ghi hong thi
	 * mat bai.
	 */
	public static Uri ensureFormatExtension(Context context, Uri uri, TGFileFormat format) {
		String displayName = findDisplayName(context, uri);
		if( displayName == null || hasFormatExtension(displayName, format) ) {
			return uri;
		}

		String newName = (displayName + TGFileFormatUtils.getDefaultExtension(format));
		try {
			Uri renamedUri = DocumentsContract.renameDocument(context.getContentResolver(), uri, newName);
			if( renamedUri != null ) {
				return renamedUri;
			}
		} catch (Throwable throwable) {
			// Nha cung cap khong cho doi ten. Van ghi binh thuong, nhung phai bao.
		}
		return uri;
	}

	/**
	 * Sau khi da goi `ensureFormatExtension`: tai lieu o `uri` da mang dung duoi
	 * chua? Doc lai ten that chu khong tin gia tri tra ve cua `renameDocument` -
	 * mot so nha cung cap tra ve Uri cu du khong doi duoc ten.
	 *
	 * Khong doc duoc ten -> coi la dat, de khong doa nguoi dung bang mot canh
	 * bao ma chinh minh khong chac.
	 */
	public static boolean hasFormatExtension(Context context, Uri uri, TGFileFormat format) {
		String displayName = findDisplayName(context, uri);
		return (displayName == null || hasFormatExtension(displayName, format));
	}
}
