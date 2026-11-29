package app.chickenguitar.graphics.control;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.song.models.TGVoice;
import app.chickenguitar.ui.resource.UIRectangle;
import app.chickenguitar.util.TGMusicKeyUtils;

/**
 * Do mot diem (x,y) tren man hinh ra vi tri trong ban nhac:
 * o nhip -> phach (thoi diem) -> day dan hoac bac tren khuong nhac.
 *
 * <p>Lop nay la HA TANG DUNG CHUNG cho moi cach nhap not: keo tha (T11), but
 * cam ung (T4), va ca cu cham chon not san co. Vi vay no THUAN LOGIC: khong
 * import gi cua Android, khong ve, khong goi action. Muon kiem thu thi dung
 * mot {@link TGLayout} da ve xong roi goi {@link #findHitPoint}.
 *
 * <h3>Vi sao khong can tu quy doi cuon va muc phong</h3>
 * Moi lan ve, {@code TGLayout.paintSong()} duoc goi voi {@code fromX = -scrollX}
 * va {@code fromY = -scrollY}, va no tinh lai {@code measure.getPosX()/getPosY()}
 * tu hai gia tri do. Nghia la toa do luu trong {@code TGMeasureImpl} DA LA toa
 * do man hinh, da tinh san ca cuon lan muc phong, dung cho ca hai bo cuc
 * ngang/doc. Tu nhan mot phep bien doi nua o day la nhan hai lan.
 *
 * <h3>Thu tu day - diem lat DUY NHAT</h3>
 * {@code TGChordImpl.paintDiagram()} ve so do hop am LAT nguoc (chi so 0 nam o
 * cot ngoai cung ben phai). Khuong tablature thi KHONG lat: engine ve day so 1
 * o dong TREN CUNG (xem {@code TGCaret.paintCaret}, {@code TGLayout.paintLines}).
 * Lop nay di theo khuong tablature, nen phep quy doi
 * {@code dong thu k tu tren (dem tu 0)  <->  day so k+1} nam o dung mot cho:
 * {@link #findStringNumber}. Khong duoc rai phep lat nay ra noi khac.
 */
public class TGHitTester {

	/** Cach dong day/khuong bao nhieu thi coi nhu khong con cham vao no. */
	private static final float TOLERANCE_LINES = 1.5f;

	private TGLayout layout;

	public TGHitTester(TGLayout layout) {
		this.layout = layout;
	}

	/**
	 * Do (x,y) ra vi tri trong ban nhac.
	 *
	 * @param voice be (voice) dang soan, de biet phach nao dang co not
	 * @return luon khac null; kiem tra {@link TGHitPoint#isValid()} truoc khi dung
	 */
	public TGHitPoint findHitPoint(float x, float y, int voice) {
		TGHitPoint hit = new TGHitPoint();
		hit.setRegion(TGHitPoint.REGION_NONE);
		hit.setMidiValue(-1);

		if (this.layout == null || this.layout.getSong() == null) {
			return hit;
		}
		TGTrackImpl track = this.findTrack(y);
		if (track == null) {
			return hit;
		}
		TGMeasureImpl measure = this.findMeasure(track, x, y);
		if (measure == null || measure.getTs() == null) {
			return hit;
		}
		hit.setTrack(track);
		hit.setMeasure(measure);

		this.applySlot(hit, measure, x, voice);
		this.applyRegion(hit, measure, y);

		return hit;
	}

	/** Be (track) nao dang o do cao y nay. */
	private TGTrackImpl findTrack(float y) {
		int number = this.layout.getTrackNumberAt(y);
		if (number < 0) {
			return null;
		}
		TGTrack track = this.layout.getSongManager().getTrack(this.layout.getSong(), number);
		return (track instanceof TGTrackImpl ? (TGTrackImpl) track : null);
	}

	/**
	 * O nhip nao chua diem nay. Phai so ca y: o bo cuc doc mot be co nhieu dong,
	 * nhieu o nhip cung khoang x nhung khac dong.
	 */
	private TGMeasureImpl findMeasure(TGTrackImpl track, float x, float y) {
		TGMeasureImpl best = null;
		float bestDistance = 0;

		Iterator<?> it = track.getMeasures();
		while (it.hasNext()) {
			TGMeasureImpl measure = (TGMeasureImpl) it.next();
			if (measure.isOutOfBounds() || measure.getTs() == null) {
				continue;
			}
			float x1 = measure.getPosX();
			float x2 = (x1 + measure.getWidth(this.layout) + measure.getSpacing());
			if (x < x1 || x > x2) {
				continue;
			}
			float y1 = measure.getPosY();
			float y2 = (y1 + measure.getTs().getSize());
			float distance = (y >= y1 && y <= y2 ? 0f : Math.min(Math.abs(y - y1), Math.abs(y - y2)));
			if (best == null || distance < bestDistance) {
				best = measure;
				bestDistance = distance;
			}
		}
		return best;
	}

