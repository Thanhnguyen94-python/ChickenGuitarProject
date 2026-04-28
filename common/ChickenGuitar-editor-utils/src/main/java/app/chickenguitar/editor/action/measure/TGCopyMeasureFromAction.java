package app.chickenguitar.editor.action.measure;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.util.TGContext;

public class TGCopyMeasureFromAction extends TGActionBase {

	public static final String NAME = "action.measure.copy.from";

	public static final String ATTRIBUTE_FROM = "from";

	public TGCopyMeasureFromAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		TGSongManager songManager = getSongManager(context);
		TGMeasure measure = ((TGMeasure) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE));
		TGMeasure from = ((TGMeasure) context.getAttribute(ATTRIBUTE_FROM));

		songManager.getTrackManager().copyMeasureFrom(measure, from);
	}
}
