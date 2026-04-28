package app.chickenguitar.editor.action.note;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.util.TGContext;

public class TGChangeStrokeAction extends TGActionBase {

	public static final String NAME = "action.beat.general.change-stroke";

	public static final String ATTRIBUTE_STROKE_DIRECTION = "strokeDirection";
	public static final String ATTRIBUTE_STROKE_VALUE = "strokeValue";

	public TGChangeStrokeAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		TGMeasure measure = ((TGMeasure) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE));
		TGBeat beat = ((TGBeat) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT));
		int strokeDirection = ((Integer) context.getAttribute(ATTRIBUTE_STROKE_DIRECTION)).intValue();
		int strokeValue = ((Integer) context.getAttribute(ATTRIBUTE_STROKE_VALUE)).intValue();

		if( getSongManager(context).getMeasureManager().setStroke(measure, beat.getStart(), strokeValue, strokeDirection) ) {
			context.setAttribute(ATTRIBUTE_SUCCESS, Boolean.TRUE);
		}
	}
}
