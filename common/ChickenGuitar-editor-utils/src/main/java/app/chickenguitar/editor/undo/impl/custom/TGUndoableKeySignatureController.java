package app.chickenguitar.editor.undo.impl.custom;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.composition.TGChangeKeySignatureAction;
import app.chickenguitar.editor.undo.TGUndoableActionController;
import app.chickenguitar.editor.undo.TGUndoableEdit;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;

public class TGUndoableKeySignatureController implements TGUndoableActionController {

	public TGUndoableEdit startUndoable(TGContext context, TGActionContext actionContext) {
		TGTrack track = ((TGTrack) actionContext.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK));
		TGMeasure measure = ((TGMeasure) actionContext.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE));

		return TGUndoableKeySignature.startUndo(context, track, measure);
	}

	public TGUndoableEdit endUndoable(TGContext context, TGActionContext actionContext, TGUndoableEdit undoableEdit) {
		int keySignature = ((Integer) actionContext.getAttribute(TGChangeKeySignatureAction.ATTRIBUTE_KEY_SIGNATURE)).intValue();
		boolean applyToEnd = ((Boolean) actionContext.getAttribute(TGChangeKeySignatureAction.ATTRIBUTE_APPLY_TO_END)).booleanValue();

		return ((TGUndoableKeySignature) undoableEdit).endUndo(keySignature, applyToEnd);
	}
}