	/**
	 * Khop vao phach gan nhat theo truc x.
	 *
	 * <p>Khong tu tinh nguoc tu x ra thoi diem: khoang cach VE cua engine khong
	 * ty le voi thoi gian NHAC (co them vach nhip, le dau o nhip, not dai hep hon
	 * ty le). Thay vao do lay chinh cac phach engine da dat san lam cac o de khop
	 * vao - dung nghia "khop vao phach gan nhat" va khong the lech.
	 */
	private void applySlot(TGHitPoint hit, TGMeasureImpl measure, float x, int voice) {
		float leftSpacing = measure.getHeaderImpl().getLeftSpacing(this.layout);
		float originX = (measure.getPosX() + leftSpacing);

		TGBeatImpl bestBeat = null;
		float bestX = originX;
		float bestDistance = -1;

		Iterator<TGBeat> it = measure.getBeats().iterator();
		while (it.hasNext()) {
			TGBeatImpl beat = (TGBeatImpl) it.next();
			float beatX = (originX + beat.getPosX() + beat.getSpacing(this.layout));
			float distance = Math.abs(x - beatX);
			if (bestDistance < 0 || distance < bestDistance) {
				bestBeat = beat;
				bestX = beatX;
				bestDistance = distance;
			}
		}

		hit.setBeat(bestBeat);
		hit.setSnapX(bestX);
		hit.setStart(bestBeat != null ? bestBeat.getStart() : measure.getStart());
	}

	/**
	 * Diem nay roi vao khuong tablature hay khuong nhac 5 dong, va o dong nao.
	 * Chi xet nhung khuong dang duoc hien.
	 */
	private void applyRegion(TGHitPoint hit, TGMeasureImpl measure, float y) {
		int style = this.layout.getStyle();
		boolean hasTab = ((style & TGLayout.DISPLAY_TABLATURE) != 0);
		boolean hasScore = ((style & TGLayout.DISPLAY_SCORE) != 0);

		float tabDistance = Float.MAX_VALUE;
		float scoreDistance = Float.MAX_VALUE;
		if (hasTab) {
			tabDistance = this.getDistanceToBand(y, this.getTabTop(measure), this.getTabBottom(measure));
		}
		if (hasScore) {
			scoreDistance = this.getDistanceToBand(y, this.getScoreTop(measure), this.getScoreBottom(measure));
		}

		if (hasTab && tabDistance <= scoreDistance) {
			hit.setRegion(TGHitPoint.REGION_TABLATURE);
			int stringNumber = this.findStringNumber(measure, y);
			hit.setStringNumber(stringNumber);
			hit.setSnapY(this.getStringY(measure, stringNumber));
		} else if (hasScore) {
			hit.setRegion(TGHitPoint.REGION_SCORE);
			int position = this.findScorePosition(measure, y);
			hit.setScorePosition(position);
			hit.setSnapY(this.getScoreTop(measure) + (position * (this.layout.getScoreLineSpacing() / 2f)));
			hit.setMidiValue(this.toMidiValue(measure, position));
		}
	}

	private float getDistanceToBand(float y, float top, float bottom) {
		float margin = (TOLERANCE_LINES * this.layout.getStringSpacing());
		if (y >= (top - margin) && y <= (bottom + margin)) {
			return 0f;
		}
		return Math.min(Math.abs(y - top), Math.abs(y - bottom));
	}

	private float getTabTop(TGMeasureImpl measure) {
		return (measure.getPosY() + measure.getTs().getPosition(TGTrackSpacing.POSITION_TABLATURE));
	}

	private float getTabBottom(TGMeasureImpl measure) {
		int count = Math.max(measure.getTrack().stringCount(), 1);
		return (this.getTabTop(measure) + ((count - 1) * this.layout.getStringSpacing()));
	}

