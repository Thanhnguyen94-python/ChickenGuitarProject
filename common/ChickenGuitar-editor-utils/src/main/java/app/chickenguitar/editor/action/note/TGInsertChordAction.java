package app.chickenguitar.editor.action.note;

import java.util.Iterator;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGChord;
import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGString;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.song.models.TGVoice;
import app.chickenguitar.util.TGContext;

public class TGInsertChordAction extends TGActionBase {

	public static final String NAME = "action.beat.general.insert-chord";
	public static final String ATTRIBUTE_CHORD_INSERT_DIAGRAM_ONLY = "action.beat.general.insert-chord-diagram-only";

	public TGInsertChordAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		android.util.Log.d("CHORD", "TGInsertChordAction started");
		TGSongManager songManager = getSongManager(context);
		TGTrack track = context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK);
		TGBeat beat = context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT);
		TGVoice voice = context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_VOICE);
		TGChord chord = context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_CHORD);
		Integer velocity = (Integer) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_VELOCITY);
		Boolean insertChordDiagramOnly = Boolean.TRUE.equals(context.getAttribute(ATTRIBUTE_CHORD_INSERT_DIAGRAM_ONLY));

		boolean restBeat = beat.isRestBeat();
		if (insertChordDiagramOnly && (chord.countNotes() > 0)) {
			songManager.getMeasureManager().addChord(beat, chord);
		}
		else if(!restBeat || chord.countNotes() > 0 ) {
			// Replace voice notes with chord notes in the tablature
			voice.clearNotes();
			Iterator<TGString> it = track.getStrings().iterator();
			while (it.hasNext()) {
				TGString string = it.next();

				int value = chord.getFretValue(string.getNumber() - 1);
				if (value >= 0) {
					TGNote note = songManager.getFactory().newNote();
					note.setValue(value);
					note.setVelocity(velocity);
					note.setString(string.getNumber());

					TGDuration duration = songManager.getFactory().newDuration();
					duration.copyFrom(voice.getDuration());

					songManager.getMeasureManager().addNote(beat, note, duration, voice.getIndex());
				}
			}
			songManager.getMeasureManager().addChord(beat, chord);

		}
	}
}
