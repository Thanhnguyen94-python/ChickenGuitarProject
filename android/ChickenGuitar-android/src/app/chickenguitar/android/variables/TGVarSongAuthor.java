package app.chickenguitar.android.variables;

import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.util.TGContext;

public class TGVarSongAuthor {

	public static final String NAME = "songauthor";

	private TGContext context;

	public TGVarSongAuthor(TGContext context) {
		this.context = context;
	}

	public String toString() {
		return TGDocumentManager.getInstance(this.context).getSong().getAuthor();
	}
}
