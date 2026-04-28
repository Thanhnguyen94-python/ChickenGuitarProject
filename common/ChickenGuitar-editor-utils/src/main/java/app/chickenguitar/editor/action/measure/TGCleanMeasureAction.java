package app.chickenguitar.editor.action.measure;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.util.TGContext;

public class TGCleanMeasureAction extends TGActionBase {

	public static final String NAME = "action.measure.clean";

	public TGCleanMeasureAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		TGMeasure tgMeasure = ((TGMeasure) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE));
		TGSongManager tgSongManager = getSongManager(context);
		tgSongManager.getMeasureManager().cleanMeasure(tgMeasure);
	}
}
