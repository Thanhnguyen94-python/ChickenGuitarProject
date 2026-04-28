package app.chickenguitar.android.storage.saf;

import android.net.Uri;

import app.chickenguitar.io.base.TGFileFormat;

public class TGSafSession {

	private Uri uri;
	private TGFileFormat fileFormat;

	public TGSafSession() {
		super();
	}

	public Uri getUri() {
		return uri;
	}

	public void setUri(Uri uri) {
		this.uri = uri;
	}

	public TGFileFormat getFileFormat() {
		return fileFormat;
	}

	public void setFileFormat(TGFileFormat fileFormat) {
		this.fileFormat = fileFormat;
	}
}
