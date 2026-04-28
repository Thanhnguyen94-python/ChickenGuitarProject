package app.chickenguitar.editor.action.note;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.util.TGContext;

public class TGRemoveTextAction extends TGActionBase {

	public static final String NAME = "action.beat.general.remove-text";

	public TGRemoveTextAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		TGBeat beat = ((TGBeat) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT));
		TGSongManager tgSongManager = getSongManager(context);
		tgSongManager.getMeasureManager().removeText(beat);
	}
}
