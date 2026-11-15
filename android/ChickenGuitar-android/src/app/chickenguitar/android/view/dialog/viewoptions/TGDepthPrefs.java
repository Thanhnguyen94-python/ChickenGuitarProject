package app.chickenguitar.android.view.dialog.viewoptions;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * T16 - nho lua chon "phoi canh khi hien thi" sau khi tat app.
 *
 * File RIENG, khong sua TGViewOptionsPrefs, nhung dung CHUNG kho "app_prefs"
 * de moi tuy chon hien thi van nam mot cho.
 *
 * Lich su: ban dau T16 con co mot che do thu hai la "nhoe dan theo khoang cach
 * toi not dang phat". Chu du an da thu tren may va BO (15/11) - nhoe len chinh
 * ban nhac dang doc thi khong doc duoc, va mat nhin ra giong loi hien thi hon
 * la hieu ung. Chi con lai phoi canh thuan hinh hoc, va no mac dinh TAT.
 */
public final class TGDepthPrefs {

	private static final String PREFS_NAME = "app_prefs";

	/** Bat phoi canh to-trai-nho-phai. Mac dinh TAT. */
	public static final String KEY_PERSPECTIVE = "view_perspective";
	/** Cuong do phoi canh, 0..1. Nguoi dung keo bang thanh truot. */
	public static final String KEY_PERSPECTIVE_STRENGTH = "view_perspective_strength";

	public static final boolean DEFAULT_PERSPECTIVE = false;
	public static final float DEFAULT_STRENGTH = 0.7f;

	/**
	 * Mep phai con lai bao nhieu phan so voi mep trai, o cuong do manh nhat.
	 *
	 * 0.65 la SAN, khong phai so chon cho dep: duoi muc do thi so ngan dan va
	 * loi bai hat o mep phai nho toi muc khong con doc noi, ma luc phat nhac
	 * thi not SAP PHAI CHOI lai nam ben phai. Thu nho qua tay la lam hong dung
	 * cai nguoi choi can nhin truoc.
	 */
	private static final float MIN_RIGHT_SCALE = 0.65f;
	private static final float MAX_RIGHT_SCALE = 1.00f;

	private TGDepthPrefs() {
	}

	private static SharedPreferences prefs(Context context) {
		return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
	}

	public static boolean isPerspectiveEnabled(Context context) {
		if( context == null ) {
			return DEFAULT_PERSPECTIVE;
		}
		return prefs(context).getBoolean(KEY_PERSPECTIVE, DEFAULT_PERSPECTIVE);
	}

	public static void setPerspectiveEnabled(Context context, boolean enabled) {
		if( context != null ) {
			prefs(context).edit().putBoolean(KEY_PERSPECTIVE, enabled).apply();
		}
	}

	public static float getStrength(Context context) {
		if( context == null ) {
			return DEFAULT_STRENGTH;
		}
		float value = prefs(context).getFloat(KEY_PERSPECTIVE_STRENGTH, DEFAULT_STRENGTH);
		return Math.max(0f, Math.min(1f, value));
	}

	public static void setStrength(Context context, float strength) {
		if( context != null ) {
			prefs(context).edit().putFloat(KEY_PERSPECTIVE_STRENGTH, Math.max(0f, Math.min(1f, strength))).apply();
		}
	}

	/** Cuong do 0..1 -> ty le chieu cao con lai o mep phai. */
	public static float toRightScale(float strength) {
		float clamped = Math.max(0f, Math.min(1f, strength));
		return (MAX_RIGHT_SCALE - ((MAX_RIGHT_SCALE - MIN_RIGHT_SCALE) * clamped));
	}
}
