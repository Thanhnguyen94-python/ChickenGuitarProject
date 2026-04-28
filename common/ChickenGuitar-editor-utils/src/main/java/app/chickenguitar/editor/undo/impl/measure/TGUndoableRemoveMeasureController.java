package app.chickenguitar.editor.undo.impl.measure;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.editor.action.measure.TGRemoveMeasureAction;
import app.chickenguitar.editor.undo.TGUndoableActionController;
import app.chickenguitar.editor.undo.TGUndoableEdit;
import app.chickenguitar.util.TGContext;

public class TGUndoableRemoveMeasureController implements TGUndoableActionController {

	public TGUndoableEdit startUndoable(TGContext context, TGActionContext actionContext) {
		return new TGUndoableRemoveMeasure(context, ((Integer) actionContext.getAttribute(TGRemoveMeasureAction.ATTRIBUTE_MEASURE_NUMBER)).intValue());
	}

	public TGUndoableEdit endUndoable(TGContext context, TGActionContext actionContext, TGUndoableEdit undoableEdit) {
		if( Boolean.TRUE.equals( actionContext.getAttribute(TGRemoveMeasureAction.ATTRIBUTE_SUCCESS)) ) {
			return ((TGUndoableRemoveMeasure) undoableEdit).endUndo();
		}
		return null;
	}
}
