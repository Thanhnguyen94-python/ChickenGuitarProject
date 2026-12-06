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
 * <h3>Cho san cho T87b (nut mo khoa)</h3>
 * "Mo khoa o che do Phat" se la: hang PLAY muon tam hang VIEW. Mot cho sua duy
 * nhat o day, khong phai rai co "dang mo khoa" ra bon noi. Dung thay the viec do
 * bang cach noi long tung o mot.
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
}
