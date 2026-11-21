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
		TGSelectionActionUtil.copyNotes(getSongManager(context), track, notes, deltaTick, deltaString, true);
	}
}
