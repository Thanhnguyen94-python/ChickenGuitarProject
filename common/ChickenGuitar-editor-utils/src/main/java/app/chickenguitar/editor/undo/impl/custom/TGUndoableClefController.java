package app.chickenguitar.editor.undo.impl.custom;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.composition.TGChangeClefAction;
import app.chickenguitar.editor.undo.TGUndoableActionController;
import app.chickenguitar.editor.undo.TGUndoableEdit;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;

public class TGUndoableClefController implements TGUndoableActionController {

	public TGUndoableEdit startUndoable(TGContext context, TGActionContext actionContext) {
		TGTrack track = ((TGTrack) actionContext.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK));
		TGMeasure measure = ((TGMeasure) actionContext.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE));

		return TGUndoableClef.startUndo(context, track, measure);
	}

	public TGUndoableEdit endUndoable(TGContext context, TGActionContext actionContext, TGUndoableEdit undoableEdit) {
		int clef = ((Integer) actionContext.getAttribute(TGChangeClefAction.ATTRIBUTE_CLEF)).intValue();
		boolean applyToEnd = ((Boolean) actionContext.getAttribute(TGChangeClefAction.ATTRIBUTE_APPLY_TO_END)).booleanValue();

		return ((TGUndoableClef) undoableEdit).endUndo(clef, applyToEnd);
	}
}
