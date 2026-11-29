package app.chickenguitar.android.view.tablature;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewOutlineProvider;

import app.chickenguitar.android.R;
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
 *
 * <h3>Ba hang nut, MOT be rong (T39)</h3>
 * Hang chinh 6 nut ({@code Nhan ban · Di chuyen · Xoa · Thang · Giang · Truong do}),
 * hang truong do 7 ({@code Tron · Trang · Den · Don · Kep · Cham doi · Quay lai}),
 * hang dat cho 5 ({@code ◀ ▶ [Chen o nhip ⇄ Ghi de] Xong Huy}). Be rong cua
 * thanh tinh theo hang DAI NHAT va khong doi khi doi hang - xem {@link #MAX_COUNT}.
 * Be rong mot o thu nho toi san 48dp cho vua man 360dp; khong chia hai hang va
 * khong an nut nao sau mot lop nua.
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
	private static final int BTN_MOVE = 1;
	private static final int BTN_DELETE = 2;
	private static final int BTN_SHARP = 3;
	private static final int BTN_FLAT = 4;
	private static final int BTN_DURATION = 5;
	private static final int MAIN_COUNT = 6;

	/** Hang truong do: tron, trang, den, moc don, moc kep, cham doi, quay lai. */
	private static final int[] DURATION_VALUES = {
		TGDuration.WHOLE, TGDuration.HALF, TGDuration.QUARTER,
		TGDuration.EIGHTH, TGDuration.SIXTEENTH
	};
	private static final String[] DURATION_LABELS = {"Tròn", "Trắng", "Đen", "Đơn", "Kép"};
	/** Cong tac dau cham doi - ap cho cai truong do bam ngay sau no (T39). */
	private static final int BTN_DOT = DURATION_VALUES.length;
	/** Nut cuoi cua hang truong do: quay lai hang chinh. */
	private static final int BTN_BACK = (DURATION_VALUES.length + 1);
	private static final int DURATION_COUNT = (DURATION_VALUES.length + 2);

	// --- hang DAT CHO cua nhan ban (T37) ---
	private static final int BTN_PLACE_PREV = 0;
	private static final int BTN_PLACE_NEXT = 1;
	private static final int BTN_PLACE_MODE = 2;
	private static final int BTN_PLACE_DONE = 3;
	private static final int BTN_PLACE_CANCEL = 4;
	private static final int PLACE_COUNT = 5;

	/** Giu mui ten bao lau thi bat dau lap. */
	private static final int REPEAT_DELAY_MS = 400;
	/** Giu tiep thi moi buoc cach nhau bao lau. */
	private static final int REPEAT_STEP_MS = 120;

	private static final int COLOR_OK = 0xFF66BB6A;

	/**
	 * Be rong mot o nut khi con cho. Thu nho dan toi {@link #BTN_MIN_DP} o man
	 * hep - khong bao gio nho hon the ({@code CLAUDE.md}: vung cham >= 48dp).
	 */
	private static final float BTN_DP = 56f;
	/** San cung cua be rong mot o. Dung bang luat 48dp, khong duoi. */
	private static final float BTN_MIN_DP = 48f;
	/** Le chua ra hai mep man hinh de thanh khong dinh sat canh. */
	private static final float EDGE_DP = 4f;
	/**
	 * So o cua hang DAI NHAT (hang truong do: 5 truong do + cham doi + quay lai).
	 *
	 * <h3>Vi sao be rong thanh tinh theo hang dai nhat, khong theo hang dang hien</h3>
	 * T37 giu duoc "thanh dung yen trong luc dat cho" nho mot su trung hop: hang
	 * chinh va hang dat cho deu dung 5 nut. T39 pha trung hop do (hang chinh 6
	 * nut, hang truong do 7). Neu be rong doi theo hang thi moi lan doi hang la
	 * mot lan {@code requestLayout} - thanh nhay ngang ngay duoi ngon tay dang
	 * bam, dung cai T37 da phai chua. Nen: <b>be rong co dinh</b>, hang nao it
	 * nut hon thi can giua trong do. Khong con loi goi {@code requestLayout} nao.
	 */
	private static final int MAX_COUNT = (DURATION_VALUES.length + 2);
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
	/** Dang o hang dat cho cua nhan ban (T37) / di chuyen (T39). */
	private boolean placeRow;
	/** Cong tac dau cham doi cua hang truong do (T39). */
	private boolean durationDotted;
	/** Be rong mot o nut da chot o {@code onMeasure}. */
	private float slotPx;
	/** Mui ten dang bi giu - de lap buoc dich. -1 = khong giu cai nao. */
	private int repeatingButton = -1;
	private Runnable repeatTask;
	/** Da lap it nhat mot buoc - de khi nha tay khong tinh them mot buoc nua. */
	private boolean repeatFired;
	/** Nut vua bi tu choi - to do mot nhip roi tat. */
	private int refusedButton = -1;

	/** Chip che do - tim mot lan roi nho lai, xem {@link #hitsModeChip}. */
	private View modeChip;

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
		if( this.placeRow ) {
			return PLACE_COUNT;
		}
		return (this.durationRow ? DURATION_COUNT : MAIN_COUNT);
	}

	/**
	 * Be rong thanh KHONG phu thuoc hang dang hien - xem {@link #MAX_COUNT}.
	 *
	 * <p>Be rong mot o thu nho cho vua be ngang thuc co ({@code widthMeasureSpec}
	 * la be ngang cha cho phep, khong phai be ngang mong muon), nhung khong bao
	 * gio xuong duoi {@value #BTN_MIN_DP}dp. O man 360dp: 7 o x 48,6dp + le =
	 * vua man; o may tinh bang: 7 o x 56dp.
	 */
	protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
		float pad = this.dp(PAD_DP);
		float slot = this.dp(BTN_DP);
		int room = View.MeasureSpec.getSize(widthMeasureSpec);
		if( room > 0 ) {
			float usable = (room - (2f * this.dp(EDGE_DP)) - (2f * pad));
			if( usable > 0f ) {
				slot = Math.max(this.dp(BTN_MIN_DP), Math.min(slot, (usable / MAX_COUNT)));
			}
		}
		this.slotPx = slot;
		float width = ((slot * MAX_COUNT) + (2f * pad));
		// O nut giu hinh VUONG: moi phep ve ben trong (vi tri hinh, duong co so
		// cua nhan) deu tinh theo mot con so `size` duy nhat.
		float height = (slot + (2f * pad));
		this.setMeasuredDimension((int) width, (int) height);
	}

	/**
	 * Mep trai cua o dau tien cua hang dang hien. Hang it nut hon hang dai nhat
	 * thi can GIUA - khoang trong chia deu hai ben doc ra la le, con don ve mot
	 * ben thi doc ra la "thieu mot nut o day".
	 */
	private float rowOffset() {
		float pad = this.dp(PAD_DP);
		return (pad + (((MAX_COUNT - this.buttonCount()) * this.slotPx) / 2f));
	}

	private float slot() {
		return (this.slotPx > 0f ? this.slotPx : this.dp(BTN_DP));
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
		// Dang dat cho (T37): DUNG YEN. Mui ten o hang nay duoc bam lien tiep va
		// duoc GIU de lap - mot hang nut tu dich di duoi ngon tay dang giu la
		// hong han thao tac, con ban nhac thi da tu cuon theo bong mo roi.
		if( this.placeRow ) {
			this.showBar();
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
		float maxX = (this.getViewWidth() - width);
		float maxY = (this.getViewHeight() - height);
		// Can be ngang TRUOC khi quyet dinh tren/duoi: phep thu "co phu chip che
		// do khong" phai hoi ve dung cho thanh SE nam, khong phai cho mong muon.
		float x = (bounds.getX() + (bounds.getWidth() / 2f) - (width / 2f));
		x = Math.max(0f, (maxX > 0f ? Math.min(x, maxX) : 0f));
		float y = (bounds.getY() - height - gap);
		float below = (bounds.getY() + bounds.getHeight() + gap);
		if( y < 0f ) {
			// Khong con cho ben tren -> xuong duoi vung chon.
			y = below;
		}
		// T41: o man hep (360dp) thanh chiem gan tron be ngang nen khi vung chon
		// nam cao, thanh PHU KIN chip che do o goc tren phai - khong chan cu cham
		// nao nhung nguoi dung mat cho doi Xem/Soan/Phat cho toi khi bo chon.
		// Ne sang ngang khong duoc (thanh rong gan bang ca man hinh), nen doi
		// TANG: xuong duoi vung chon. Chi doi khi ben duoi con du cho - khong du
		// thi tha de nguyen o tren, con hon day thanh ra ngoai man hinh.
		else if( this.hitsModeChip(x, y, width, height) && ((below + height) <= this.getViewHeight()) ) {
			y = below;
		}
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
			this.durationDotted = false;
			this.invalidate();
		}
		// Mat vung chon giua chung buoc dat cho -> bo luon buoc do. Chua ghi gi
		// vao bai hat nen khong co gi phai hoan tac.
		if( this.placeRow ) {
			this.placeRow = false;
			this.stopRepeat();
			if( this.controller != null && !this.controller.isDisposed() ) {
				this.controller.getMarqueeController().cancelPlacement();
			}
			this.invalidate();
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

		float size = this.slot();
		float offset = this.rowOffset();
		int count = this.buttonCount();
		for(int index = 0; index < count; index ++) {
			float left = (offset + (index * size));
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
			if( this.placeRow ) {
				this.drawPlaceButton(canvas, index, left, pad, size);
			} else if( this.durationRow ) {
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
			this.drawLabel(canvas, "Nhân bản", centerX, labelY, COLOR_LABEL, size);
			break;
		case BTN_MOVE:
			this.drawMoveGlyph(canvas, centerX, glyphY, size);
			this.drawLabel(canvas, "Di chuyển", centerX, labelY, COLOR_LABEL, size);
			break;
		case BTN_DELETE:
			this.drawTrashGlyph(canvas, centerX, glyphY, size);
			this.drawLabel(canvas, "Xoá", centerX, labelY, COLOR_LABEL, size);
			break;
		case BTN_SHARP:
			this.drawSymbol(canvas, "♯", centerX, glyphY, size * 0.52f, COLOR_ACCENT);
			this.drawLabel(canvas, "Thăng", centerX, labelY, COLOR_LABEL, size);
			break;
		case BTN_FLAT:
			this.drawSymbol(canvas, "♭", centerX, glyphY, size * 0.52f, COLOR_ACCENT);
			this.drawLabel(canvas, "Giáng", centerX, labelY, COLOR_LABEL, size);
			break;
		case BTN_DURATION:
			this.drawNoteGlyph(canvas, centerX, glyphY, size, true, true, 1);
			this.drawLabel(canvas, "Trường độ", centerX, labelY, COLOR_LABEL, size);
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
			this.drawLabel(canvas, "Quay lại", centerX, labelY, COLOR_LABEL, size);
			return;
		}
		if( index == BTN_DOT ) {
			this.drawDotButton(canvas, left, top, size, centerX, glyphY, labelY);
			return;
		}
		int value = DURATION_VALUES[index];
		boolean filled = (value >= TGDuration.QUARTER);
		boolean stem = (value >= TGDuration.HALF);
		int flags = (value == TGDuration.EIGHTH ? 1 : (value == TGDuration.SIXTEENTH ? 2 : 0));
		this.drawNoteGlyph(canvas, centerX, glyphY, size, filled, stem, flags);
		// Cong tac cham doi dang bat -> MOI hinh not trong hang deu mang dau cham.
		// Khong lam the thi cong tac chi la mot nut sang mau o goc, va nguoi dung
		// khong noi duoc no dinh toi cai gi.
		if( this.durationDotted ) {
			this.drawDurationDot(canvas, centerX, glyphY, size);
		}
		this.drawLabel(canvas, DURATION_LABELS[index], centerX, labelY, COLOR_LABEL, size);
	}

	/**
	 * Cong tac <b>dau cham doi</b> (T39) - ap cho truong do bam NGAY SAU no.
	 *
	 * <h3>Vi sao la cong tac chu khong phai 5 nut cham rieng</h3>
	 * Mot hang gom "Tron, Tron-cham, Trang, Trang-cham..." la 10 nut, khong hang
	 * nao vua man 360dp. Cong tac thi them dung MOT o, va trang thai cua no
	 * khong an: nut to nen mau chu dao, va moi hinh not trong hang deu hien ra
	 * dau cham ngay khi bat.
	 */
	private void drawDotButton(Canvas canvas, float left, float top, float size,
			float centerX, float glyphY, float labelY) {
		boolean on = this.durationDotted;
		float inset = this.dp(3f);
		float radius = this.dp(CORNER_DP) / 2f;
		this.rect.set(left + inset, top + inset, left + size - inset, top + size - inset);
		this.backgroundPaint.setColor(on ? COLOR_ACCENT : 0x33FFFFFF);
		this.backgroundPaint.setStyle(on ? Paint.Style.FILL : Paint.Style.STROKE);
		this.backgroundPaint.setStrokeWidth(this.dp(1.5f));
		canvas.drawRoundRect(this.rect, radius, radius, this.backgroundPaint);
		this.backgroundPaint.setStyle(Paint.Style.FILL);

		int ink = (on ? 0xFF1C2024 : COLOR_LABEL);
		// Mot dau not den kem dau cham - dung thu ma nut nay them vao.
		this.glyphPaint.setColor(ink);
		this.glyphPaint.setStyle(Paint.Style.FILL);
		float head = (size * 0.15f);
		float x = (centerX - (size * 0.10f));
		this.rect.set(x - head, glyphY - (head * 0.72f), x + head, glyphY + (head * 0.72f));
		canvas.drawOval(this.rect, this.glyphPaint);
		// Dau cham phai ROI HAN khoi dau not, neu khong hai hinh dinh lai thanh
		// mot vet - da thay tren may o ban dau.
		canvas.drawCircle(x + (size * 0.26f), glyphY, (size * 0.055f), this.glyphPaint);
		this.drawLabel(canvas, "Chấm dôi", centerX, labelY, ink, size);
	}

	/** Dau cham dat sau dau not, dung cho cac hinh not cua hang truong do. */
	private void drawDurationDot(Canvas canvas, float centerX, float centerY, float size) {
		this.glyphPaint.setColor(COLOR_ACCENT);
		this.glyphPaint.setStyle(Paint.Style.FILL);
		canvas.drawCircle(centerX + (size * 0.26f), (centerY + (size * 0.10f)),
				(size * 0.055f), this.glyphPaint);
	}

	/**
	 * Mui ten hai dau - "doi cho cua cum not nay".
	 *
	 * <p>Ve tay chu khong dung ky tu {@code ⇄}: khong co gi bao dam phong chu he
	 * thong tren may nguoi dung co ky tu do, va thieu thi no ra o vuong rong -
	 * mot nut khong doc duoc nghia.
	 */
	private void drawMoveGlyph(Canvas canvas, float centerX, float centerY, float size) {
		float w = (size * 0.30f);
		float head = (size * 0.10f);
		this.glyphPaint.setColor(COLOR_ACCENT);
		this.glyphPaint.setStyle(Paint.Style.STROKE);
		this.glyphPaint.setStrokeWidth(this.dp(2f));
		canvas.drawLine(centerX - w, centerY, centerX + w, centerY, this.glyphPaint);
		canvas.drawLine(centerX - w, centerY, centerX - w + head, centerY - head, this.glyphPaint);
		canvas.drawLine(centerX - w, centerY, centerX - w + head, centerY + head, this.glyphPaint);
		canvas.drawLine(centerX + w, centerY, centerX + w - head, centerY - head, this.glyphPaint);
		canvas.drawLine(centerX + w, centerY, centerX + w - head, centerY + head, this.glyphPaint);
	}

	/**
	 * Hang dat cho: {@code ◀ ▶ [Chen o nhip / Ghi de] Xong Huy} (T37).
	 *
	 * <h3>Nut kieu dat phai NHIN LA BIET dang o kieu nao</h3>
	 * Hai kieu nay cho ket qua khac han nhau - mot ben day nhac phia sau lui lai,
	 * mot ben an mat nhac co san. Mot cai cong tac ma phai bam thu moi biet no
	 * dang o dau la cach chac chan de nguoi dung mat nhac. Nen: dang bat (chen o
	 * nhip) thi nut to NEN mau chu dao va chu doi sang mau toi; dang tat (ghi de)
	 * thi chi co vien mo. Khac nhau ca mau nen, ca chu, ca hinh - khong phai chi
	 * doi mot sac do.
	 */
	private void drawPlaceButton(Canvas canvas, int index, float left, float top, float size) {
		float centerX = (left + (size / 2f));
		float glyphY = (top + (size * 0.40f));
		float labelY = (top + (size * 0.86f));
		switch(index) {
		case BTN_PLACE_PREV:
			this.drawSymbol(canvas, "◀", centerX, glyphY, size * 0.34f, COLOR_ACCENT);
			this.drawLabel(canvas, "Lùi", centerX, labelY, COLOR_LABEL, size);
			break;
		case BTN_PLACE_NEXT:
			this.drawSymbol(canvas, "▶", centerX, glyphY, size * 0.34f, COLOR_ACCENT);
			this.drawLabel(canvas, "Tiến", centerX, labelY, COLOR_LABEL, size);
			break;
		case BTN_PLACE_MODE:
			this.drawModeButton(canvas, left, top, size, centerX, glyphY, labelY);
			break;
		case BTN_PLACE_DONE:
			// Nhan cua nut Xong noi ra VIEC SAP LAM. Hang dat cho dung chung cho
			// Nhan ban va Di chuyen (T39), hai viec cho ket qua khac han nhau -
			// mot chu "Xong" tron khong noi duoc dang dat cho cai gi, va bong mo
			// net dut thi giong nhau ca hai ben.
			this.drawCheckGlyph(canvas, centerX, glyphY, size);
			this.drawLabel(canvas, (this.isPlaceMove() ? "Di chuyển" : "Nhân bản"),
					centerX, labelY, COLOR_LABEL, size);
			break;
		case BTN_PLACE_CANCEL:
			this.drawSymbol(canvas, "✕", centerX, glyphY, size * 0.38f, COLOR_DANGER);
			this.drawLabel(canvas, "Huỷ", centerX, labelY, COLOR_LABEL, size);
			break;
		default:
			break;
		}
	}

	private void drawModeButton(Canvas canvas, float left, float top, float size,
			float centerX, float glyphY, float labelY) {
		boolean insert = this.isPlaceInsert();
		float inset = this.dp(3f);
		float radius = this.dp(CORNER_DP) / 2f;
		this.rect.set(left + inset, top + inset, left + size - inset, top + size - inset);
		this.backgroundPaint.setColor(insert ? COLOR_ACCENT : 0x33FFFFFF);
		this.backgroundPaint.setStyle(insert ? Paint.Style.FILL : Paint.Style.STROKE);
		this.backgroundPaint.setStrokeWidth(this.dp(1.5f));
		canvas.drawRoundRect(this.rect, radius, radius, this.backgroundPaint);
		this.backgroundPaint.setStyle(Paint.Style.FILL);

		int ink = (insert ? 0xFF1C2024 : COLOR_LABEL);
		if( insert ) {
			this.drawInsertGlyph(canvas, centerX, glyphY, size, ink);
			this.drawLabel(canvas, "Chèn ô nhịp", centerX, labelY, ink, size);
		} else {
			this.drawOverwriteGlyph(canvas, centerX, glyphY, size, ink);
			this.drawLabel(canvas, "Ghi đè", centerX, labelY, ink, size);
		}
	}

	/** Hai vach nhac day ra hai ben, mot khoang trong chen vao giua. */
	private void drawInsertGlyph(Canvas canvas, float centerX, float centerY, float size, int color) {
		float w = (size * 0.30f);
		float h = (size * 0.22f);
		this.glyphPaint.setColor(color);
		this.glyphPaint.setStyle(Paint.Style.STROKE);
		this.glyphPaint.setStrokeWidth(this.dp(2f));
		canvas.drawLine(centerX - w, centerY - h, centerX - w, centerY + h, this.glyphPaint);
		canvas.drawLine(centerX + w, centerY - h, centerX + w, centerY + h, this.glyphPaint);
		float arm = (size * 0.10f);
		canvas.drawLine(centerX - arm, centerY, centerX + arm, centerY, this.glyphPaint);
		canvas.drawLine(centerX, centerY - arm, centerX, centerY + arm, this.glyphPaint);
	}

	/** Hai hinh chong len nhau - cai sau de len cai truoc. */
	private void drawOverwriteGlyph(Canvas canvas, float centerX, float centerY, float size, int color) {
		float w = (size * 0.22f);
		this.glyphPaint.setColor(color);
		this.glyphPaint.setStyle(Paint.Style.STROKE);
		this.glyphPaint.setStrokeWidth(this.dp(2f));
		float radius = this.dp(2f);
		this.rect.set(centerX - w, centerY - (w * 0.8f), centerX + (w * 0.2f), centerY + (w * 0.8f));
		canvas.drawRoundRect(this.rect, radius, radius, this.glyphPaint);
		this.rect.set(centerX - (w * 0.2f), centerY - (w * 0.8f), centerX + w, centerY + (w * 0.8f));
		this.backgroundPaint.setColor(COLOR_BACKGROUND);
		canvas.drawRoundRect(this.rect, radius, radius, this.backgroundPaint);
		canvas.drawRoundRect(this.rect, radius, radius, this.glyphPaint);
	}

	/** Dau tich - "chot cai dang thay". */
	private void drawCheckGlyph(Canvas canvas, float centerX, float centerY, float size) {
		float w = (size * 0.22f);
		this.glyphPaint.setColor(COLOR_OK);
		this.glyphPaint.setStyle(Paint.Style.STROKE);
		this.glyphPaint.setStrokeWidth(this.dp(2.4f));
		canvas.drawLine(centerX - w, centerY, centerX - (w * 0.2f), centerY + (w * 0.7f), this.glyphPaint);
		canvas.drawLine(centerX - (w * 0.2f), centerY + (w * 0.7f), centerX + w, centerY - (w * 0.7f), this.glyphPaint);
	}

	private boolean isPlaceMove() {
		if( this.controller == null || this.controller.isDisposed() ) {
			return false;
		}
		return this.controller.getMarqueeController().isPlaceMove();
	}

	private boolean isPlaceInsert() {
		if( this.controller == null || this.controller.isDisposed() ) {
			return false;
		}
		return this.controller.getMarqueeController().isPlaceInsert();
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

	/**
	 * Nhan cua mot nut. Co {@code buttonSize} thi chu TU THU NHO cho vua be ngang
	 * nut - "Chen o nhip" dai hon be ngang 56dp o co chu thuong, de nguyen la no
	 * tran sang nut ben canh va hai chu dinh nhau, doc khong ra.
	 */
	private void drawLabel(Canvas canvas, String text, float centerX, float baseline, int color, float buttonSize) {
		float textSize = this.sp(LABEL_SP);
		this.labelPaint.setTextSize(textSize);
		if( buttonSize > 0f ) {
			float room = (buttonSize - this.dp(4f));
			float width = this.labelPaint.measureText(text);
			if( width > room && width > 0f ) {
				textSize = Math.max(textSize * (room / width), this.sp(7f));
				this.labelPaint.setTextSize(textSize);
			}
		}
		this.labelPaint.setColor(color);
		canvas.drawText(text, centerX, baseline, this.labelPaint);
	}

	public boolean onTouchEvent(MotionEvent event) {
		int index = this.findButton(event.getX(), event.getY());
		switch(event.getActionMasked()) {
		case MotionEvent.ACTION_DOWN:
			this.pressedButton = index;
			this.invalidate();
			this.startRepeat(index);
			return true;
		case MotionEvent.ACTION_MOVE:
			if( this.pressedButton != index ) {
				this.pressedButton = index;
				this.invalidate();
				// Truot ngon ra khoi mui ten = dung lap. Khong dung thi ban sao
				// con chay tiep trong khi ngon tay da o nut khac.
				this.stopRepeat();
			}
			return true;
		case MotionEvent.ACTION_UP:
			int pressed = this.pressedButton;
			boolean repeated = (this.repeatingButton >= 0 && this.repeatFired);
			this.pressedButton = -1;
			this.stopRepeat();
			this.invalidate();
			// Giu de lap thi moi buoc da chay roi - nha tay khong duoc tinh them
			// mot buoc nua.
			if( pressed >= 0 && pressed == index && !repeated ) {
				this.fire(pressed);
			}
			return true;
		case MotionEvent.ACTION_CANCEL:
			this.pressedButton = -1;
			this.stopRepeat();
			this.invalidate();
			return true;
		default:
			return true;
		}
	}

	/**
	 * Giu mui ten thi lap buoc dich: cho {@value #REPEAT_DELAY_MS}ms roi moi
	 * {@value #REPEAT_STEP_MS}ms mot buoc.
	 *
	 * <p>Rung mot nhip moi buoc, kieu rung nac {@code CLOCK_TICK} - cung kieu
	 * rung ma vong tron chon not dung khi qua moi nac. Giu cho giong nhau de ca
	 * app noi cung mot thu tieng; va khi lap nhanh thi rung la thu duy nhat noi
	 * cho ngon tay biet da di bao nhieu buoc ma khong phai nhin.
	 */
	private void startRepeat(int index) {
		this.stopRepeat();
		if(!this.placeRow || (index != BTN_PLACE_PREV && index != BTN_PLACE_NEXT) ) {
			return;
		}
		this.repeatingButton = index;
		this.repeatFired = false;
		this.repeatTask = new Runnable() {
			public void run() {
				if( repeatingButton < 0 ) {
					return;
				}
				repeatFired = true;
				nudge(repeatingButton == BTN_PLACE_NEXT ? 1 : -1);
				handler.postDelayed(this, REPEAT_STEP_MS);
			}
		};
		this.handler.postDelayed(this.repeatTask, REPEAT_DELAY_MS);
	}

	private void stopRepeat() {
		if( this.repeatTask != null ) {
			this.handler.removeCallbacks(this.repeatTask);
			this.repeatTask = null;
		}
		this.repeatingButton = -1;
	}

	/** Dich ban sao mot phach, rung mot nhip neu that su dich duoc. */
	private void nudge(int steps) {
		if( this.controller == null || this.controller.isDisposed() ) {
			return;
		}
		if( this.controller.getMarqueeController().nudgePlacement(steps) ) {
			// FLAG_IGNORE_GLOBAL_SETTING: khong dung. Tat rung he thong la co y.
			this.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
		}
		this.invalidate();
	}

	private int findButton(float x, float y) {
		float pad = this.dp(PAD_DP);
		float size = this.slot();
		if( y < pad || y > (pad + size) ) {
			return -1;
		}
		float offset = this.rowOffset();
		if( x < offset ) {
			return -1;
		}
		int index = (int) ((x - offset) / size);
		return (index >= 0 && index < this.buttonCount() ? index : -1);
	}

	private void fire(final int index) {
		if( this.controller == null || this.controller.isDisposed() ) {
			return;
		}
		final TGMarqueeController marquee = this.controller.getMarqueeController();
		if( this.placeRow ) {
			this.firePlace(marquee, index);
			return;
		}
		if( this.durationRow ) {
			if( index == BTN_DOT ) {
				// Cong tac: khong ap gi, khong dong hang. Buoc ke tiep moi la
				// truong do - va luc do no mang theo dau cham.
				this.durationDotted = !this.durationDotted;
				this.invalidate();
			} else if( index == BTN_BACK ) {
				this.setDurationRow(false);
			} else {
				// Hang dong lai ngay, nen nut sang do khi bi tu choi phai la nut
				// "Truong do" cua hang chinh - cho nguoi dung vua bam vao.
				marquee.setSelectionDuration(DURATION_VALUES[index], this.durationDotted,
						this.reportRefusal(marquee, BTN_DURATION));
				this.setDurationRow(false);
			}
			return;
		}
		switch(index) {
		case BTN_DUPLICATE:
			// T37: khong dat ban sao ngay nua - mo hang DAT CHO. Dat ngay roi bat
			// keo tay la cach cu: not roi vao tick le va de len not co san.
			if( marquee.beginPlacement(false) ) {
				this.setPlaceRow(true);
			} else {
				this.flashRefusal(index);
			}
			break;
		case BTN_MOVE:
			// T39: di chuyen cung di qua dung buoc dat cho do. Truoc T39 di
			// chuyen chi lam duoc bang cach keo tay - ma keo tay thi diem den roi
			// vao tick le (no cua T36a).
			if( marquee.beginPlacement(true) ) {
				this.setPlaceRow(true);
			} else {
				this.flashRefusal(index);
			}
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

	private void firePlace(final TGMarqueeController marquee, int index) {
		switch(index) {
		case BTN_PLACE_PREV:
			this.nudge(-1);
			break;
		case BTN_PLACE_NEXT:
			this.nudge(1);
			break;
		case BTN_PLACE_MODE:
			marquee.setPlaceInsert(!marquee.isPlaceInsert());
			this.invalidate();
			break;
		case BTN_PLACE_DONE:
			// Doc kieu dat TRUOC khi dong hang: sau khi dong thi trang thai dat
			// cho da bi xoa, va nut sang do se roi vao sai nut cua hang chinh.
			int refusal = (marquee.isPlaceMove() ? BTN_MOVE : BTN_DUPLICATE);
			this.setPlaceRow(false);
			marquee.commitPlacement(this.reportRefusal(marquee, refusal));
			break;
		case BTN_PLACE_CANCEL:
			marquee.cancelPlacement();
			this.setPlaceRow(false);
			break;
		default:
			break;
		}
	}

	private void setPlaceRow(boolean placeRow) {
		if( this.placeRow == placeRow ) {
			return;
		}
		this.placeRow = placeRow;
		this.pressedButton = -1;
		this.refusedButton = -1;
		this.stopRepeat();
		this.invalidate();
		// KHONG dat lai appliedX/appliedY va KHONG requestLayout. Tu T39 be rong
		// thanh tinh theo hang DAI NHAT (xem MAX_COUNT) nen doi hang khong doi be
		// rong - thanh o nguyen cho. Nhay mot cai ngay luc vua bam la mat dau
		// ngon tay dang giu mui ten.
	}

	/** To do mot nut mot nhip - dung khi tu choi ngay tai cho, chua chay lenh nao. */
	private void flashRefusal(final int index) {
		this.refusedButton = index;
		this.invalidate();
		this.handler.postDelayed(new Runnable() {
			public void run() {
				refusedButton = -1;
				invalidate();
			}
		}, REFUSE_MS);
	}

	/**
	 * Lenh tu choi lam (thang/giang het duong, hoac nhan ban ra ngoai bai) thi
	 * NUT SANG DO mot nhip. Khong dung Toast: {@code setOnFinish} chay o luong
	 * NEN, va {@code Toast} tao o luong nen lam app chet that - da dinh mot lan
	 * o vong chon not cu (BAY da ghi 16/11). Ca cau tra loi deu nam o cho nguoi
	 * dung vua bam, dung nguyen tac cua T24.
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
		// Ra khoi hang truong do thi cong tac cham doi tat han: giu lai qua lan
		// sau la trang thai an - bam "Den" lai ra not den co cham ma khong hieu
		// vi sao.
		if(!durationRow ) {
			this.durationDotted = false;
		}
		this.invalidate();
		// KHONG requestLayout va KHONG dat lai appliedX/appliedY: tu T39 be rong
		// thanh co dinh theo hang dai nhat nen doi hang khong doi be rong.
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

	/**
	 * Thanh dat o cho nay co PHU LEN chip che do khong? (T41)
	 *
	 * <p>Chip {@code R.id.tgModeSwitch} va thanh nay la hai con cua CUNG mot
	 * {@code FrameLayout} ({@code main_body}, xem {@code view_main.xml}), nen
	 * {@code getLeft()/getTop()} cua chip da cung he toa do voi do dich
	 * ({@code translation}) cua thanh - khong phai quy doi qua man hinh.
	 *
	 * <p>Tim chip MOT lan roi nho lai: ham nay duoc goi tu vong ve, do cay view
	 * moi khung hinh la phi.
	 */
	private boolean hitsModeChip(float x, float y, float width, float height) {
		View chip = this.findModeChip();
		if( chip == null || chip.getVisibility() != View.VISIBLE || chip.getWidth() <= 0 || chip.getHeight() <= 0 ) {
			return false;
		}
		float left = (chip.getLeft() + chip.getTranslationX());
		float top = (chip.getTop() + chip.getTranslationY());
		return ((x < (left + chip.getWidth())) && ((x + width) > left)
				&& (y < (top + chip.getHeight())) && ((y + height) > top));
	}

	private View findModeChip() {
		if( this.modeChip == null ) {
			View parent = (View) this.getParent();
			if( parent != null ) {
				this.modeChip = parent.findViewById(R.id.tgModeSwitch);
			}
		}
		return this.modeChip;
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
