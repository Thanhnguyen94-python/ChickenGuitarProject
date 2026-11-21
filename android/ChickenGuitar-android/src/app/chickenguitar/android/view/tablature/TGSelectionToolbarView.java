package app.chickenguitar.android.view.tablature;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewOutlineProvider;

import app.chickenguitar.android.application.TGApplicationUtil;
import app.chickenguitar.android.mode.TGAppMode;
import app.chickenguitar.android.mode.TGModeListener;
import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.ui.resource.UIRectangle;
import app.chickenguitar.util.TGContext;

/**
 * Thanh cong cu ngu canh noi ngay tren vung chon (T36).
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
 * <h3>Truong do mo ra NGAY TRONG thanh, khong mo hop thoai</h3>
 * Bam "Truong do" thi chinh hang nut nay doi thanh hang truong do, bam mot cai
 * la ap xong va quay lai. Mot hop thoai o giua man hinh se keo mat nguoi dung
 * ra khoi doan nhac dang chon - dung cai ma thanh nay sinh ra de tranh. Bo
 * truong do lay dung bo cua {@link TGDuration}, cung bo ma luoi cong cu (nhan
 * giu) va vong chon not dang dung.
 */
public class TGSelectionToolbarView extends View implements TGModeListener {

	/** Cung mau nen voi ban dieu khien che do Phat - mot ho mat phang noi. */
	private static final int COLOR_BACKGROUND = 0xF21C2024;
	private static final int COLOR_LABEL = 0xFFE6EDF2;
	private static final int COLOR_GLYPH = 0xFFE6EDF2;
	/** Mau chu dao cua app, cho cac viec dung nghia "sua nhac". */
	private static final int COLOR_ACCENT = 0xFFFF8F00;
	/** Mau canh bao cho viec xoa. Khong dung mau chu dao: xoa la viec mat du lieu. */
	private static final int COLOR_DANGER = 0xFFEF5350;
	private static final int COLOR_PRESSED = 0x33FFFFFF;
	/** Nhay len khi mot lenh TU CHOI lam (vi du het nua cung de di). */
	private static final int COLOR_REFUSED = 0x55EF5350;

	// --- hang chinh ---
	private static final int BTN_DUPLICATE = 0;
	private static final int BTN_DELETE = 1;
	private static final int BTN_SHARP = 2;
	private static final int BTN_FLAT = 3;
	private static final int BTN_DURATION = 4;
	private static final int MAIN_COUNT = 5;

	/** Hang truong do: tron, trang, den, moc don, moc kep, quay lai. */
	private static final int[] DURATION_VALUES = {
		TGDuration.WHOLE, TGDuration.HALF, TGDuration.QUARTER,
		TGDuration.EIGHTH, TGDuration.SIXTEENTH
	};
	private static final String[] DURATION_LABELS = {"Tròn", "Trắng", "Đen", "Đơn", "Kép"};
	private static final int DURATION_COUNT = (DURATION_VALUES.length + 1);
	/** Nut cuoi cua hang truong do: quay lai hang chinh. */
	private static final int BTN_BACK = DURATION_VALUES.length;

	/** Vung cham mot nut. Khong duoc nho hon 48dp ({@code CLAUDE.md}). */
	private static final float BTN_DP = 56f;
	private static final float PAD_DP = 6f;
	private static final float CORNER_DP = 14f;
	private static final float GAP_DP = 10f;
	private static final float LABEL_SP = 10f;
	private static final int FADE_MS = 140;
	private static final int REFUSE_MS = 420;

	private Paint backgroundPaint;
	private Paint glyphPaint;
	private Paint labelPaint;
	private RectF rect;
	private Handler handler;

