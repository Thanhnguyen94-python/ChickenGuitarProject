package app.chickenguitar.editor.undo.impl.custom;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.undo.TGUndoableActionController;
import app.chickenguitar.editor.undo.TGUndoableEdit;
import app.chickenguitar.editor.undo.impl.TGUndoableEditComposite;
import app.chickenguitar.editor.undo.impl.measure.TGUndoableMeasureGeneric;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.util.TGBeatRange;
import app.chickenguitar.util.TGContext;

public class TGUndoableBeatRangeController implements TGUndoableActionController {

	public TGUndoableEdit startUndoable(TGContext context, TGActionContext actionContext) {
		TGBeatRange beats = actionContext.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT_RANGE);
		TGUndoableEditComposite editComposite = new TGUndoableEditComposite();
		for (TGMeasure editedMeasure : beats.getMeasures()) {
			editComposite.addEdit(TGUndoableMeasureGeneric.startUndo(context, editedMeasure));
		}
		return editComposite;
	}

	public TGUndoableEdit endUndoable(TGContext context, TGActionContext actionContext, TGUndoableEdit undoableEdit) {
		TGBeatRange beats = actionContext.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT_RANGE);
		TGUndoableEditComposite undoableEditComposite = (TGUndoableEditComposite) undoableEdit;
		int i = 0;
		for (TGMeasure editedMeasure : beats.getMeasures()) {
			TGUndoableMeasureGeneric measureEdit = (TGUndoableMeasureGeneric) undoableEditComposite.getEdits().get(i);
			measureEdit.endUndo(editedMeasure);
			i++;
		}
		return undoableEdit;
	}
}
