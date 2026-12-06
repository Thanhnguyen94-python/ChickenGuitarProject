package app.chickenguitar.android.storage.saf;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;

import app.chickenguitar.android.R;
import app.chickenguitar.io.base.TGFileFormat;
import app.chickenguitar.io.base.TGFileFormatUtils;

public class TGSafSaveHandler extends TGSafBaseHandler {

	private TGFileFormat fileFormat;

	public TGSafSaveHandler(TGSafProvider provider, TGFileFormat fileFormat) {
		super(provider);

		this.fileFormat = fileFormat;
	}

	public void onActivityResult(int resultCode, Intent data) {
		super.onActivityResult(resultCode, data);

		if( resultCode == Activity.RESULT_OK && data != null ) {
			Activity activity = this.getProvider().getActivity();
			Uri uri = this.findUriToWrite(activity, data.getData());

			this.getProvider().getActionHandler().callWriteUri(uri, this.fileFormat);

			// Bao SAU khi da ghi: luc nay cau "tep da duoc luu" moi dung.
			if( activity != null && uri != null && !TGSafDocumentName.hasFormatExtension(activity, uri, this.fileFormat) ) {
				this.showMissingExtensionWarning(activity);
			}
		}
	}

	/**
	 * T93: hop luu cua Android tra ve tai lieu mang DUNG cai ten nguoi dung go.
	 * Go ten khong co duoi thi tep sinh ra khong co duoi - va app da biet chac
	 * dinh dang tu truoc (nguoi dung vua chon o hop "Chon dinh dang"), nen tu
	 * them duoi vao, khong bat nguoi dung go lai.
	 *
	 * Doi ten TRUOC khi ghi, roi ghi vao Uri ket qua.
	 */
	private Uri findUriToWrite(Activity activity, Uri uri) {
		if( activity == null || uri == null ) {
			return uri;
		}
		// Nha cung cap nao khong cho doi ten thi van ghi binh thuong - bai cua
		// nguoi dung quan trong hon cai ten - nhung khong duoc im lang.
		return TGSafDocumentName.ensureFormatExtension(activity, uri, this.fileFormat);
	}

	private void showMissingExtensionWarning(Activity activity) {
		String extension = TGFileFormatUtils.getDefaultExtension(this.fileFormat);
		String title = activity.getString(R.string.storage_saf_missing_extension_title);
		String message = activity.getString(R.string.storage_saf_missing_extension_message, extension);

		this.getProvider().getActionHandler().callMessageDialog(title, message);
	}
}
