package app.chickenguitar.android.action.impl.selection;

import java.util.ArrayList;
import java.util.List;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.graphics.control.TGScoreSelection;
import app.chickenguitar.song.managers.TGMeasureManager;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.song.models.TGTrack;

/**
 * Phan dung chung cua cac lenh lam viec tren mot vung chon (T36).
 *
 * <p>Ton tai de "vung chon nay gom nhung not nao" va "chep mot tap not sang cho
 * khac" chi duoc tra loi o DUNG MOT cho. Moi lenh tu lap mot vong quet rieng la
 * cach chac chan nhat de hai lenh hieu khac nhau ve cung mot vung chon sau vai
 * thang - dung loai lech ma {@code CLAUDE.md} goi la "danh sach thu hai".
 */
public final class TGSelectionActionUtil {

	/** Ten thuoc tinh: {@link TGScoreSelection} ma lenh phai lam viec tren. */
	public static final String ATTRIBUTE_SELECTION = "scoreSelection";

	/** Ten thuoc tinh: vat {@link Result} de lenh ghi ket qua nguoc ve ben goi. */
	public static final String ATTRIBUTE_RESULT = "selectionResult";

	/**
	 * Duong tra ket qua nguoc ve cho ben goi.
	 *
	 * <h3>Vi sao can</h3>
	 * {@code TGActionProcessor.process()} chay o luong khac va {@code setOnFinish}
	 * KHONG duoc dua {@code TGActionContext} vao, nen khong co cach nao doc lai
	 * thuoc tinh ma lenh vua dat. Ma hai viec cua T36b thi bat buoc phai biet ket
	 * qua: nhan ban phai cho vung chon NHAY SANG ban sao, va thang/giang co the
	 * TU CHOI ca cu (khi mot not khong con nua cung de di) - khong noi ra thi no
	 * dung la kieu loi cam ma du an da dinh nhieu lan.
	 *
	 * <p>Ben goi tao vat nay, nhet vao thuoc tinh, roi doc lai trong
	 * {@code setOnFinish} - luc do lenh da chay xong tren cung luong do.
	 */
	public static class Result {

		private boolean done;
		private TGScoreSelection selection;

		public boolean isDone() {
			return this.done;
		}

		public void setDone(boolean done) {
			this.done = done;
		}

		public TGScoreSelection getSelection() {
			return this.selection;
		}

		public void setSelection(TGScoreSelection selection) {
			this.selection = selection;
		}
	}

	public static Result getResult(TGActionContext context) {
		Object value = context.getAttribute(ATTRIBUTE_RESULT);
		return (value instanceof Result ? (Result) value : null);
	}

	private TGSelectionActionUtil() {
	}

	public static TGScoreSelection getSelection(TGActionContext context) {
		Object value = context.getAttribute(ATTRIBUTE_SELECTION);
		if(!(value instanceof TGScoreSelection) ) {
			return null;
		}
		TGScoreSelection selection = (TGScoreSelection) value;
		return (selection.isActive() ? selection : null);
	}

