package app.chickenguitar.android.view.radial;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.animation.DecelerateInterpolator;
import android.widget.Toast;

import app.chickenguitar.android.application.TGApplicationUtil;
import app.chickenguitar.android.view.dialog.viewoptions.TGViewOptionsPrefs;
import app.chickenguitar.android.view.tablature.TGCaret;
import app.chickenguitar.android.view.tablature.TGNoteDragController;
import app.chickenguitar.android.view.tablature.TGSongView;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.note.TGChangeTiedNoteAction;
import app.chickenguitar.graphics.control.TGHitPoint;
import app.chickenguitar.graphics.control.TGHitTester;
import app.chickenguitar.graphics.control.TGLayout;
import app.chickenguitar.graphics.control.TGMeasureImpl;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGString;
import app.chickenguitar.song.models.TGVoice;
import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.util.TGContext;

/**
 * Bang chon not hinh NUA VONG TRON o mep man hinh.
 *
 * <p>Thay cho thanh cong cu not truoc day. Ly do doi: mot thanh cong cu thu hai
 * chiem dung mot dai ngang suot ca phien lam viec, du phan lon thoi gian nguoi
 * dung dang nhin ban nhac chu khong chon not.
 *
 * <h3>Cach dung</h3>
 * <ul>
 * <li>Luc dong chi la mot mau nua tron be o mep, gan nhu khong chiem cho.
 * <li>Cham vao mau do thi no NO RA thanh nua vong tron, cac mon xep theo cung.
 * <li>Mon DANG AP DUNG luon nam o dinh cung (9 gio khi o mep phai) - cho xa mep
 *     nhat, de voi toi nhat. Vong tu xoay de dua no ve do.
 * <li>Keo tiep mot mon RA NGOAI vong la bat dau keo not vao ban nhac (T11): tu
 *     do {@link TGNoteDragController} tiep quan, hien not mo va goi y dung tong.
 * <li>Mon "dau noi" khong chen not moi - no SUA not da co. Cham vao no la
 *     GAI SAN; cham tiep vao mot not tren ban nhac thi not do duoc danh dau
 *     noi voi not truoc no, roi che do tu tat. Vuot (cuon ban nhac) la bo.
 * <li>GIU LAU tren mau do thi hien them vong thu hai - cac truong do it dung.
 * <li>Keo mau do LEN/XUONG doc mep de dat cho vua tam tay; keo NGANG qua phia
 *     ben kia de doi mep. Doi mep la bat buoc tren may tinh bang: nguoi cam but
 *     tay phai se lay ban tay che dung cho vong tron ben phai.
 * </ul>
 *
 * <h3>Vi sao khong lam cua so noi keo di khap man hinh</h3>
 * Cua so noi van che ban nhac va van bat nguoi dung don cho cho no. Ghim vao mep
 * + keo doc + doi ben cho du linh hoat ma khong che gi.
 *
 * <h3>Muot</h3>
 * No ra / thu vao chay bang {@link ValueAnimator} co noi suy, moi khung hinh ve
 * lai mot gia tri khac - khong nhay trang thai. View nay chi ve vai hinh tron
 * nen mot khung ton phan nghin giay, xa muc 16ms. KHONG dung
 * {@code setShadowLayer}: no bat buoc ve bang CPU, ca view phu toan man hinh se
 * cham. Do bong lam bang mot hinh tron mo ve lech xuong - re va chay bang GPU.
 *
 * <h3>Khong chan cham khi dong</h3>
 * {@link #onTouchEvent} tra ve false neu cu cham khong roi vao mau hoac vao vong
 * dang mo. Khi do {@code FrameLayout} chuyen cu cham xuong {@code TGSongView}
 * ben duoi, ban nhac van cuon/chon not binh thuong.
 */
public class TGRadialNoteMenuView extends View {

	// ----- khoa nho trang thai (chung kho "app_prefs" voi TGViewOptionsPrefs) --

	private static final String KEY_SIDE_LEFT = "radial_side_left";
	private static final String KEY_ANCHOR = "radial_anchor_fraction";
	private static final String KEY_DURATION = "radial_duration";
	private static final String KEY_DOTTED = "radial_dotted";

	// ----- hinh hoc, tinh theo dp ------------------------------------------

	/** Ban kinh mau nua tron luc dong. */
	private static final float HANDLE_DP = 30f;
	/**
	 * Noi them bao nhieu quanh mau cho de cham.
	 *
	 * 30 + 26 = 56dp ban kinh, tuc o cham 112dp - vuot xa muc toi thieu 48dp.
	 * Khong phai lam to cho chac an: mau nam SAT MEP, ma Android 10 tro len
	 * danh rieng khoang 24dp sat mep cho cu vuot "quay lai", nen phan thuc su
	 * con lai cho minh bi an mot dai. Truoc day vung cham chi 40dp, tru 24dp
	 * con 16dp - duoi xa muc 48dp, va do la ly do "bam hoai khong mo duoc".
	 * Dai xin he thong khong cuop cu vuot cung dung DUNG con so nay (truoc day
	 * no 42dp, LECH voi vung cham 40dp nen con mot vanh bi he thong an).
	 */
	private static final float HANDLE_REACH_EXTRA_DP = 26f;
	/** Ban kinh tu tam toi GIUA cac mon cua vong 1. */
	private static final float RING_DP = 128f;
	/** Ban kinh mot mon cua vong 1. 25dp -> duong kinh 50dp, tren muc 48dp. */
	private static final float ITEM_DP = 25f;
	/** Vong 2 nam ngoai vong 1. */
	private static final float RING2_DP = 190f;
	private static final float ITEM2_DP = 22f;

