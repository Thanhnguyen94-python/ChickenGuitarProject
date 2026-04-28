package app.chickenguitar.editor.action.note;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.managers.TGMeasureManager;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.TGNoteRange;

public class TGChangeVelocityAction extends TGActionBase {

	public static final String NAME = "action.note.general.velocity";

	public TGChangeVelocityAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		Integer velocity = (Integer) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_VELOCITY);

		if (velocity != null) {
			TGMeasureManager measureManager = getSongManager(context).getMeasureManager();
			TGNoteRange noteRange = context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_NOTE_RANGE);

			if ((noteRange != null) && !noteRange.isEmpty()) {
				for (TGNote note : noteRange.getNotes()) {
					measureManager.changeVelocity(velocity, note);
				}
				context.setAttribute(ATTRIBUTE_SUCCESS, Boolean.TRUE);
			}
		}
	}
}
