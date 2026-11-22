package app.chickenguitar.android.action.impl.selection;

import java.util.List;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.graphics.control.TGScoreSelection;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;

/**
 * Di chuyen moi not trong mot vung chon di mot khoang thoi gian va/hoac mot so
 * day (T36a).
 *
 * <h3>Vi sao phai la lenh RIENG</h3>
 * Lenh chep/dan co san chi lam viec o muc <b>ca o nhip</b>
 * ({@code TGCopyMeasureAction} / {@code TGPasteMeasureAction}) hoac <b>mot
 * beat</b> ({@code TGCopyBeatAction}). Khong lenh nao nhan mot khoang tick +
 * khoang day tuy y. Con {@code TGMoveBeatsAction} doi CA o nhip tro ve sau, la
 * viec khac han.
 *
 * <h3>Hoan tac: sao ca bai, khong sao mot o nhip</h3>
 * Dang ky voi {@code UNDOABLE_SONG_GENERIC}. {@code UNDOABLE_MEASURE_GENERIC}
 * chi chup dung MOT o nhip - o nhip o {@code ATTRIBUTE_MEASURE} - con mot cu di
 * chuyen vat qua nhieu o nhip ca o dau di lan dau den. Lenh dan o nhip co san
 * cung dung song-generic vi dung ly do do.
 *
 * <p>Phai dang ky o CA HAI cho, neu khong no im lang khong lam gi:
 * {@code TGActionInstaller.installAction} va {@code TGActionConfigMap.map}.
 */
public class TGMoveSelectionAction extends TGActionBase {

	public static final String NAME = "action.selection.move";

	/** {@code Long} - doi bao nhieu tick. Am = ve truoc. */
	public static final String ATTRIBUTE_DELTA_TICK = "selectionDeltaTick";
	/** {@code Integer} - doi bao nhieu day. Duong = xuong day tram hon. */
	public static final String ATTRIBUTE_DELTA_STRING = "selectionDeltaString";
	/**
	 * {@code Boolean}, co the bo trong (T39) - true thi <b>chen o nhip trong</b>
	 * o cho dat roi doi vao do, day phan nhac phia sau lui lai. Bo trong hoac
	 * false thi ghi de len cai dang co, y nhu T36a.
	 *
	 * <p>Them thuoc tinh vao lenh cu chu khong viet lenh moi: lenh moi phai dang
	 * ky o CA HAI cho (BAY 1), sot mot cho la loi cam; con co
	 * {@code UNDOABLE_SONG_GENERIC} dang co thi van dung cho duong moi.
	 */
	public static final String ATTRIBUTE_INSERT_MEASURES = "selectionInsertMeasures";

	public TGMoveSelectionAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context) {
		if(!TGModeManager.requireEditable(getContext()) ) {
			return;
		}
		TGScoreSelection selection = TGSelectionActionUtil.getSelection(context);
		Long deltaTickValue = (Long) context.getAttribute(ATTRIBUTE_DELTA_TICK);
		Integer deltaStringValue = (Integer) context.getAttribute(ATTRIBUTE_DELTA_STRING);
		if( selection == null || deltaTickValue == null || deltaStringValue == null ) {
			return;
		}
		long deltaTick = deltaTickValue.longValue();
		int deltaString = deltaStringValue.intValue();
		if( deltaTick == 0 && deltaString == 0 ) {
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
		// Do dich dung DE DOI co the khac do dich nguoi dung chon, khi viec chen o
		// nhip day chinh vung chon lui lai - xem
		// {@code TGSelectionActionUtil.insertRoom}. Vung chon moi thi van tinh
		// theo do dich NGUOI DUNG CHON.
		long moveTick = deltaTick;
		boolean insert = this.readInsertMeasures(context);
		if( insert ) {
			TGSong song = ((TGSong) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG));
			Long adjusted = TGSelectionActionUtil.insertRoom(songManager, song, track, selection, notes, deltaTick);
			if( adjusted == null ) {
				return;
			}
			moveTick = adjusted.longValue();
		}
		// Ghi de (T40) = xoa not cu o dung vung den roi moi doi cum not vao. Vung
		// nguon va vung dich GIAO NHAU khi chi dich 1-2 phach, nen phep xoa do
		// phai loai chinh cum not dang chuyen - xem copyNotes. Duong "Chen o
		// nhip" khong can xoa gi: o nhip vua chen con rong.
		int placed = TGSelectionActionUtil.copyNotes(songManager, track, selection, notes,
				moveTick, deltaString, true, !insert);
		// Duong tra ket qua: can cho buoc dat cho cua T39 (vung chon phai NHAY
		// SANG cho moi, khong thi dai to sang o lai cho da khong con not nao).
		// Duong keo tay cua T36a khong dat `Result` nen no khong doc gi o day va
		// van tu lo viec nhay vung chon nhu cu.
		TGSelectionActionUtil.Result result = TGSelectionActionUtil.getResult(context);
		if( result != null && placed > 0 ) {
			result.setDone(true);
			result.setSelection(selection.translated(deltaTick, deltaString));
		}
	}

	private boolean readInsertMeasures(TGActionContext context) {
		Object value = context.getAttribute(ATTRIBUTE_INSERT_MEASURES);
		return (value instanceof Boolean && ((Boolean) value).booleanValue());
	}
}
