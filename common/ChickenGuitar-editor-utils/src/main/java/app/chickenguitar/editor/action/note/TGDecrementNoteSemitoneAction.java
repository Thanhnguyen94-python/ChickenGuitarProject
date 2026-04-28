package app.chickenguitar.editor.action.note;

import app.chickenguitar.song.managers.TGMeasureManager;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.util.TGContext;

public class TGDecrementNoteSemitoneAction extends TGTransposeNoteSemitoneAction {

	public static final String NAME = "action.note.general.decrement-semitone";

	public TGDecrementNoteSemitoneAction(TGContext context) {
		super(context, NAME);
	}

	@Override
	protected boolean canTransposeSemiTone(TGMeasureManager measureManager, TGMeasure measure, TGBeat beat, TGNote note) {
		return measureManager.canMoveSemitoneDown(measure, beat.getStart(), note.getString());
	}
	@Override
	protected boolean transposeSemiTone(TGMeasureManager measureManager, TGMeasure measure, TGBeat beat, TGNote note) {
		return measureManager.moveSemitoneDown(measure, beat.getStart(), note.getString());
	}

}
