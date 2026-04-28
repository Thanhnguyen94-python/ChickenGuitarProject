package app.chickenguitar.editor.undo.impl.track;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.track.TGMoveTrackDownAction;
import app.chickenguitar.editor.undo.TGUndoableActionController;
import app.chickenguitar.editor.undo.TGUndoableEdit;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;

public class TGUndoableMoveTrackDownController implements TGUndoableActionController {

	public TGUndoableEdit startUndoable(TGContext context, TGActionContext actionContext) {
		return TGUndoableMoveTrackDown.startUndo(context);
	}

	public TGUndoableEdit endUndoable(TGContext context, TGActionContext actionContext, TGUndoableEdit undoableEdit) {
		if( Boolean.TRUE.equals( actionContext.getAttribute(TGMoveTrackDownAction.ATTRIBUTE_SUCCESS)) ) {
			return ((TGUndoableMoveTrackDown) undoableEdit).endUndo((TGTrack) actionContext.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK));
		}
		return null;
	}
}