	/** Goc giua hai mon ke nhau. 7 mon x 25 do = 175 do, vua trong nua vong tron. */
	private static final float STEP_DEGREES = 25f;

	private static final int OPEN_MS = 220;
	private static final int CLOSE_MS = 160;
	private static final int ROTATE_MS = 240;
	private static final long LONG_PRESS_MS = 450;

	/** Keo ngang qua bao nhieu phan be rong man hinh thi doi mep. */
	private static final float SIDE_SWITCH_FRACTION = 0.25f;

	// ----- cac mon ----------------------------------------------------------

	/**
	 * Vong 1 - nhung thu dung gan nhu moi luc. Toi da 8 mon mot vong: hon nua
	 * la cac mon dinh nhau, ngon tay cham sai.
	 */
	private static final int[] RING1 = new int[]{
			TGDuration.HALF,
			TGDuration.QUARTER,
			TGDuration.EIGHTH,
			TGDuration.SIXTEENTH,
			TGNoteGlyph.KIND_REST,
			TGNoteGlyph.KIND_DOTTED,
			TGNoteGlyph.KIND_TIE,
	};

	/** Vong 2 - truong do it dung, chi hien khi GIU LAU. */
	private static final int[] RING2 = new int[]{
			TGDuration.WHOLE,
			TGDuration.THIRTY_SECOND,
			TGDuration.SIXTY_FOURTH,
	};

	// ----- trang thai -------------------------------------------------------

	private boolean sideLeft;
	/** Vi tri doc cua mau tren mep, tinh theo phan chieu cao view. */
	private float anchorFraction = 0.5f;

	private int selectedDuration = TGDuration.QUARTER;
	private boolean dotted;
	private boolean restMode;
	/**
	 * Da gai che do dau noi, dang cho nguoi dung cham vao mot not. Mot lan
	 * dung mot not roi tu tat - khong phai mot cong tac giu mai, vi khi gai
	 * thi view nay nuot cu cham de lay diem, ban nhac khong cuon duoc.
	 */
	private boolean tieMode;
	/** Cu cham dang do co phai cu cham de chon not noi khong. */
	private boolean tieTapPending;

	/**
	 * Vong da mo va O YEN - khong tu dong dong khi nha tay.
	 *
	 * Truoc day {@link #onUp} LUON goi {@code setOpen(false)} o dong cuoi, khong
	 * co ngoai le, nen cham-roi-nha thi vong no ra roi cup lai ngay. Thiet ke cu
	 * la "giu roi truot" (nhan giu -> truot toi mon -> nha) nhung khong co gi
	 * tren man hinh goi y dieu do, nen khong ai doan ra. Gio co HAI loi: cham
	 * roi tha de chot mo, va giu roi truot cho nguoi da quen.
	 */
	private boolean openLatched;
	/** Luc nhan xuong vong da dang chot mo chua - de cham lan hai thi dong. */
	private boolean openLatchedOnDown;
	/** 0 = dong han, 1 = no het. Do {@link ValueAnimator} keo. */
	private float openProgress;
	/** 0 = chua hien vong 2, 1 = hien het. */
	private float ring2Progress;
	/** Goc xoay cua vong, de mon dang ap dung ve dung dinh cung. */
	private float ringRotation;

	private ValueAnimator openAnimator;
	private ValueAnimator rotateAnimator;
	private ValueAnimator ring2Animator;

	private int highlightRing = -1;
	private int highlightIndex = -1;

	private boolean gestureOwned;
	private boolean movingHandle;
	private boolean draggingNote;
	private float downX;
	private float downY;
	private float downAnchorFraction;

	private final Handler handler = new Handler(Looper.getMainLooper());
	private final Runnable longPressRunnable = new Runnable() {
		public void run() {
			if (gestureOwned && !movingHandle && !draggingNote) {
				setRing2Shown(true);
			}
		}
	};

	private final Rect gestureExclusion = new Rect();
	private final java.util.List<Rect> gestureExclusionRects = new java.util.ArrayList<Rect>();

	private final Paint platePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint inkFill = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint inkStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final RectF arcRect = new RectF();

	private TGNoteDragController dragController;

	public TGRadialNoteMenuView(Context context) {
		super(context);
		this.init();
	}

	public TGRadialNoteMenuView(Context context, AttributeSet attrs) {
		super(context, attrs);
		this.init();
	}

	private void init() {
		this.inkStroke.setStyle(Paint.Style.STROKE);
		this.inkStroke.setStrokeCap(Paint.Cap.ROUND);
		this.arcPaint.setStyle(Paint.Style.STROKE);
		this.arcPaint.setStrokeCap(Paint.Cap.ROUND);
		this.shadowPaint.setColor(Color.argb(46, 0, 0, 0));
		this.setClickable(true);
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		this.restoreState();
	}

