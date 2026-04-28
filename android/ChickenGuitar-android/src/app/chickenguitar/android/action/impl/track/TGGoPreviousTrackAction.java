package app.chickenguitar.android.action.impl.track;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;

public class TGGoPreviousTrackAction extends TGActionBase {

	public static final String NAME = "action.track.go-previous";

	public TGGoPreviousTrackAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		TGSong song = ((TGSong) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG));
		TGTrack track = ((TGTrack) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK));
		TGTrack previousTrack = getSongManager(context).getTrack(song, track.getNumber() - 1);
		if( previousTrack != null ){
			getEditor().getCaret().update(previousTrack.getNumber());
		}
	}
}
