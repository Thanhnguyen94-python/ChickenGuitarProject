package app.chickenguitar.android.mode;

/**
 * Cac cu chi NGON TAY tren khuon nhac (T89).
 *
 * <p>Danh sach nay la cac COT cua bang cu chi - xem {@link TGGestureTable}.
 * Moi gia tri la mot cu chi nguoi dung lam duoc bang tay tren
 * {@code TGSongView}; khong phai lenh menu, khong phai nut bam.
 *
 * <p><b>Them mot gia tri vao day la them mot cot vao bang</b>, va trinh bien
 * dich se bat {@link TGGestureTable} phai khai bao du ca ba che do cho cot do
 * (bang tu kiem kich thuoc trong khoi static). Do la co y: khong con kieu
 * "them cu chi moi roi quen mat mot che do".
 */
public enum TGGesture {

	/**
	 * Cham mot phat de dua CON TRO soan toi o nhip/phach vua cham.
	 * Khong sua ban nhac - chi doi cho dang nhin.
	 */
	TAP_MOVE_CARET,

	/** T69 - cham mot phat vao cho trong tren tablature la CHEN LUON mot not. */
	TAP_INSERT_NOTE,

	/** T86 - nhan giu, keo ngang de chay so ngan, nhac ngon la dat not. */
	LONG_PRESS_FRET_DRAG,

	/** Keo tu VONG CHON NOT (ban phim tron) tha xuong khuon nhac de dat not. */
	NOTE_CIRCLE_DRAG,

	/**
	 * T35/T36a - keo mot ngon tu vung trong de QUET CHON hinh chu nhat, va keo
	 * tu trong vung chon de DI CHUYEN vung chon do.
	 */
	MARQUEE_SELECT,

	/** Cuon ban nhac bang MOT ngon. */
	SCROLL_ONE_FINGER,

	/** T37 - cuon ban nhac bang HAI ngon (bo pan rieng, khong qua onScroll). */
	SCROLL_TWO_FINGER,

	/** Chum/xoe hai ngon de doi muc phong. */
	PINCH_ZOOM;
}
