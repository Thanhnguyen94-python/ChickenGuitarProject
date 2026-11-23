package app.chickenguitar.android.view.tablature;

import android.util.Log;
import android.view.View;

import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.android.view.dialog.viewoptions.TGDepthPrefs;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.ui.resource.UIColorModel;
import app.chickenguitar.ui.resource.UIImage;
import app.chickenguitar.ui.resource.UIPainter;
import app.chickenguitar.ui.resource.UIPosition;
import app.chickenguitar.ui.resource.UIRectangle;

public class TGSongViewLayoutPainter {

	/**
	 * Do thoi gian ve va ghi vao logcat (the "TGDepthPerf"). De bat san: mot
	 * dong log moi 20 khung hinh, va ba lan goi System.nanoTime() - re hon
	 * nhieu so voi chinh cai gia tri no do duoc. Du an can SO MS, khong can
	 * cam nhan; may thu dang o che do cua so kieu DeX nen gfxinfo khong dung
	 * duoc, day la cach do con lai.
	 */
	private static final boolean PROFILE = false;
	private static final int PROFILE_EVERY = 20;

	private TGSongViewController controller;
	private UIImage buffer;
	private UIPosition point;
	private boolean refreshBuffer;

	/**
	 * T16 muc B - phoi canh. Chi doc/giu TUY CHON o day; phep bien doi thuc su
	 * duoc ap dung o {@link TGSongView#onDraw} tren lop ve phan cung, vi lam o
	 * day (Canvas phan mem) ton 40ms moi khung hinh - da do tren may that.
	 */
	private boolean perspectiveLoaded;
	private boolean perspective;
	private float rightScale = 1f;

	private int profileFrames;
	private int profileRefreshes;
	private long profileInside;
	private long profileCompose;
	private long profileLastEntry;
	private long profileInterval;

	public TGSongViewLayoutPainter(TGSongViewController controller) {
		this.controller = controller;
	}

	public void dispose() {
		if( this.buffer != null && !this.buffer.isDisposed() ) {
			this.buffer.dispose();
			this.buffer = null;
		}
	}

	public void refreshBuffer() {
		this.refreshBuffer = true;
	}

	/**
	 * Doc lai tuy chon phoi canh tu kho prefs.
	 *
	 * Goi sau khi nguoi dung gat cong tac hoac keo thanh truot trong hop thoai
	 * "Tuy chon hien thi". Anh dem KHONG can ve lai - phoi canh chi doi cach
	 * DAN anh dem len man hinh, khong doi noi dung cua no - nhung van phai goi
	 * redraw() de thay doi thay ngay.
	 */
	public void refreshDepthMode() {
		this.perspectiveLoaded = false;
	}

	/**
	 * Nguoi dung co BAT phoi canh trong tuy chon hien thi khong.
	 *
	 * Khac {@link #getPerspectiveRightScale()}: cai nay la tuy chon, cai kia la
	 * co THUC SU dang ve phoi canh hay khong (con phu thuoc che do).
	 */
	public boolean isPerspectiveEnabled() {
		this.loadDepthPrefs();
		return this.perspective;
	}

	/**
	 * Mep phai con lai bao nhieu phan so voi mep trai. 1 = khong bien dang.
	 *
	 * Phoi canh duoc ve o Xem VA Phat, chi che do SOAN moi ep phang (T31 sua lai
	 * T24 - xem {@code TGModeManager.isPerspectiveAllowed}). Vi sao: anh bi bop meo luc dan
	 * len man hinh ma lop do toa do tinh theo toa do CHUA bop, nen o che do Soan
	 * moi cu cham se roi lech khoi not nham. Truoc day giai bai nay bang cach
	 * CHAN SOAN khi bat phoi canh ({@code TGDepthGuard}) va chi bao bang toast -
	 * chu du an tuong app mat chuc nang. Nay doi chieu lai: Soan thi ban nhac
	 * phang, nen khong con gi phai chan.
	 */
	public float getPerspectiveRightScale() {
		this.loadDepthPrefs();
		if(!this.perspective ) {
			return 1f;
		}
		TGContext tgContext = this.controller.getContext();
		if( tgContext != null && !TGModeManager.getInstance(tgContext).isPerspectiveAllowed() ) {
			return 1f;
		}
		return this.rightScale;
	}

