package app.chickenguitar.android.view.tablature;

import android.view.View;
import android.widget.Toast;

import app.chickenguitar.android.R;
import app.chickenguitar.util.TGContext;

/**
 * Chot chan cho che do phoi canh (T16 muc B): phoi canh la che do XEM, khong
 * soan nhac duoc.
 *
 * Vi sao bat buoc phai co: phoi canh lam ban nhac bi bop meo luc DAN anh len
 * man hinh, nhung lop do toa do ({@code TGHitTester}) van tinh theo toa do
 * CHUA bop meo. Cu de nguoi dung cham thi not se roi lech khoi cho ho nham,
 * cang ra mep phai cang lech nhieu - va ho khong co cach nao doan ra vi sao.
 * Tha tu choi va noi ro ly do.
 *
 * Mot cho duy nhat quyet dinh viec nay, de khong phai nho sua bao nhieu diem
 * nhap lieu khi hanh vi doi.
 */
public final class TGDepthGuard {

	/** Khong hien lai thong bao lien tuc khi nguoi dung cham nhieu lan. */
	private static final long TOAST_INTERVAL_MS = 2500L;

	private static long lastToastTime;

	private TGDepthGuard() {
	}

	/**
	 * @return true neu dang o che do phoi canh -> ben goi phai BO QUA thao tac
	 *         soan nhac. Da tu hien thong bao giai thich.
	 */
	public static boolean blockEditing(TGContext tgContext) {
		if( tgContext == null ) {
			return false;
		}
		TGSongViewController controller = TGSongViewController.getInstance(tgContext);
		if( controller == null || controller.isDisposed() ) {
			return false;
		}
		if( !controller.getLayoutPainter().isPerspectiveEnabled() ) {
			return false;
		}
		explain(controller.getSongView());
		return true;
	}

	/** Noi ro vi sao khong soan duoc, thay vi im lang khong phan ung. */
	private static void explain(final View view) {
		if( view == null ) {
			return;
		}
		long now = System.currentTimeMillis();
		if( (now - lastToastTime) < TOAST_INTERVAL_MS ) {
			return;
		}
		lastToastTime = now;
		// Co the dang o luong khac (action chay bat dong bo) -> dua ve luong
		// giao dien, neu khong Toast se nem IllegalStateException.
		view.post(new Runnable() {
			public void run() {
				Toast.makeText(view.getContext(), R.string.view_perspective_view_only, Toast.LENGTH_LONG).show();
			}
		});
	}
}
