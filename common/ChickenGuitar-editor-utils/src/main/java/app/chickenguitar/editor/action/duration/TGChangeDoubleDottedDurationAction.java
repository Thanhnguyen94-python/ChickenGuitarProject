package app.chickenguitar.editor.action.duration;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionManager;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.util.TGContext;

public class TGChangeDoubleDottedDurationAction extends TGActionBase {

	public static final String NAME = "action.note.duration.change-double-dotted";

	public TGChangeDoubleDottedDurationAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context) {
		TGDuration duration = ((TGDuration) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_DURATION));

		duration.setDoubleDotted(!duration.isDoubleDotted());
		duration.setDotted(false);

		TGActionManager tgActionManager = TGActionManager.getInstance(getContext());
		tgActionManager.execute(TGSetDurationAction.NAME, context);
	}
}