	private float getScoreTop(TGMeasureImpl measure) {
		return (measure.getPosY() + measure.getTs().getPosition(TGTrackSpacing.POSITION_SCORE_MIDDLE_LINES));
	}

	private float getScoreBottom(TGMeasureImpl measure) {
		return (this.getScoreTop(measure) + (4f * this.layout.getScoreLineSpacing()));
	}

	/**
	 * DIEM LAT DUY NHAT. Dong thu k tinh tu tren (dem tu 0) la day so k+1 trong
	 * mo hinh. Giong cong thuc engine dung de VE (xem {@code TGCaret.paintCaret}):
	 * {@code y = tabTop + (number * stringSpacing) - stringSpacing}.
	 */
	private int findStringNumber(TGMeasureImpl measure, float y) {
		float spacing = this.layout.getStringSpacing();
		int count = Math.max(measure.getTrack().stringCount(), 1);
		if (spacing <= 0f) {
			return 1;
		}
		int row = Math.round((y - this.getTabTop(measure)) / spacing);
		return Math.max(1, Math.min(row + 1, count));
	}

	private float getStringY(TGMeasureImpl measure, int stringNumber) {
		float spacing = this.layout.getStringSpacing();
		return (this.getTabTop(measure) + ((stringNumber * spacing) - spacing));
	}

	/**
	 * Bac tren khuong nhac. Nguoc lai cong thuc ve cua engine:
	 * {@code scorePosY = TGNotation.computePosition(...) * (scoreLineSpacing / 2)}
	 * tinh tu {@code POSITION_SCORE_MIDDLE_LINES}.
	 */
	private int findScorePosition(TGMeasureImpl measure, float y) {
		float step = (this.layout.getScoreLineSpacing() / 2f);
		if (step <= 0f) {
			return 0;
		}
		return Math.round((y - this.getScoreTop(measure)) / step);
	}

	/**
	 * Bac tren khuong nhac -> cao do MIDI. Nguoc lai
	 * {@code TGNotation.computePosition()}:
	 * {@code position = clefOffset - noteIndex - 7 * octave}.
	 *
	 * @return cao do MIDI, hoac -1 neu ra ngoai khoang MIDI hop le
	 */
	private int toMidiValue(TGMeasureImpl measure, int position) {
		if (measure.getTrack().isPercussion()) {
			// Bo go khong co cao do theo khuong nhac - de phan goi y lo qua.
			return -1;
		}
		return toMidiValue(measure.getClef(), measure.getKeySignature(), position);
	}

	/**
	 * Bac tren khuong nhac -> cao do MIDI. HAM THUAN, de kiem thu duoc ma khong
	 * can thiet bi lan ban nhac: day la phep de sai nhat trong ca lop.
	 *
	 * <p>Chu y: mot bac tren khuong CHI ra duoc dung mot cao do (bac do cong
	 * dau hoa bieu cua no). Nghia la cac not ngoai giong khong the go vao bang
	 * khuong nhac - dung y nghia cua T13: moi vi tri tren khuong nhac deu san
	 * trong giong.
	 *
	 * @param clef         so hieu khoa nhac, dem tu 1
	 * @param keySignature hoa bieu, 0 = khong dau, 1..7 thang, 8..14 giang
	 * @param position     bac, cung quy uoc {@link TGNotation#computePosition}
	 * @return cao do MIDI, hoac -1 neu ra ngoai khoang MIDI hop le
	 */
	public static int toMidiValue(int clef, int keySignature, int position) {
		int clefOffset = TGNotation.getClefOffset(clef);
		if (clefOffset < 0) {
			return -1;
		}
		int total = (clefOffset - position);
		int octave = (int) Math.floor(total / 7.0);
		int noteIndex = (total - (7 * octave));

		int midiValue = TGMusicKeyUtils.midiNote(noteIndex, octave);
		int alteration = TGMusicKeyUtils.noteIndexAlteration(noteIndex, keySignature);
		if (alteration == TGMusicKeyUtils.SHARP) {
			midiValue++;
		} else if (alteration == TGMusicKeyUtils.FLAT) {
			midiValue--;
		}
		if (midiValue < TGMusicKeyUtils.MIN_MIDI_NOTE || midiValue > TGMusicKeyUtils.MAX_MIDI_NOTE) {
			return -1;
		}
		return midiValue;
	}

