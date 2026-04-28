package app.chickenguitar.android.variables;

import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.util.TGContext;

public class TGVarSongArtist {

	public static final String NAME = "songartist";

	private TGContext context;

	public TGVarSongArtist(TGContext context) {
		this.context = context;
	}

	public String toString() {
		return TGDocumentManager.getInstance(this.context).getSong().getArtist();
	}
}
