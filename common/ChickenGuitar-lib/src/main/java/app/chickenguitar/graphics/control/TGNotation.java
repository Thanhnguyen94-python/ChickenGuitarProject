package app.chickenguitar.graphics.control;

import app.chickenguitar.util.TGMusicKeyUtils;

public class TGNotation {

	// TODO: move these clef-specific attributes in a dedicated class representing Clef object
	private static final int SCORE_CLEF_OFFSETS[] = new int[]{30, 18, 22, 24};

	/**
	 * Moc bac cua mot khoa nhac, de phan DO TOA DO ({@link TGHitTester}) lam
	 * nguoc lai duoc phep tinh trong {@link #computePosition}. Giu bang so o dung
	 * MOT cho duy nhat: hai cho se lech nhau khi sua.
	 *
	 * @param clef so hieu khoa nhac, dem tu 1 nhu {@code TGMeasure.getClef()}
	 * @return moc bac, hoac -1 neu so hieu khoa khong hop le
	 */
	public static int getClefOffset(int clef) {
		if (clef < 1 || clef > SCORE_CLEF_OFFSETS.length) {
			return -1;
		}
		return SCORE_CLEF_OFFSETS[clef - 1];
	}

	public static int computePosition(TGLayout layout, TGNoteImpl note) {
		int noteValue = layout.getSongManager().getMeasureManager().getRealNoteValue(note);

		if (note.getMeasureImpl().getTrack().isPercussion()) {
			return layout.getDrumMap().getPosition(noteValue);
		}
		int clefPosition = SCORE_CLEF_OFFSETS[note.getMeasureImpl().getClef() - 1];
		int keySignature = note.getMeasureImpl().getKeySignature();
		int noteIndex = TGMusicKeyUtils.noteIndex(noteValue, keySignature, note.isAltEnharmonic());
		int noteOctave = TGMusicKeyUtils.noteOctave(noteValue, keySignature, note.isAltEnharmonic());
		return (clefPosition - noteIndex - 7*noteOctave);
	}
}
