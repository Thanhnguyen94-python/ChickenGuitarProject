package app.chickenguitar.editor.action.effect;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.effects.TGEffectHarmonic;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.TGNoteRange;

public class TGChangeHarmonicNoteAction extends TGActionBase {

	public static final String NAME = "action.note.effect.change-harmonic";

	public static final String ATTRIBUTE_EFFECT = TGEffectHarmonic.class.getName();

	public TGChangeHarmonicNoteAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		TGNoteRange noteRange = (TGNoteRange) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_NOTE_RANGE);
		TGEffectHarmonic harmonic = (TGEffectHarmonic) context.getAttribute(ATTRIBUTE_EFFECT);

		if ((noteRange != null) && !noteRange.isEmpty()) {
			for (TGNote note : noteRange.getNotes()) {
				getSongManager(context).getMeasureManager().setHarmonicNote(note, harmonic);
			}
		}
	}
}