	/**
	 * Cao do MIDI -> bac tren khuong nhac. Cung phep tinh ma
	 * {@link TGNotation#computePosition} dung de VE, nhung khong can doi tuong
	 * not - de kiem thu vong tron (bac -> cao do -> bac) duoc.
	 */
	public static int toScorePosition(int clef, int keySignature, int midiValue) {
		int clefOffset = TGNotation.getClefOffset(clef);
		if (clefOffset < 0) {
			return 0;
		}
		int noteIndex = TGMusicKeyUtils.noteIndex(midiValue, keySignature);
		int noteOctave = TGMusicKeyUtils.noteOctave(midiValue, keySignature);
		return (clefOffset - noteIndex - (7 * noteOctave));
	}

	/**
	 * Day nao va ngan nao cho ra dung cao do nay. Uu tien day co ngan THAP nhat
	 * ma khong am - do la the bam tu nhien nhat.
	 *
	 * @return {@code new int[]{soHieuDay, ngan}} hoac null neu khong day nao voi duoc
	 */
	public int[] findStringAndFret(TGTrackImpl track, int midiValue) {
		return findStringAndFret(track, midiValue, null);
	}

	/**
	 * Nhu tren, nhung TRANH nhung day ma phach dich DA CO not (T71).
	 *
	 * <p>Cham mot cao do tren khuong 5 dong thi nguoi dung chi noi CAO DO, con
	 * day la do may chon. Neu may chon trung day dang co not thi not cu bi thay
	 * - "cham mot cai, mat mot not" - trong khi mot day khac van choi duoc dung
	 * cao do do. Nen: uu tien day CON TRONG co ngan thap nhat; khong day trong
	 * nao voi toi cao do nay thi moi quay ve day ngan thap nhat nhu cu (luc do
	 * thay not tren dung day la hanh vi dung).
	 *
	 * @param voice be cua phach dich, hoac null neu khong co phach nao
	 */
	public int[] findStringAndFret(TGTrackImpl track, int midiValue, TGVoice voice) {
		if (track == null || midiValue < 0) {
			return null;
		}
		int maxFret = track.getMaxFret();
		int[] best = null;
		int[] bestFree = null;
		for (int number = 1; number <= track.stringCount(); number++) {
			int fret = (midiValue - track.getString(number).getValue());
			if (fret < 0 || fret > maxFret) {
				continue;
			}
			if (best == null || fret < best[1]) {
				best = new int[]{number, fret};
			}
			if (!isStringTaken(voice, number) && (bestFree == null || fret < bestFree[1])) {
				bestFree = new int[]{number, fret};
			}
		}
		return (bestFree != null ? bestFree : best);
	}

	/** Be nay da co not tren day so {@code stringNumber} chua. */
	private boolean isStringTaken(TGVoice voice, int stringNumber) {
		if (voice == null || voice.isEmpty()) {
			return false;
		}
		for (TGNote note : voice.getNotes()) {
			if (note.getString() == stringNumber) {
				return true;
			}
		}
		return false;
	}

	// ====================================================================
	// T35 - do theo VUNG, khong phai theo diem
	//
	// Vi sao nam trong lop nay chu khong o mot lop moi: moi phep quy doi
	// y -> day / bac khuong nam o day (getTabTop, getStringY, getScoreTop), va
	// chu thich dau lop goi phep lat day la "DIEM LAT DUY NHAT". Mot lop moi se
	// phai chep lai chung - tuc la nhan doi dung cai diem lat ma ORIENT.md cam
	// rai ra noi khac.
	// ====================================================================

	/** Ban kinh coi la "cham trung mot not", tinh theo khoang cach day. */
	private static final float NOTE_HIT_LINES = 0.75f;

	/** Le ngang/doc them vao dai to sang, tinh theo khoang cach day. */
	private static final float BAND_PAD_LINES = 0.6f;

	/**
	 * Diem nay co nam TRONG dai ve cua mot o nhip khong (T35).
	 *
	 * <p><b>Can thiet vi {@link #findMeasure} KHONG tu choi theo y.</b> No tra ve
	 * o nhip GAN nhat, nen mot diem o giua khoang trang trang giay van cho ra mot
	 * o nhip. Dung thang no de quyet dinh "co quet chon khong" la quet chon o
	 * khap man hinh, va che do Soan mat han duong cuon mot ngon.
	 *
	 * <p>"Dai ve" lay ca le tren/duoi cua o nhip ({@code ts.getSize()}), khong chi
	 * rieng nam dong khuong - de keo tu khoang trong sat tren/duoi not van la quet
	 * chon, dung nghia "vung trong cua khuon nhac".
	 */
	public boolean isInsideStaffArea(float x, float y) {
		if (this.layout == null || this.layout.getSong() == null) {
			return false;
		}
		TGTrackImpl track = this.findTrack(y);
		if (track == null) {
			return false;
		}
		TGMeasureImpl measure = this.findMeasure(track, x, y);
		if (measure == null || measure.getTs() == null) {
			return false;
		}
		float top = measure.getPosY();
		float bottom = (top + measure.getTs().getSize());
		return (y >= top && y <= bottom);
	}

