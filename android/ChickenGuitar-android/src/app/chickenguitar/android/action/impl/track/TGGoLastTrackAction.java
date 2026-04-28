package app.chickenguitar.android.action.impl.track;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;

public class TGGoLastTrackAction extends TGActionBase {

	public static final String NAME = "action.track.go-last";

	public TGGoLastTrackAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		TGSong song = ((TGSong) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG));
		TGTrack track = getSongManager(context).getLastTrack(song);
		if( track != null ){
			getEditor().getCaret().update(track.getNumber());
		}
	}
}
