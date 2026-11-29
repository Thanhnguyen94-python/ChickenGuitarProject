package app.chickenguitar.editor.action.note;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGString;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.song.models.TGVoice;
import app.chickenguitar.util.TGContext;

public class TGChangeNoteAction extends TGActionBase {

	public static final String NAME = "action.note.general.change";

	public TGChangeNoteAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		Long start = (Long) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_POSITION);
		Integer fret = (Integer) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_FRET);
		Integer velocity = (Integer) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_VELOCITY);
		TGDuration duration = (TGDuration) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_DURATION);
		TGVoice voice = ((TGVoice) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_VOICE));
		TGMeasure measure = (TGMeasure) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE);
		TGBeat beat = (TGBeat) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT);
		TGString string = (TGString) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_STRING);
		TGTrack track = (TGTrack) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK);
		TGSongManager songManager = getSongManager(context);
		boolean freeEditionMode = songManager.isFreeEditionMode(measure);
		
		if ((track != null) && (track.isPercussion() || (fret <= track.getMaxFret()))) {
			TGNote note = songManager.getFactory().newNote();
			note.setValue(fret);
			note.setVelocity(velocity);
			note.setString(string.getNumber());
			
			// T71 - phach tai DUNG moc thoi gian nay DA CO not thi chi THEM not
			// vao thanh hop am, giu nguyen truong do cua phach. Truong do dang
			// chon tren bang cong cu chi ap cho phach MOI TAO.
			//
			// Phai tim lai phach theo MOC THOI GIAN chu khong tin thuoc tinh
			// ATTRIBUTE_BEAT: duong keo-tha gui phach gan nhat theo truc x, co
			// the la mot phach khac moc. Tim duoc dung moc thi moi di loi nay.
			TGBeat beatAtStart = ((measure != null && start != null)
					? songManager.getMeasureManager().getBeat(measure, start.longValue())
					: null);
			if (fret >= 0 && beatAtStart != null
					&& songManager.getMeasureManager().addNoteKeepingDuration(beatAtStart, note, voice.getIndex())) {
				context.setAttribute(ATTRIBUTE_SUCCESS, Boolean.TRUE);
			}
			else if (beat != null && freeEditionMode) {
				songManager.getMeasureManager().addNoteWithoutControl(beat, note, duration.clone(songManager.getFactory()), voice.getIndex());
				context.setAttribute(ATTRIBUTE_SUCCESS, Boolean.TRUE);
			}
			else if( measure != null && fret >= 0 ) {
				songManager.getMeasureManager().addNote(measure, start, note, duration.clone(songManager.getFactory()), voice.getIndex());
				context.setAttribute(ATTRIBUTE_SUCCESS, Boolean.TRUE);
			}
		}
	}
	
}