package app.chickenguitar.android.view.util;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.util.function.Consumer;

/**
 * Lam MO THAT phia sau hop thoai - chat kinh kieu iOS.
 *
 * Van de truoc day: khap app dung nen BAN TRONG SUOT va goi do la "kinh".
 * Mau ban trong suot khong lam nhoe gi ca - nhin xuyen qua van doc duoc ro
 * mon mot chu bai nhac phia sau, nen hop thoai khong tach khoi nen. Kinh that
 * phai LAM NHOE cai dang o phia sau. Da ra soat: khong mot cho nao trong app
 * goi API lam mo cua Android - do la ly do hieu ung chua bao gio "ra".
 *
 * MOT CHO DUY NHAT. Lop nay duoc goi tu {@link TGDialogUIUtils#applyStandardSize}
 * - cho ma moi hop thoai cua app deu da di qua - nen khong phai va hieu ung
 * vao tung hop thoai mot (khao sat truoc day dem khoang 158 cho dung nen kinh).
 * Muon doi do mo, do toi: sua o day, ca app doi theo.
 *
 * <h3>Hai duong, chon theo may</h3>
 *
 * <b>1. Lam mo cua he thong</b> ({@code FLAG_BLUR_BEHIND} +
 * {@code setBlurBehindRadius}). Re nhat vi SurfaceFlinger lam, nhung:
 * <ul>
 * <li>chi co tu Android 12 (API 31), ma minSdk du an la 24;
 * <li>he thong co quyen TAT bat cu luc nao (tiet kiem pin, may yeu, tuy chon
 *     nha phat trien), nen phai hoi {@code isCrossWindowBlurEnabled()} VA dang
 *     ky {@code addCrossWindowBlurEnabledListener} chu khong duoc chi kiem tra
 *     {@code Build.VERSION} roi coi la xong;
 * <li><b>va rat nhieu may don gian la khong ho tro.</b> Do thuc te tren may
 *     cua chu du an (Galaxy Tab S10 FE, Android 16):
 *     {@code isCrossWindowBlurEnabled()} tra ve <b>false</b> va
 *     {@code ro.surface_flinger.supports_background_blur} khong duoc dat.
 *     Tuc duong nay KHONG BAO GIO chay tren chinh may do.
 * </ul>
 *
 * <b>2. Tu lam lop nen mo trong app</b> - duong dung that su o day. Chup lai
 * man hinh dang co, lam nhoe, dat lam lop nen ngay duoi hop thoai. Chay tu
 * Android 5 tro len, khong phu thuoc he thong.
 *
 * Phep nhoe: thu nho roi phong to co loc song tuyen - mot phep LOC THONG THAP
 * THAT, chi tiet nho bi mat han chu khong phai bi lam sang len. Khong dung
 * {@code RenderEffect}: no chi chay tren lop ve phan cung, muon lay ket qua
 * ve lai thanh Bitmap de lam lop nen phai qua HardwareRenderer + ImageReader
 * roi sao chep nguoc tu HardwareBuffer - dat hon chinh phep nhoe, lai bat dong
 * bo va chi co tu API 31.
 *
 * Chi chup VA nhoe MOT LAN luc hop thoai mo ra, khong lam lai moi khung hinh:
 * cai dang o phia sau dung yen trong suot thoi gian hop thoai mo.
 *
 * <h3>T60: KHONG con la mac dinh. Phai XIN moi co.</h3>
 *
 * Truoc T60 moi hop thoai di qua {@link TGDialogUIUtils#applyStandardSize} deu
 * duoc lam mo + phu toi. Chu du an bac: <i>"lam mo nen khi mo hop thoai la
 * khong can thiet, doi khi con te vi mo sheet nhac. Co nhung hop thoai mo thao
 * tac thi sheet nhac cung cap nhat ngay, vi bi mo nen nguoi dung khong nhin
 * thay su thay doi."</i> Dung: hop <b>Tuy chon hien thi</b> doi mau/phong ban
 * nhac ngay luc gat cong tac, ma cai can nhin thi dang bi nhoe tam lan.
 *
 * Nen tu T60 quan he dao lai: <b>mac dinh KHONG lam mo, khong phu toi</b>. Chi
 * hop thoai <b>CO Y BAT NGUOI DUNG DUNG LAI</b> moi goi
 * {@link #applyBlocking(Activity, Dialog)} - va goi ngay tai chinh no, khong
 * co danh sach trung tam nao de lech.
 *
 * Mot cau de quyet: <i>"hop nay co dang bat nguoi dung dung lai truoc mot viec
 * kho dao nguoc (xoa, dang xuat, go may) hay truoc tien khong?"</i> Khong thi
 * dung goi gi ca. Xem muc "Chuan hop thoai" trong docs/ORIENT.md.
 */
public final class TGGlassWindow {

	/** Ban kinh lam mo cua he thong, tinh theo dp. */
	private static final float BLUR_RADIUS_DP = 24f;

	/**
	 * Thu nho bao nhieu lan khi tu lam nhoe. 8 lan la muc khong con doc ra chu
	 * nhung van giu duoc mang mau va bo cuc - van nhan ra la ban nhac o duoi.
	 */
	private static final int BACKDROP_DOWNSCALE = 8;

