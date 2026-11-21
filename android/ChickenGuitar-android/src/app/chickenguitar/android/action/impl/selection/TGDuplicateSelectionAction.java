package app.chickenguitar.android.action.impl.selection;

import java.util.List;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.graphics.control.TGScoreSelection;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;

/**
 * Nhan ban vung chon, dat ban sao NGAY SAU vung chon (T36b).
 *
 * <h3>Mot cham la ra ket qua dung duoc</h3>
 * Lap lai mot cau nhac la viec hay lam nhat khi soan. Nen nut nay khong hoi
 * "dat o dau" - no dat ngay sau, roi vung chon nhay sang ban sao. Muon de cho
 * khac thi keo tiep bang chinh cu keo cua T36a.
 *
 * <h3>"Ngay sau" la bao xa</h3>
 * Khong phai {@code endTick - startTick}: khoang do do tu DAU phach dau toi DAU
 * phach cuoi, nen ban sao se de len chinh phach cuoi. Phai cong them do dai cua
 * phach cuoi - tinh bang {@code getMinimumDuration}, dung ham ma engine dung de
 * biet mot phach chiem toi dau ({@code getBeatIn}).
 *
 * <p>Do dich duoc tinh TRONG lenh chu khong do ben goi truyen vao: no la mot su
 * that cua ban nhac, khong phai mot lua chon cua giao dien. Tinh o giao dien thi
 * se co mot cong thuc thu hai o cho khac ngay khi co nut nhan ban thu hai.
 */
public class TGDuplicateSelectionAction extends TGActionBase {

	public static final String NAME = "action.selection.duplicate";

	public TGDuplicateSelectionAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context) {
		if(!TGModeManager.requireEditable(getContext()) ) {
			return;
		}
		TGScoreSelection selection = TGSelectionActionUtil.getSelection(context);
		if( selection == null ) {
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
		long shift = this.computeShift(selection, notes);
		if( shift <= 0 ) {
			return;
		}
		int placed = TGSelectionActionUtil.copyNotes(getSongManager(context), track, notes, shift, 0, false);
		TGSelectionActionUtil.Result result = TGSelectionActionUtil.getResult(context);
		if( result != null && placed > 0 ) {
			result.setDone(true);
			result.setSelection(selection.translated(shift, 0));
		}
	}

	/** Be rong cua vung chon tinh theo tick, ke ca do dai cua phach cuoi. */
	private long computeShift(TGScoreSelection selection, List<TGNote> notes) {
		long tail = 0;
		for(TGNote note : notes) {
			if( note.getVoice().getBeat().getStart() != selection.getEndTick() ) {
				continue;
			}
			long time = note.getVoice().getDuration().getTime();
			tail = Math.max(tail, time);
		}
		if( tail <= 0 ) {
			return 0;
		}
		return ((selection.getEndTick() - selection.getStartTick()) + tail);
	}
}