	/** Be chua vung chon, tra ve null neu khong con (vi du vua xoa be). */
	public static TGTrack findTrack(TGActionContext context, TGScoreSelection selection) {
		TGSongManager songManager = (TGSongManager) context.getAttribute(TGSongManager.class.getName());
		TGSong song = (TGSong) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG);
		if( songManager == null || song == null || selection == null ) {
			return null;
		}
		return songManager.getTrack(song, selection.getTrackNumber());
	}

	/**
	 * Be rong THAT SU cua vung chon theo tick - tu dau phach dau toi HET phach cuoi.
	 *
	 * <p>Khong phai {@code endTick - startTick}: khoang do do tu DAU phach dau toi
	 * DAU phach cuoi, nen cai gi dat sat sau no se de len chinh phach cuoi. Phai
	 * cong them do dai cua phach cuoi.
	 *
	 * <p>O day chu khong o tung lenh: ca "nhan ban dat ngay sau" lan "chen du o
	 * nhip de chua ban sao" deu hoi dung con so nay. Hai cho tu tinh lay la dung
	 * cai ma {@code CLAUDE.md} goi la danh sach thu hai - chac chan lech nhau.
	 */
	public static long selectionSpan(TGScoreSelection selection, List<TGNote> notes) {
		long tail = 0;
		for(TGNote note : notes) {
			if( note.getVoice().getBeat().getStart() != selection.getEndTick() ) {
				continue;
			}
			tail = Math.max(tail, note.getVoice().getDuration().getTime());
		}
		if( tail <= 0 ) {
			return 0;
		}
		return ((selection.getEndTick() - selection.getStartTick()) + tail);
	}

	/** Cho dat mac dinh cua nut Nhan ban: ngay sau vung chon. */
	public static long defaultDuplicateShift(TGScoreSelection selection, List<TGNote> notes) {
		return selectionSpan(selection, notes);
	}

	/**
	 * Chen du o nhip TRONG o cho dat, de cum not dat vao do khong de len gi ca.
	 *
	 * <p>Dung chung cho nhan ban (T37) va di chuyen (T39). Hai lenh tu chen lay
	 * la dung cai {@code CLAUDE.md} goi la "danh sach thu hai": phep tinh so o
	 * nhip phai chen chac chan lech nhau sau vai thang.
	 *
	 * <h3>Chen bao nhieu o nhip</h3>
	 * Du de cum not nam GON trong vung vua chen, ke ca khi diem dat khong trung
	 * dau o nhip: {@code ceil((do_lech_trong_o_nhip + do_dai_cum) / do_dai_o_nhip)}.
	 * Lam tron LEN: thua mot o nhip trong thi nhin thay va xoa duoc, thieu mot o
	 * thi duoi cum not thoc sang nhac cu va an mat no.
	 *
	 * <h3>Vi sao tra ve mot do dich KHAC (loi cua T37, sua o T39)</h3>
	 * {@code addNewMeasure} day moi o nhip tu cho chen tro di lui lai - ke ca
	 * chinh VUNG CHON, khi cho dat nam TRUOC no (nguoi dung bam ◀ Lui). Ma
	 * {@link #copyNotes} doc {@code beat.getStart()} <b>sau</b> khi chen, nen
	 * {@code nguon + do_dich} se tro sang nhac cu da bi day di, khong vao nhung o
	 * nhip vua chen. Nen o day do moc thoi gian SONG cua cum not truoc va sau khi
	 * chen roi bu dung bang do lech do.
	 *
	 * @return do dich phai dung cho {@link #copyNotes}, hoac {@code null} neu
	 *         khong tim duoc cho dat (khi do KHONG chen gi - khong duoc chen o
	 *         nhip roi bo do, nhu vay la lam ban bai hat)
	 */
	public static Long insertRoom(TGSongManager songManager, TGSong song, TGTrack track,
			TGScoreSelection selection, List<TGNote> notes, long shift) {
		if( song == null || track == null || selection == null ) {
			return null;
		}
		long destStart = (selection.getStartTick() + shift);
		TGMeasure destMeasure = songManager.getTrackManager().getMeasureAt(track, destStart);
		if( destMeasure == null ) {
			return null;
		}
		long measureStart = destMeasure.getStart();
		long measureLength = destMeasure.getHeader().getLength();
		if( measureLength <= 0 ) {
			return null;
		}
		long offset = (destStart - measureStart);
		long span = selectionSpan(selection, notes);
		if( span <= 0 ) {
			return null;
		}
		int count = (int) (((offset + span) + (measureLength - 1)) / measureLength);
		if( count <= 0 ) {
			return null;
		}
		int number = destMeasure.getNumber();
		long before = liveStart(notes);
		for(int i = 0; i < count; i ++) {
			songManager.addNewMeasure(song, number);
		}
		long after = liveStart(notes);
		return Long.valueOf(shift - (after - before));
	}

	/** Moc thoi gian SONG cua cum not - doc lai tu mo hinh, khong tu so da nho. */
	private static long liveStart(List<TGNote> notes) {
		long start = Long.MAX_VALUE;
		for(TGNote note : notes) {
			start = Math.min(start, note.getVoice().getBeat().getStart());
		}
		return (start == Long.MAX_VALUE ? 0 : start);
	}

	/** Mot not da duoc SAO ra khoi mo hinh, kem cho no se toi. */
	private static class Entry {
		private TGNote note;
		private TGDuration duration;
		private long destStart;
		private int voiceIndex;
	}

	/**
	 * Chep (hoac di chuyen) mot tap not di {@code deltaTick} ve thoi gian va
	 * {@code deltaString} ve day.
	 *
	 * <h3>Doc truoc, xoa sau, dat cuoi</h3>
	 * Ba pha tach roi, va day KHONG phai cho cau truc: neu xoa dan trong luc dang
	 * doc thi {@code removeNote} co the gop/tach beat ngay duoi chan vong lap, va
	 * nhung not chua doc toi se bi doc sai hoac mat.
	 *
	 * @param removeSource true = di chuyen (xoa cho cu), false = nhan ban
	 * @return so not that su da dat duoc vao cho moi
	 */
	public static int copyNotes(TGSongManager songManager, TGTrack track, List<TGNote> notes,
			long deltaTick, int deltaString, boolean removeSource) {
		TGMeasureManager measureManager = songManager.getMeasureManager();

		// --- pha 1: sao ra ---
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
			return 0;
		}

		// --- pha 2: xoa cho cu (chi khi di chuyen) ---
		if( removeSource ) {
			for(TGNote note : notes) {
				measureManager.removeNote(note);
			}
		}

		// --- pha 3: dat vao cho moi ---
		int placed = 0;
		for(Entry entry : entries) {
			TGMeasure destMeasure = songManager.getTrackManager().getMeasureAt(track, entry.destStart);
			if( destMeasure == null ) {
				// Ra ngoai bai hat: bo not do. Khong tu them o nhip moi - them o
				// nhip la mot quyet dinh khac, phai do nguoi dung bam.
				continue;
			}
			measureManager.addNote(destMeasure, entry.destStart, entry.note, entry.duration, entry.voiceIndex);
			placed ++;
		}
		return placed;
	}
}