	/** Co lam mo roi thi khong can phu toi nhieu - de con thay chat kinh. */
	private static final float DIM_WITH_BLUR = 0.22f;
	/** Khong lam mo duoc gi thi phu toi dam hon de chu phia sau khong doc ra. */
	private static final float DIM_WITHOUT_BLUR = 0.66f;

	/** Lop nen mo hien ra trong bao lau (mili giay). */
	private static final long FADE_MS = 150L;

	private TGGlassWindow() {
	}

	/**
	 * Mac dinh cua moi hop thoai (T60): <b>khong</b> lam mo, <b>khong</b> phu
	 * toi - de nguyen ban nhac phia sau cho nguoi dung thay no doi theo.
	 *
	 * Van phai goi tay du theme da tat {@code backgroundDimEnabled}: co
	 * {@code FLAG_DIM_BEHIND} con duoc dat tu nhieu duong khac (theme cha cua
	 * thu vien, lenh goi tay trong tung controller), va mot hop thoai bi phu
	 * toi vi mot dong o tep khac dung la loai loi cam du an nay da dinh nhieu
	 * lan. Xoa co tai cho thi doc duoc ngay tai cho.
	 */
	public static void applyPlain(Dialog dialog) {
		if( dialog == null ) {
			return;
		}
		Window window = dialog.getWindow();
		if( window == null ) {
			return;
		}
		window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
		WindowManager.LayoutParams params = window.getAttributes();
		params.dimAmount = 0f;
		window.setAttributes(params);
	}

	/**
	 * Ap chat kinh cho mot hop thoai <b>co y chan thao tac</b>: xac nhan mot
	 * viec kho dao nguoc, hoac mot hop dung toi tien. Lam mo + phu toi o day
	 * la CO ICH - no noi rang "dung lai tra loi cau nay truoc da".
	 *
	 * Hop thoai chi doi cai nguoi dung dang nhin (tuy chon hien thi, mau ban
	 * nhac, phong, nhip do) thi <b>dung goi ham nay</b> - xem chu thich dau lop.
	 *
	 * @param activity man hinh dang o phia sau; null thi chi dung duoc lam mo
	 *                 cua he thong.
	 */
	public static void applyBlocking(Activity activity, Dialog dialog) {
		if( dialog == null ) {
			return;
		}
		Window window = dialog.getWindow();
		if( window == null ) {
			return;
		}
		if( applySystemBlur(window) ) {
			return;
		}
		// He thong khong lam mo duoc -> tu lam lop nen mo trong app.
		boolean attached = attachBackdrop(activity, window);
		applyDim(window, attached ? DIM_WITH_BLUR : DIM_WITHOUT_BLUR);
	}

	// ---- Duong 1: lam mo cua he thong -----------------------------------

	/** @return true neu he thong nhan lam mo. */
	private static boolean applySystemBlur(final Window window) {
		if( Build.VERSION.SDK_INT < Build.VERSION_CODES.S ) {
			return false;
		}
		Context context = window.getContext();
		final WindowManager windowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
		if( windowManager == null || !windowManager.isCrossWindowBlurEnabled() ) {
			return false;
		}
		WindowManager.LayoutParams params = window.getAttributes();
		window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
		window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
		params.dimAmount = DIM_WITH_BLUR;
		params.setBlurBehindRadius(Math.round(BLUR_RADIUS_DP
			* context.getResources().getDisplayMetrics().density));
		window.setAttributes(params);
		listenForBlurToggle(window, windowManager);
		return true;
	}

