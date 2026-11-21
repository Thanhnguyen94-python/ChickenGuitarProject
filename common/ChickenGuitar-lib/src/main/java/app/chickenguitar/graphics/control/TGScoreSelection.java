package app.chickenguitar.graphics.control;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.song.models.TGVoice;

/**
 * Mot vung dang duoc chon tren khuon nhac (T35).
 *
 * <h3>Vi sao KHONG luu danh sach doi tuong not</h3>
 * Cach hien nhien la "quet xong thi nho lai danh sach {@code TGNote} nam trong
 * khung". Cach do hong ngay lan sua dau tien: moi lenh sua ban nhac di qua bo
 * hoan tac, va bo hoan tac thay the ca o nhip bang ban sao khac - danh sach con
 * tro cu tro vao nhung doi tuong khong con thuoc bai hat nua. Nhin tu ngoai la
 * "chon roi, bam xoa thi khong xoa gi".
 *
 * <p>Nen vung chon duoc luu bang <b>toa do NHAC</b>, khong phai bang con tro:
 * mot be, mot khoang thoi gian (tick), mot khoang day. Ba thu do khong doi khi
 * ban nhac duoc dan trang lai, va dung la ba thu ma <b>xoa / chuyen quang / doi
 * truong do</b> can biet. Doi chieu mot not vao vung chon la phep so sanh so,
 * khong can tra bang.
 *
 * <h3>Khoang day co nghia gi o khuong nhac 5 dong</h3>
 * O vung tablature, y cua mot not la day cua no, nen khoang day la that. O
 * khuong nhac 5 dong thi y la cao do, khong phai day - keo doc o do khong noi
 * len "nhung day nao". Vi vay khi quet trong vung khuong nhac,
 * {@link TGHitTester} dat khoang day la TOAN BO so day cua be: y nghia tro
 * thanh "moi not trong khoang thoi gian nay". Dung nhu nguoi dung cho doi, va
 * khong sinh ra mot y nghia thu hai cho cung mot o du lieu.
 *
 * <h3>Khong co quy uoc chieu keo</h3>
 * Lop nay chi nhan gia tri da chuan hoa (min/max). Keo tu phai sang trai hay
 * trai sang phai cho ra cung mot vung chon - chu du an da chot ro dieu nay.
 *
 * <p>Thuan logic: khong import gi cua Android, khong ve, khong goi action.
 */
public class TGScoreSelection {

	/** Be (track) chua vung chon, dem tu 1. 0 = chua co vung chon. */
	private int trackNumber;

	/** Tick cua phach dau tien duoc chon. */
	private long startTick;

	/** Tick cua phach cuoi cung duoc chon (bao gom ca no). */
	private long endTick;

	/** So hieu day nho nhat duoc chon, dem tu 1 (1 = day cao nhat). */
	private int minString;

	/** So hieu day lon nhat duoc chon, bao gom ca no. */
	private int maxString;

	/**
	 * Khuong nao da sinh ra vung chon nay: {@link TGHitPoint#REGION_TABLATURE}
	 * hoac {@link TGHitPoint#REGION_SCORE}. Dung de VE cho dung khuong; viec doi
	 * chieu not thi khong dung toi no.
	 */
	private int region;

	public TGScoreSelection() {
		this.clear();
	}

	/** Bo chon. Sau loi goi nay {@link #isActive()} tra false. */
	public void clear() {
		this.trackNumber = 0;
		this.startTick = 0;
		this.endTick = -1;
		this.minString = 0;
		this.maxString = -1;
		this.region = TGHitPoint.REGION_NONE;
	}

	/**
	 * Dat vung chon. Tu chuan hoa, nen ben goi khong phai lo thu tu hai dau.
	 *
	 * @param trackNumber be, dem tu 1
	 * @param tickA       tick mot dau
	 * @param tickB       tick dau con lai
	 * @param stringA     day mot dau, dem tu 1
	 * @param stringB     day dau con lai
	 * @param region      khuong da sinh ra vung chon
	 */
	public void set(int trackNumber, long tickA, long tickB, int stringA, int stringB, int region) {
		this.trackNumber = trackNumber;
		this.startTick = Math.min(tickA, tickB);
		this.endTick = Math.max(tickA, tickB);
		this.minString = Math.min(stringA, stringB);
		this.maxString = Math.max(stringA, stringB);
		this.region = region;
	}

	public void copyFrom(TGScoreSelection other) {
		if( other == null ) {
			this.clear();
			return;
		}
		this.trackNumber = other.trackNumber;
		this.startTick = other.startTick;
		this.endTick = other.endTick;
		this.minString = other.minString;
		this.maxString = other.maxString;
		this.region = other.region;
	}

