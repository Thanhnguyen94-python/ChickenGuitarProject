package app.chickenguitar.android.mode;

/**
 * BANG CU CHI - mot cho duy nhat tra loi "che do nay cho cu chi nao" (T89).
 *
 * <h3>Vi sao phai co bang</h3>
 * Truoc T89 cau tra loi nam rai o BON noi, moi noi chan theo mot tieu chi
 * khac: {@code TGSongView.onTouchEvent} tu biet "Phat thi khoa sach",
 * {@code TGModeManager.canPointAtScore} hoi che do, hai lop cu chi hoi
 * {@code canEdit()}, con bo phong to hoi {@code MidiPlayer.isRunning()}. Khong
 * ai biet ai. Cau hoi "o che do Phat con cu chi nao song?" phai do bon cho moi
 * ghep ra duoc - va da ghep sai that: so tay du an tung ghi "phong hai ngon van
 * chay o Phat". Day la nguon goc phan lon tien de sai trong dot T85-T87.
 *
 * <h3>BANG (doc mot lan la biet het)</h3>
 * <pre>
 *                            Xem    Soan   Phat
 *  cham dat con tro           CO     CO    khong
 *  cham mot phat ra not      khong   CO    khong
 *  nhan giu -&gt; keo ngan      khong   CO    khong
 *  keo tu vong chon not      khong   CO    khong
 *  quet chon / keo vung chon khong   CO    khong
 *  cuon mot ngon              CO     CO    khong
 *  cuon hai ngon              CO     CO    khong
 *  phong hai ngon             CO     CO    khong
 * </pre>
 *
 * <h3>HAI TRUC, dung tron vao nhau</h3>
 * Bang nay chi tra loi truc CHE DO. Con mot truc thu hai hoan toan khac la
 * dieu kien LUC CHAY: dang phat nhac ({@code MidiPlayer.isRunning}), trinh soan
 * dang khoa ({@code TGEditorManager.isLocked}), ngon tay dang o trong mot cu chi
 * khac. Nhung dieu kien do KHONG phai thuoc tinh cua che do - chung bat/tat
 * trong cung mot che do - nen ep chung thanh mot o cua bang la ep sai va se doi
 * hanh vi. Noi goi hoi bang TRUOC, roi hoi dieu kien luc chay SAU
 * ({@code TGSongViewController.isScaleActionAvailable} /
 * {@code isScrollActionAvailable} van giu nguyen vai tro do).
 *
 * <h3>T87b - nut mo khoa: hang PLAY MUON hang VIEW</h3>
 * Da lam, dung nhu cho san o day: xem
 * {@link #allows(TGAppMode, TGGesture, boolean)}. Mo khoa KHONG them o nao vao
 * bang - no chi doi CHE DO DUOC TRA CUU tu PLAY sang VIEW. Nho vay khong o nao
 * bi noi long rai rac, va cau "mo khoa khong phai la cho sua" tu dung: hang
 * VIEW von da KHONG cho ca bon cu chi sua (cham mot phat ra not, nhan giu keo
 * ngan, keo tu vong chon not, quet chon), nen muon NGUYEN hang do thi khong the
 * lot mot cu chi sua nao vao che do Phat. Them hay bot so voi hang VIEW la pha
 * dung tinh chat do - dung lam.
 *
 * <p>Trang thai "dang mo khoa" song o {@link TGModeManager}, khong o day: bang
 * la mot hang so, con mo khoa la trang thai luc chay va phai tat moi lan doi
 * che do.
 *
 * <p><b>Luat:</b> khong noi nao duoc tu ket luan ve che do nua. Noi nao can biet
 * thi hoi {@link TGModeManager#allows(TGGesture)}.
 */
public final class TGGestureTable {

	private static final boolean CO = true;
	private static final boolean KHONG = false;

