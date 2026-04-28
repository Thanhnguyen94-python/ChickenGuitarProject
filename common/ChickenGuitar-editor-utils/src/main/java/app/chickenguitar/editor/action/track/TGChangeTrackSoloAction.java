package app.chickenguitar.editor.action.track;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionManager;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;

public class TGChangeTrackSoloAction extends TGActionBase {

	public static final String NAME = "action.track.change-solo";

	public TGChangeTrackSoloAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		TGTrack track = ((TGTrack) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK));

		context.setAttribute(TGSetTrackSoloAction.ATTRIBUTE_SOLO, Boolean.valueOf(!track.isSolo()));

		TGActionManager.getInstance(getContext()).execute(TGSetTrackSoloAction.NAME, context);
	}
}
