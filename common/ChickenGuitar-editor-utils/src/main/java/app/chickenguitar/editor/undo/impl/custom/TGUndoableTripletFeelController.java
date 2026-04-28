package app.chickenguitar.editor.undo.impl.custom;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.composition.TGChangeTripletFeelAction;
import app.chickenguitar.editor.undo.TGUndoableActionController;
import app.chickenguitar.editor.undo.TGUndoableEdit;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.util.TGContext;

public class TGUndoableTripletFeelController implements TGUndoableActionController {

	public TGUndoableEdit startUndoable(TGContext context, TGActionContext actionContext) {
		return TGUndoableTripletFeel.startUndo(context, (TGMeasureHeader) actionContext.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_HEADER));
	}

	public TGUndoableEdit endUndoable(TGContext context, TGActionContext actionContext, TGUndoableEdit undoableEdit) {
		int tripletFeel = ((Integer) actionContext.getAttribute(TGChangeTripletFeelAction.ATTRIBUTE_TRIPLET_FEEL)).intValue();
		boolean applyToEnd = ((Boolean) actionContext.getAttribute(TGChangeTripletFeelAction.ATTRIBUTE_APPLY_TO_END)).booleanValue();

		return ((TGUndoableTripletFeel) undoableEdit).endUndo(tripletFeel, applyToEnd);
	}
}
