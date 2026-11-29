package app.chickenguitar.graphics.control.fingering;

/**
 * Tuy chon cua bo may the tay.
 *
 * <p>Mac dinh la bo may TRUNG THUC TUYET DOI: khong dich quang tam, khong bo
 * not. Moi su nhuong bo phai do nguoi goi bat len mot cach co y thuc.
 */
public final class TGFingeringOptions {

	private boolean allowOctaveShift = false;
	private int maxOctaveShift = 2;

	/** Ban mac dinh: KHONG dich quang tam. */
	public static TGFingeringOptions strict() {
		return new TGFingeringOptions();
	}

	/**
	 * Cho phep dich quang tam cho not ngoai tam dan.
	 *
	 * <p>MAC DINH la TAT. Khi bat va co dung tới, not do duoc danh dau
	 * {@link TGFingering#isOctaveShifted()} de giao dien con bao cho nguoi dung
	 * biet ban nhac da bi doi cao do.
	 */
	public TGFingeringOptions allowOctaveShift(boolean allow) {
		this.allowOctaveShift = allow;
		return this;
	}

	public boolean isAllowOctaveShift() {
		return this.allowOctaveShift;
	}

	/** Dich toi da bao nhieu quang tam (moi huong). */
	public TGFingeringOptions maxOctaveShift(int octaves) {
		this.maxOctaveShift = Math.max(0, octaves);
		return this;
	}

	public int getMaxOctaveShift() {
		return this.maxOctaveShift;
	}
}
