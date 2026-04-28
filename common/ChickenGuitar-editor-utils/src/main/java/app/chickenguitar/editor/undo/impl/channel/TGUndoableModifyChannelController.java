package app.chickenguitar.editor.undo.impl.channel;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.undo.TGUndoableActionController;
import app.chickenguitar.editor.undo.TGUndoableEdit;
import app.chickenguitar.song.models.TGChannel;
import app.chickenguitar.util.TGContext;

public class TGUndoableModifyChannelController implements TGUndoableActionController {

	public TGUndoableEdit startUndoable(TGContext context, TGActionContext actionContext) {
		return TGUndoableModifyChannel.startUndo(context, ((TGChannel) actionContext.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_CHANNEL)).getChannelId());
	}

	public TGUndoableEdit endUndoable(TGContext context, TGActionContext actionContext, TGUndoableEdit undoableEdit) {
		return ((TGUndoableModifyChannel) undoableEdit).endUndo();
	}
}