	/**
	 * Co not nao dung ngay duoi diem nay khong.
	 *
	 * <p>Day la cau hoi "cu keo nay bat dau tren mot not, hay tren cho trong".
	 * Keo tu cho trong -> quet chon; keo tu tren mot not -> danh cho viec DI
	 * CHUYEN not (chua lam, xem {@code docs/worklog/T35.md}).
	 *
	 * @return not gan nhat trong ban kinh, hoac null
	 */
	public TGNoteImpl findNoteAt(float x, float y) {
		if (this.layout == null || this.layout.getSong() == null) {
			return null;
		}
		TGTrackImpl track = this.findTrack(y);
		if (track == null) {
			return null;
		}
		TGMeasureImpl measure = this.findMeasure(track, x, y);
		if (measure == null || measure.getTs() == null) {
			return null;
		}
		int style = this.layout.getStyle();
		boolean hasTab = ((style & TGLayout.DISPLAY_TABLATURE) != 0);
		boolean hasScore = ((style & TGLayout.DISPLAY_SCORE) != 0);
		float tolX = (NOTE_HIT_LINES * this.layout.getStringSpacing());
		float tolTabY = (NOTE_HIT_LINES * this.layout.getStringSpacing());
		float tolScoreY = (NOTE_HIT_LINES * this.layout.getScoreLineSpacing());

		TGNoteImpl best = null;
		float bestDistance = -1;

		for (TGBeat beat : measure.getBeats()) {
			TGBeatImpl beatImpl = (TGBeatImpl) beat;
			for (int v = 0; v < beat.countVoices(); v++) {
				TGVoice voice = beat.getVoice(v);
				if (voice == null || voice.isRestVoice()) {
					continue;
				}
				for (TGNote note : voice.getNotes()) {
					TGNoteImpl noteImpl = (TGNoteImpl) note;
					float noteX = this.getNoteX(measure, beatImpl, noteImpl);
					float dx = Math.abs(x - noteX);
					if (dx > tolX) {
						continue;
					}
					if (hasTab) {
						float dy = Math.abs(y - this.getNoteTabY(measure, noteImpl));
						if (dy <= tolTabY && (bestDistance < 0 || (dx + dy) < bestDistance)) {
							best = noteImpl;
							bestDistance = (dx + dy);
						}
					}
					if (hasScore) {
						float dy = Math.abs(y - this.getNoteScoreY(measure, noteImpl));
						if (dy <= tolScoreY && (bestDistance < 0 || (dx + dy) < bestDistance)) {
							best = noteImpl;
							bestDistance = (dx + dy);
						}
					}
				}
			}
		}
		return best;
	}

