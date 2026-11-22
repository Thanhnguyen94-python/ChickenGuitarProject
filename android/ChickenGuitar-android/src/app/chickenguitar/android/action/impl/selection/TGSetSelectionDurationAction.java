package app.chickenguitar.android.action.impl.selection;

import java.util.ArrayList;
import java.util.List;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.graphics.control.TGScoreSelection;
import app.chickenguitar.song.managers.TGMeasureManager;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;

/**
 * Doi truong do cua moi phach trong vung chon (T36b).
 *
 * <h3>Dung lai bo truong do da co, khong dinh nghia bo thu hai</h3>
 * Cac gia tri nhan vao la hang so cua {@link TGDuration} - dung bo ma luoi cong
 * cu (nhan giu) va vong chon not dang dung. Viec sua that su cung la
 * {@code measureManager.changeDuration}, dung ham ma
 * {@code TGSetDurationAction} goi.
 *
 * <h3>Nho MOC THOI GIAN, khong nho doi tuong phach</h3>
 * {@code changeDuration} dan lai ca o nhip, nen nhung phach lay ra tu dau vong
 * lap co the khong con thuoc bai hat o vong sau. Vi vay pha 1 chi nho
 * {@code (o nhip, tick, be)}, pha 2 tra lai phach theo tick ngay truoc khi sua.
 *
 * <p>Hoan tac {@code UNDOABLE_SONG_GENERIC} - cung ly do voi cac lenh T36 khac:
 * vung chon vat qua nhieu o nhip.
 */
public class TGSetSelectionDurationAction extends TGActionBase {

	public static final String NAME = "action.selection.set-duration";

	/** {@code Integer} - hang so cua {@link TGDuration} (WHOLE, HALF, QUARTER...). */
	public static final String ATTRIBUTE_DURATION_VALUE = "selectionDurationValue";
	/** {@code Boolean} - co dau cham doi khong. */
	public static final String ATTRIBUTE_DOTTED = "selectionDurationDotted";

	public TGSetSelectionDurationAction(TGContext context) {
		super(context, NAME);
	}

	/** Mot phach can doi, nho bang moc thoi gian chu khong bang con tro. */
	private static class Slot {
		private TGMeasure measure;
		private long start;
		private int voiceIndex;
	}

	protected void processAction(TGActionContext context) {
		if(!TGModeManager.requireEditable(getContext()) ) {
			return;
		}
		TGScoreSelection selection = TGSelectionActionUtil.getSelection(context);
		Integer durationValue = (Integer) context.getAttribute(ATTRIBUTE_DURATION_VALUE);
		Boolean dotted = (Boolean) context.getAttribute(ATTRIBUTE_DOTTED);
		if( selection == null || durationValue == null ) {
			return;
		}
		TGTrack track = TGSelectionActionUtil.findTrack(context, selection);
		if( track == null ) {
			return;
		}
		List<TGNote> notes = selection.collectNotes(track);
		if( notes.isEmpty() ) {
			return;
		}
		TGSongManager songManager = getSongManager(context);
		TGMeasureManager measureManager = songManager.getMeasureManager();

		List<Slot> slots = new ArrayList<Slot>();
		for(TGNote note : notes) {
			TGBeat beat = note.getVoice().getBeat();
			Slot slot = new Slot();
			slot.measure = beat.getMeasure();
			slot.start = beat.getStart();
			slot.voiceIndex = note.getVoice().getIndex();
			if(!this.alreadyListed(slots, slot) ) {
				slots.add(slot);
			}
		}
		TGDuration duration = songManager.getFactory().newDuration();
		duration.setValue(durationValue.intValue());
		duration.setDotted(Boolean.TRUE.equals(dotted));

		int changed = 0;
		for(Slot slot : slots) {
			TGBeat beat = measureManager.getBeat(slot.measure, slot.start);
			if( beat == null ) {
				// Phach nay da bi mot lan doi truoc do nuot mat. Bo qua, khong
				// doan xem no da thanh phach nao.
				continue;
			}
			TGDuration before = beat.getVoice(slot.voiceIndex).getDuration().clone(songManager.getFactory());
			measureManager.changeDuration(slot.measure, beat, duration.clone(songManager.getFactory()),
					slot.voiceIndex, true);
			if(!beat.getVoice(slot.voiceIndex).getDuration().isEqual(before) ) {
				changed ++;
			}
		}
		// T39: noi ra khi KHONG doi duoc gi. `changeDuration` tu tra lai truong do
		// cu khi truong do moi khong vua o nhip (`validateDuration`) - o nhip da
		// day thi moi phep lam DAI them deu bi tu choi am tham. Truoc T39 nut
		// Truong do khong co duong bao nguoc nen nguoi dung bam xong thay ban
		// nhac y nguyen va khong biet vi sao; nay nut sang do mot nhip.
		TGSelectionActionUtil.Result result = TGSelectionActionUtil.getResult(context);
		if( result != null && changed > 0 ) {
			result.setDone(true);
		}
	}

	private boolean alreadyListed(List<Slot> slots, Slot candidate) {
		for(Slot slot : slots) {
			if( slot.measure == candidate.measure && slot.start == candidate.start
					&& slot.voiceIndex == candidate.voiceIndex ) {
				return true;
			}
		}
		return false;
	}
}
