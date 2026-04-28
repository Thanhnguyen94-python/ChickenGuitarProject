package app.chickenguitar.editor.undo.impl.custom;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.composition.TGChangeTimeSignatureAction;
import app.chickenguitar.editor.undo.TGUndoableActionController;
import app.chickenguitar.editor.undo.TGUndoableEdit;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGTimeSignature;
import app.chickenguitar.util.TGContext;

public class TGUndoableTimeSignatureController implements TGUndoableActionController {

	public TGUndoableEdit startUndoable(TGContext context, TGActionContext actionContext) {
		return TGUndoableTimeSignature.startUndo(context);
	}

	public TGUndoableEdit endUndoable(TGContext context, TGActionContext actionContext, TGUndoableEdit undoableEdit) {
		TGMeasure measure = ((TGMeasure) actionContext.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE));
		TGTimeSignature timeSignature = ((TGTimeSignature) actionContext.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_TIME_SIGNATURE));
		boolean applyToEnd = ((Boolean) actionContext.getAttribute(TGChangeTimeSignatureAction.ATTRIBUTE_APPLY_TO_END)).booleanValue();

		return ((TGUndoableTimeSignature) undoableEdit).endUndo(timeSignature, measure.getStart(), applyToEnd);
	}
}
