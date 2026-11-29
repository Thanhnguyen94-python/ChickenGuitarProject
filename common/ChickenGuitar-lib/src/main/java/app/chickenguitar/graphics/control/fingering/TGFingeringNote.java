package app.chickenguitar.graphics.control.fingering;

/**
 * Mot not DAU VAO cua bo may the tay.
 *
 * <p>Nhan duoc CA HAI dang dau vao ma du an can:
 * <ul>
 * <li>{@link #fromPitch(int)} - chi biet cao do (soan tren khuong 5 dong, nhap
 *     .gp5 / midi, hoac doi nhac cu tu piano sang guitar). Bo may chon day+ngan.</li>
 * <li>{@link #fromPosition(int, int)} - da biet (day, ngan). MAC DINH la KHOA:
 *     bo may chi tinh ngon tay + the tay, khong doi gi. Goi {@link #unlock()}
 *     neu muon bo may dat lai vi tri (dung khi tinh lai the tay cho ban TAB
 *     nhap tu ngoai).</li>
 * </ul>
 *
 * <p><b>Luat cung:</b> not {@link #isLocked()} thi bo may KHONG BAO GIO doi
 * day/ngan cua no. May chi doan o cho nguoi dung chua noi gi.
 */
public final class TGFingeringNote {

	/** Khi khong biet cao do truoc (suy ra tu day+ngan). */
	public static final int NO_PITCH = Integer.MIN_VALUE;

	private final int pitch;
	private final int stringNumber;
	private final int fret;
	private boolean locked;

	private TGFingeringNote(int pitch, int stringNumber, int fret, boolean locked) {
		this.pitch = pitch;
		this.stringNumber = stringNumber;
		this.fret = fret;
		this.locked = locked;
	}

	/** Chi biet cao do MIDI - bo may tu tim day, ngan, ngon. */
	public static TGFingeringNote fromPitch(int midiValue) {
		return new TGFingeringNote(midiValue, 0, -1, false);
	}

	/** Da biet day + ngan. Mac dinh KHOA (nguoi dung da chon). */
	public static TGFingeringNote fromPosition(int stringNumber, int fret) {
		return new TGFingeringNote(NO_PITCH, stringNumber, fret, true);
	}

	/** Da biet day + ngan, va cho phep bo may dat lai. */
	public TGFingeringNote unlock() {
		this.locked = false;
		return this;
	}

	/** Khoa lai mot not vao dung day/ngan nay. */
	public TGFingeringNote lock() {
		this.locked = true;
		return this;
	}

	public boolean isLocked() {
		return this.locked;
	}

	public boolean hasPitch() {
		return (this.pitch != NO_PITCH);
	}

	public boolean hasPosition() {
		return (this.stringNumber >= 1 && this.fret >= 0);
	}

	public int getPitch() {
		return this.pitch;
	}

	public int getStringNumber() {
		return this.stringNumber;
	}

	public int getFret() {
		return this.fret;
	}

	/** Cao do that cua not nay tren can dan da cho. */
	public int resolvePitch(TGFretboard fretboard) {
		if (this.hasPitch()) {
			return this.pitch;
		}
		if (this.hasPosition() && this.stringNumber <= fretboard.stringCount()) {
			return fretboard.pitchAt(this.stringNumber, this.fret);
		}
		return NO_PITCH;
	}
}
