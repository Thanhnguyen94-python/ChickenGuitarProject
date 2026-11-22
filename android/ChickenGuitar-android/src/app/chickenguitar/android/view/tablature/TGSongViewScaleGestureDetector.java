package app.chickenguitar.android.view.tablature;

import app.chickenguitar.android.action.impl.layout.TGSetLayoutScaleAction;
import app.chickenguitar.android.application.TGApplicationUtil;
import app.chickenguitar.editor.action.TGActionProcessor;

import android.content.Context;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;

public class TGSongViewScaleGestureDetector implements ScaleGestureDetector.OnScaleGestureListener {

	/** Muc phong luc dat hai ngon xuong, de biet nguoi dung CO that su phong khong. */
	private float scaleAtBegin;

	/**
	 * Duoi nguong nay thi coi nhu nguoi dung khong phong, chi keo. 2% - du rong
	 * de bo qua do rung tay trong mot cu keo dai, du hep de mot cu chum that
	 * (thuong doi 20-50%) khong bi bo sot.
	 */
	private static final float SCALE_EPSILON = 0.02f;

	private float scaleFactor;
	private ScaleGestureDetector gestureDetector;
	private TGSongView songView;

	public TGSongViewScaleGestureDetector(Context context, TGSongView songView) {
		this.gestureDetector = new ScaleGestureDetector(context, this);
		this.songView = songView;
	}

	public boolean processTouchEvent(MotionEvent event) {
		if( this.songView.getController().isScaleActionAvailable() ) {
			return this.gestureDetector.onTouchEvent(event);
		}
		return false;
	}

	public boolean isInProgress() {
		if( this.songView.getController().isScaleActionAvailable() ) {
			return this.gestureDetector.isInProgress();
		}
		return false;
	}

	@Override
	public boolean onScaleBegin(ScaleGestureDetector detector) {
		this.scaleFactor = this.songView.getController().getLayout().getScale();
		this.scaleAtBegin = this.scaleFactor;
		return true;
	}

	@Override
	public boolean onScale(ScaleGestureDetector detector) {
        this.scaleFactor = Math.max(this.songView.getMinimumScale(), Math.min(this.scaleFactor * detector.getScaleFactor(), this.songView.getMaximumScale()));
        this.previewScale();
		return true;
	}

	/**
	 * CHI ap muc phong khi nguoi dung THAT SU da phong.
	 *
	 * <p>{@code ScaleGestureDetector} bat dau ngay khi khoang cach hai ngon lech
	 * qua ~16dp, nen cu chi hai ngon NAO cung ket thuc bang onScaleEnd - ke ca
	 * mot cu keo song song de cuon. Truoc day o day ap muc phong vo dieu kien:
	 * {@link #applyScale()} goi {@code TGSongViewController.scale()} ->
	 * {@code loadStyles()} nap lai ca bo cuc ban nhac, va vi tri cuon mat theo.
	 * Nhin tu ngoai: "keo hai ngon thi ban nhac chay theo, buong tay la no nhay
	 * ve cho cu". Chu du an bao loi nay sau khi T37 mo duong cuon hai ngon.
	 */
	@Override
	public void onScaleEnd(ScaleGestureDetector detector) {
		if( Math.abs(this.scaleFactor - this.scaleAtBegin) <= (this.scaleAtBegin * SCALE_EPSILON) ) {
			// Khong phong gi ca -> tra ban xem ve dung muc phong cu, dung dong
			// vao bo cuc. Khong tra thi ban nhac giu muc phong xem-truoc lech
			// mot chut sau moi cu cuon, cong don lai thanh sai han.
			this.scaleFactor = this.scaleAtBegin;
			this.songView.getController().setScalePreview(this.scaleAtBegin);
			this.songView.redraw();
			return;
		}
		this.applyScale();
	}

	public void previewScale() {
		this.songView.getController().setScalePreview(this.scaleFactor);
	}

	public void applyScale() {
		// T38: ghi lai o nhip dang o mep khung nhin TRUOC khi ban lenh. Nap lai
		// bo cuc xong, vong ve se keo dung o nhip do ve lai mep - vua giu duoc
		// cho dang xem khi phong to that, vua khong con bi nem ve con tro khi
		// mot cu keo hai ngon bi hieu nham la phong.
		this.songView.captureViewportAnchor();

		// Tu day ban nhac KHONG duoc tu can lai muc phong nua: nguoi dung da tu
		// chon, tu dong de len la cuop quyen dieu khien.
		this.songView.setUserScaled(true);

		TGActionProcessor tgActionProcessor = new TGActionProcessor(TGApplicationUtil.findContext(this.songView), TGSetLayoutScaleAction.NAME);
		tgActionProcessor.setAttribute(TGSetLayoutScaleAction.ATTRIBUTE_SCALE, this.scaleFactor);
		tgActionProcessor.processOnNewThread();
	}
}
