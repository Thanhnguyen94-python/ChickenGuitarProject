package app.chickenguitar.editor.action.song;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.util.TGContext;

public class TGCopySongFromAction extends TGActionBase {

	public static final String NAME = "action.song.copy.from";

	public static final String ATTRIBUTE_FROM = "from";

	public TGCopySongFromAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		TGSongManager songManager = getSongManager(context);
		TGSong song = ((TGSong) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG));
		TGSong from = ((TGSong) context.getAttribute(ATTRIBUTE_FROM));

		songManager.copySongFrom(song, from);
	}
}
