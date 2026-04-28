package app.chickenguitar.editor.action.song;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.util.TGContext;

public class TGClearSongAction extends TGActionBase {

	public static final String NAME = "action.song.clear";

	public static final String ATTRIBUTE_SONG = "songToClear";

	public TGClearSongAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		TGSongManager songManager = getSongManager(context);
		TGSong song = context.getAttribute(ATTRIBUTE_SONG);

		songManager.clearSong(song);
	}
}