	/**
	 * Quy mot hinh chu nhat tren man hinh ra mot vung chon theo toa do NHAC.
	 *
	 * <p>Khong co quy uoc chieu keo: hai diem duoc chuan hoa truoc moi viec khac,
	 * nen keo tu phai sang trai cho dung cung mot ket qua.
	 *
	 * <p>Be va khuong (tablature / khuong nhac 5 dong) lay theo DIEM NEO - cho
	 * ngon tay dat xuong - chu khong lay theo diem hien tai. Neu lay theo diem
	 * hien tai thi keo qua be khac giua duong se nhay vung chon sang be do, nhin
	 * nhu loi.
	 *
	 * @param selection vat chua ket qua (duoc ghi de). Khong duoc null.
	 * @param anchorX   x cho ngon tay dat xuong
	 * @param anchorY   y cho ngon tay dat xuong
	 * @param currentX  x hien tai
	 * @param currentY  y hien tai
	 */
	public void buildSelection(TGScoreSelection selection, float anchorX, float anchorY, float currentX, float currentY) {
		selection.clear();
		if (this.layout == null || this.layout.getSong() == null) {
			return;
		}
		TGTrackImpl track = this.findTrack(anchorY);
		if (track == null) {
			return;
		}
		TGMeasureImpl anchorMeasure = this.findMeasure(track, anchorX, anchorY);
		if (anchorMeasure == null || anchorMeasure.getTs() == null) {
			return;
		}
		float x1 = Math.min(anchorX, currentX);
		float x2 = Math.max(anchorX, currentX);
		float y1 = Math.min(anchorY, currentY);
		float y2 = Math.max(anchorY, currentY);

		// --- khoang thoi gian: lay chinh cac phach engine da dat san ---
		// Khong tinh nguoc tu x ra tick: khoang cach VE khong ty le voi thoi gian
		// NHAC (vach nhip, le dau o nhip, not dai hep hon ty le) - cung ly do da
		// ghi o applySlot().
		long startTick = Long.MAX_VALUE;
		long endTick = Long.MIN_VALUE;
		Iterator<?> it = track.getMeasures();
		while (it.hasNext()) {
			TGMeasureImpl measure = (TGMeasureImpl) it.next();
			if (measure.isOutOfBounds() || measure.getTs() == null) {
				continue;
			}
			float rowTop = measure.getPosY();
			float rowBottom = (rowTop + measure.getTs().getSize());
			if (y2 < rowTop || y1 > rowBottom) {
				continue;
			}
			float originX = (measure.getPosX() + measure.getHeaderImpl().getLeftSpacing(this.layout));
			for (TGBeat beat : measure.getBeats()) {
				TGBeatImpl beatImpl = (TGBeatImpl) beat;
				float beatX = (originX + beatImpl.getPosX() + beatImpl.getSpacing(this.layout));
				if (beatX < x1 || beatX > x2) {
					continue;
				}
				startTick = Math.min(startTick, beat.getStart());
				endTick = Math.max(endTick, beat.getStart());
			}
		}
		if (startTick > endTick) {
			return;
		}

		// --- khoang day ---
		int region = this.findRegion(anchorMeasure, anchorY);
		int stringCount = Math.max(track.stringCount(), 1);
		int minString = 1;
		int maxString = stringCount;

		float anchorRowTop = anchorMeasure.getPosY();
		float anchorRowBottom = (anchorRowTop + anchorMeasure.getTs().getSize());
		boolean singleRow = (y1 >= anchorRowTop && y2 <= anchorRowBottom);

		// Keo vat qua nhieu DONG nhac thi "khoang day" khong con nghia gi (moi
		// dong mot goc toa do khac) - luc do y nguoi dung la "moi not trong
		// khoang thoi gian nay". O khuong nhac 5 dong thi y la CAO DO chu khong
		// phai day, nen cung lay toan bo day: xem chu thich dau TGScoreSelection.
		if (singleRow && region == TGHitPoint.REGION_TABLATURE) {
			int a = this.findStringNumber(anchorMeasure, y1);
			int b = this.findStringNumber(anchorMeasure, y2);
			minString = Math.min(a, b);
			maxString = Math.max(a, b);
		}
		selection.set(track.getNumber(), startTick, endTick, minString, maxString, region);
	}

	/**
	 * Dai to sang cua vung chon, theo toa do man hinh - MOT hinh cho mot o nhip
	 * co phach duoc chon. Mot o nhip mot hinh (chu khong phai mot hinh cho ca
	 * vung chon) vi o bo cuc doc vung chon co the vat qua nhieu dong nhac.
	 */
	public List<UIRectangle> collectSelectionBands(TGScoreSelection selection) {
		List<UIRectangle> rectangles = new ArrayList<UIRectangle>();
		TGTrackImpl track = this.findTrackByNumber(selection);
		if (track == null) {
			return rectangles;
		}
		float pad = (BAND_PAD_LINES * this.layout.getStringSpacing());

		Iterator<?> it = track.getMeasures();
		while (it.hasNext()) {
			TGMeasureImpl measure = (TGMeasureImpl) it.next();
			if (measure.isOutOfBounds() || measure.getTs() == null) {
				continue;
			}
			float originX = (measure.getPosX() + measure.getHeaderImpl().getLeftSpacing(this.layout));
			float from = Float.MAX_VALUE;
			float to = -Float.MAX_VALUE;
			for (TGBeat beat : measure.getBeats()) {
				if (!selection.containsTick(beat.getStart())) {
					continue;
				}
				TGBeatImpl beatImpl = (TGBeatImpl) beat;
				float beatX = (originX + beatImpl.getPosX() + beatImpl.getSpacing(this.layout));
				from = Math.min(from, beatX);
				to = Math.max(to, beatX);
			}
			if (from > to) {
				continue;
			}
			int style = this.layout.getStyle();
			if ((style & TGLayout.DISPLAY_TABLATURE) != 0) {
				float top = this.getStringY(measure, selection.getMinString());
				float bottom = this.getStringY(measure, selection.getMaxString());
				rectangles.add(new UIRectangle(from - pad, top - pad, (to - from) + (2f * pad), (bottom - top) + (2f * pad)));
			}
			if ((style & TGLayout.DISPLAY_SCORE) != 0) {
				float top = (this.getScoreTop(measure) - this.layout.getScoreLineSpacing());
				float bottom = (this.getScoreBottom(measure) + this.layout.getScoreLineSpacing());
				rectangles.add(new UIRectangle(from - pad, top, (to - from) + (2f * pad), (bottom - top)));
			}
		}
		return rectangles;
	}

