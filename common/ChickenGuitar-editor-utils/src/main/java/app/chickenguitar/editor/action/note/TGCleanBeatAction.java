package app.chickenguitar.editor.action.note;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.util.TGBeatRange;
import app.chickenguitar.util.TGContext;

public class TGCleanBeatAction extends TGActionBase {

	public static final String NAME = "action.note.general.clean-beat";

	public TGCleanBeatAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		TGBeatRange beats = (TGBeatRange) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT_RANGE);

		if (beats!=null && !beats.isEmpty()){
			for (TGBeat beat : beats.getBeats()) {
				getSongManager(context).getMeasureManager().cleanBeat(beat);
			}
		} else {
			TGBeat beat = (TGBeat) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT);
			if( beat != null ){
				getSongManager(context).getMeasureManager().cleanBeat(beat);
			}
		}
	}
}
