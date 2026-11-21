package app.chickenguitar.android.action.impl.selection;

import java.util.ArrayList;
import java.util.List;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.graphics.control.TGScoreSelection;
import app.chickenguitar.song.managers.TGMeasureManager;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.song.models.TGMeasure;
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
 * <h3>Doc truoc, xoa sau, dat cuoi</h3>
 * Ba pha tach roi, va day KHONG phai cho cau truc: neu xoa dan trong luc dang
 * doc thi {@code removeNote} co the gop/tach beat ngay duoi chan vong lap, va
 * nhung not chua doc toi se bi doc sai hoac mat. Nen pha 1 chi SAO ra
 * ({@link Entry}), pha 2 xoa het, pha 3 dat lai.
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

	/** Mot not da duoc SAO ra khoi mo hinh, kem cho no se toi. */
	private static class Entry {
		private TGNote note;
		private TGDuration duration;
		private long destStart;
		private int voiceIndex;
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
		TGSongManager songManager = getSongManager(context);
		TGMeasureManager measureManager = songManager.getMeasureManager();

		// --- pha 1: sao ra ---
		List<TGNote> notes = selection.collectNotes(track);
		if( notes.isEmpty() ) {
			return;
		}
		List<Entry> entries = new ArrayList<Entry>();
		for(TGNote note : notes) {
			int destString = (note.getString() + deltaString);
			if( destString < 1 || destString > track.stringCount() ) {
				// Ra ngoai can dan thi bo not do, khong ep ve day gan nhat: ep la
				// doi cao do thay nguoi dung. Ben goi da chan truoc bang cach kep
				// do dich, nen duong nay chi la luoi an toan.
				continue;
			}
			Entry entry = new Entry();
			entry.note = note.clone(songManager.getFactory());
			entry.note.setString(destString);
			entry.duration = note.getVoice().getDuration().clone(songManager.getFactory());
			entry.destStart = (note.getVoice().getBeat().getStart() + deltaTick);
			entry.voiceIndex = note.getVoice().getIndex();
			entries.add(entry);
		}
		if( entries.isEmpty() ) {
			return;
		}

		// --- pha 2: xoa het cho cu ---
		for(TGNote note : notes) {
			measureManager.removeNote(note);
		}

		// --- pha 3: dat vao cho moi ---
		for(Entry entry : entries) {
			TGMeasure destMeasure = songManager.getTrackManager().getMeasureAt(track, entry.destStart);
			if( destMeasure == null ) {
				// Keo ra ngoai bai hat: bo not do. Khong tu them o nhip moi - them
				// o nhip la mot quyet dinh khac, phai do nguoi dung bam.
				continue;
			}
			measureManager.addNote(destMeasure, entry.destStart, entry.note, entry.duration, entry.voiceIndex);
		}
	}
}
