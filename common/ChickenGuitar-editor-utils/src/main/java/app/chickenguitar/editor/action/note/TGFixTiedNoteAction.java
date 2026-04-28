package app.chickenguitar.editor.action.note;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.util.TGContext;

public class TGFixTiedNoteAction extends TGActionBase {

	public static final String NAME = "action.measure.fix-tied-note";

	public TGFixTiedNoteAction(TGContext context) {
		super(context, NAME);
	}

	@Override
	protected void processAction(TGActionContext actionContext) {
		TGSongManager songMgr = getSongManager(actionContext);
		TGNote note = actionContext.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_NOTE);

		songMgr.getTrackManager().fixInvalidTiedNote(note);
	}

}