	@Override
	protected void onDetachedFromWindow() {
		this.handler.removeCallbacks(this.longPressRunnable);
		this.cancel(this.openAnimator);
		this.cancel(this.rotateAnimator);
		this.cancel(this.ring2Animator);
		super.onDetachedFromWindow();
	}

	private void cancel(ValueAnimator animator) {
		if (animator != null) {
			animator.cancel();
		}
	}

	// ----------------------------------------------------------- nho trang thai

	private void restoreState() {
		Context context = this.getContext();
		this.sideLeft = TGViewOptionsPrefs.getBoolean(context, KEY_SIDE_LEFT, false);
		this.anchorFraction = TGViewOptionsPrefs.getFloat(context, KEY_ANCHOR, 0.5f);
		this.selectedDuration = TGViewOptionsPrefs.getInt(context, KEY_DURATION, TGDuration.QUARTER);
		this.dotted = TGViewOptionsPrefs.getBoolean(context, KEY_DOTTED, false);

		// Khoi phuc co goi y T13 o day chu khong trong TGNoteDragController:
		// controller chi co TGContext, khong co Context cua Android de doc
		// SharedPreferences. View nay gan vao cua so luc MO APP nen dung luc.
		TGNoteDragController drag = this.getDragController();
		if (drag != null) {
			drag.setSuggestionsEnabled(TGViewOptionsPrefs.getBoolean(
					context, TGViewOptionsPrefs.KEY_NOTE_SUGGESTIONS, true));
		}

		this.ringRotation = this.targetRotation();
		this.invalidate();
	}

	private void saveState() {
		Context context = this.getContext();
		TGViewOptionsPrefs.save(context, KEY_SIDE_LEFT, this.sideLeft);
		TGViewOptionsPrefs.save(context, KEY_ANCHOR, this.anchorFraction);
		TGViewOptionsPrefs.save(context, KEY_DURATION, this.selectedDuration);
		TGViewOptionsPrefs.save(context, KEY_DOTTED, this.dotted);
	}

	// ------------------------------------------------------------- hinh hoc

	private float dp(float value) {
		return (value * this.getResources().getDisplayMetrics().density);
	}

	private float centerX() {
		return (this.sideLeft ? 0f : this.getWidth());
	}

	private float centerY() {
		float margin = this.dp(RING_DP) * 0.55f;
		float min = margin;
		float max = Math.max(this.getHeight() - margin, margin);
		return Math.max(min, Math.min(this.anchorFraction * this.getHeight(), max));
	}

	/** Huong dinh cung: quay RA XA mep. Mep phai -> 180 do (9 gio). */
	private float apexDegrees() {
		return (this.sideLeft ? 0f : 180f);
	}

	/**
	 * Goc xoay can thiet de truong do dang chon ve dung dinh cung.
	 * Chon gia tri gan {@link #ringRotation} hien tai nhat de duong xoay ngan.
	 */
	private float targetRotation() {
		int index = this.indexOfSelected();
		float span = (RING1.length * STEP_DEGREES);
		float target = (-(index - (RING1.length / 2)) * STEP_DEGREES);
		while ((target - this.ringRotation) > (span / 2f)) {
			target -= span;
		}
		while ((target - this.ringRotation) < (-span / 2f)) {
			target += span;
		}
		return target;
	}

	private int indexOfSelected() {
		for (int i = 0; i < RING1.length; i++) {
			if (RING1[i] == this.selectedDuration) {
				return i;
			}
		}
		return (RING1.length / 2);
	}

	/**
	 * Goc cua mon thu {@code index} tren vong 1, tinh bang do trong he toa do
	 * man hinh (x = cx + r*cos, y = cy + r*sin).
	 */
	private float angleOf(int index) {
		float span = (RING1.length * STEP_DEGREES);
		float offset = (((index - (RING1.length / 2)) * STEP_DEGREES) + this.ringRotation);
		// Cuon vao nua vong tron: mon bi xoay qua mep se vong sang dau ben kia
		// cua cung, thay vi chay ra sau mep man hinh.
		while (offset > (span / 2f)) {
			offset -= span;
		}
		while (offset < (-span / 2f)) {
			offset += span;
		}
		return (this.apexDegrees() + (this.sideLeft ? offset : -offset));
	}

	private float angleOfRing2(int index) {
		float offset = ((index - ((RING2.length - 1) / 2f)) * (STEP_DEGREES * 1.4f));
		return (this.apexDegrees() + (this.sideLeft ? offset : -offset));
	}

	private float xAt(float degrees, float radius) {
		return (this.centerX() + (radius * (float) Math.cos(Math.toRadians(degrees))));
	}

	private float yAt(float degrees, float radius) {
		return (this.centerY() + (radius * (float) Math.sin(Math.toRadians(degrees))));
	}

	// ------------------------------------------------------------------- ve

