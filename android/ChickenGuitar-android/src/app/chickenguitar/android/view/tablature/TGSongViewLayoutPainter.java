package app.chickenguitar.android.view.tablature;

import android.util.Log;
import android.view.View;

import app.chickenguitar.android.view.dialog.viewoptions.TGDepthPrefs;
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
	private static final boolean PROFILE = true;
	private static final int PROFILE_EVERY = 20;

	private TGSongViewController controller;
	private UIImage buffer;
	private UIPosition point;
	private boolean refreshBuffer;

	/** T16 muc B - phoi canh luc dan anh dem. Xem TGDepthRenderer. */
	private TGDepthRenderer depthRenderer;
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

	/** Dang bat phoi canh? Dung de tat nhap not - xem TGDepthGuard. */
	public boolean isPerspectiveEnabled() {
		this.loadDepthPrefs();
		return this.perspective;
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
		boolean composed = false;
		if( this.perspective ) {
			composed = this.getDepthRenderer().compose(target, this.buffer, this.point, this.rightScale);
		}
		if( !composed ) {
			target.drawImage(this.buffer, 0, 0);
		}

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

	private TGDepthRenderer getDepthRenderer() {
		if( this.depthRenderer == null ) {
			this.depthRenderer = new TGDepthRenderer(this.controller);
		}
		return this.depthRenderer;
	}

	private void paintLayout(UIPainter painter, UIRectangle area) {
		this.controller.getLayout().paint(painter, area, this.point.getX(), this.point.getY());
	}

	private void paintArea(UIPainter painter, UIRectangle area) {
		painter.setBackground(this.controller.getResourceFactory().createColor(255, 255, 255));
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
