package app.chickenguitar.editor.action.track;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;

public class TGSetTrackMuteAction extends TGActionBase {

	public static final String NAME = "action.track.set-mute";

	public static final String ATTRIBUTE_MUTE = "mute";

	public TGSetTrackMuteAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		Boolean mute = ((Boolean) context.getAttribute(ATTRIBUTE_MUTE));
		TGTrack track = ((TGTrack) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK));
		TGSongManager tgSongManager = getSongManager(context);
		tgSongManager.getTrackManager().changeMute(track, mute);
	}
}