	/**
	 * Theo doi luc he thong TAT lam mo trong khi hop thoai dang mo - neu khong
	 * se co luc hop thoai bong trong suot tro ra.
	 *
	 * Gan/go theo vong doi cua decor view: khong go thi listener giu tham chieu
	 * toi cua so da dong va ro ri bo nho.
	 */
	private static void listenForBlurToggle(final Window window, final WindowManager windowManager) {
		final View decorView = window.getDecorView();
		final Consumer<Boolean> listener = new Consumer<Boolean>() {
			public void accept(Boolean enabled) {
				if( Boolean.TRUE.equals(enabled) ) {
					window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
					applyDim(window, DIM_WITH_BLUR);
				} else {
					window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
					applyDim(window, DIM_WITHOUT_BLUR);
				}
			}
		};
		decorView.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
			public void onViewAttachedToWindow(View v) {
				windowManager.addCrossWindowBlurEnabledListener(
					window.getContext().getMainExecutor(), listener);
			}

			public void onViewDetachedFromWindow(View v) {
				windowManager.removeCrossWindowBlurEnabledListener(listener);
				decorView.removeOnAttachStateChangeListener(this);
			}
		});
	}

	// ---- Duong 2: tu lam lop nen mo --------------------------------------

	/** @return true neu da dat duoc lop nen mo. */
	private static boolean attachBackdrop(Activity activity, Window dialogWindow) {
		if( activity == null || activity.isFinishing() || activity.getWindow() == null ) {
			return false;
		}
		View decor = activity.getWindow().getDecorView();
		View content = decor.findViewById(android.R.id.content);
		if( !(content instanceof ViewGroup) ) {
			return false;
		}
		final ViewGroup root = (ViewGroup) content;
		long started = System.nanoTime();
		Bitmap blurred = blurSnapshot(root);
		if( blurred == null ) {
			return false;
		}
		// Chup + nhoe chi chay MOT LAN moi lan mo hop thoai. Ghi lai so ms de
		// con biet neu co may nao cham bat thuong.
		android.util.Log.i("TGGlass", String.format("lop nen mo: %.1fms (%dx%d)",
			Float.valueOf((System.nanoTime() - started) / 1000000f),
			Integer.valueOf(blurred.getWidth()), Integer.valueOf(blurred.getHeight())));
		final ImageView backdrop = new ImageView(activity);
		backdrop.setImageBitmap(blurred);
		// FIT_XY: phong ban thu nho ra kin man hinh. Chinh phep phong nay la
		// phan con lai cua lam nhoe, nen KHONG duoc tat loc anh.
		backdrop.setScaleType(ImageView.ScaleType.FIT_XY);
		backdrop.setLayoutParams(new FrameLayout.LayoutParams(
			ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
		backdrop.setAlpha(0f);
		root.addView(backdrop);
		backdrop.animate().alpha(1f).setDuration(FADE_MS).start();

		// Go theo vong doi cua chinh hop thoai, KHONG dung setOnDismissListener:
		// nhieu hop thoai da tu dat listener do roi, dat de len se lam mat
		// resetDialogState() cua ho.
		final View dialogDecor = dialogWindow.getDecorView();
		dialogDecor.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
			public void onViewAttachedToWindow(View v) {
				// khong lam gi - lop nen da duoc dat truoc khi hop thoai hien
			}

			public void onViewDetachedFromWindow(View v) {
				dialogDecor.removeOnAttachStateChangeListener(this);
				removeBackdrop(root, backdrop);
			}
		});
		return true;
	}

	private static void removeBackdrop(final ViewGroup root, final ImageView backdrop) {
		backdrop.animate().alpha(0f).setDuration(FADE_MS).withEndAction(new Runnable() {
			public void run() {
				root.removeView(backdrop);
				backdrop.setImageDrawable(null);
			}
		}).start();
	}

	/**
	 * Chup man hinh dang co roi lam nhoe.
	 *
	 * Ve thang vao mot anh DA THU NHO (canvas.scale) chu khong chup nguyen co
	 * roi thu nho sau: lam vay vua do mot lan cap phat anh to, vua do mot lan
	 * duyet toan bo diem anh.
	 *
	 * @return anh da nhoe, hoac null neu khong chup duoc.
	 */
	private static Bitmap blurSnapshot(ViewGroup root) {
		int width = root.getWidth();
		int height = root.getHeight();
		if( width < BACKDROP_DOWNSCALE || height < BACKDROP_DOWNSCALE ) {
			return null;
		}
		// Thu hai nua lien tiep thay vi mot phat 8 lan: ve o ty le 1/4 roi thu
		// tiep con 1/8. Thu mot phat se bo qua phan lon diem anh va ra rang cua
		// / van moire tren dong ke khuong nhac, chu khong ra nhoe.
		int halfScale = Math.max(1, BACKDROP_DOWNSCALE / 2);
		int midWidth = Math.max(1, width / halfScale);
		int midHeight = Math.max(1, height / halfScale);
		int smallWidth = Math.max(1, width / BACKDROP_DOWNSCALE);
		int smallHeight = Math.max(1, height / BACKDROP_DOWNSCALE);

		Bitmap mid;
		Bitmap small;
		try {
			mid = Bitmap.createBitmap(midWidth, midHeight, Bitmap.Config.ARGB_8888);
			small = Bitmap.createBitmap(smallWidth, smallHeight, Bitmap.Config.ARGB_8888);
		} catch(OutOfMemoryError error) {
			return null;
		}
		try {
			Canvas canvas = new Canvas(mid);
			// Nen trang: cay view co the co cho trong suot, de nguyen se ra
			// mang den khi dan len.
			canvas.drawColor(Color.WHITE);
			canvas.scale((1f / halfScale), (1f / halfScale));
			root.draw(canvas);
		} catch(Throwable throwable) {
			// Co cho trong cay view khong ve duoc len canvas phan mem (vi du
			// SurfaceView). Bo lop nen mo con hon lam hong hop thoai.
			mid.recycle();
			small.recycle();
			return null;
		}
		android.graphics.Paint paint = new android.graphics.Paint();
		paint.setFilterBitmap(true);
		new Canvas(small).drawBitmap(mid,
			new android.graphics.Rect(0, 0, midWidth, midHeight),
			new android.graphics.Rect(0, 0, smallWidth, smallHeight), paint);
		mid.recycle();
		return small;
	}

	private static void applyDim(Window window, float dim) {
		WindowManager.LayoutParams params = window.getAttributes();
		window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
		params.dimAmount = dim;
		window.setAttributes(params);
	}
}
