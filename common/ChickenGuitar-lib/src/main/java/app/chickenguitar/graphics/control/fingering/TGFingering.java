package app.chickenguitar.graphics.control.fingering;

/**
 * KET QUA cho MOT not: day, ngan, ngon tay, the tay. Du bon thu, luon luon.
 *
 * <p>Ngon tay va the tay la yeu cau cung cua chu du an: tinh ngay tu dau thi
 * gan nhu mien phi, bo qua thi sau nay phai viet lai loi.
 *
 * <p><b>Bo may khong bao gio bia.</b> Not nao khong bam duoc tren len day hien
 * tai thi {@link #isPlayable()} tra false va {@link #getStatus()} noi ro VI SAO
 * - khong im lang dich quang tam, khong im lang bo not, khong tra ve mot ngan
 * sai cho xong. Nguoi goi quyet dinh lam gi voi su that do.
 */
public final class TGFingering {

	/** Bam duoc binh thuong. */
	public static final int STATUS_OK = 0;

	/** Thap hon ca day tram nhat buong - cay dan nay khong co not do. */
	public static final int STATUS_TOO_LOW = 1;

	/** Cao hon ngan cuoi cung cua day manh nhat. */
	public static final int STATUS_TOO_HIGH = 2;

	/**
	 * Nam trong khoang cua dan nhung lot vao mot KHE cua len day la (vd tuning
	 * co hai day cach nhau xa hon so ngan cua dan).
	 */
	public static final int STATUS_TUNING_GAP = 3;

	/** Trung day voi mot not khac trong CUNG mot hop am, va khong con day thay. */
	public static final int STATUS_STRING_CONFLICT = 4;

	/** Hop am giang qua tam mot ban tay - khong the tay nao phu het. */
	public static final int STATUS_CHORD_TOO_WIDE = 5;

	/** Hop am co nhieu not hon so day cua dan (vd hop am piano 8 not tren 6 day). */
	public static final int STATUS_MORE_NOTES_THAN_STRINGS = 6;

	/** Ngon tay: 0 = day buong khong can ngon. */
	public static final int FINGER_OPEN = 0;
	public static final int FINGER_INDEX = 1;
	public static final int FINGER_MIDDLE = 2;
	public static final int FINGER_RING = 3;
	public static final int FINGER_PINKY = 4;

	/** Khong biet ngon nao (not khong bam duoc). */
	public static final int FINGER_UNKNOWN = -1;

	private final int stringNumber;
	private final int fret;
	private final int finger;
	private final int handPosition;
	private final int status;
	private final boolean locked;
	private final int octaveShift;

	TGFingering(int stringNumber, int fret, int finger, int handPosition,
			int status, boolean locked, int octaveShift) {
		this.stringNumber = stringNumber;
		this.fret = fret;
		this.finger = finger;
		this.handPosition = handPosition;
		this.status = status;
		this.locked = locked;
		this.octaveShift = octaveShift;
	}

	/** Day so may (1 = day manh nhat). 0 nghia la khong dat duoc. */
	public int getStringNumber() {
		return this.stringNumber;
	}

	/** Ngan may (0 = day buong). -1 nghia la khong dat duoc. */
	public int getFret() {
		return this.fret;
	}

	/** 1 = tro, 2 = giua, 3 = ap ut, 4 = ut, 0 = day buong, -1 = khong biet. */
	public int getFinger() {
		return this.finger;
	}

	/** The tay: NGON TRO dang dong o ngan so may. */
	public int getHandPosition() {
		return this.handPosition;
	}

	public int getStatus() {
		return this.status;
	}

	public boolean isPlayable() {
		return (this.status == STATUS_OK);
	}

	/** Not nay do nguoi dung tu chon (bo may khong duoc doi). */
	public boolean isLocked() {
		return this.locked;
	}

	/**
	 * So quang tam da bi dich de not lot vao tam dan (0 = khong dich).
	 * Chi khac 0 khi {@link TGFingeringOptions#isAllowOctaveShift()} duoc BAT -
	 * mac dinh tuy chon do TAT.
	 */
	public int getOctaveShift() {
		return this.octaveShift;
	}

	public boolean isOctaveShifted() {
		return (this.octaveShift != 0);
	}

	public String toString() {
		return ("[day=" + this.stringNumber + " ngan=" + this.fret
				+ " ngon=" + this.finger + " the=" + this.handPosition
				+ " status=" + this.status
				+ (this.octaveShift != 0 ? (" octave=" + this.octaveShift) : "") + "]");
	}
}
