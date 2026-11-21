package app.chickenguitar.android.view.tablature;

import android.content.Context;
import android.graphics.Canvas;

import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewOutlineProvider;

import app.chickenguitar.android.application.TGApplicationUtil;
import app.chickenguitar.android.mode.TGAppMode;
import app.chickenguitar.android.mode.TGModeListener;
import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.ui.resource.UIRectangle;
import app.chickenguitar.util.TGContext;

/**
 * Thanh cong cu ngu canh noi ngay tren vung chon (T36a).
 *
 * <h3>Vi sao la mot thanh noi chu khong la hop thoai hay thanh cong cu tren</h3>
 * Day la quy uoc nguoi dung da quen tu viec <b>chon chu tren dien thoai</b>: quet
 * chon xong thi cac viec lam duoc hien ra ngay canh cho vua chon. Mot hop thoai
 * (kieu desktop, nhu {@code TGOpenMeasureCopyDialogAction} dang lam) bat nguoi
 * dung roi mat khoi cho dang lam viec; mot thanh cong cu o mep tren thi xa tay
 * va khong noi len duoc no dang noi ve cai gi.
 *
 * <h3>Vi sao la View that chu khong ve vao canvas cua ban nhac</h3>
 * Ba ly do, deu da tra gia o cho khac trong du an:
 * <ul>
 * <li>Vung cham phai du 48dp va phai co phan hoi khi bam - ve tay thi phai tu
 *     lam lai ca hai.
 * <li>Do bong / lop noi chi duoc phep cho "mat phang noi that su" ({@code CLAUDE.md}).
 *     Thanh nay dung la mot mat phang noi, nen no co bong - va bong thi can
 *     {@code elevation} cua he thong View.
 * <li>Hien/an co the mo dan bang {@code animate()} cua View, khong keo theo mot
 *     vong ve lai anh dem ban nhac nao (19-20ms/khung, no T7c).
 * </ul>
 *
 * <h3>Dat o dau tren man hinh</h3>
 * Nam trong {@code main_body}, cung FrameLayout voi {@link TGSongView} va cung
 * goc toa do - nen do dich lay thang tu toa do vung chon, khong phai quy doi gi.
 * Uu tien nam TREN vung chon; khong con cho thi xuong duoi. Khong bao gio de len
 * chinh vung chon: che mat cai vua chon la mat ca y nghia cua thanh nay.
 *
 * <h3>T36a chi co nut Xoa</h3>
 * Nhan ban / thang / giang / truong do thuoc T36b. KHONG ve san nut chet o day:
 * nut bam ma khong lam gi la dung kieu loi cam ma du an da dinh nhieu lan.
 */
public class TGSelectionToolbarView extends View implements TGModeListener {

	/** Cung mau nen voi ban dieu khien che do Phat - mot ho mat phang noi. */
	private static final int COLOR_BACKGROUND = 0xF21C2024;
	private static final int COLOR_LABEL = 0xFFE6EDF2;
	/** Mau canh bao cho viec xoa. Khong dung mau chu dao: xoa la viec mat du lieu. */
	private static final int COLOR_DANGER = 0xFFEF5350;
	private static final int COLOR_PRESSED = 0x33FFFFFF;

	private static final int BTN_DELETE = 0;
	private static final int BTN_COUNT = 1;

	/** Vung cham mot nut. Khong duoc nho hon 48dp ({@code CLAUDE.md}). */
	private static final float BTN_DP = 56f;
	private static final float PAD_DP = 6f;
	private static final float CORNER_DP = 14f;
	private static final float GAP_DP = 10f;
	private static final float LABEL_SP = 10f;
	private static final int FADE_MS = 140;

	private Paint backgroundPaint;
	private Paint glyphPaint;
	private Paint labelPaint;
	private RectF rect;

	private TGSongViewController controller;
	private int pressedButton = -1;

	/** Do dich da ap lan truoc - de khong goi lai {@code setTranslation} moi khung. */
	private float appliedX = Float.NaN;
	private float appliedY = Float.NaN;
	private boolean shown;

	public TGSelectionToolbarView(Context context) {
		super(context);
		this.init();
	}

	public TGSelectionToolbarView(Context context, AttributeSet attrs) {
		super(context, attrs);
		this.init();
	}