	private void loadDepthPrefs() {
		if( this.perspectiveLoaded ) {
			return;
		}
		View view = this.controller.getSongView();
		android.content.Context context = (view != null ? view.getContext() : null);
		if( context == null ) {
			// Chua gan vao cua so -> chua doc duoc prefs. De nguyen mac dinh va
			// thu lai o khung hinh sau, dung danh dau la "da doc".
			this.perspective = TGDepthPrefs.DEFAULT_PERSPECTIVE;
			this.rightScale = 1f;
			return;
		}
		this.perspective = TGDepthPrefs.isPerspectiveEnabled(context);
		this.rightScale = TGDepthPrefs.toRightScale(TGDepthPrefs.getStrength(context));
		this.perspectiveLoaded = true;
	}

	public void paint(UIPainter target, UIRectangle clientArea, float fromX, float fromY) {
		long entry = (PROFILE ? System.nanoTime() : 0L);

		this.resizeBuffer(clientArea);
		this.updatePoint(fromX, fromY);
		this.loadDepthPrefs();

		if( this.refreshBuffer ) {
			this.refreshBuffer = false;
			this.profileRefreshes++;

			UIPainter tgPainter = this.buffer.createPainter();
			this.paintArea(tgPainter, clientArea);
			this.paintLayout(tgPainter, clientArea);
			tgPainter.dispose();
		}

		long beforeCompose = (PROFILE ? System.nanoTime() : 0L);
		target.drawImage(this.buffer, 0, 0);

		if( PROFILE ) {
			long now = System.nanoTime();
			this.profileInside += (now - entry);
			this.profileCompose += (now - beforeCompose);
			if( this.profileLastEntry != 0L ) {
				this.profileInterval += (entry - this.profileLastEntry);
			}
			this.profileLastEntry = entry;
			this.profileFrames++;
			if( this.profileFrames >= PROFILE_EVERY ) {
				Log.i("TGDepthPerf", String.format(
					"phoicanh=%b khung=%.1fms trong-paint=%.1fms dan-anh=%.2fms ve-lai-anh-dem=%d/%d",
					Boolean.valueOf(this.perspective),
					Float.valueOf((this.profileInterval / 1000000f) / this.profileFrames),
					Float.valueOf((this.profileInside / 1000000f) / this.profileFrames),
					Float.valueOf((this.profileCompose / 1000000f) / this.profileFrames),
					Integer.valueOf(this.profileRefreshes), Integer.valueOf(this.profileFrames)));
				this.profileFrames = 0;
				this.profileRefreshes = 0;
				this.profileInside = 0L;
				this.profileCompose = 0L;
				this.profileInterval = 0L;
				this.profileLastEntry = 0L;
			}
		}
	}

	private void paintLayout(UIPainter painter, UIRectangle area) {
		this.controller.getLayout().paint(painter, area, this.point.getX(), this.point.getY());
	}

	private void paintArea(UIPainter painter, UIRectangle area) {
		// T45a: TRANG GIAY cua ban nhac. Truoc day ghi cung (255,255,255) nen ban
		// dem ca app toi di ma to nhac van trang loa. Nay lay tu TGSongViewStyles,
		// ma lop do doc colors.xml/values-night -> tu doi theo che do.
		// BAY 4b: PATH_FILL to bang mau NEN (setBackground), khong phai setForeground.
		UIColorModel paper = this.controller.getStyles().getBackgroundColor();
		painter.setBackground(this.controller.getResourceFactory().createColor(paper.getRed(), paper.getGreen(), paper.getBlue()));
		painter.initPath(UIPainter.PATH_FILL);
		painter.addRectangle(area.getX(), area.getY(), area.getWidth(), area.getHeight());
		painter.closePath();
	}

	private void updatePoint(float x, float y) {
		if( this.point == null || this.point.getX() != x || this.point.getY() != y ) {
			this.point = new UIPosition(x, y);
			this.refreshBuffer();
		}
	}

	private void resizeBuffer(UIRectangle area) {
		if( this.buffer == null || this.buffer.isDisposed() || this.buffer.getWidth() != area.getWidth() || this.buffer.getHeight() != area.getHeight() ) {
			this.dispose();
			this.buffer = this.controller.getResourceFactory().createImage(area.getWidth(), area.getHeight());
			this.refreshBuffer();
		}
	}
}
