package app.chickenguitar.graphics.control;

import java.util.Iterator;

import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGTrack;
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
		if (track == null || midiValue < 0) {
			return null;
		}
		int maxFret = track.getMaxFret();
		int[] best = null;
		for (int number = 1; number <= track.stringCount(); number++) {
			int fret = (midiValue - track.getString(number).getValue());
			if (fret < 0 || fret > maxFret) {
				continue;
			}
			if (best == null || fret < best[1]) {
				best = new int[]{number, fret};
			}
		}
		return best;
	}
}