	/**
	 * Bao he dieu hanh ĐUNG cuop cu vuot o cho dat mau.
	 *
	 * <p>Android 10 tro len danh rieng khoang 24dp sat mep trai/phai cho cu vuot
	 * "quay lai". Mau cua vong nam dung o do, nen neu khong xin loai tru thi
	 * ngon tay dat len mau se bi he dieu hanh nuot mat - da do tren may that:
	 * cham o mep trai khong mo duoc vong, lui vao 45px thi mo binh thuong.
	 */
	private void updateGestureExclusion() {
		if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
			return;
		}
		float reach = this.handleReach();
		float cy = this.centerY();
		int left = (this.sideLeft ? 0 : Math.round(this.getWidth() - reach));
		int right = (this.sideLeft ? Math.round(reach) : this.getWidth());
		int top = Math.round(cy - reach);
		int bottom = Math.round(cy + reach);
		if (this.gestureExclusion.left == left && this.gestureExclusion.top == top
				&& this.gestureExclusion.right == right && this.gestureExclusion.bottom == bottom) {
			// Khong doi thi thoi. Ham nay goi tu onDraw nen chay moi khung hinh;
			// setSystemGestureExclusionRects di qua lien he voi he thong, goi thua
			// moi khung la dung thoi gian cua khung hinh - trai voi muc "Muot".
			return;
		}
		this.gestureExclusion.set(left, top, right, bottom);
		this.gestureExclusionRects.clear();
		this.gestureExclusionRects.add(this.gestureExclusion);
		this.setSystemGestureExclusionRects(this.gestureExclusionRects);
	}

	@Override
	protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
		super.onLayout(changed, left, top, right, bottom);
		this.updateGestureExclusion();
	}

	@Override
	protected void onDraw(Canvas canvas) {
		this.updateGestureExclusion();
		float handle = this.dp(HANDLE_DP);
		float cx = this.centerX();
		float cy = this.centerY();
		float progress = this.openProgress;

		boolean idle = this.isIdle();
		int plateAlpha = Math.round((idle ? 150 : 240) + ((255 - (idle ? 150 : 240)) * progress));

		// Mau nua tron: luc dong thi be, luc no thi phinh ra lam tam vong.
		float handleRadius = (handle * (1f + (0.25f * progress)));
		this.platePaint.setColor(Color.argb(plateAlpha, 255, 255, 255));
		canvas.drawCircle(cx, cy + this.dp(2f), handleRadius, this.shadowPaint);
		canvas.drawCircle(cx, cy, handleRadius, this.platePaint);

		// Mui ten nho chi ra phia vong se no ra - de nguoi dung doan duoc.
		this.inkStroke.setColor(Color.argb(Math.round(200 * (1f - progress)), 30, 60, 110));
		this.inkStroke.setStrokeWidth(this.dp(2.4f));
		float tip = (handleRadius * 0.42f);
		float dir = (this.sideLeft ? 1f : -1f);
		canvas.drawLine(cx + (dir * tip * 0.2f), cy - tip, cx + (dir * tip), cy, this.inkStroke);
		canvas.drawLine(cx + (dir * tip), cy, cx + (dir * tip * 0.2f), cy + tip, this.inkStroke);

		if (progress <= 0.001f) {
			return;
		}

		// Cung nen mo, cho mat thay vong tron la mot khoi.
		float ring = (this.dp(RING_DP) * progress);
		this.arcPaint.setColor(Color.argb(Math.round(38 * progress), 20, 40, 80));
		this.arcPaint.setStrokeWidth(this.dp(ITEM_DP) * 2.5f * progress);
		this.arcRect.set(cx - ring, cy - ring, cx + ring, cy + ring);
		float sweepStart = (this.sideLeft ? -90f : 90f);
		canvas.drawArc(this.arcRect, sweepStart, 180f, false, this.arcPaint);

		if (this.ring2Progress > 0.001f) {
			float ring2 = (this.dp(RING2_DP) * progress);
			for (int i = 0; i < RING2.length; i++) {
				this.drawItem(canvas, this.angleOfRing2(i), ring2,
						this.dp(ITEM2_DP) * this.ring2Progress, RING2[i],
						(this.highlightRing == 2 && this.highlightIndex == i),
						false, (progress * this.ring2Progress));
			}
		}

		for (int i = 0; i < RING1.length; i++) {
			int kind = RING1[i];
			boolean active = this.isActive(kind);
			this.drawItem(canvas, this.angleOf(i), ring, this.dp(ITEM_DP), kind,
					(this.highlightRing == 1 && this.highlightIndex == i), active, progress);
		}
	}

	private boolean isActive(int kind) {
		if (kind == TGNoteGlyph.KIND_REST) {
			return this.restMode;
		}
		if (kind == TGNoteGlyph.KIND_DOTTED) {
			return this.dotted;
		}
		if (kind == TGNoteGlyph.KIND_TIE) {
			return this.tieMode;
		}
		return (kind == this.selectedDuration);
	}

	private void drawItem(Canvas canvas, float degrees, float radius, float itemRadius,
			int kind, boolean highlighted, boolean active, float progress) {
		float x = this.xAt(degrees, radius);
		float y = this.yAt(degrees, radius);
		float scale = (highlighted ? 1.18f : 1f);
		float r = (itemRadius * scale * progress);
		int alpha = Math.round(255 * progress);

		canvas.drawCircle(x, y + this.dp(1.5f), r, this.shadowPaint);
		this.platePaint.setColor(active
				? Color.argb(alpha, 28, 94, 180)
				: Color.argb(alpha, 252, 252, 254));
		canvas.drawCircle(x, y, r, this.platePaint);

		if (highlighted) {
			this.arcPaint.setColor(Color.argb(alpha, 28, 94, 180));
			this.arcPaint.setStrokeWidth(this.dp(2.5f));
			canvas.drawCircle(x, y, r + this.dp(3f), this.arcPaint);
		}

		int ink = (active ? Color.WHITE : Color.argb(alpha, 26, 30, 38));
		this.inkFill.setColor(ink);
		this.inkFill.setStyle(Paint.Style.FILL);
		this.inkStroke.setColor(ink);
		this.inkStroke.setStrokeWidth(Math.max(this.dp(1.5f), r * 0.07f));
		TGNoteGlyph.draw(canvas, x, y, (r * 1.55f), kind, this.inkFill, this.inkStroke);
	}

	/** Dang phat nhac thi chac chan khong soan - lam mo mau di cho do vuong mat. */
	private boolean isIdle() {
		TGContext context = this.findTgContext();
		return (context != null && MidiPlayer.getInstance(context).isRunning());
	}

	// ---------------------------------------------------------------- cham

	@Override
	public boolean onTouchEvent(MotionEvent event) {
		float x = event.getX();
		float y = event.getY();

		switch (event.getActionMasked()) {
		case MotionEvent.ACTION_DOWN:
			if (!this.isInsideReach(x, y)) {
				if (this.openProgress > 0.5f || this.openLatched) {
					// Dang chot mo ma cham ra NGOAI vong -> dong lai. Van tra
					// false de cu cham di tiep xuong ban nhac: nguoi dung cham
					// vao ban nhac la de lam viec voi ban nhac, nuot cu cham do
					// se bat ho cham hai lan.
					this.closeMenu();
				}
				if (this.tieMode) {
					// Dang gai che do dau noi: giu cu cham nay lai de lay diem,
					// khong tha xuong TGSongView.
					this.gestureOwned = true;
					this.tieTapPending = true;
					this.downX = x;
					this.downY = y;
					return true;
				}
				// Khong phai cho cua minh: tra false de FrameLayout chuyen cu cham
				// xuong TGSongView ben duoi, ban nhac van cuon va chon not duoc.
				return false;
			}
			this.gestureOwned = true;
			this.movingHandle = false;
			this.draggingNote = false;
			this.tieTapPending = false;
			this.openLatchedOnDown = this.openLatched;
			this.downX = x;
			this.downY = y;
			this.downAnchorFraction = this.anchorFraction;
			this.setOpen(true);
			// Cham THANG vao mot mon dang nhin thay cung phai chon duoc: tinh
			// ngay mon duoi ngon tay o lan nhan xuong, khong cho ACTION_MOVE.
			// Thieu dong nay thi cham dut khoat (khong di chuyen) khong chon gi.
			this.updateHighlight(x, y, (float) Math.hypot(x - this.centerX(), y - this.centerY()));
			this.handler.postDelayed(this.longPressRunnable, LONG_PRESS_MS);
			return true;

		case MotionEvent.ACTION_MOVE:
			if (this.tieTapPending) {
				// Vuot chu khong cham -> nguoi dung muon cuon ban nhac. Bo che do
				// dau noi de cu cham sau tra lai cho TGSongView.
				int slop = ViewConfiguration.get(this.getContext()).getScaledTouchSlop();
				if (Math.hypot(x - this.downX, y - this.downY) > slop) {
					this.cancelTieMode(true);
				}
				return true;
			}
			if (this.gestureOwned) {
				this.onMove(event, x, y);
			}
			return this.gestureOwned;

		case MotionEvent.ACTION_UP:
			if (this.tieTapPending) {
				this.tieTapPending = false;
				this.gestureOwned = false;
				this.applyTieAt(x, y);
				return true;
			}
			if (this.gestureOwned) {
				this.onUp(event, x, y);
			}
			return true;

		case MotionEvent.ACTION_CANCEL:
			this.handler.removeCallbacks(this.longPressRunnable);
			if (this.draggingNote) {
				this.getDragController().cancelDrag();
			}
			if (this.tieTapPending) {
				this.cancelTieMode(false);
			}
			this.gestureOwned = false;
			this.draggingNote = false;
			if (!this.openLatched) {
				this.setOpen(false);
			}
			return true;

		default:
			return this.gestureOwned;
		}
	}

	/** Ban kinh vung cham cua mau nua tron. */
	private float handleReach() {
		return this.dp(HANDLE_DP + HANDLE_REACH_EXTRA_DP);
	}

	/** Cu cham nay co phai cho cua vong khong. */
	private boolean isInsideReach(float x, float y) {
		float dx = (x - this.centerX());
		float dy = (y - this.centerY());
		float distance = (float) Math.hypot(dx, dy);
		if (this.openProgress > 0.5f) {
			return (distance <= (this.dp(RING_DP) + (this.dp(ITEM_DP) * 2f)));
		}
		// Luc dong: chi mau nua tron, noi them mot chut cho de cham.
		return (distance <= this.handleReach());
	}

	/** Dong han: bo chot mo, thu vong lai, bo mon dang tro toi. */
	private void closeMenu() {
		this.openLatched = false;
		this.highlightRing = -1;
		this.highlightIndex = -1;
		this.setOpen(false);
	}

	/** Mo va O YEN. */
	private void latchOpen() {
		this.openLatched = true;
		this.setOpen(true);
	}

	private void onMove(MotionEvent event, float x, float y) {
		if (this.draggingNote) {
			this.forwardToDrag(event, x, y);
			return;
		}
		float dx = (x - this.downX);
		float dy = (y - this.downY);
		float distance = (float) Math.hypot(x - this.centerX(), y - this.centerY());
		int slop = ViewConfiguration.get(this.getContext()).getScaledTouchSlop();

		// Con quanh quan trong long mau -> dang keo CHINH MAU DO: doi cho doc mep
		// hoac nem sang mep ben kia.
		if (!this.movingHandle && this.highlightIndex < 0
				&& distance < (this.dp(HANDLE_DP) + this.dp(24f))
				&& Math.hypot(dx, dy) > slop) {
			this.movingHandle = true;
			this.handler.removeCallbacks(this.longPressRunnable);
		}
		if (this.movingHandle) {
			this.anchorFraction = Math.max(0.08f, Math.min(
					this.downAnchorFraction + (dy / Math.max(this.getHeight(), 1)), 0.92f));
			this.invalidate();
			return;
		}

		// Ra khoi vong 1 mot khoang -> chuyen sang KEO NOT vao ban nhac.
		float outer = (this.dp(RING_DP) + (this.dp(ITEM_DP) * 1.9f));
		if (this.highlightRing == 1 && this.highlightIndex >= 0 && distance > outer) {
			if (this.beginNoteDrag(RING1[this.highlightIndex])) {
				this.forwardToDrag(event, x, y);
				return;
			}
		}

		this.updateHighlight(x, y, distance);
	}

	private void updateHighlight(float x, float y, float distance) {
		int ring = -1;
		int index = -1;
		float best = Float.MAX_VALUE;

		if (this.ring2Progress > 0.5f) {
			for (int i = 0; i < RING2.length; i++) {
				float d = (float) Math.hypot(x - this.xAt(this.angleOfRing2(i), this.dp(RING2_DP)),
						y - this.yAt(this.angleOfRing2(i), this.dp(RING2_DP)));
				if (d < best && d < (this.dp(ITEM2_DP) * 2f)) {
					best = d;
					ring = 2;
					index = i;
				}
			}
		}
		for (int i = 0; i < RING1.length; i++) {
			float d = (float) Math.hypot(x - this.xAt(this.angleOf(i), this.dp(RING_DP)),
					y - this.yAt(this.angleOf(i), this.dp(RING_DP)));
			if (d < best && d < (this.dp(ITEM_DP) * 2f)) {
				best = d;
				ring = 1;
				index = i;
			}
		}
		if (ring != this.highlightRing || index != this.highlightIndex) {
			this.highlightRing = ring;
			this.highlightIndex = index;
			if (index >= 0) {
				this.handler.removeCallbacks(this.longPressRunnable);
			}
			this.invalidate();
		}
	}

	private void onUp(MotionEvent event, float x, float y) {
		this.handler.removeCallbacks(this.longPressRunnable);
		this.gestureOwned = false;

		if (this.draggingNote) {
			this.forwardToDrag(event, x, y);
			this.getDragController().endDrag();
			this.draggingNote = false;
			this.closeMenu();
			return;
		}
		if (this.movingHandle) {
			// Nem ngang qua phia ben kia -> doi mep. Chi xet khi dang keo chinh
			// mau, nen khong the nham voi thao tac keo not ra ban nhac.
			float dx = (x - this.downX);
			float threshold = (this.getWidth() * SIDE_SWITCH_FRACTION);
			if ((this.sideLeft && dx > threshold) || (!this.sideLeft && dx < -threshold)) {
				this.sideLeft = !this.sideLeft;
			}
			this.movingHandle = false;
			this.saveState();
			// Chi dat lai cho mau thi KHONG dong neu dang chot mo - nguoi dung
			// vua don cho cho vong, dong lai la bat ho mo lan nua.
			if (!this.openLatched) {
				this.setOpen(false);
			} else {
				this.invalidate();
			}
			return;
		}
		if (this.highlightIndex >= 0) {
			int kind = (this.highlightRing == 2 ? RING2[this.highlightIndex] : RING1[this.highlightIndex]);
			this.activate(kind);
			this.highlightRing = -1;
			this.highlightIndex = -1;
			if (kind == TGNoteGlyph.KIND_REST || kind == TGNoteGlyph.KIND_DOTTED) {
				// Dau lang / dau cham doi la CONG TAC: giu vong mo de nguoi dung
				// ket hop nhieu thu trong mot lan mo, thay vi mo lai tung lan.
				this.latchOpen();
			} else {
				this.closeMenu();
			}
			return;
		}
		// Cham roi tha ma khong trung mon nao: day la cham vao chinh mau (hoac
		// cham vao cho trong trong long vong) -> bat/tat trang thai chot mo.
		this.highlightRing = -1;
		this.highlightIndex = -1;
		if (this.openLatchedOnDown) {
			this.closeMenu();
		} else {
			this.latchOpen();
		}
	}

	/** Chon mot mon: doi truong do, hoac bat/tat mot cong tac. */
	private void activate(int kind) {
		if (kind == TGNoteGlyph.KIND_REST) {
			this.restMode = !this.restMode;
		} else if (kind == TGNoteGlyph.KIND_DOTTED) {
			this.dotted = !this.dotted;
		} else if (kind == TGNoteGlyph.KIND_TIE) {
			this.tieMode = !this.tieMode;
			this.tieTapPending = false;
			// Khong co dau hieu nao khac cho biet dang gai, va gai thi ban nhac
			// tam thoi khong cuon duoc - phai noi ro.
			this.toast(this.tieMode
					? "Dau noi: cham vao not can noi voi not truoc no"
					: "Da tat che do dau noi");
		} else {
			this.selectedDuration = kind;
			this.animateRotation();
		}
		this.saveState();
		this.invalidate();
	}

	// -------------------------------------------------------------- keo not

	private boolean beginNoteDrag(int kind) {
		int duration = this.selectedDuration;
		boolean dragDotted = this.dotted;
		boolean dragRest = this.restMode;

		if (kind == TGNoteGlyph.KIND_DOTTED) {
			dragDotted = true;
		} else if (kind == TGNoteGlyph.KIND_REST) {
			dragRest = true;
		} else if (kind == TGNoteGlyph.KIND_TIE) {
			// Dau noi khong phai mot not de keo ra - no sua not DA CO. Khong keo.
			return false;
		} else {
			duration = kind;
			this.selectedDuration = kind;
			this.animateRotation();
			this.saveState();
		}
		TGNoteDragController controller = this.getDragController();
		if (controller == null) {
			return false;
		}
		controller.startDrag(duration, dragDotted, dragRest);
		this.draggingNote = true;
		this.closeMenu();
		return true;
	}

	/**
	 * Chuyen toa do sang he cua {@code TGSongView}. Hai view cung nam trong
	 * {@code main_body} nen thuong trung goc, nhung van di qua toa do man hinh
	 * de khoi phu thuoc vao cach xep layout.
	 */
	private void forwardToDrag(MotionEvent event, float x, float y) {
		TGSongView songView = this.getSongView();
		TGNoteDragController controller = this.getDragController();
		if (songView == null || controller == null) {
			return;
		}
		int[] from = new int[2];
		int[] to = new int[2];
		this.getLocationOnScreen(from);
		songView.getLocationOnScreen(to);
		controller.updateDrag((from[0] + x) - to[0], (from[1] + y) - to[1]);
	}

	// ---------------------------------------------------------- hoat hinh

	private void setOpen(boolean open) {
		float target = (open ? 1f : 0f);
		if (Math.abs(this.openProgress - target) < 0.001f) {
			return;
		}
		if (!open) {
			this.setRing2Shown(false);
		}
		this.cancel(this.openAnimator);
		this.openAnimator = ValueAnimator.ofFloat(this.openProgress, target);
		this.openAnimator.setDuration(open ? OPEN_MS : CLOSE_MS);
		this.openAnimator.setInterpolator(new DecelerateInterpolator(open ? 1.6f : 1f));
		this.openAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
			public void onAnimationUpdate(ValueAnimator animation) {
				openProgress = ((Float) animation.getAnimatedValue()).floatValue();
				invalidate();
			}
		});
		this.openAnimator.start();
	}

	private void setRing2Shown(boolean shown) {
		float target = (shown ? 1f : 0f);
		if (Math.abs(this.ring2Progress - target) < 0.001f) {
			return;
		}
		this.cancel(this.ring2Animator);
		this.ring2Animator = ValueAnimator.ofFloat(this.ring2Progress, target);
		this.ring2Animator.setDuration(shown ? OPEN_MS : CLOSE_MS);
		this.ring2Animator.setInterpolator(new DecelerateInterpolator());
		this.ring2Animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
			public void onAnimationUpdate(ValueAnimator animation) {
				ring2Progress = ((Float) animation.getAnimatedValue()).floatValue();
				invalidate();
			}
		});
		this.ring2Animator.start();
	}

	/** Quay vong de truong do vua chon ve dung dinh cung, thay vi nhay mot cai. */
	private void animateRotation() {
		float target = this.targetRotation();
		if (Math.abs(this.ringRotation - target) < 0.01f) {
			return;
		}
		this.cancel(this.rotateAnimator);
		this.rotateAnimator = ValueAnimator.ofFloat(this.ringRotation, target);
		this.rotateAnimator.setDuration(ROTATE_MS);
		this.rotateAnimator.setInterpolator(new DecelerateInterpolator(1.4f));
		this.rotateAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
			public void onAnimationUpdate(ValueAnimator animation) {
				ringRotation = ((Float) animation.getAnimatedValue()).floatValue();
				invalidate();
			}
		});
		this.rotateAnimator.start();
	}

	// ------------------------------------------------------------- dau noi

	private void cancelTieMode(boolean notify) {
		this.tieMode = false;
		this.tieTapPending = false;
		this.gestureOwned = false;
		if (notify) {
			this.toast("Da bo che do dau noi");
		}
		this.invalidate();
	}

	/**
	 * Cham vao (x,y) khi dang gai che do dau noi: tim not that o do roi goi
	 * {@link TGChangeTiedNoteAction}.
	 *
	 * <p>Dau noi la THUOC TINH cua mot not da co, khong phai mot not moi. Cham
	 * vao cho trong thi bao va khong lam gi - tu tao not se sua bai cua nguoi
	 * dung theo cach ho khong yeu cau.
	 */
	private void applyTieAt(float x, float y) {
		this.tieMode = false;
		this.invalidate();

		TGContext context = this.findTgContext();
		TGSongView songView = this.getSongView();
		if (context == null || songView == null) {
			return;
		}
		TGSongViewController controller = TGSongViewController.getInstance(context);
		TGLayout layout = controller.getLayout();
		TGCaret caret = controller.getCaret();
		if (layout == null || caret == null) {
			return;
		}

		// Doi sang he toa do cua TGSongView, giong forwardToDrag().
		int[] from = new int[2];
		int[] to = new int[2];
		this.getLocationOnScreen(from);
		songView.getLocationOnScreen(to);
		float songX = ((from[0] + x) - to[0]);
		float songY = ((from[1] + y) - to[1]);

		TGHitPoint hit = new TGHitTester(layout).findHitPoint(songX, songY, caret.getVoice());
		if (!hit.isValid() || hit.getBeat() == null) {
			this.toast("Cho nay khong co not nao de noi");
			return;
		}
		TGNote target = this.findNoteAt(hit, caret.getVoice());
		if (target == null) {
			this.toast("Cho nay chua co not - dau noi chi sua not da co");
			return;
		}

		// Dua con tro toi dung not do roi chay action. Di duong nay de dung CHUNG
		// mot loi voi menu chuot phai: TGActionContextFactoryImpl lay moi thuoc
		// tinh (not, phach, giong, o nhip) tu con tro, khong phai tu tay minh dat.
		caret.moveTo(hit.getTrack(), hit.getMeasure(), target.getVoice().getBeat(), target.getString());
		if (caret.getSelectedNote() != target) {
			this.toast("Khong chon duoc not nay");
			return;
		}

		TGActionProcessor processor = new TGActionProcessor(context, TGChangeTiedNoteAction.NAME);
		// process() chay BAT DONG BO - phan ve lai phai di qua setOnFinish,
		// khong duoc doc/ve ngay sau loi goi.
		processor.setOnFinish(new Runnable() {
			public void run() {
				TGContext tgContext = findTgContext();
				if (tgContext == null) {
					return;
				}
				TGSongViewController ctl = TGSongViewController.getInstance(tgContext);
				// Chi lam phan VE. Khung action da tu goi updateMeasures roi
				// (UPDATE_MEASURE_CTL trong TGActionConfigMap) - goi lan hai se
				// lam TGNoteImpl.update() doc phai beatGroup rong -> crash.
				// Nhung no KHONG xoa anh dem, ma redraw() mot minh chi dan lai
				// anh CU, dau noi vua them se khong hien.
				ctl.getLayoutPainter().refreshBuffer();
				ctl.redraw();
			}
		});
		processor.process();
	}

	/**
	 * Not that nam o diem vua cham. O vung tab thi so theo day; o vung khuong
	 * nhac thi lay not co cao do gan nhat trong phach (tren khuong nhac khong
	 * doc duoc day tu toa do).
	 */
	private TGNote findNoteAt(TGHitPoint hit, int voiceIndex) {
		TGBeat beat = hit.getBeat();
		if (beat == null) {
			return null;
		}
		TGNote best = null;
		int bestDistance = Integer.MAX_VALUE;
		for (int v = 0; v < beat.countVoices(); v++) {
			TGVoice voice = beat.getVoice(v);
			if (voice == null || (voiceIndex >= 0 && v != voiceIndex)) {
				continue;
			}
			for (TGNote note : voice.getNotes()) {
				int distance;
				if (hit.getRegion() == TGHitPoint.REGION_TABLATURE) {
					// Theo day. Khong doi cham dung y day: ngon tay khong chinh
					// xac den vay, lay day GAN NHAT trong phach la du ro nghia.
					distance = Math.abs(note.getString() - hit.getStringNumber());
				} else {
					int value = note.getValue();
					TGString string = hit.getTrack().getString(note.getString());
					if (string != null) {
						value += string.getValue();
					}
					distance = (hit.getMidiValue() < 0 ? 0 : Math.abs(value - hit.getMidiValue()));
				}
				if (distance < bestDistance) {
					bestDistance = distance;
					best = note;
				}
			}
		}
		return best;
	}

	private void toast(String message) {
		Toast.makeText(this.getContext(), message, Toast.LENGTH_SHORT).show();
	}

	// ------------------------------------------------------------------ phu

	private TGContext findTgContext() {
		try {
			return TGApplicationUtil.findContext(this);
		} catch (Throwable throwable) {
			return null;
		}
	}

	private TGNoteDragController getDragController() {
		if (this.dragController == null) {
			TGContext context = this.findTgContext();
			if (context != null) {
				this.dragController = TGSongViewController.getInstance(context).getNoteDragController();
			}
		}
		return this.dragController;
	}

	private TGSongView getSongView() {
		TGContext context = this.findTgContext();
		return (context != null ? TGSongViewController.getInstance(context).getSongView() : null);
	}
}