	/**
	 * Co vung chon dung dan khong. Mot vung chon rong (khong phach nao, khong day
	 * nao) KHONG duoc coi la dang chon: no se ve ra mot vach mong vo nghia va lam
	 * cac lenh sau tuong la co viec de lam.
	 */
	public boolean isActive() {
		return (this.trackNumber > 0 && this.endTick >= this.startTick && this.maxString >= this.minString);
	}

	/**
	 * Not nay co nam trong vung chon khong.
	 *
	 * <p>Chi so sanh so - khong so sanh dong nhat doi tuong - nen van dung sau khi
	 * ban nhac duoc dan trang lai hay sau mot lan hoan tac.
	 */
	public boolean contains(TGNote note) {
		if(!this.isActive() || note == null ) {
			return false;
		}
		if( note.getVoice() == null || note.getVoice().getBeat() == null ) {
			return false;
		}
		if( note.getVoice().getBeat().getMeasure() == null
				|| note.getVoice().getBeat().getMeasure().getTrack() == null
				|| note.getVoice().getBeat().getMeasure().getTrack().getNumber() != this.trackNumber ) {
			return false;
		}
		long start = note.getVoice().getBeat().getStart();
		if( start < this.startTick || start > this.endTick ) {
			return false;
		}
		return (note.getString() >= this.minString && note.getString() <= this.maxString);
	}

	/** Phach bat dau o tick nay co nam trong khoang thoi gian duoc chon khong. */
	public boolean containsTick(long tick) {
		return (this.isActive() && tick >= this.startTick && tick <= this.endTick);
	}

	/**
	 * Nhung not that su dang nam trong vung chon, doc tu bai hat (T36).
	 *
	 * <p><b>Day la DINH NGHIA DUY NHAT cua "nhung not dang duoc chon".</b> Ca
	 * lenh di chuyen, lenh xoa, va sau nay ca thang/giang va truong do deu goi
	 * vao day. Neu de moi lenh tu lap vong thi "vung chon" se co nhieu nghia
	 * khac nhau tuy lenh - dung kieu hai danh sach lech nhau ma {@code CLAUDE.md}
	 * cam.
	 *
	 * <p>Tra ve danh sach moi moi lan goi, va KHONG nho lai: con tro {@code TGNote}
	 * chet ngay sau mot lan hoan tac (xem chu thich dau lop). Cho nen goi lai
	 * ngay truoc khi dung, dung giu lai.
	 *
	 * @param track be chua vung chon. Khong doi chieu so hieu be o day - ben goi
	 *              da phai lay dung be tu {@link #getTrackNumber()}.
	 * @return danh sach not, co the rong. Khong bao gio null.
	 */
	public List<TGNote> collectNotes(TGTrack track) {
		List<TGNote> notes = new ArrayList<TGNote>();
		if(!this.isActive() || track == null ) {
			return notes;
		}
		Iterator<TGMeasure> measures = track.getMeasures();
		while( measures.hasNext() ) {
			TGMeasure measure = measures.next();
			for(TGBeat beat : measure.getBeats()) {
				if(!this.containsTick(beat.getStart()) ) {
					continue;
				}
				for(int v = 0; v < beat.countVoices(); v ++) {
					TGVoice voice = beat.getVoice(v);
					if( voice == null || voice.isRestVoice() ) {
						continue;
					}
					for(TGNote note : voice.getNotes()) {
						if( this.contains(note) ) {
							notes.add(note);
						}
					}
				}
			}
		}
		return notes;
	}

	/**
	 * Vung chon nay doi di {@code deltaTick} ve thoi gian va {@code deltaString}
	 * ve day (T36). Dung cho HAI viec: ve bong mo o cho sap dat, va chuyen vung
	 * chon sang cho moi sau khi di chuyen xong.
	 *
	 * <p>Tra ve vat MOI, khong sua vat goc: luc dang keo thi vung chon cu van
	 * phai con nguyen tren man hinh de nguoi dung thay "tu day sang day".
	 */
	public TGScoreSelection translated(long deltaTick, int deltaString) {
		TGScoreSelection moved = new TGScoreSelection();
		if( this.isActive() ) {
			moved.set(this.trackNumber, this.startTick + deltaTick, this.endTick + deltaTick,
					this.minString + deltaString, this.maxString + deltaString, this.region);
		}
		return moved;
	}

	public int getTrackNumber() {
		return this.trackNumber;
	}

	public long getStartTick() {
		return this.startTick;
	}

	public long getEndTick() {
		return this.endTick;
	}

	public int getMinString() {
		return this.minString;
	}

	public int getMaxString() {
		return this.maxString;
	}

	public int getRegion() {
		return this.region;
	}
}