	/**
	 * O vuong to sang quanh tung not nam trong vung chon, theo toa do man hinh.
	 * Mot not duoc to sang o CA HAI khuong neu ca hai dang hien - no la cung mot
	 * not, nguoi dung thay no o hai cho.
	 */
	public List<UIRectangle> collectNoteMarks(TGScoreSelection selection) {
		List<UIRectangle> rectangles = new ArrayList<UIRectangle>();
		TGTrackImpl track = this.findTrackByNumber(selection);
		if (track == null) {
			return rectangles;
		}
		int style = this.layout.getStyle();
		boolean hasTab = ((style & TGLayout.DISPLAY_TABLATURE) != 0);
		boolean hasScore = ((style & TGLayout.DISPLAY_SCORE) != 0);
		float tabSize = this.layout.getStringSpacing();
		float scoreSize = this.layout.getScoreLineSpacing();

		Iterator<?> it = track.getMeasures();
		while (it.hasNext()) {
			TGMeasureImpl measure = (TGMeasureImpl) it.next();
			if (measure.isOutOfBounds() || measure.getTs() == null) {
				continue;
			}
			for (TGBeat beat : measure.getBeats()) {
				if (!selection.containsTick(beat.getStart())) {
					continue;
				}
				TGBeatImpl beatImpl = (TGBeatImpl) beat;
				for (int v = 0; v < beat.countVoices(); v++) {
					TGVoice voice = beat.getVoice(v);
					if (voice == null || voice.isRestVoice()) {
						continue;
					}
					for (TGNote note : voice.getNotes()) {
						if (!selection.contains(note)) {
							continue;
						}
						TGNoteImpl noteImpl = (TGNoteImpl) note;
						float x = this.getNoteX(measure, beatImpl, noteImpl);
						if (hasTab) {
							float y = this.getNoteTabY(measure, noteImpl);
							rectangles.add(new UIRectangle(x - tabSize, y - (tabSize / 2f), (2f * tabSize), tabSize));
						}
						if (hasScore) {
							float y = this.getNoteScoreY(measure, noteImpl);
							rectangles.add(new UIRectangle(x - scoreSize, y - (scoreSize / 2f), (2f * scoreSize), scoreSize));
						}
					}
				}
			}
		}
		return rectangles;
	}

	/**
	 * Diem neo cua mot vung chon tren MAN HINH (T36): dung cot cua phach dau
	 * tien duoc chon, dung dong cua day {@code minString}.
	 *
	 * <p>Vi sao can: de keo vung chon di, phai do ra "neu dich ngon tay tu day
	 * den kia thi vung chon roi vao phach nao, day nao". Cach do la lay diem neo
	 * roi cong them do dich cua ngon tay, xong nem vao {@link #findHitPoint} -
	 * tuc la DUNG lai phep khop phach san co, khong tu tinh nguoc tu x ra tick
	 * (khoang cach ve khong ty le voi thoi gian nhac - xem {@link #applySlot}).
	 *
	 * @return {@code new float[]{x, y}} hoac null neu khong tim thay phach dau
	 */
	public float[] findSelectionAnchor(TGScoreSelection selection) {
		TGTrackImpl track = this.findTrackByNumber(selection);
		if (track == null) {
			return null;
		}
		Iterator<?> it = track.getMeasures();
		while (it.hasNext()) {
			TGMeasureImpl measure = (TGMeasureImpl) it.next();
			if (measure.isOutOfBounds() || measure.getTs() == null) {
				continue;
			}
			float originX = (measure.getPosX() + measure.getHeaderImpl().getLeftSpacing(this.layout));
			for (TGBeat beat : measure.getBeats()) {
				if (beat.getStart() != selection.getStartTick()) {
					continue;
				}
				TGBeatImpl beatImpl = (TGBeatImpl) beat;
				float x = (originX + beatImpl.getPosX() + beatImpl.getSpacing(this.layout));
				float y = (selection.getRegion() == TGHitPoint.REGION_SCORE
						? this.getScoreTop(measure)
						: this.getStringY(measure, selection.getMinString()));
				return new float[]{x, y};
			}
		}
		return null;
	}

