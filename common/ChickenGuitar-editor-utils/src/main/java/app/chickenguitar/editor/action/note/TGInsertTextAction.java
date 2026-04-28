package app.chickenguitar.editor.action.note;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGText;
import app.chickenguitar.util.TGContext;

public class TGInsertTextAction extends TGActionBase {

	public static final String NAME = "action.beat.general.insert-text";

	public static final String ATTRIBUTE_TEXT_VALUE = "textValue";

	public TGInsertTextAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		TGBeat beat = ((TGBeat) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT));
		String textValue = ((String) context.getAttribute(ATTRIBUTE_TEXT_VALUE));

		if( beat != null && textValue != null ){
			TGSongManager tgSongManager = getSongManager(context);
			TGText tgText = getSongManager(context).getFactory().newText();
			tgText.setValue(textValue);

			tgSongManager.getMeasureManager().addText(beat, tgText);
		}
	}
}
