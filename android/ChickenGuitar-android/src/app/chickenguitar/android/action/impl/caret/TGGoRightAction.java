package app.chickenguitar.android.action.impl.caret;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionManager;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.view.tablature.TGCaret;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.measure.TGAddMeasureAction;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.util.TGContext;

public class TGGoRightAction extends TGActionBase{

	public static final String NAME = "action.caret.go-right";

	public TGGoRightAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		TGSong song = ((TGSong) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG));
		TGCaret caret = getEditor().getCaret();
		if(!caret.moveRight()){
			context.setAttribute(TGAddMeasureAction.ATTRIBUTE_MEASURE_NUMBER, Integer.valueOf((song.countMeasureHeaders() + 1)));

			TGActionManager tgActionManager = TGActionManager.getInstance(getContext());
			tgActionManager.execute(TGAddMeasureAction.NAME, context);

			caret.moveRight();
		}
	}
}