	/**
	 * Hinh chu nhat bao tron ca vung chon tren MAN HINH, hoac null neu vung chon
	 * khong co gi hien ra (cuon ra ngoai khung nhin).
	 *
	 * <p>Dung de dat thanh cong cu ngu canh (T36) ngay tren vung chon. Tinh bang
	 * cach gop cac dai ma {@link #collectSelectionBands} da tra ve - khong do
	 * lai mot lan nua, de thanh cong cu khong bao gio lech khoi cai dang to sang.
	 */
	public UIRectangle getSelectionBounds(TGScoreSelection selection) {
		List<UIRectangle> bands = this.collectSelectionBands(selection);
		if (bands.isEmpty()) {
			return null;
		}
		float x1 = Float.MAX_VALUE;
		float y1 = Float.MAX_VALUE;
		float x2 = -Float.MAX_VALUE;
		float y2 = -Float.MAX_VALUE;
		for (UIRectangle band : bands) {
			x1 = Math.min(x1, band.getX());
			y1 = Math.min(y1, band.getY());
			x2 = Math.max(x2, band.getX() + band.getWidth());
			y2 = Math.max(y2, band.getY() + band.getHeight());
		}
		return new UIRectangle(x1, y1, (x2 - x1), (y2 - y1));
	}

	private TGTrackImpl findTrackByNumber(TGScoreSelection selection) {
		if (this.layout == null || this.layout.getSong() == null || selection == null || !selection.isActive()) {
			return null;
		}
		TGTrack track = this.layout.getSongManager().getTrack(this.layout.getSong(), selection.getTrackNumber());
		return (track instanceof TGTrackImpl ? (TGTrackImpl) track : null);
	}

	/**
	 * Diem nay thuoc khuong nao. Cung phep so sanh ma {@link #applyRegion} dung,
	 * tach ra de dung lai duoc; dung hai phep khac nhau cho cung cau hoi la mam
	 * cho hai hanh vi lech nhau.
	 */
	private int findRegion(TGMeasureImpl measure, float y) {
		int style = this.layout.getStyle();
		boolean hasTab = ((style & TGLayout.DISPLAY_TABLATURE) != 0);
		boolean hasScore = ((style & TGLayout.DISPLAY_SCORE) != 0);

		float tabDistance = Float.MAX_VALUE;
		float scoreDistance = Float.MAX_VALUE;
		if (hasTab) {
			tabDistance = this.getDistanceToBand(y, this.getTabTop(measure), this.getTabBottom(measure));
		}
		if (hasScore) {
			scoreDistance = this.getDistanceToBand(y, this.getScoreTop(measure), this.getScoreBottom(measure));
		}
		if (hasTab && tabDistance <= scoreDistance) {
			return TGHitPoint.REGION_TABLATURE;
		}
		return (hasScore ? TGHitPoint.REGION_SCORE : TGHitPoint.REGION_NONE);
	}

	/** Toa do x tren man hinh cua mot not. Cung phep ma engine dung de VE no. */
	private float getNoteX(TGMeasureImpl measure, TGBeatImpl beat, TGNoteImpl note) {
		return (measure.getPosX() + measure.getHeaderImpl().getLeftSpacing(this.layout)
				+ note.getPosX() + beat.getSpacing(this.layout));
	}

	private float getNoteTabY(TGMeasureImpl measure, TGNoteImpl note) {
		return (this.getTabTop(measure) + note.getTabPosY());
	}

	private float getNoteScoreY(TGMeasureImpl measure, TGNoteImpl note) {
		return (this.getScoreTop(measure) + note.getScorePosY());
	}
}
