package app.chickenguitar.android.view.tablature;

import app.chickenguitar.android.application.TGApplicationUtil;
import app.chickenguitar.android.graphics.TGPainterImpl;
import app.chickenguitar.android.transport.TGTransport;
import app.chickenguitar.android.transport.TGTransportCache;
import app.chickenguitar.editor.TGEditorManager;
import app.chickenguitar.ui.resource.UIPainter;
import app.chickenguitar.ui.resource.UIRectangle;
import app.chickenguitar.graphics.control.TGBeatImpl;
import app.chickenguitar.graphics.control.TGMeasureImpl;
import app.chickenguitar.graphics.control.TGLayout;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.TGException;
import app.chickenguitar.util.error.TGErrorManager;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class TGSongView extends View {

	private TGContext context;
	private TGSongViewController controller;
	private TGSongViewGestureDetector gestureDetector;

	private Bitmap bufferedBitmap;
	private boolean painting;

	public TGSongView(Context context) {
		super(context);
	}

	public TGSongView(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	public TGSongView(Context context, AttributeSet attrs, int defStyle) {
		super(context, attrs, defStyle);
	}

	@Override
	protected void onFinishInflate() {
		super.onFinishInflate();

		this.context = TGApplicationUtil.findContext(this);
		this.controller = TGSongViewController.getInstance(this.context);
		this.controller.setSongView(this);
		this.controller.getLayout().loadStyles(this.getDefaultScale());
		this.controller.updateTablature();
		this.gestureDetector = new TGSongViewGestureDetector(getContext(), this);
	}

	public float getDefaultScale() {
		return this.getResources().getDisplayMetrics().density;
	}

	public float getMinimumScale() {
		return (this.getDefaultScale() / 2f);
	}

	public float getMaximumScale() {
		return (this.getDefaultScale() * 2f);
	}

	public void redraw() {
		this.setPainting(true);
		// Ưu tiên invalidate trực tiếp nếu đang ở UI thread
		if (Looper.myLooper() == Looper.getMainLooper()) {
			this.invalidate();
		} else {
			this.postInvalidate();
		}
	}

	public void paintBuffer(Canvas canvas) {
		try {
			UIRectangle area = createClientArea(canvas);

			UIPainter painter = createBufferedPainter(area);

			this.paintArea(painter, area);

			if (this.controller.getScalePreview() != TGSongViewController.EMPTY_SCALE) {
				float currentSale = (1 / (this.controller.getLayout().getScale()) * this.controller.getScalePreview());
				((TGPainterImpl) painter).getCanvas().scale(currentSale, currentSale);
			}

			this.paintTablature(painter, area);

			painter.dispose();
		} catch (Throwable throwable) {
			TGErrorManager.getInstance(this.context).handleError(throwable);
		}
	}

	public void paintArea(UIPainter painter, UIRectangle area) {
		painter.setBackground(this.controller.getResourceFactory().createColor(255, 255, 255));
		painter.initPath(UIPainter.PATH_FILL);
		painter.addRectangle(area.getX(), area.getY(), area.getWidth(), area.getHeight());
		painter.closePath();
	}

	public void paintTablature(UIPainter painter, UIRectangle area) {
		if (this.controller.getSong() != null) {
			this.controller.getLayoutPainter().paint(painter, area, -this.getPaintableScrollX(), -this.getPaintableScrollY());
			this.controller.getCaret().paintCaret(this.controller.getLayout(), painter);

			this.controller.updateScroll(area);

			if (MidiPlayer.getInstance(this.context).isRunning()) {
				this.paintTablaturePlayMode(painter, area);
			}
			// Si no estoy reproduciendo y hay cambios
			// muevo el scroll al compas seleccionado
			else if (this.controller.getCaret().hasChanges()) {
				// Mover el scroll puede necesitar redibujar
				// por eso es importante desmarcar los cambios antes de hacer el
				// moveScrollTo
				this.controller.getCaret().setChanges(false);

				this.moveScrollTo(this.controller.getCaret().getMeasure(), area);
			}
		}
	}

	public void paintTablaturePlayMode(UIPainter painter, UIRectangle area) {
		TGTransportCache transportCache = TGTransport.getInstance(this.context).getCache();
		TGMeasureImpl measure = transportCache.getPlayMeasure();
		TGBeatImpl beat = transportCache.getPlayBeat();
		if (measure != null && measure.hasTrack(this.controller.getCaret().getTrack().getNumber())) {
			if ((this.controller.getLayout().getStyle() & TGLayout.CONTINUOUS_SCROLL) != 0) {
				this.moveScrollToCenter(measure, beat, area);
			} else {
				this.moveScrollTo(measure, area);
			}

			if(!measure.isOutOfBounds() ) {
				this.controller.getLayout().paintPlayMode(painter, measure, beat);
			}
		}
	}

	/**
	 * Cuon de GHIM vi tri dang phat o GIUA man hinh, thay vi doi no cham mep
	 * man hinh roi moi nhay mot trang (xem {@link #moveScrollTo}).
	 *
	 * Ap dung cho ca hai kieu bo cuc, va moi kieu lam mot viec khac nhau:
	 *
	 *   - Bo cuc NGANG (mot hang dai): ghim theo truc X. Ban nhac troi sang
	 *     trai lien tuc, not dang phat luon o giua - kieu may nhac chu.
	 *   - Bo cuc DOC (dang trang): mot dong da vua be ngang man hinh nen ghim
	 *     theo truc Y. Ca trang troi len deu, dong dang phat nam giua man hinh.
	 *
	 * Nguoi dung chon kieu bang nut doi bo cuc san co tren thanh cong cu.
	 */
	public boolean moveScrollToCenter(TGMeasureImpl measure, TGBeatImpl beat, UIRectangle area) {
		boolean success = false;
		if (measure == null || measure.getTs() == null || area == null) {
			return false;
		}
		TGScrollAxis axisX = this.controller.getScroll().getX();
		TGScrollAxis axisY = this.controller.getScroll().getY();

		// Truc X: chi ghim khi ban nhac rong hon man hinh, tuc la dang bo cuc ngang.
		// O bo cuc doc thi mot dong vua khit be ngang, keo ngang se chi lam rung hinh.
		if (axisX.isEnabled() && axisX.getMaximum() > 0) {
			float beatX = measure.getPosX() + (beat != null ? beat.getPosX() : 0f);
			float target = (this.getPaintableScrollX() + beatX) - (area.getWidth() / 2f);
			if (this.applyScroll(axisX, target)) {
				success = true;
			}
		}

		// Truc Y: ghim giua O NHIP dang phat, khong phai mep tren, de thay duoc
		// ca phan ban nhac phia truoc lan phia sau.
		if (axisY.isEnabled() && axisY.getMaximum() > 0) {
			float measureMiddleY = measure.getPosY() + (measure.getTs().getSize() / 2f);
			float target = (this.getPaintableScrollY() + measureMiddleY) - (area.getHeight() / 2f);
			if (this.applyScroll(axisY, target)) {
				success = true;
			}
		}

		if (success) {
			this.redraw();
		}
		return success;
	}

	/**
	 * Gan gia tri cuon, cat bot cho khoi vuot ra ngoai ban nhac.
	 * Tra ve true neu gia tri thuc su doi - de khong ve lai thua.
	 */
	private boolean applyScroll(TGScrollAxis axis, float target) {
		float clamped = Math.max(0f, Math.min(target, axis.getMaximum()));
		if (Math.abs(clamped - axis.getValue()) < 0.5f) {
			return false;
		}
		axis.setValue(clamped);
		return true;
	}

	public boolean moveScrollTo(TGMeasureImpl measure, UIRectangle area) {
		boolean success = false;
		if (measure != null && measure.getTs() != null) {
			int scrollX = getPaintableScrollX();
			int scrollY = getPaintableScrollY();

			float mX = measure.getPosX();
			float mY = measure.getPosY();
			float mWidth = measure.getWidth(this.controller.getLayout());
			float mHeight = measure.getTs().getSize();
			float marginWidth = this.controller.getLayout().getFirstMeasureSpacing();
			float marginHeight = this.controller.getLayout().getFirstTrackSpacing();

			// Solo se ajusta si es necesario
			// si el largo del compas es mayor al de la pantalla. nunca se puede
			// ajustar a la medida.
			if (mX < 0 || ((mX + mWidth) > area.getWidth() && (area.getWidth() >= mWidth + marginWidth || mX > marginWidth))) {
				this.controller.getScroll().getX().setValue((scrollX + mX) - marginWidth);
				success = true;
			}

			// Solo se ajusta si es necesario
			// si el alto del compas es mayor al de la pantalla. nunca se puede
			// ajustar a la medida.
			if (mY < 0 || ((mY + mHeight) > area.getHeight() && (area.getHeight() >= mHeight + marginHeight || mY > marginHeight))) {
				this.controller.getScroll().getY().setValue((scrollY + mY) - marginHeight);
				success = true;
			}

			if (success) {
				redraw();
			}
		}
		return success;
	}

	public void onDraw(Canvas canvas) {
		try {
			if(!this.controller.isDisposed()) {
				TGEditorManager editor = TGEditorManager.getInstance(this.context);
				if (editor.tryLock()) {
					try {
						this.setPainting(true);

						this.paintBuffer(canvas);

						this.setPainting(false);
					} finally {
						editor.unlock();
					}
				} else {
					// try later
					this.postInvalidate();
				}
			}

			if (this.bufferedBitmap != null) {
				canvas.drawBitmap(this.bufferedBitmap, 0, 0, null);
			}
		} catch (Throwable throwable) {
			this.handleError(throwable);
		}
	}

	public boolean onTouchEvent(MotionEvent event) {
		this.gestureDetector.processTouchEvent(event);
		this.redraw();

		return true;
	}

//	protected void onSizeChanged(int w, int h, int oldw, int oldh) {
//		super.onSizeChanged(w, h, oldw, oldh);
//
//		this.controller.getCaret().setChanges(true);
//		this.controller.resetScroll();
//		this.redraw();
//	}
	@Override
	protected void onSizeChanged(int w, int h, int oldw, int oldh) {
		super.onSizeChanged(w, h, oldw, oldh);
		// Dọn buffer cũ để tạo lại với kích thước mới
		this.recycleBuffer();
		// Báo cho controller biết cần cập nhật lại layout và scroll
		this.controller.getCaret().setChanges(true);
		this.controller.resetCaret();
		this.controller.resetScroll();
		// Yêu cầu vẽ lại toàn bộ
		this.redraw();
	}

	protected void onDetachedFromWindow() {
		super.onDetachedFromWindow();

		this.recycleBuffer();
		this.controller.getLayoutPainter().dispose();
	}

	public UIPainter createPainter(Canvas canvas) {
		return new TGPainterImpl(canvas);
	}

	public UIPainter createBufferedPainter(UIRectangle area) {
		if( this.bufferedBitmap == null || this.bufferedBitmap.getWidth() != area.getWidth() || this.bufferedBitmap.getHeight() != area.getHeight() ) {
			this.recycleBuffer();
			this.bufferedBitmap = Bitmap.createBitmap(Math.round(area.getWidth()), Math.round(area.getHeight()), Bitmap.Config.ARGB_8888);
		}
		return createPainter(new Canvas(this.bufferedBitmap));
	}

	public void recycleBuffer() {
		if( this.bufferedBitmap != null && !this.bufferedBitmap.isRecycled() ) {
			this.bufferedBitmap.recycle();
			this.bufferedBitmap = null;
		}
	}

	public UIRectangle createClientArea(Canvas canvas) {
		Rect rect = canvas.getClipBounds();
		return new UIRectangle(rect.left, rect.top, rect.right, rect.bottom);
	}

	public void handleError(Throwable throwable) {
		TGErrorManager.getInstance(this.context).handleError(new TGException(throwable));
	}

	public int getPaintableScrollX() {
		if (this.controller.getScroll().getX().isEnabled()) {
			return Math.round(this.controller.getScroll().getX().getValue());
		}
		return 0;
	}

	public int getPaintableScrollY() {
		if (this.controller.getScroll().getY().isEnabled()) {
			return Math.round(this.controller.getScroll().getY().getValue());
		}
		return 0;
	}

	public TGSongViewController getController() {
		return controller;
	}

	public boolean isPainting() {
		return this.painting;
	}

	public void setPainting(boolean painting) {
		this.painting = painting;
	}
}
