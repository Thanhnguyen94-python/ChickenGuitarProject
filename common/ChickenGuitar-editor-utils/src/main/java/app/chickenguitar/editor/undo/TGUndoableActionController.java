package app.chickenguitar.editor.undo;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.util.TGContext;

public interface TGUndoableActionController {

	TGUndoableEdit startUndoable(TGContext context, TGActionContext actionContext);

	TGUndoableEdit endUndoable(TGContext context, TGActionContext actionContext, TGUndoableEdit undoableEdit);
}
