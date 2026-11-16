package app.chickenguitar.android.view.dialog.viewoptions;

import android.content.Context;
import android.content.SharedPreferences;

import app.chickenguitar.graphics.control.TGLayout;

/**
 * Nho trang thai cac o trong hop thoai "Tuy chon hien thi".
 *
 * Truoc day ca 5 o deu quen sau khi tat app: moi lan mo lai, kieu hien thi
 * tro ve gia tri mac dinh trong TGSongViewController.
 *
 * Dung dung kho "app_prefs" ma TGLayoutManager da dung cho khoa
 * "layout_horizontal" - mot cho duy nhat cho moi tuy chon hien thi.
 */
public final class TGViewOptionsPrefs {

	private static final String PREFS_NAME = "app_prefs";

	public static final String KEY_LYRICS = "view_show_lyrics";
	public static final String KEY_TEXT = "view_show_text";
	public static final String KEY_CHORD_NAME = "view_show_chord_name";
	public static final String KEY_CHORD_DIAGRAM = "view_show_chord_diagram";
	public static final String KEY_CONTINUOUS_SCROLL = "view_continuous_scroll";
	public static final String KEY_TABLATURE = "view_show_tablature";

	/**
	 * T31: den roi cua che do Phat (lam toi phan ban nhac ngoai cho dang vang
	 * len). <b>Mac dinh TAT.</b>
	 *
	 * <p>Vi sao mac dinh tat: T24b bat san no de Phat "trong khac Xem" - do la
	 * trang tri. Chu du an thu that va noi no CHE BOT phan ban nhac nhin duoc,
	 * dung thu ma nguoi dang tap can nhieu nhat. Giu lai code vi trong phong
	 * toi no co ly, nhung khong duoc ap dat.
	 */
	public static final String KEY_PLAY_SPOTLIGHT = "view_play_spotlight";
	public static final boolean DEFAULT_PLAY_SPOTLIGHT = false;

	/** T13 muc 1: to sang cac vi tri thuoc giong khi dang dat not. */
	public static final String KEY_NOTE_SUGGESTIONS = "view_note_suggestions";

	/**
	 * T19: bo giao dien cua vong chon not (co khi / de thuong / toi gian).
	 *
	 * De o DAY chu khong o trong TGRadialNoteMenuView vi hai ben deu can doc:
	 * vong de ve, hop thoai de hien o chon. Dat trong vong roi hop thoai tham
	 * chieu nguoc lai la buoc hop thoai phu thuoc vao mot View co the chua gan.
	 */
	public static final String KEY_RADIAL_THEME = "radial_theme";

	private TGViewOptionsPrefs() {
	}

	private static SharedPreferences prefs(Context context) {
		return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
	}

	/** Ghi lai trang thai mot o ngay khi nguoi dung gat. */
	public static void save(Context context, String key, boolean enabled) {
		prefs(context).edit().putBoolean(key, enabled).apply();
	}

	// ---- Truy cap chung cho cac tuy chon giao dien khac -------------------
	// Vong chon not hinh nua tron (TGRadialNoteMenuView) nho mep nao, cao bao
	// nhieu, truong do dang chon. Dung chung kho "app_prefs" o day chu khong de
	// ra mot kho rieng: mot cho duy nhat cho moi tuy chon hien thi.

	public static void save(Context context, String key, int value) {
		prefs(context).edit().putInt(key, value).apply();
	}

	public static void save(Context context, String key, float value) {
		prefs(context).edit().putFloat(key, value).apply();
	}

	public static boolean getBoolean(Context context, String key, boolean fallback) {
		return prefs(context).getBoolean(key, fallback);
	}

	public static int getInt(Context context, String key, int fallback) {
		return prefs(context).getInt(key, fallback);
	}

	public static float getFloat(Context context, String key, float fallback) {
		return prefs(context).getFloat(key, fallback);
	}

	public static void save(Context context, String key, String value) {
		prefs(context).edit().putString(key, value).apply();
	}

	public static String getString(Context context, String key, String fallback) {
		return prefs(context).getString(key, fallback);
	}

	/**
	 * Khoi phuc toan bo tuy chon da luu vao style cua layout.
	 * Goi luc MO APP (TGLayoutManager.initialize), khong phai luc mo hop thoai.
	 *
	 * Gia tri mac dinh cua moi khoa = dung bit dang co trong style, nen lan
	 * chay dau tien (chua co gi trong SharedPreferences) hanh vi khong doi.
	 */
	public static void restore(Context context, TGLayout layout) {
		if( context == null || layout == null ){
			return;
		}
		SharedPreferences p = prefs(context);
		int style = layout.getStyle();
		style = apply(style, TGLayout.DISPLAY_TABLATURE, p, KEY_TABLATURE);
		style = apply(style, TGLayout.DISPLAY_LYRICS, p, KEY_LYRICS);
		style = apply(style, TGLayout.DISPLAY_TEXT, p, KEY_TEXT);
		style = apply(style, TGLayout.DISPLAY_CHORD_NAME, p, KEY_CHORD_NAME);
		style = apply(style, TGLayout.DISPLAY_CHORD_DIAGRAM, p, KEY_CHORD_DIAGRAM);
		style = apply(style, TGLayout.CONTINUOUS_SCROLL, p, KEY_CONTINUOUS_SCROLL);

		// Chot chan: khong de ca khuong nhac lan tab cung bi tat - khi do man
		// hinh trong tron, nguoi dung khong hieu vi sao.
		if( (style & TGLayout.DISPLAY_TABLATURE) == 0 && (style & TGLayout.DISPLAY_SCORE) == 0 ){
			style |= TGLayout.DISPLAY_SCORE;
		}
		layout.setStyle(style);
	}

	private static int apply(int style, int flag, SharedPreferences p, String key) {
		boolean enabled = p.getBoolean(key, (style & flag) != 0);
		return (enabled ? (style | flag) : (style & ~flag));
	}
}
