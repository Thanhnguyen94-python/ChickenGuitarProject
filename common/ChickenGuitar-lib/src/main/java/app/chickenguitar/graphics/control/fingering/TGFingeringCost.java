package app.chickenguitar.graphics.control.fingering;

import app.chickenguitar.song.models.TGDuration;

/**
 * MOI he so chi phi cua bo may the tay nam o day - khong rai so ma noi khac.
 *
 * <p><b>Don vi:</b> 100 = chi phi dich ban tay DOC can dan DUNG MOT NGAN. Moi
 * con so duoi day deu doc theo moc do, nen so sanh duoc bang mat: cai gi lon
 * hon 100 tuc la "dat hon ca viec dich tay mot ngan".
 *
 * <p>Cac con so la uoc luong cua nguoi choi dan, khong phai do bang may. Chung
 * duoc chon de thu tu uu tien dung, chu khong phai de khop mot so tuyet doi:
 * doi 150 thanh 160 khong doi ket qua, doi 150 thanh 50 thi doi.
 */
public final class TGFingeringCost {

	private TGFingeringCost() {
	}

	/**
	 * Mot the tay phu 4 ngan lien nhau: ngon 1 o ngan {@code p}, ngon 4 o
	 * {@code p + 3}. Day la the "mot ngon mot ngan" co ban nhat.
	 */
	public static final int HAND_SPAN = 4;

	/** Ngon ut con ruon them DUNG 1 ngan nua ({@code p + 4}), co phat. */
	public static final int PINKY_STRETCH = 1;

	/** Dich the tay 1 ngan. Day la MOC do cua moi he so khac. */
	public static final int SHIFT_PER_FRET = 100;

	/**
	 * Dich the tay 1 ngan khi TRUOC DO co cho trong (dau lang, hoac not ngan
	 * dai). Tay co thoi gian di chuyen nen re hon nhieu - chi con 40%.
	 */
	public static final int SHIFT_PER_FRET_RELAXED = 40;

	/**
	 * Bao nhieu tick trong thi coi la "co thoi gian dich tay". Mot not den
	 * ({@link TGDuration#QUARTER_TIME}) la nguong de chiu: ngan hon thi tay
	 * khong kip.
	 */
	public static final long RELAXED_GAP_TICKS = TGDuration.QUARTER_TIME;

	/**
	 * Phat khi phai ruon ngon ut ra ngan thu 5 cua the tay. Dat hon dich tay
	 * mot ngan (120 > 100): neu chi can dich tay mot ngan la het ruon thi nen
	 * dich tay.
	 */
	public static final int STRETCH_PINKY = 120;

	/** Nhay qua may day thi chua tinh phat (tay phai voi duoc trong tam). */
	public static final int STRING_JUMP_FREE = 2;

	/**
	 * Phat NHE cho moi day vuot qua {@link #STRING_JUMP_FREE}. Nhe co y: nhay
	 * day la chuyen cua tay phai, kho hon mot chut chu khong phai khong choi
	 * duoc nhu dich ca ban tay trai.
	 */
	public static final int STRING_JUMP_PER_STRING = 25;

	/**
	 * Thuong khi dung DAY BUONG (ngan 0). Day buong luon bam duoc, khong phu
	 * thuoc tay dang o dau, va trong nhac that no la lua chon dung nhieu nhat
	 * - nen phai duoc uu tien khi ngang diem.
	 */
	public static final int OPEN_STRING_REWARD = 30;

	/**
	 * Phat rat nhe theo do CAO cua the tay, chi tinh cho su kien co not bam
	 * (khong tinh cho doan toan day buong - neu khong tay se "troi" ve ngan 1
	 * mien phi roi phai dich nguoc lai).
	 */
	public static final int HIGH_POSITION_PER_FRET = 4;

	/** Hop am giang trong 2 ngan thi coi la de bam, chua phat. */
	public static final int CHORD_SPREAD_FREE = 2;

	/**
	 * Phat NANG cho moi ngan giang them cua mot hop am. 150 > 100: tha dich ca
	 * ban tay con hon bop cho mot the bam cang.
	 */
	public static final int CHORD_SPREAD_PER_FRET = 150;

	/** Chan ngang ngon TRO (barre) qua nhieu day: chuyen thuong ngay. */
	public static final int BARRE_INDEX = 40;

	/** Chan ngang bang ngon khac ngon tro: rat kho, gan nhu khong ai lam. */
	public static final int BARRE_OTHER = 250;

	/**
	 * Phat moi ngan ma mot not DA KHOA nam ngoai the tay. 200 > 100 nen bo may
	 * se keo ban tay ve phia not khoa thay vi de tay dung yen - dung voi thuc
	 * te la nguoi choi phai voi tới cho da chon.
	 */
	public static final int LOCKED_OUT_OF_HAND_PER_FRET = 200;

	/**
	 * Phat moi ngan ma mot not TU DO bi dat ngoai the tay. Rat lon, coi nhu
	 * cam: chi xay ra khi KHONG the tay nao phu het ca hop am. Khi chuyen nay
	 * xay ra, not do duoc bao cao la {@link TGFingering#STATUS_CHORD_TOO_WIDE}
	 * chu khong im lang tra ve mot the bam khong voi noi.
	 */
	public static final int OUT_OF_WINDOW_PER_FRET = 50000;

	/**
	 * Chi phi khi phai bo hẳn mot not (khong voi tới cao do, hoac tranh day).
	 * Lon hon moi thu khac cong lai, nen bo may luon chon phuong an bo IT not
	 * nhat truoc khi nghi tới chuyen tay dep.
	 */
	public static final int GIVE_UP_NOTE = 1000000;
}
