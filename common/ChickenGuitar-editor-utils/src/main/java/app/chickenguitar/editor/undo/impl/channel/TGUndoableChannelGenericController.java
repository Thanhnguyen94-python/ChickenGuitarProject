package app.chickenguitar.editor.undo.impl.channel;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.editor.undo.TGUndoableActionController;
import app.chickenguitar.editor.undo.TGUndoableEdit;
import app.chickenguitar.util.TGContext;

public class TGUndoableChannelGenericController implements TGUndoableActionController {

	public TGUndoableEdit startUndoable(TGContext context, TGActionContext actionContext) {
		return TGUndoableChannelGeneric.startUndo(context);
	}

	public TGUndoableEdit endUndoable(TGContext context, TGActionContext actionContext, TGUndoableEdit undoableEdit) {
		return ((TGUndoableChannelGeneric) undoableEdit).endUndo();
	}
}
