package app.chickenguitar.android.view.tablature;

import app.chickenguitar.android.action.impl.layout.TGSetLayoutScaleAction;
import app.chickenguitar.android.application.TGApplicationUtil;
import app.chickenguitar.android.mode.TGGesture;
import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.util.TGContext;

import android.content.Context;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;

public class TGSongViewScaleGestureDetector implements ScaleGestureDetector.OnScaleGestureListener {

	/** Muc phong luc dat hai ngon xuong, de biet nguoi dung CO that su phong khong. */
	private float scaleAtBegin;

	/**
	 * Muc phong phai doi it nhat ngan nay thi moi coi la mot cu phong. 10%:
	 * mot cu chum that doi 20-50%, con rung tay trong mot cu keo dai thi cac
	 * buoc phinh ra co vao phan lon tu triet tieu nhau nen hiem khi qua 10%.
	 *
	 * <p>Truoc T38 cho nay de 2%. Nang len duoc la nho T38: mot cu phong bi bo
	 * sot nay chi lam ban nhac giu nguyen co, khong con nem man hinh di dau nua.
	 */
	private static final float SCALE_EPSILON = 0.10f;

	/**
	 * Phep thu thu hai: PHONG hay KEO.
	 *
	 * <p>Chi nhin muc phong dau-cuoi thi khong du - mot cu keo dai co the troi
	 * dan mot chieu va cong don qua 10%. Nen hoi them: trong ca cu chi, khoang
	 * cach hai ngon doi duoc bao nhieu so voi quang duong TAM hai ngon di duoc?
	 *
	 * <ul>
	 * <li>Chum/xoe that: hai ngon chay nguoc chieu nhau nen tam gan nhu dung
	 *     yen - khoang cach doi nhieu, quang duong tam be.</li>
	 * <li>Keo de cuon: hai ngon chay cung chieu nen tam di ca man hinh, con
	 *     khoang cach chi rung quanh gia tri cu.</li>
	 * </ul>
	 *
	 * Lay 0.4: khoang cach phai doi it nhat 40% quang duong tam da di thi moi
	 * tinh la phong.
	 */
	private static final float SPAN_VS_TRAVEL = 0.4f;

	private float scaleFactor;
	/** Khoang cach hai ngon luc dat xuong, va quang duong tam hai ngon da di. */
	private float spanAtBegin;
	private float lastFocusX;
	private float lastFocusY;
	private float focusTravel;
	private float maxSpanDelta;
	private ScaleGestureDetector gestureDetector;
	private TGSongView songView;

	public TGSongViewScaleGestureDetector(Context context, TGSongView songView) {
		this.gestureDetector = new ScaleGestureDetector(context, this);
		this.songView = songView;
	}

	/**
	 * HAI TRUC, hoi theo dung thu tu (T89).
	 *
	 * <ol>
	 * <li><b>Truc che do</b> - bang cu chi: che do nay co cho phong hai ngon
	 *     khong. Hoi TRUOC.
	 * <li><b>Truc luc chay</b> - {@code isScaleActionAvailable}: trinh soan dang
	 *     khoa, hoac DANG PHAT NHAC. Hoi SAU, va giu nguyen khong dong vao.
	 * </ol>
	 *
	 * <p><b>Vi sao khong gop {@code MidiPlayer.isRunning()} vao bang:</b> no
	 * khong phai thuoc tinh cua che do. Nhac co the dang chay hoac khong trong
	 * CUNG mot che do, va nguoc lai mot che do khong noi len duoc nhac co chay
	 * hay khong. Nhet no thanh mot o cua bang la ep hai thu khac nhau vao mot
	 * truc, va se doi hanh vi that.
	 */
	public boolean processTouchEvent(MotionEvent event) {
		if( this.allowsZoom() ) {
			return this.gestureDetector.onTouchEvent(event);
		}
		return false;
	}

	public boolean isInProgress() {
		if( this.allowsZoom() ) {
			return this.gestureDetector.isInProgress();
		}
		return false;
	}

	/** Bang cu chi TRUOC, dieu kien luc chay SAU - xem {@link #processTouchEvent}. */
	private boolean allowsZoom() {
		TGContext tgContext = TGApplicationUtil.findContext(this.songView);
		if( tgContext != null && !TGModeManager.getInstance(tgContext).allows(TGGesture.PINCH_ZOOM) ) {
			return false;
		}
		return this.songView.getController().isScaleActionAvailable();
	}

	@Override
	public boolean onScaleBegin(ScaleGestureDetector detector) {
		this.scaleFactor = this.songView.getController().getLayout().getScale();
		this.scaleAtBegin = this.scaleFactor;
		this.spanAtBegin = detector.getCurrentSpan();
		this.lastFocusX = detector.getFocusX();
		this.lastFocusY = detector.getFocusY();
		this.focusTravel = 0f;
		this.maxSpanDelta = 0f;
		return true;
	}

	@Override
	public boolean onScale(ScaleGestureDetector detector) {
		// Cong don quang duong TAM hai ngon di duoc (cong tung buoc chu khong
		// lay diem dau tru diem cuoi: mot cu keo di roi ve se cho ra 0).
		float focusX = detector.getFocusX();
		float focusY = detector.getFocusY();
		this.focusTravel += (float) Math.hypot(focusX - this.lastFocusX, focusY - this.lastFocusY);
		this.lastFocusX = focusX;
		this.lastFocusY = focusY;
		this.maxSpanDelta = Math.max(this.maxSpanDelta, Math.abs(detector.getCurrentSpan() - this.spanAtBegin));

        this.scaleFactor = Math.max(this.songView.getMinimumScale(), Math.min(this.scaleFactor * detector.getScaleFactor(), this.songView.getMaximumScale()));
        this.previewScale();
		return true;
	}

	/**
	 * Cu chi vua roi la PHONG hay chi la KEO? Phai dat CA HAI dieu kien: muc
	 * phong doi du nhieu, VA khoang cach hai ngon doi du nhieu so voi quang
	 * duong tam hai ngon di duoc (xem {@link #SPAN_VS_TRAVEL}).
	 */
	private boolean isRealZoom() {
		if( Math.abs(this.scaleFactor - this.scaleAtBegin) <= (this.scaleAtBegin * SCALE_EPSILON) ) {
			return false;
		}
		return (this.maxSpanDelta >= (this.focusTravel * SPAN_VS_TRAVEL));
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
		if(!this.isRealZoom() ) {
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
