package app.chickenguitar.graphics.control.fingering;

import java.util.List;

import app.chickenguitar.song.models.TGString;
import app.chickenguitar.song.models.TGTrack;

/**
 * Can dan: len day that cua mot be + so ngan + offset chuyen dieu.
 *
 * <p>Lop nay la DIEM LAT DUY NHAT giua cao do MIDI va cap (day, ngan) cho bo
 * may the tay. Cong thuc lay y nguyen cua mo hinh nhac (xem ORIENT muc 5):
 * <pre>cao do = TGString.getValue() + ngan + TGTrack.getOffset()</pre>
 *
 * <p><b>Khong bao gio gia dinh 6 day chuan.</b> App co bass 4-5 day, ukulele,
 * dan 7 day va tuning la; moi thu doc tu {@link TGTrack}. Lop cung co ban
 * {@link #of(int[], int)} de kiem thu thuan logic khong can dung mo hinh nhac.
 */
public final class TGFretboard {

	/** Cao do day buong theo so hieu day: phan tu 0 = day so 1 (day mảnh nhat). */
	private final int[] openValues;

	/** Ngan cao nhat bam duoc, da BAO GOM (giong TGTrack.getMaxFret). */
	private final int maxFret;

	/** Offset chuyen dieu cua be. */
	private final int offset;

	private TGFretboard(int[] openValues, int maxFret, int offset) {
		this.openValues = openValues;
		this.maxFret = Math.max(0, maxFret);
		this.offset = offset;
	}

	/** Ban cho kiem thu / goi tu ben ngoai mo hinh nhac. */
	public static TGFretboard of(int[] openValues, int maxFret) {
		return of(openValues, maxFret, 0);
	}

	public static TGFretboard of(int[] openValues, int maxFret, int offset) {
		if (openValues == null || openValues.length < 1) {
			throw new IllegalArgumentException("can dan phai co it nhat mot day");
		}
		int[] copy = new int[openValues.length];
		System.arraycopy(openValues, 0, copy, 0, openValues.length);
		return new TGFretboard(copy, maxFret, offset);
	}

	/** Doc len day THAT cua be - khong hardcode gi. */
	public static TGFretboard fromTrack(TGTrack track) {
		if (track == null) {
			throw new IllegalArgumentException("track null");
		}
		List<TGString> strings = track.getStrings();
		int[] values = new int[strings.size()];
		for (int i = 0; i < values.length; i++) {
			values[i] = strings.get(i).getValue();
		}
		return new TGFretboard(values, track.getMaxFret(), track.getOffset());
	}

	public int stringCount() {
		return this.openValues.length;
	}

	public int maxFret() {
		return this.maxFret;
	}

	public int offset() {
		return this.offset;
	}

	/** Cao do day buong cua day so {@code number} (1 .. stringCount). */
	public int openValue(int number) {
		return this.openValues[number - 1];
	}

	/** Cao do khi bam day so {@code number} tai {@code fret}. */
	public int pitchAt(int number, int fret) {
		return (this.openValue(number) + fret + this.offset);
	}

	/**
	 * Ngan phai bam tren day {@code number} de ra cao do {@code midiValue}.
	 *
	 * @return ngan trong [0, maxFret], hoac -1 neu day nay khong voi tới cao do do
	 */
	public int fretFor(int number, int midiValue) {
		if (number < 1 || number > this.stringCount()) {
			return -1;
		}
		int fret = (midiValue - this.openValue(number) - this.offset);
		if (fret < 0 || fret > this.maxFret) {
			return -1;
		}
		return fret;
	}
}
