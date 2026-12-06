package app.chickenguitar.android.view.util;

import android.app.Dialog;
import android.view.Window;
import android.view.WindowManager;

/**
 * Bo lam mo / phu toi phia sau hop thoai.
 *
 * <h3>Lich su: tu "lam mo that" thanh "khong lam mo gi"</h3>
 *
 * Lop nay tung lam chat kinh kieu iOS: chup man hinh dang co, lam nhoe, dat
 * lam lop nen duoi hop thoai (vi {@code FLAG_BLUR_BEHIND} cua he thong tra ve
 * {@code isCrossWindowBlurEnabled() == false} tren may cua chu du an).
 *
 * T60 dao lai mac dinh: <b>khong lam mo, khong phu toi</b>, vi nhieu hop thoai
 * doi ban nhac NGAY luc gat cong tac - lam mo che mat chinh cai nguoi dung can
 * thay. Nhung T60 van giu 5 hop thoai "chan thao tac" (go may, dang xuat, don
 * o nhip, bo o nhip, mua goi) duoc lam mo qua {@code applyBlocking()}.
 *
 * <b>T90 bo nhung ngoai le do.</b> Chu du an chot: bo lam mo o MOI hop thoai,
 * ke ca hop dung toi tien hay viec kho dao nguoc. {@code applyBlocking()} va
 * toan bo duong lam mo (lam mo cua he thong, lop nen tu chup + nhoe, cac hang
 * do phu toi va thoi gian hien dan) da duoc XOA trong cung ban sua - khong de
 * lai ma chet. Muon doc lai thi xem lich su git truoc T90.
 *
 * <h3>Ba cong chan phu toi hien nay</h3>
 *
 * <ol>
 * <li>{@code TGDialog.Alert} (res/values/styles.xml) dat
 *     {@code android:backgroundDimEnabled=false} - cho moi hop thoai thua ke no.
 * <li>{@code alertDialogTheme} trong {@code AppBaseTheme} tro vao
 *     {@code TGDialog.AppCompatAlert} - cho hop thoai dung
 *     {@code androidx.appcompat.app.AlertDialog.Builder} ma KHONG truyen theme
 *     (truoc T90 nhung hop nay roi ve theme cua Material, noi phu toi dang bat;
 *     thuoc tinh {@code android:alertDialogTheme} khong bat duoc chung).
 * <li>{@link #applyPlain(Dialog)}, goi tu {@link TGDialogUIUtils#applyStandardSize}
 *     - xoa co tai cho luc chay.
 * </ol>
 */
public final class TGGlassWindow {

	private TGGlassWindow() {
	}

	/**
	 * Mac dinh cua moi hop thoai: <b>khong</b> lam mo, <b>khong</b> phu toi -
	 * de nguyen ban nhac phia sau cho nguoi dung thay no doi theo.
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
}
