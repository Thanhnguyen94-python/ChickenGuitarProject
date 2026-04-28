package app.chickenguitar.android.action.impl.caret;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.graphics.control.TGMeasureImpl;
import app.chickenguitar.graphics.control.TGTrackImpl;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGString;
import app.chickenguitar.util.TGContext;

public class TGMoveToAction extends TGActionBase{

	public static final String NAME = "action.caret.move-to";

	public TGMoveToAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		TGTrackImpl track = ((TGTrackImpl) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK));
		TGMeasureImpl measure = ((TGMeasureImpl) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE));
		TGBeat beat = ((TGBeat) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT));
		TGString string = ((TGString) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_STRING));

		getEditor().getCaret().moveTo(track, measure, beat, string.getNumber());
	}
}
