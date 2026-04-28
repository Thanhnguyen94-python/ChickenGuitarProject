package app.chickenguitar.editor.action.track;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;

public class TGSetTrackStringCountAction extends TGActionBase {

	public static final String NAME = "action.track.set-string-count";

	public static final String ATTRIBUTE_STRING_COUNT = "stringCount";

	public TGSetTrackStringCountAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		Integer count = context.getAttribute(ATTRIBUTE_STRING_COUNT);
		TGTrack track = context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK);
		if( track != null && count != null ){
			getSongManager(context).getTrackManager().changeStringCount(track, count);
		}
	}
}
