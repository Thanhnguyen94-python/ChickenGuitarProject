package app.chickenguitar.android.action.impl.track;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;

public class TGGoToTrackAction extends TGActionBase {

	public static final String NAME = "action.track.goto";

	public TGGoToTrackAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		TGTrack track = ((TGTrack) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK));
		if( track != null ){
			getEditor().getCaret().update(track.getNumber());
		}
	}
}