	/**
	 * Hang = cu chi ({@link TGGesture}), cot = che do ({@link TGAppMode}).
	 * Thu tu hai chieu phai khop voi thu tu khai bao cua hai enum - khoi
	 * {@code static} ben duoi kiem lai kich thuoc, con thu tu thi giu bang cach
	 * viet ten ra o moi dong.
	 */
	private static final boolean[][] TABLE = {
		//                              Xem    Soan   Phat
		/* TAP_MOVE_CARET       */ {    CO,    CO,    KHONG },
		/* TAP_INSERT_NOTE      */ { KHONG,    CO,    KHONG },
		/* LONG_PRESS_FRET_DRAG */ { KHONG,    CO,    KHONG },
		/* NOTE_CIRCLE_DRAG     */ { KHONG,    CO,    KHONG },
		/* MARQUEE_SELECT       */ { KHONG,    CO,    KHONG },
		/* SCROLL_ONE_FINGER    */ {    CO,    CO,    KHONG },
		/* SCROLL_TWO_FINGER    */ {    CO,    CO,    KHONG },
		/* PINCH_ZOOM           */ {    CO,    CO,    KHONG },
	};

	static {
		if( TABLE.length != TGGesture.values().length ) {
			throw new IllegalStateException("Bang cu chi thieu hang: them gia tri vao TGGesture thi phai them dong vao TGGestureTable");
		}
		for( int i = 0 ; i < TABLE.length ; i ++ ) {
			if( TABLE[i].length != TGAppMode.values().length ) {
				throw new IllegalStateException("Bang cu chi thieu cot o dong " + TGGesture.values()[i]);
			}
		}
	}

	private TGGestureTable() {
		// Chi co phuong thuc tinh.
	}

	/** Che do {@code mode} co cho cu chi {@code gesture} song khong? */
	public static boolean allows(TGAppMode mode, TGGesture gesture) {
		if( mode == null || gesture == null ) {
			return false;
		}
		return TABLE[gesture.ordinal()][mode.ordinal()];
	}

	/**
	 * T87b - cau hoi co ke theo trang thai mo khoa. <b>Day la CHO SUA DUY NHAT
	 * cua viec mo khoa trong toan bo du an.</b>
	 *
	 * @param playUnlocked nguoi dung da bam nut mo khoa o ban dieu khien Phat.
	 *                     Chi co nghia khi {@code mode == PLAY}; o hai che do
	 *                     kia khong anh huong gi (khong co gi dang khoa de ma
	 *                     mo). Luc do hang PLAY muon nguyen hang VIEW.
	 */
	public static boolean allows(TGAppMode mode, TGGesture gesture, boolean playUnlocked) {
		return allows(lookupMode(mode, playUnlocked), gesture);
	}

	/**
	 * Che do nay co con cu chi NAO song khong?
	 *
	 * <p>Dung cho cho chan som nhat - {@code TGSongView.onTouchEvent}. Hoi bang
	 * thay vi viet thang "neu dang o Phat": hom nao hang PLAY duoc mo (T87b) thi
	 * cai chan som do tu nhuong duong, khong phai nho sua them mot cho.
	 */
	public static boolean allowsAny(TGAppMode mode) {
		for(TGGesture gesture : TGGesture.values()) {
			if( allows(mode, gesture) ) {
				return true;
			}
		}
		return false;
	}

	/** T87b - ban co ke mo khoa cua {@link #allowsAny(TGAppMode)}. */
	public static boolean allowsAny(TGAppMode mode, boolean playUnlocked) {
		return allowsAny(lookupMode(mode, playUnlocked));
	}

	/**
	 * Hang nao cua bang duoc tra cuu. Mo khoa o Phat = tra cuu hang VIEW; moi
	 * truong hop khac = tra cuu dung hang cua che do dang o.
	 */
	private static TGAppMode lookupMode(TGAppMode mode, boolean playUnlocked) {
		return ((playUnlocked && mode == TGAppMode.PLAY) ? TGAppMode.VIEW : mode);
	}
}
