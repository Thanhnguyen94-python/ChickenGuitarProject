package app.chickenguitar.android.action.impl.selection;

import java.util.List;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.graphics.control.TGScoreSelection;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;

/**
 * Nhan ban vung chon (T36b), nay cho CHON CHO DAT va chon kieu dat (T37).
 *
 * <h3>Hai thuoc tinh moi, deu co the bo trong</h3>
 * <ul>
 * <li>{@link #ATTRIBUTE_DELTA_TICK} - dat ban sao cach cho cu bao nhieu tick.
 *     Bo trong thi lay <b>dung sau vung chon</b>, y nhu T36b.
 * <li>{@link #ATTRIBUTE_INSERT_MEASURES} - true thi <b>chen them o nhip trong</b>
 *     du chua ban sao roi dat vao do, day phan nhac phia sau lui lai. False (mac
 *     dinh) thi ghi de len cai dang co, y nhu T36b.
 * </ul>
 * Bo trong ca hai thi lenh nay chay y het T36b - nen duong goi cu khong gay.
 *
 * <h3>Vi sao chen o nhip lam TRONG lenh nay chu khong goi {@code TGAddMeasureAction}</h3>
 * {@code TGAddMeasureAction} co bo hoan tac rieng. Long mot lenh co bo hoan tac
 * vao mot lenh cung co bo hoan tac thi MOT thao tac cua nguoi dung sinh ra HAI
 * buoc hoan tac (BAY 21) - bam hoan tac mot lan se tra lai o nhip nhung giu lai
 * ban sao, nhin ra la nham. Nen o day goi thang
 * {@code TGSongManager.addNewMeasure} - dung ham ma chinh lenh kia goi, khong
 * phai viet lai phep chen.
 *
 * <h3>Chen bao nhieu o nhip</h3>
 * Du de ca ban sao nam GON trong vung vua chen, ke ca khi diem dat khong trung
 * dau o nhip: {@code ceil((do_lech_trong_o_nhip + do_dai_ban_sao) / do_dai_o_nhip)}.
 * Thieu mot o la duoi ban sao thoc sang nhac cu va an mat no - dung cai dang
 * phai tranh.
 */
public class TGDuplicateSelectionAction extends TGActionBase {

	public static final String NAME = "action.selection.duplicate";

	/** Do dich (tick) tu vung chon toi cho dat. Bo trong = ngay sau vung chon. */
	public static final String ATTRIBUTE_DELTA_TICK = "duplicateDeltaTick";

	/** True = chen o nhip trong roi dat vao; false/bo trong = ghi de. */
	public static final String ATTRIBUTE_INSERT_MEASURES = "duplicateInsertMeasures";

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
		TGSongManager songManager = getSongManager(context);
		long shift = this.readShift(context, selection, notes);
		if( shift == 0 ) {
			return;
		}
		if( this.readInsertMeasures(context) ) {
			TGSong song = ((TGSong) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG));
			if(!this.insertRoom(songManager, song, track, selection, notes, shift) ) {
				return;
			}
		}
		int placed = TGSelectionActionUtil.copyNotes(songManager, track, notes, shift, 0, false);
		TGSelectionActionUtil.Result result = TGSelectionActionUtil.getResult(context);
		if( result != null && placed > 0 ) {
			result.setDone(true);
			result.setSelection(selection.translated(shift, 0));
		}
	}

	private long readShift(TGActionContext context, TGScoreSelection selection, List<TGNote> notes) {
		Object value = context.getAttribute(ATTRIBUTE_DELTA_TICK);
		if( value instanceof Long ) {
			return ((Long) value).longValue();
		}
		return TGSelectionActionUtil.defaultDuplicateShift(selection, notes);
	}

	private boolean readInsertMeasures(TGActionContext context) {
		Object value = context.getAttribute(ATTRIBUTE_INSERT_MEASURES);
		return (value instanceof Boolean && ((Boolean) value).booleanValue());
	}

	/**
	 * Chen du o nhip trong o cho dat, de ban sao khong de len gi ca.
	 *
	 * @return false neu khong tim duoc cho dat (khi do lenh khong lam gi het -
	 *         khong duoc chen o nhip roi bo do, nhu vay la lam ban bai hat)
	 */
	private boolean insertRoom(TGSongManager songManager, TGSong song, TGTrack track,
			TGScoreSelection selection, List<TGNote> notes, long shift) {
		if( song == null ) {
			return false;
		}
		long destStart = (selection.getStartTick() + shift);
		TGMeasure destMeasure = songManager.getTrackManager().getMeasureAt(track, destStart);
		if( destMeasure == null ) {
			return false;
		}
		long measureStart = destMeasure.getStart();
		long measureLength = destMeasure.getHeader().getLength();
		if( measureLength <= 0 ) {
			return false;
		}
		long offset = (destStart - measureStart);
		long span = TGSelectionActionUtil.selectionSpan(selection, notes);
		if( span <= 0 ) {
			return false;
		}
		// Lam tron LEN: thua mot o nhip trong thi nhin thay va xoa duoc, thieu
		// mot o nhip thi duoi ban sao de len nhac cu va khong ai thay.
		int count = (int) (((offset + span) + (measureLength - 1)) / measureLength);
		if( count <= 0 ) {
			return false;
		}
		int number = destMeasure.getNumber();
		for(int i = 0; i < count; i ++) {
			songManager.addNewMeasure(song, number);
		}
		return true;
	}
}