	private TGSongViewController controller;
	private int pressedButton = -1;
	/** Dang o hang truong do thay vi hang chinh. */
	private boolean durationRow;
	/** Nut vua bi tu choi - to do mot nhip roi tat. */
	private int refusedButton = -1;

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
		this.handler = new Handler(Looper.getMainLooper());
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
		this.handler.removeCallbacksAndMessages(null);
		super.onDetachedFromWindow();
	}

	private int buttonCount() {
		return (this.durationRow ? DURATION_COUNT : MAIN_COUNT);
	}

	protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
		float width = (this.dp(BTN_DP) * this.buttonCount()) + (2f * this.dp(PAD_DP));
		float height = (this.dp(BTN_DP) + (2f * this.dp(PAD_DP)));
		this.setMeasuredDimension((int) width, (int) height);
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
		this.refusedButton = -1;
		this.appliedX = Float.NaN;
		this.appliedY = Float.NaN;
		// Lan hien sau bao gio cung bat dau o hang chinh: hang truong do la mot
		// buoc dang do, giu lai qua lan chon khac la bat nguoi dung thoat ra.
		if( this.durationRow ) {
			this.durationRow = false;
			this.requestLayout();
		}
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
		int count = this.buttonCount();
		for(int index = 0; index < count; index ++) {
			float left = (pad + (index * size));
			int highlight = 0;
			if( index == this.refusedButton ) {
				highlight = COLOR_REFUSED;
			} else if( index == this.pressedButton ) {
				highlight = COLOR_PRESSED;
			}
			if( highlight != 0 ) {
				this.backgroundPaint.setColor(highlight);
				this.rect.set(left, pad, left + size, pad + size);
				canvas.drawRoundRect(this.rect, corner / 2f, corner / 2f, this.backgroundPaint);
			}
			if( this.durationRow ) {
				this.drawDurationButton(canvas, index, left, pad, size);
			} else {
				this.drawMainButton(canvas, index, left, pad, size);
			}
		}
	}

	private void drawMainButton(Canvas canvas, int index, float left, float top, float size) {
		float centerX = (left + (size / 2f));
		float glyphY = (top + (size * 0.40f));
		float labelY = (top + (size * 0.86f));
		switch(index) {
		case BTN_DUPLICATE:
			this.drawCopyGlyph(canvas, centerX, glyphY, size);
			this.drawLabel(canvas, "Nhân bản", centerX, labelY, COLOR_LABEL);
			break;
		case BTN_DELETE:
			this.drawTrashGlyph(canvas, centerX, glyphY, size);
			this.drawLabel(canvas, "Xoá", centerX, labelY, COLOR_LABEL);
			break;
		case BTN_SHARP:
			this.drawSymbol(canvas, "♯", centerX, glyphY, size * 0.52f, COLOR_ACCENT);
			this.drawLabel(canvas, "Thăng", centerX, labelY, COLOR_LABEL);
			break;
		case BTN_FLAT:
			this.drawSymbol(canvas, "♭", centerX, glyphY, size * 0.52f, COLOR_ACCENT);
			this.drawLabel(canvas, "Giáng", centerX, labelY, COLOR_LABEL);
			break;
		case BTN_DURATION:
			this.drawNoteGlyph(canvas, centerX, glyphY, size, true, true, 1);
			this.drawLabel(canvas, "Trường độ", centerX, labelY, COLOR_LABEL);
			break;
		default:
			break;
		}
	}

	private void drawDurationButton(Canvas canvas, int index, float left, float top, float size) {
		float centerX = (left + (size / 2f));
		float glyphY = (top + (size * 0.40f));
		float labelY = (top + (size * 0.86f));
		if( index == BTN_BACK ) {
			this.drawSymbol(canvas, "‹", centerX, glyphY, size * 0.60f, COLOR_LABEL);
			this.drawLabel(canvas, "Quay lại", centerX, labelY, COLOR_LABEL);
			return;
		}
		int value = DURATION_VALUES[index];
		boolean filled = (value >= TGDuration.QUARTER);
		boolean stem = (value >= TGDuration.HALF);
		int flags = (value == TGDuration.EIGHTH ? 1 : (value == TGDuration.SIXTEENTH ? 2 : 0));
		this.drawNoteGlyph(canvas, centerX, glyphY, size, filled, stem, flags);
		this.drawLabel(canvas, DURATION_LABELS[index], centerX, labelY, COLOR_LABEL);
	}

	/** Hai hinh chu nhat chong nhau - bieu tuong "nhan ban" quen thuoc. */
	private void drawCopyGlyph(Canvas canvas, float centerX, float centerY, float size) {
		float w = (size * 0.26f);
		float offset = (size * 0.07f);
		this.glyphPaint.setColor(COLOR_ACCENT);
		this.glyphPaint.setStyle(Paint.Style.STROKE);
		this.glyphPaint.setStrokeWidth(this.dp(2f));
		float radius = this.dp(2f);
		this.rect.set(centerX - w, centerY - w, centerX, centerY + (w * 0.4f));
		canvas.drawRoundRect(this.rect, radius, radius, this.glyphPaint);
		this.rect.set(centerX - w + offset + (w * 0.3f), centerY - w + offset,
				centerX + w, centerY + (w * 0.4f) + offset);
		canvas.drawRoundRect(this.rect, radius, radius, this.glyphPaint);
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

		canvas.drawLine(centerX - (w * 0.72f), bodyTop - this.dp(3f),
				centerX + (w * 0.72f), bodyTop - this.dp(3f), this.glyphPaint);
		canvas.drawLine(centerX - (w * 0.24f), bodyTop - this.dp(7f),
				centerX + (w * 0.24f), bodyTop - this.dp(7f), this.glyphPaint);
		float inset = (h * 0.16f);
		canvas.drawLine(centerX - (w * 0.18f), bodyTop + inset, centerX - (w * 0.18f), bodyBottom - inset, this.glyphPaint);
		canvas.drawLine(centerX + (w * 0.18f), bodyTop + inset, centerX + (w * 0.18f), bodyBottom - inset, this.glyphPaint);
	}

	/** Mot not nhac: dau not (dac hay rong), duoi, va so moc. */
	private void drawNoteGlyph(Canvas canvas, float centerX, float centerY, float size,
			boolean filled, boolean stem, int flags) {
		float head = (size * 0.17f);
		float x = (centerX - (size * 0.10f));
		float y = (centerY + (size * 0.10f));
		this.glyphPaint.setColor(COLOR_ACCENT);
		this.glyphPaint.setStrokeWidth(this.dp(1.8f));
		this.glyphPaint.setStyle(filled ? Paint.Style.FILL : Paint.Style.STROKE);
		this.rect.set(x - head, y - (head * 0.72f), x + head, y + (head * 0.72f));
		canvas.drawOval(this.rect, this.glyphPaint);

		this.glyphPaint.setStyle(Paint.Style.STROKE);
		if( stem ) {
			float stemX = (x + head);
			float stemTop = (y - (size * 0.33f));
			canvas.drawLine(stemX, y, stemX, stemTop, this.glyphPaint);
			for(int i = 0; i < flags; i ++) {
				float flagY = (stemTop + (i * (size * 0.09f)));
				canvas.drawLine(stemX, flagY, stemX + (size * 0.14f), flagY + (size * 0.12f), this.glyphPaint);
			}
		}
	}

	private void drawSymbol(Canvas canvas, String text, float centerX, float centerY, float textSize, int color) {
		this.labelPaint.setColor(color);
		this.labelPaint.setTextSize(textSize);
		Paint.FontMetrics metrics = this.labelPaint.getFontMetrics();
		float baseline = (centerY - ((metrics.ascent + metrics.descent) / 2f));
		canvas.drawText(text, centerX, baseline, this.labelPaint);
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
		return (index >= 0 && index < this.buttonCount() ? index : -1);
	}

	private void fire(final int index) {
		if( this.controller == null || this.controller.isDisposed() ) {
			return;
		}
		final TGMarqueeController marquee = this.controller.getMarqueeController();
		if( this.durationRow ) {
			if( index == BTN_BACK ) {
				this.setDurationRow(false);
			} else {
				marquee.setSelectionDuration(DURATION_VALUES[index], false, null);
				this.setDurationRow(false);
			}
			return;
		}
		switch(index) {
		case BTN_DUPLICATE:
			marquee.duplicateSelection(this.reportRefusal(marquee, index));
			break;
		case BTN_DELETE:
			marquee.deleteSelection(null);
			break;
		case BTN_SHARP:
			marquee.transposeSelection(true, this.reportRefusal(marquee, index));
			break;
		case BTN_FLAT:
			marquee.transposeSelection(false, this.reportRefusal(marquee, index));
			break;
		case BTN_DURATION:
			this.setDurationRow(true);
			break;
		default:
			break;
		}
	}

	/**
	 * Lenh tu choi lam (thang/giang het duong, hoac nhan ban ra ngoai bai) thi
	 * NUT SANG DO mot nhip. Khong dung Toast: {@code setOnFinish} chay o luong
	 * NEN, va {@code Toast} tao o luong nen lam app chet that - da dinh o
	 * {@code TGRadialNoteMenuView}. Ca cau tra loi deu nam o cho nguoi dung vua
	 * bam, dung nguyen tac cua T24.
	 */
	private Runnable reportRefusal(final TGMarqueeController marquee, final int index) {
		return new Runnable() {
			public void run() {
				if( marquee.wasLastActionDone() ) {
					return;
				}
				handler.post(new Runnable() {
					public void run() {
						refusedButton = index;
						invalidate();
						handler.postDelayed(new Runnable() {
							public void run() {
								refusedButton = -1;
								invalidate();
							}
						}, REFUSE_MS);
					}
				});
			}
		};
	}

	private void setDurationRow(boolean durationRow) {
		if( this.durationRow == durationRow ) {
			return;
		}
		this.durationRow = durationRow;
		this.pressedButton = -1;
		this.refusedButton = -1;
		// So nut doi -> be rong doi. requestLayout o day an toan: dang o luong
		// giao dien va dang xu ly cu cham, khong phai dang ve.
		this.requestLayout();
		this.invalidate();
		// Vi tri cu duoc tinh theo be rong cu, bat syncTo dat lai o khung sau.
		this.appliedX = Float.NaN;
		this.appliedY = Float.NaN;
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