	private void init() {
		this.backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
		this.backgroundPaint.setStyle(Paint.Style.FILL);
		this.glyphPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
		this.labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
		this.labelPaint.setTextAlign(Paint.Align.CENTER);
		this.rect = new RectF();
		// AN bang INVISIBLE chu khong GONE: view GONE KHONG duoc do kich thuoc, nen
		// lan hien dau tien se khong biet minh rong bao nhieu va se nhay mot khung
		// hinh o goc trai tren. INVISIBLE thi van duoc do, van khong an cu cham.
		this.setVisibility(View.INVISIBLE);
		this.setAlpha(0f);
		this.setElevation(this.dp(8f));
		this.setOutlineProvider(new ViewOutlineProvider() {
			public void getOutline(View view, Outline outline) {
				outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(CORNER_DP));
			}
		});
	}

	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		TGModeManager manager = this.findManager();
		if( manager != null ) {
			manager.addListener(this);
		}
	}

	protected void onDetachedFromWindow() {
		TGModeManager manager = this.findManager();
		if( manager != null ) {
			manager.removeListener(this);
		}
		super.onDetachedFromWindow();
	}

	protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
		int width = (int) ((BTN_DP * BTN_COUNT) + (2f * PAD_DP));
		int height = (int) (BTN_DP + (2f * PAD_DP));
		this.setMeasuredDimension((int) this.dp(width), (int) this.dp(height));
	}

	/**
	 * Bam theo vung chon. Goi tu {@link TGSongView#onDraw} - tuc la tren luong
	 * giao dien, va o dung thoi diem ban nhac vua duoc ve xong, nen thanh nay
	 * khong bao gio lech mot khung hinh so voi cai dang to sang.
	 *
	 * <p>Chi goi {@code setTranslation} khi gia tri THAT SU doi: moi lan dat lai
	 * do dich la mot lan ve lai, goi vo dieu kien trong {@code onDraw} se thanh
	 * vong ve lai khong bao gio dung.
	 */
	public void syncTo(TGSongViewController controller) {
		this.controller = controller;
		if( controller == null || controller.isDisposed() ) {
			this.hideBar();
			return;
		}
		TGMarqueeController marquee = controller.getMarqueeController();
		// Dang keo (quet moi hoac di chuyen) thi an di: luc do ca man hinh dang
		// noi ve cu keo, mot thanh nut noi lo lung chi lam nhieu - va neu de lai
		// thi no se nhay theo tung khung hinh.
		if( marquee.isDragging() ) {
			this.hideBar();
			return;
		}
		UIRectangle bounds = marquee.getSelectionBounds();
		if( bounds == null ) {
			this.hideBar();
			return;
		}
		float width = this.getMeasuredWidth();
		float height = this.getMeasuredHeight();
		if( width <= 0f || height <= 0f ) {
			// Chua do xong: hien len de he thong do, khung sau se dat dung cho.
			this.showBar();
			return;
		}
		float gap = this.dp(GAP_DP);
		float x = (bounds.getX() + (bounds.getWidth() / 2f) - (width / 2f));
		float y = (bounds.getY() - height - gap);
		if( y < 0f ) {
			// Khong con cho ben tren -> xuong duoi vung chon.
			y = (bounds.getY() + bounds.getHeight() + gap);
		}
		float maxX = (this.getViewWidth() - width);
		float maxY = (this.getViewHeight() - height);
		x = Math.max(0f, (maxX > 0f ? Math.min(x, maxX) : 0f));
		y = Math.max(0f, (maxY > 0f ? Math.min(y, maxY) : 0f));

		if( x != this.appliedX || y != this.appliedY ) {
			this.appliedX = x;
			this.appliedY = y;
			this.setTranslationX(x);
			this.setTranslationY(y);
		}
		this.showBar();
	}

	private void showBar() {
		if( this.shown ) {
			return;
		}
		this.shown = true;
		this.pressedButton = -1;
		this.setVisibility(View.VISIBLE);
		this.animate().cancel();
		this.animate().alpha(1f).setDuration(FADE_MS).start();
	}

	private void hideBar() {
		if(!this.shown ) {
			return;
		}
		this.shown = false;
		this.pressedButton = -1;
		this.appliedX = Float.NaN;
		this.appliedY = Float.NaN;
		this.animate().cancel();
		this.animate().alpha(0f).setDuration(FADE_MS).withEndAction(new Runnable() {
			public void run() {
				if(!shown ) {
					setVisibility(View.INVISIBLE);
				}
			}
		}).start();
	}

	protected void onDraw(Canvas canvas) {
		float pad = this.dp(PAD_DP);
		float corner = this.dp(CORNER_DP);
		this.backgroundPaint.setColor(COLOR_BACKGROUND);
		this.rect.set(0f, 0f, this.getWidth(), this.getHeight());
		canvas.drawRoundRect(this.rect, corner, corner, this.backgroundPaint);

		float size = this.dp(BTN_DP);
		for(int index = 0; index < BTN_COUNT; index ++) {
			float left = (pad + (index * size));
			if( index == this.pressedButton ) {
				this.backgroundPaint.setColor(COLOR_PRESSED);
				this.rect.set(left, pad, left + size, pad + size);
				canvas.drawRoundRect(this.rect, corner / 2f, corner / 2f, this.backgroundPaint);
			}
			this.drawButton(canvas, index, left, pad, size);
		}
	}

	private void drawButton(Canvas canvas, int index, float left, float top, float size) {
		float centerX = (left + (size / 2f));
		// Chua chuyen cho dong chu: hinh o nua tren, chu o nua duoi.
		float glyphCenterY = (top + (size * 0.40f));
		if( index == BTN_DELETE ) {
			this.drawTrashGlyph(canvas, centerX, glyphCenterY, size);
			this.drawLabel(canvas, "Xoá", centerX, (top + (size * 0.86f)), COLOR_LABEL);
		}
	}

	/** Hinh thung rac: nap, than, hai vach doc. Ve tay de khong them file anh. */
	private void drawTrashGlyph(Canvas canvas, float centerX, float centerY, float size) {
		float w = (size * 0.30f);
		float h = (size * 0.34f);
		this.glyphPaint.setColor(COLOR_DANGER);
		this.glyphPaint.setStyle(Paint.Style.STROKE);
		this.glyphPaint.setStrokeWidth(this.dp(2f));

		float bodyTop = (centerY - (h / 2f) + (h * 0.18f));
		float bodyBottom = (centerY + (h / 2f));
		this.rect.set(centerX - (w / 2f), bodyTop, centerX + (w / 2f), bodyBottom);
		canvas.drawRoundRect(this.rect, this.dp(2f), this.dp(2f), this.glyphPaint);

		// Nap
		canvas.drawLine(centerX - (w * 0.72f), bodyTop - this.dp(3f),
				centerX + (w * 0.72f), bodyTop - this.dp(3f), this.glyphPaint);
		// Tay nam
		canvas.drawLine(centerX - (w * 0.24f), bodyTop - this.dp(7f),
				centerX + (w * 0.24f), bodyTop - this.dp(7f), this.glyphPaint);
		// Hai vach doc trong than
		float inset = (h * 0.16f);
		canvas.drawLine(centerX - (w * 0.18f), bodyTop + inset, centerX - (w * 0.18f), bodyBottom - inset, this.glyphPaint);
		canvas.drawLine(centerX + (w * 0.18f), bodyTop + inset, centerX + (w * 0.18f), bodyBottom - inset, this.glyphPaint);
	}

	private void drawLabel(Canvas canvas, String text, float centerX, float baseline, int color) {
		this.labelPaint.setColor(color);
		this.labelPaint.setTextSize(this.sp(LABEL_SP));
		canvas.drawText(text, centerX, baseline, this.labelPaint);
	}

	public boolean onTouchEvent(MotionEvent event) {
		int index = this.findButton(event.getX(), event.getY());
		switch(event.getActionMasked()) {
		case MotionEvent.ACTION_DOWN:
			this.pressedButton = index;
			this.invalidate();
			return true;
		case MotionEvent.ACTION_MOVE:
			if( this.pressedButton != index ) {
				this.pressedButton = index;
				this.invalidate();
			}
			return true;
		case MotionEvent.ACTION_UP:
			int pressed = this.pressedButton;
			this.pressedButton = -1;
			this.invalidate();
			if( pressed >= 0 && pressed == index ) {
				this.fire(pressed);
			}
			return true;
		case MotionEvent.ACTION_CANCEL:
			this.pressedButton = -1;
			this.invalidate();
			return true;
		default:
			return true;
		}
	}

	private int findButton(float x, float y) {
		float pad = this.dp(PAD_DP);
		float size = this.dp(BTN_DP);
		if( y < pad || y > (pad + size) ) {
			return -1;
		}
		int index = (int) ((x - pad) / size);
		return (index >= 0 && index < BTN_COUNT ? index : -1);
	}

	private void fire(int index) {
		if( this.controller == null || this.controller.isDisposed() ) {
			return;
		}
		if( index == BTN_DELETE ) {
			this.controller.getMarqueeController().deleteSelection();
		}
	}

	public void onModeChanged(TGAppMode mode) {
		// Ra khoi Soan thi vung chon khong con y nghia. An ngay, khong doi mot
		// lan ve lai cua ban nhac - co the khong co lan nao.
		if( mode != TGAppMode.EDIT ) {
			this.hideBar();
		}
	}

	public void onEditBlocked(TGAppMode mode) {
		// Chip che do tu lo viec giai thich.
	}

	private float getViewWidth() {
		View parent = (View) this.getParent();
		return (parent != null ? parent.getWidth() : 0f);
	}

	private float getViewHeight() {
		View parent = (View) this.getParent();
		return (parent != null ? parent.getHeight() : 0f);
	}

	private TGModeManager findManager() {
		TGContext context = TGApplicationUtil.findContext(this);
		return (context != null ? TGModeManager.getInstance(context) : null);
	}

	private float dp(float value) {
		return (value * this.getResources().getDisplayMetrics().density);
	}

	private float sp(float value) {
		return (value * this.getResources().getDisplayMetrics().scaledDensity);
	}
}
