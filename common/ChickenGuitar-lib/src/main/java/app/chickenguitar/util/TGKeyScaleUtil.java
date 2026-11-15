package app.chickenguitar.util;

/**
 * Giong (tong) cua ban nhac, tinh thuan bang thuat toan tu hoa bieu.
 *
 * <p>Dung cho T13 muc 1 (goi y vi tri dung tong). KHONG dung {@code TGScale}:
 * lop do la lop truu tuong, bang 12 not phai do ben ngoai dien vao, va trong du
 * an nay khong co cho nao dien. Trong khi do {@code TGMeasure.keySignature} da
 * xac dinh tron bo 7 bac cua giong - khong can gi them.
 *
 * <p>Quy uoc hoa bieu giong het phan con lai cua du an:
 * 0 = khong dau, 1..7 = 1..7 dau thang, 8..14 = 1..7 dau giang.
 */
public class TGKeyScaleUtil {

	/** So nua cung tu Do len tung bac C D E F G A B. */
	private static final int[] SEMITONES_TO_C = new int[]{0, 2, 4, 5, 7, 9, 11};

	private TGKeyScaleUtil() {
	}

	/**
	 * 12 lop cao do cua giong: phan tu thu i = true neu {@code midi % 12 == i}
	 * thuoc giong. Luon dung 7 phan tu true.
	 */
	public static boolean[] pitchClasses(int keySignature) {
		boolean[] classes = new boolean[12];
		if (keySignature < 0 || keySignature > 14) {
			keySignature = 0;
		}
		for (int noteIndex = 0; noteIndex < 7; noteIndex++) {
			int pitchClass = SEMITONES_TO_C[noteIndex];
			int alteration = TGMusicKeyUtils.noteIndexAlteration(noteIndex, keySignature);
			if (alteration == TGMusicKeyUtils.SHARP) {
				pitchClass++;
			} else if (alteration == TGMusicKeyUtils.FLAT) {
				pitchClass--;
			}
			classes[((pitchClass % 12) + 12) % 12] = true;
		}
		return classes;
	}

	/** Cao do nay co thuoc giong hay khong. */
	public static boolean isInKey(int midiValue, int keySignature) {
		if (midiValue < 0) {
			return false;
		}
		return pitchClasses(keySignature)[midiValue % 12];
	}

	/**
	 * Ngan dan nen bam tren mot day de duoc not thuoc giong.
	 *
	 * <p>Chon ngan GAN {@code homeFret} nhat de ban tay khong phai nhay doc can
	 * dan. Bang nhau thi uu tien ngan thap hon.
	 *
	 * @param stringValue cao do day buong, tuc {@code TGString.getValue()}
	 * @param homeFret    vung tay dang o - thuong la ngan trung binh cua cac not
	 *                    da co trong o nhip, khong co thi 0
	 * @return ngan trong khoang [0, maxFret], hoac -1 neu khong co ngan nao
	 */
	public static int suggestFret(int stringValue, int keySignature, int homeFret, int maxFret) {
		if (maxFret < 0) {
			return -1;
		}
		boolean[] classes = pitchClasses(keySignature);
		int best = -1;
		int bestDistance = Integer.MAX_VALUE;
		for (int fret = 0; fret <= maxFret; fret++) {
			if (!classes[(stringValue + fret) % 12]) {
				continue;
			}
			int distance = Math.abs(fret - homeFret);
			if (distance < bestDistance) {
				best = fret;
				bestDistance = distance;
			}
		}
		return best;
	}
}
