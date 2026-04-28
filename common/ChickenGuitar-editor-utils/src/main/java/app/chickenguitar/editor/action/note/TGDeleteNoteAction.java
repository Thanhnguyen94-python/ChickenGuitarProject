package app.chickenguitar.editor.action.note;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.util.TGContext;

public class TGDeleteNoteAction extends TGActionBase {

	public static final String NAME = "action.beat.general.delete-note";

	public TGDeleteNoteAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		TGSongManager songManager = getSongManager(context);
		TGNote note = (TGNote) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_NOTE);

		songManager.getMeasureManager().removeNote(note);
	}
}
