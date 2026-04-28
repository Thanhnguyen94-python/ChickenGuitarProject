package app.chickenguitar.editor.undo.impl.measure;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.editor.action.measure.TGAddMeasureAction;
import app.chickenguitar.editor.undo.TGUndoableActionController;
import app.chickenguitar.editor.undo.TGUndoableEdit;
import app.chickenguitar.util.TGContext;

public class TGUndoableAddMeasureController implements TGUndoableActionController {

	public TGUndoableEdit startUndoable(TGContext context, TGActionContext actionContext) {
		return TGUndoableAddMeasure.startUndo(context, ((Integer) actionContext.getAttribute(TGAddMeasureAction.ATTRIBUTE_MEASURE_NUMBER)).intValue());
	}

	public TGUndoableEdit endUndoable(TGContext context, TGActionContext actionContext, TGUndoableEdit undoableEdit) {
		return ((TGUndoableAddMeasure) undoableEdit).endUndo();
	}
}
