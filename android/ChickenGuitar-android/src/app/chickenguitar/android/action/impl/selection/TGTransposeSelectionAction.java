package app.chickenguitar.android.action.impl.selection;

import java.util.List;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.graphics.control.TGScoreSelection;
import app.chickenguitar.song.managers.TGMeasureManager;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;

/**
 * Chuyen quang ca vung chon len / xuong mot nua cung (T36b).
 *
 * <h3>Lam duoc het thi moi lam - giong lenh co san</h3>
 * {@code TGTransposeNoteSemitoneAction} kiem TRUOC cho moi not roi moi sua. Lop
 * nay giu dung luat do: nua cung tren can dan khong phai luc nao cung toi duoc
 * (ngan 0 khong co ngan -1, ngan cuoi khong co ngan sau), va sua duoc nua roi
 * dung lai se cho ra mot hop am sai hoan toan ve nhac ly - te hon la khong lam gi.
 *
 * <h3>Vi sao khong goi thang lenh co san</h3>
 * {@code TGIncrementNoteSemitoneAction} nhan dung cai can
 * ({@code ATTRIBUTE_NOTE_RANGE}), nhung no duoc dang ky voi
 * {@code UNDOABLE_MEASURE_GENERIC} - chi chup MOT o nhip. Goi long mot lenh da
 * co bo hoan tac vao trong mot lenh khac cung co bo hoan tac thi sinh HAI buoc
 * hoan tac cho mot thao tac. Nen di bang lenh rieng, {@code UNDOABLE_SONG_GENERIC}.
 */
public class TGTransposeSelectionAction extends TGActionBase {

	public static final String NAME = "action.selection.transpose-semitone";

	/** {@code Boolean} - true = len (thang), false = xuong (giang). */
	public static final String ATTRIBUTE_UP = "selectionTransposeUp";

	public TGTransposeSelectionAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context) {
		if(!TGModeManager.requireEditable(getContext()) ) {
			return;
		}
		TGScoreSelection selection = TGSelectionActionUtil.getSelection(context);
		Boolean up = (Boolean) context.getAttribute(ATTRIBUTE_UP);
		if( selection == null || up == null ) {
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
		TGMeasureManager measureManager = getSongManager(context).getMeasureManager();
		for(TGNote note : notes) {
			TGBeat beat = note.getVoice().getBeat();
			boolean can = (up.booleanValue()
					? measureManager.canMoveSemitoneUp(beat.getMeasure(), beat.getStart(), note.getString())
					: measureManager.canMoveSemitoneDown(beat.getMeasure(), beat.getStart(), note.getString()));
			if(!can ) {
				return;
			}
		}
		for(TGNote note : notes) {
			TGBeat beat = note.getVoice().getBeat();
			if( up.booleanValue() ) {
				measureManager.moveSemitoneUp(beat.getMeasure(), beat.getStart(), note.getString());
			} else {
				measureManager.moveSemitoneDown(beat.getMeasure(), beat.getStart(), note.getString());
			}
		}
		TGSelectionActionUtil.Result result = TGSelectionActionUtil.getResult(context);
		if( result != null ) {
			result.setDone(true);
		}
	}
}
