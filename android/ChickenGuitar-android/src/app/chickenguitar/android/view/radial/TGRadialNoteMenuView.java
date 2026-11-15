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
	/** Danh sach mon vua dung, ghi thanh chuoi so cach nhau bang dau phay. */
	private static final String KEY_RECENT = "radial_recent";

	// ----- hinh hoc, tinh theo dp ------------------------------------------

	/**
	 * Bat len thi ghi ra logcat thoi gian ve mot khung va khoang cach giua hai
	 * khung, moi {@value #PROFILE_EVERY} khung, the {@code TGRadialPerf}. Dung
	 * de DO chu khong de doan. Phai TAT truoc khi giao.
	 */
	private static final boolean PROFILE = false;
	private static final int PROFILE_EVERY = 30;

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
	/** Vong 3 - cac mon VUA DUNG. */
	private static final float RING3_DP = 250f;
	private static final float ITEM3_DP = 20f;
	private static final float STEP3_DEGREES = 30f;
	/** Toi da bao nhieu mon duoc nho la "vua dung". */
	private static final int RECENT_MAX = 5;

	/**
	 * Mot vong chi duoc bat neu no chiem khong qua phan nay cua be rong man hinh.
	 *
	 * 0.62 khong phai so chon cho dep. Vong 3 (250 + 20 = 270dp) van LOT vao
	 * dien thoai 360dp theo nghia hinh hoc, nhung no an 75% be rong - nguoi dung
	 * khong con thay ban nhac de biet minh dang chen not vao dau. Nguong nay cat
	 * vong 3 tren dien thoai 360dp (0.62 x 360 = 223dp < 270dp) va van du cho ca
	 * ba vong tren may tinh bang.
	 */
	private static final float MAX_WIDTH_FRACTION = 0.62f;

	/** Goc giua hai mon ke nhau. 7 mon x 25 do = 175 do, vua trong nua vong tron. */
	private static final float STEP_DEGREES = 25f;

	private static final int OPEN_MS = 220;
	private static final int CLOSE_MS = 160;
	private static final int ROTATE_MS = 240;
	private static final long LONG_PRESS_MS = 450;

	/**
	 * Ngoai goc nay so voi dinh cung thi mon bi an han - khung nhin CHI la nua
	 * hinh tron du vong xoay bao nhieu.
	 */
	private static final float WINDOW_DEG = 82f;
	/** Tu goc nay tro ra thi mon bat dau mo dan, de khong bien mat dot ngot. */
	private static final float FADE_FROM_DEG = 64f;
	/** Nha tay roi vong con troi tiep bao nhieu giay theo van toc hien tai. */
	private static final float FLING_COAST_SECONDS = 0.16f;

	/**
	 * Khong dung toi bao lau thi vong mo dan di.
	 *
	 * Vong gio o yen suot phien soan nhac nen no che mot phan ban nhac. Lam mo
	 * bot la cach duy nhat giu duoc CA HAI: van doc duoc ban nhac ben duoi, ma
	 * vong van o nguyen do, cham mot cai la dung duoc ngay. Thu nho hay dong
	 * lai deu sai - nguoi dung dang can no.
	 */
	private static final long IDLE_DIM_DELAY_MS = 2500L;
	/** Mo con bao nhieu phan. Khong xuong thap hon - phai con nhin ra la cai gi. */
	private static final float IDLE_DIM_ALPHA = 0.42f;
	private static final int IDLE_DIM_MS = 420;
	private static final int IDLE_WAKE_MS = 120;

	/** Keo ngang qua bao nhieu phan be rong man hinh thi doi mep. */
	private static final float SIDE_SWITCH_FRACTION = 0.25f;

	// ----- cac mon ----------------------------------------------------------

	/**
	 * Vong 1 - nhung thu dung gan nhu moi luc. Toi da 8 mon mot vong: hon nua
	 * la cac mon dinh nhau, ngon tay cham sai.
	 */
	private static final int[] RING1 = new int[]{
			TGDuration.WHOLE,
			TGDuration.HALF,
			TGDuration.QUARTER,
			TGDuration.EIGHTH,
			TGDuration.SIXTEENTH,
			TGDuration.THIRTY_SECOND,
			TGDuration.SIXTY_FOURTH,
	};

	/**
	 * Vong 2 - thuoc tinh di kem, khong phai truong do.
	 *
	 * Truoc day vong 1 tron ca truong do lan cong tac (dau lang, dau cham doi,
	 * dau noi), con vong 2 chua not tron va cac truong do ngan. Khi vong XOAY
	 * duoc thi cach xep do SAI: quy uoc "mon o dinh cung la mon dang chon" chi
	 * co nghia neu moi mon tren vong deu la mot lua chon cua CUNG MOT thu. Van
	 * dau lang toi dinh cung thi khong the noi "dang chon dau lang" - no la mot
	 * cong tac bat/tat, khong thay the truong do.
	 *
	 * Nen vong 1 gio la TOAN BO truong do (num van chon truong do), vong 2 la
	 * cac cong tac. Gioi han "toi da 7-8 mon mot vong" cung het hieu luc: mon
	 * xoay ra ngoai cung chi an chu khong mat.
	 */
	private static final int[] RING2 = new int[]{
			TGNoteGlyph.KIND_REST,
			TGNoteGlyph.KIND_DOTTED,
			TGNoteGlyph.KIND_TIE,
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

	/**
	 * Cac mon VUA DUNG, moi nhat dung dau. Chua lan lon ca truong do lan cong
	 * tac - tieu chi la "vua dung", khong phai loai gi.
	 *
	 * Lan chay dau MOI SAN ba mon hay dung nhat thay vi de rong. Ly do: mot
	 * vong rong khong day duoc cho nguoi dung biet no de lam gi, con mot vong
	 * TU MOC RA sau cu cham dau tien thi lam bo cuc nhay ngay duoi ngon tay ho.
	 * Mon moi san bi thay het chi sau vai thao tac that.
	 */
	private int[] recentKinds = new int[]{
			TGDuration.QUARTER, TGDuration.EIGHTH, TGNoteGlyph.KIND_REST};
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
	/**
	 * Cu cham nay BAT DAU tren vong dang chot mo (khong phai tren mau), nen neu
	 * no di chuyen thi y dinh la VAN VONG, khong phai "giu roi truot".
	 *
	 * Hai y dinh phai tach bang diem bat dau chu khong bang huong di: tu mau
	 * truot ra la chon mon (loi cu), tu chinh vong keo doc theo cung la xoay.
	 */
	private boolean rotateCandidate;
	private boolean rotating;
	/**
	 * Mon dang "cam tren tay" de keo ra ban nhac, va ban kinh luc no duoc cam.
	 *
	 * Truoc day cho keo not doc thang {@code highlightIndex} tai thoi diem vuot
	 * nguong. Do la LOI: tu khoang 160dp tro ra, mon cua vong 2 (o 190dp) gan
	 * ngon tay hon mon cua vong 1 (o 128dp) nen no cuop mat o sang, trong khi
	 * nguong bat dau keo tan 175dp. Den luc vuot nguong thi
	 * {@code highlightRing} da la 2, dieu kien "== 1" khong bao gio dung nua ->
	 * keo not KHONG BAO GIO chay. Loi nay chi lo ra khi vong 2 duoc hien thuong
	 * truc; truoc do no an nen hai vong khong tranh nhau.
	 *
	 * Gio mon duoc CAM va GIU: vua roi khoi ray cua no mot doan la khoa lai,
	 * khong con doi theo ngon tay nua.
	 */
	private int carriedKind;
	private float carriedDistance;
	private boolean carriedLocked;
	/** Goc cua ngon tay o khung truoc, do tu dinh cung. */
	private float lastDragOffset;
	/** Goc va ban kinh tai luc NHAN XUONG, de biet cu cham di doc cung hay di ra. */
	private float downOffsetDegrees;
	private float downDistance;
	private long lastDragTime;
	/** do/giay, do khi keo, dung cho quan tinh luc nha tay. */
	private float rotationVelocity;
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

	/** 1 = ro het, {@link #IDLE_DIM_ALPHA} = dang mo vi lau khong dung toi. */
	private float idleAlpha = 1f;
	private ValueAnimator idleAnimator;
	private final Runnable idleDimRunnable = new Runnable() {
		public void run() {
			animateIdleAlpha(IDLE_DIM_ALPHA, IDLE_DIM_MS);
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
		this.handler.removeCallbacks(this.idleDimRunnable);
		this.cancel(this.idleAnimator);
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
		this.restoreRecent(TGViewOptionsPrefs.getString(context, KEY_RECENT, null));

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
		TGViewOptionsPrefs.save(context, KEY_RECENT, this.recentToString());
	}

	// ------------------------------------------------- vong 3: mon vua dung

	private String recentToString() {
		StringBuilder builder = new StringBuilder();
		for (int i = 0; i < this.recentKinds.length; i++) {
			if (i > 0) {
				builder.append(',');
			}
			builder.append(this.recentKinds[i]);
		}
		return builder.toString();
	}

	/**
	 * Nap lai danh sach mon vua dung.
	 *
	 * Doc phong thu: chuoi nay nam trong SharedPreferences, mot ban cu tu phien
	 * ban truoc hoac mot gia tri hong khong duoc lam chet man hinh soan nhac.
	 * Hong thi giu nguyen danh sach moi san.
	 */
	private void restoreRecent(String stored) {
		if (stored == null || stored.length() == 0) {
			return;
		}
		String[] parts = stored.split(",");
		int[] parsed = new int[Math.min(parts.length, RECENT_MAX)];
		int count = 0;
		for (int i = 0; i < parts.length && count < parsed.length; i++) {
			try {
				int kind = Integer.parseInt(parts[i].trim());
				if (this.isKnownKind(kind)) {
					parsed[count++] = kind;
				}
			} catch (NumberFormatException ignored) {
				// Bo qua phan hong, giu phan con doc duoc.
			}
		}
		if (count > 0) {
			int[] result = new int[count];
			System.arraycopy(parsed, 0, result, 0, count);
			this.recentKinds = result;
		}
	}

	/** Chi nhan lai nhung mon THAT SU con ton tai tren vong 1 hoac vong 2. */
	private boolean isKnownKind(int kind) {
		for (int i = 0; i < RING1.length; i++) {
			if (RING1[i] == kind) {
				return true;
			}
		}
		for (int i = 0; i < RING2.length; i++) {
			if (RING2[i] == kind) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Ghi nhan mot mon VUA DUNG: dua len dau, bo trung, cat bot duoi.
	 *
	 * Chi goi khi nguoi dung THAT SU dung mon do (cham chon, hoac keo ra ban
	 * nhac). KHONG goi luc van vong: van vong la de TIM, moi nac di qua deu
	 * chay commitApex, ghi het vao day thi "vua dung" thanh "vua luot qua".
	 */
	private void pushRecent(int kind) {
		if (kind == 0 || !this.isKnownKind(kind)) {
			return;
		}
		if (this.recentKinds.length > 0 && this.recentKinds[0] == kind) {
			return;
		}
		int[] next = new int[Math.min(this.recentKinds.length + 1, RECENT_MAX)];
		next[0] = kind;
		int count = 1;
		for (int i = 0; i < this.recentKinds.length && count < next.length; i++) {
			if (this.recentKinds[i] != kind) {
				next[count++] = this.recentKinds[i];
			}
		}
		if (count < next.length) {
			int[] trimmed = new int[count];
			System.arraycopy(next, 0, trimmed, 0, count);
			next = trimmed;
		}
		this.recentKinds = next;
		TGViewOptionsPrefs.save(this.getContext(), KEY_RECENT, this.recentToString());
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

	/** Chi so nam dung dinh cung khi {@code ringRotation == 0}. */
	private static float ringCenter() {
		return ((RING1.length - 1) / 2f);
	}

	/**
	 * Goc xoay toi da ve mot phia: xoay den khi mon DAU hoac mon CUOI toi dinh
	 * cung thi het.
	 *
	 * KHONG cho xoay vong tron vo han. Bang chuyen 7 mon x 25 do = 175 do, ngan
	 * hon mot vong tron, nen cho "noi lai" la mot khoang trong; mon nhay tu dau
	 * nay sang dau kia qua khoang trong do nhin nhu loi hien thi. Co gioi han
	 * ro rang va co luc bi can lai thi nguoi dung biet minh da den cuoi danh
	 * sach - dung nhu mot num van that.
	 */
	private static float rotationLimit() {
		return (ringCenter() * STEP_DEGREES);
	}

	/** Goc xoay can thiet de truong do dang chon ve dung dinh cung. */
	private float targetRotation() {
		return this.rotationForIndex(this.indexOfSelected());
	}

	private float rotationForIndex(int index) {
		return ((ringCenter() - index) * STEP_DEGREES);
	}

	/** Mon dang nam o dinh cung - theo quy uoc, do la mon dang chon. */
	private int apexIndex() {
		int index = Math.round(ringCenter() - (this.ringRotation / STEP_DEGREES));
		return Math.max(0, Math.min(index, RING1.length - 1));
	}

	/** Goc cua mon thu {@code index} so voi dinh cung. */
	private float itemOffset(int index) {
		return (((index - ringCenter()) * STEP_DEGREES) + this.ringRotation);
	}

	/**
	 * 1 = giua cung, 0 = da ra ngoai khung nhin nua hinh tron.
	 *
	 * Day la cho thuc hien rang buoc "khung nhin VAN CHI la nua hinh tron":
	 * mon bi xoay ra ngoai cung khong duoc ve, khong duoc cham. No chi AN chu
	 * khong mat - van con do, van xoay nguoc lai lay duoc.
	 */
	private static float visibility(float offset) {
		float a = Math.abs(offset);
		if (a >= WINDOW_DEG) {
			return 0f;
		}
		if (a <= FADE_FROM_DEG) {
			return 1f;
		}
		return ((WINDOW_DEG - a) / (WINDOW_DEG - FADE_FROM_DEG));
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
		float offset = this.itemOffset(index);
		return (this.apexDegrees() + (this.sideLeft ? offset : -offset));
	}

	/**
	 * Bao nhieu vong duoc bat tren man hinh NAY. Luon it nhat 2.
	 *
	 * Tinh lai moi lan goi chu khong nho lai: be rong co the doi (quay may, che
	 * do nhieu cua so tren DeX) va luc do so vong phai doi theo. Day la cho
	 * thuc hien yeu cau "tu co: may tinh bang 3 vong, dien thoai 2 vong".
	 */
	private int enabledRingCount() {
		int width = this.getWidth();
		if (width <= 0) {
			return 2;
		}
		if (this.dp(RING3_DP + ITEM3_DP) <= (width * MAX_WIDTH_FRACTION)) {
			return 3;
		}
		return 2;
	}

	private boolean isRing3Enabled() {
		return (this.enabledRingCount() >= 3 && this.recentKinds.length > 0);
	}

	/** Mon nam o (vong, chi so). Mot cho duy nhat doi chieu ba mang. */
	private int itemKind(int ring, int index) {
		if (ring == 3) {
			return (index < this.recentKinds.length ? this.recentKinds[index] : 0);
		}
		if (ring == 2) {
			return RING2[index];
		}
		return RING1[index];
	}

	private float ringRadiusDp(int ring) {
		return (ring == 3 ? RING3_DP : (ring == 2 ? RING2_DP : RING_DP));
	}

	private float ringItemDp(int ring) {
		return (ring == 3 ? ITEM3_DP : (ring == 2 ? ITEM2_DP : ITEM_DP));
	}

	/**
	 * Mon vua dung thu {@code index} nam o NAC thu may tinh tu dinh cung.
	 *
	 * 0 -> dinh cung, 1 -> duoi mot nac, 2 -> tren mot nac, 3 -> duoi hai nac...
	 * Tuc la MOI NHAT nam ngay dinh cung - cho de voi toi nhat - roi cu the toa
	 * dan ra hai ben. Xep theo kieu danh sach tu tren xuong thi mon moi nhat lai
	 * roi vao mot DAU cung, la cho xa tay nhat va cung la cho bi cat truoc khi
	 * man hinh thap.
	 */
	private static int recentSlot(int index) {
		int step = ((index + 1) / 2);
		return (((index % 2) == 1) ? step : -step);
	}

	/**
	 * Bao nhieu mon cua vong 3 ve vua chieu CAO con lai.
	 *
	 * Day la cho bi sot o ban truoc: enabledRingCount() chi do BE RONG. Do that
	 * tren may: cua so DeX cao 790px, vong 3 voi 5 mon can 414px tinh tu tam
	 * trong khi chi co 395px - mon tren cung bi cat mat ngoai khung nhin. Be
	 * rong du khong co nghia la chieu cao du.
	 *
	 * Cat bot tu DUOI danh sach, tuc bo mon CU nhat truoc - dung thu tu uu tien.
	 */
	private int visibleRecentCount() {
		int count = this.recentKinds.length;
		float half = (this.getHeight() / 2f);
		if (half <= 0f) {
			return count;
		}
		float radius = this.dp(RING3_DP);
		float room = (half - this.dp(ITEM3_DP + 6f));
		while (count > 1) {
			float maxOffset = (Math.abs(recentSlot(count - 1)) * STEP3_DEGREES);
			if ((radius * (float) Math.sin(Math.toRadians(maxOffset))) <= room) {
				break;
			}
			count--;
		}
		return count;
	}

	private float angleOfRing3(int index) {
		float offset = (recentSlot(index) * STEP3_DEGREES);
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

	private long profileFrames;
	private long profileDrawNanos;
	private long profileWorstNanos;
	private long profileLastFrameNanos;
	private long profileIntervalNanos;
	private long profileIntervalFrames;

	@Override
	protected void onDraw(Canvas canvas) {
		long profileEntry = (PROFILE ? System.nanoTime() : 0L);
		this.drawMenu(canvas);
		if (PROFILE) {
			long now = System.nanoTime();
			long draw = (now - profileEntry);
			this.profileDrawNanos += draw;
			this.profileWorstNanos = Math.max(this.profileWorstNanos, draw);
			// Bo qua khoang NGHI giua hai dot ve: view nay chi ve khi co viec,
			// cong ca luc nam yen vao thi con so khong noi gi ve do muot.
			long gap = (now - this.profileLastFrameNanos);
			if (this.profileLastFrameNanos != 0L && gap < 100_000_000L) {
				this.profileIntervalNanos += gap;
				this.profileIntervalFrames++;
			}
			this.profileLastFrameNanos = now;
			this.profileFrames++;
			if (this.profileFrames >= PROFILE_EVERY) {
				android.util.Log.d("TGRadialPerf", "ve TB "
						+ (this.profileDrawNanos / this.profileFrames / 1000L) + "us, xau nhat "
						+ (this.profileWorstNanos / 1000L) + "us, khoang cach khung TB "
						+ (this.profileIntervalNanos / Math.max(this.profileIntervalFrames, 1) / 1000L)
						+ "us");
				this.profileFrames = 0;
				this.profileDrawNanos = 0L;
				this.profileWorstNanos = 0L;
				this.profileIntervalNanos = 0L;
				this.profileIntervalFrames = 0L;
			}
		}
	}

	private void drawMenu(Canvas canvas) {
		this.updateGestureExclusion();
		float handle = this.dp(HANDLE_DP);
		float cx = this.centerX();
		float cy = this.centerY();
		float progress = this.openProgress;

		boolean idle = this.isIdle();
		int plateAlpha = Math.round((idle ? 150 : 240) + ((255 - (idle ? 150 : 240)) * progress));

		// Mau nua tron: luc dong thi be, luc no thi phinh ra lam tam vong.
		// Dat lai mau bong: drawItem co doi no de lam mo dan theo tung mon.
		this.shadowPaint.setColor(Color.argb(46, 0, 0, 0));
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

		// Cung nen mo, cho mat thay vong tron la mot khoi. Tu day tro xuong moi
		// thu deu nhan them idleAlpha: lau khong dung toi thi CA VONG mo bot cho
		// doc duoc ban nhac ben duoi, nhung MAU o tren van ro nguyen de con tim
		// ra cho ma cham.
		float dim = this.idleAlpha;
		float ring = (this.dp(RING_DP) * progress);
		this.arcPaint.setColor(Color.argb(Math.round(38 * progress * dim), 20, 40, 80));
		this.arcPaint.setStrokeWidth(this.dp(ITEM_DP) * 2.5f * progress);
		this.arcRect.set(cx - ring, cy - ring, cx + ring, cy + ring);
		float sweepStart = (this.sideLeft ? -90f : 90f);
		canvas.drawArc(this.arcRect, sweepStart, 180f, false, this.arcPaint);

		if (this.ring2Progress > 0.001f && this.isRing3Enabled()) {
			float ring3 = (this.dp(RING3_DP) * progress);
			int shown = this.visibleRecentCount();
			for (int i = 0; i < shown; i++) {
				this.drawItem(canvas, this.angleOfRing3(i), ring3,
						this.dp(ITEM3_DP) * this.ring2Progress, this.recentKinds[i],
						(this.highlightRing == 3 && this.highlightIndex == i),
						this.isActive(this.recentKinds[i]), (progress * this.ring2Progress), dim);
			}
		}

		if (this.ring2Progress > 0.001f) {
			float ring2 = (this.dp(RING2_DP) * progress);
			for (int i = 0; i < RING2.length; i++) {
				this.drawItem(canvas, this.angleOfRing2(i), ring2,
						this.dp(ITEM2_DP) * this.ring2Progress, RING2[i],
						(this.highlightRing == 2 && this.highlightIndex == i),
						this.isActive(RING2[i]), (progress * this.ring2Progress), dim);
			}
		}

		int apex = this.apexIndex();
		for (int i = 0; i < RING1.length; i++) {
			float vis = visibility(this.itemOffset(i));
			if (vis <= 0.01f) {
				// Da xoay ra ngoai nua hinh tron -> khong ve. Day la cho giu
				// rang buoc "khung nhin van chi la nua hinh tron".
				continue;
			}
			int kind = RING1[i];
			boolean active = this.isActive(kind);
			// Mon cang ra xa dinh cung cang nho lai: mat doc ra do sau cua mot
			// bang chuyen dang xoay, thay vi mot day nut phang.
			float scale = (0.84f + (0.16f * vis)) + ((i == apex) ? 0.10f : 0f);
			this.drawItem(canvas, this.angleOf(i), ring, this.dp(ITEM_DP) * scale, kind,
					(this.highlightRing == 1 && this.highlightIndex == i), active,
					progress, (vis * dim));
		}
		this.drawApexMarker(canvas, progress, dim);
	}

	/**
	 * Dau chi vao dinh cung.
	 *
	 * Khong co no thi "van vong de chon" khong co nghia: khong gi noi cho nguoi
	 * dung biet o nao la o dang chon, va num van tro lai thanh mot day nut.
	 */
	private void drawApexMarker(Canvas canvas, float progress, float dim) {
		float radius = ((this.dp(RING_DP) * progress) - (this.dp(ITEM_DP) * 1.75f));
		if (radius <= this.dp(HANDLE_DP)) {
			return;
		}
		float x = this.xAt(this.apexDegrees(), radius);
		float y = this.yAt(this.apexDegrees(), radius);
		float size = (this.dp(7f) * progress);
		float dir = (this.sideLeft ? 1f : -1f);
		this.arcPaint.setColor(Color.argb(Math.round(230 * progress * dim), 28, 94, 180));
		this.arcPaint.setStrokeWidth(this.dp(2.6f));
		canvas.drawLine(x, y - size, x + (dir * size), y, this.arcPaint);
		canvas.drawLine(x + (dir * size), y, x, y + size, this.arcPaint);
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
			int kind, boolean highlighted, boolean active, float progress, float visAlpha) {
		float x = this.xAt(degrees, radius);
		float y = this.yAt(degrees, radius);
		float scale = (highlighted ? 1.18f : 1f);
		float r = (itemRadius * scale * progress);
		int alpha = Math.round(255 * progress * visAlpha);

		this.shadowPaint.setColor(Color.argb(Math.round(46 * progress * visAlpha), 0, 0, 0));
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

		int ink = (active ? Color.argb(alpha, 255, 255, 255) : Color.argb(alpha, 26, 30, 38));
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
			// Danh thuc TRUOC khi phan loai cu cham: ke ca cu cham roi xuong ban
			// nhac cung co nghia la nguoi dung dang lam viec, vong phai ro lai.
			this.wakeUp();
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
			this.rotating = false;
			this.carriedKind = 0;
			this.carriedLocked = false;
			this.carriedDistance = 0f;
			this.openLatchedOnDown = this.openLatched;
			// Nhan xuong tren chinh VONG (khong phai tren mau) thi cu cham nay
			// co the la mot cu van vong.
			this.rotateCandidate = (this.openProgress > 0.5f
					&& Math.hypot(x - this.centerX(), y - this.centerY()) > this.handleReach());
			this.rotationVelocity = 0f;
			this.downOffsetDegrees = this.offsetDegreesAt(x, y);
			this.downDistance = (float) Math.hypot(x - this.centerX(), y - this.centerY());
			this.lastDragOffset = this.downOffsetDegrees;
			this.lastDragTime = System.nanoTime();
			this.cancel(this.rotateAnimator);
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
			this.scheduleIdleDim();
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
			if (this.rotating) {
				this.settleRotation();
			}
			this.gestureOwned = false;
			this.draggingNote = false;
			this.rotating = false;
			this.rotateCandidate = false;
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

	/**
	 * Ban kinh ngoai cung con thuoc ve vong, luc dang mo.
	 *
	 * Phai tinh theo vong NGOAI CUNG dang hien. Truoc day no la
	 * {@code RING_DP + ITEM_DP*2} = 178dp, NHO HON ca ban kinh vong 2 (190dp):
	 * cham vao mot mon cua vong 2 bi coi la "cham ra ngoai vong" nen vong dong
	 * lai va cu cham roi xuong ban nhac - ba mon dau lang / cham doi / dau noi
	 * khong cham duoc. Loi nay cung chi lo ra khi vong 2 hien thuong truc.
	 */
	private float outerReach() {
		if (this.ring2Progress > 0.5f) {
			if (this.isRing3Enabled()) {
				return (this.dp(RING3_DP) + (this.dp(ITEM3_DP) * 1.8f));
			}
			return (this.dp(RING2_DP) + (this.dp(ITEM2_DP) * 1.8f));
		}
		return (this.dp(RING_DP) + (this.dp(ITEM_DP) * 1.8f));
	}

	/** Cu cham nay co phai cho cua vong khong. */
	private boolean isInsideReach(float x, float y) {
		float dx = (x - this.centerX());
		float dy = (y - this.centerY());
		float distance = (float) Math.hypot(dx, dy);
		if (this.openProgress > 0.5f) {
			return (distance <= this.outerReach());
		}
		// Luc dong: chi mau nua tron, noi them mot chut cho de cham.
		return (distance <= this.handleReach());
	}

	/**
	 * Danh thuc vong (ro lai ngay) va hen gio mo dan neu khong dung toi nua.
	 * Goi o MOI cu cham, ke ca cu cham khong phai cua minh.
	 */
	private void wakeUp() {
		this.handler.removeCallbacks(this.idleDimRunnable);
		if (this.idleAlpha < 0.999f) {
			this.animateIdleAlpha(1f, IDLE_WAKE_MS);
		}
	}

	private void scheduleIdleDim() {
		this.handler.removeCallbacks(this.idleDimRunnable);
		if (this.openLatched) {
			this.handler.postDelayed(this.idleDimRunnable, IDLE_DIM_DELAY_MS);
		}
	}

	private void animateIdleAlpha(float target, int duration) {
		if (Math.abs(this.idleAlpha - target) < 0.001f) {
			return;
		}
		this.cancel(this.idleAnimator);
		this.idleAnimator = ValueAnimator.ofFloat(this.idleAlpha, target);
		this.idleAnimator.setDuration(duration);
		this.idleAnimator.setInterpolator(new DecelerateInterpolator());
		this.idleAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
			public void onAnimationUpdate(ValueAnimator animation) {
				idleAlpha = ((Float) animation.getAnimatedValue()).floatValue();
				invalidate();
			}
		});
		this.idleAnimator.start();
	}

	/** Dong han: bo chot mo, thu vong lai, bo mon dang tro toi. */
	private void closeMenu() {
		this.handler.removeCallbacks(this.idleDimRunnable);
		this.idleAlpha = 1f;
		this.openLatched = false;
		this.highlightRing = -1;
		this.highlightIndex = -1;
		this.setOpen(false);
	}

	/**
	 * Mo va O YEN.
	 *
	 * Hien luon ca vong 2: khi da chot mo thi nguoi dung dang o trong bang
	 * chon, giau mot vong sau cu GIU LAU la giau mot nua chuc nang sau mot cu
	 * chi khong co gi goi y - dung cai bay da lam ho khong tim ra cach dung.
	 * Loi "giu roi truot" van hien vong 2 bang cu giu lau nhu cu.
	 */
	private void latchOpen() {
		this.openLatched = true;
		this.setOpen(true);
		this.setRing2Shown(true);
		this.scheduleIdleDim();
	}

	// ------------------------------------------------------------- van vong

	private static float normalizeDegrees(float value) {
		float v = value;
		while (v > 180f) {
			v -= 360f;
		}
		while (v <= -180f) {
			v += 360f;
		}
		return v;
	}

	/**
	 * Goc cua diem cham, do TU DINH CUNG, dau duong cung chieu voi ringRotation.
	 * Doi dau theo mep de keo len/xuong luon cho ra cung mot chieu quay o ca hai
	 * ben - khong bat nguoi dung hoc lai khi doi mep.
	 */
	private float offsetDegreesAt(float x, float y) {
		float angle = (float) Math.toDegrees(Math.atan2(y - this.centerY(), x - this.centerX()));
		float offset = (this.sideLeft ? (angle - this.apexDegrees()) : (this.apexDegrees() - angle));
		return normalizeDegrees(offset);
	}

	/** Keo ngon tay doc theo cung -> vong xoay theo, HAI CHIEU. */
	private void dragRotate(float x, float y) {
		float offset = this.offsetDegreesAt(x, y);
		float delta = normalizeDegrees(offset - this.lastDragOffset);
		long now = System.nanoTime();
		float seconds = Math.max((now - this.lastDragTime) / 1_000_000_000f, 0.001f);
		// Van toc lam tron nhe: mot khung hinh le co the cho ra con so vo ly, va
		// quan tinh tinh tu con so do thi vong bay vut di.
		this.rotationVelocity = ((this.rotationVelocity * 0.4f) + ((delta / seconds) * 0.6f));
		this.lastDragOffset = offset;
		this.lastDragTime = now;

		this.ringRotation = this.rubberBand(this.ringRotation + delta);
		this.commitApex();
		this.invalidate();
	}

	/**
	 * Keo qua gioi han thi can lai 0.35 lan roi bat ve - de nguoi dung CAM THAY
	 * da het danh sach, thay vi tuong may dung.
	 */
	private float rubberBand(float rotation) {
		float limit = rotationLimit();
		float maxOver = (STEP_DEGREES * 0.8f);
		if (rotation > limit) {
			return (limit + Math.min((rotation - limit) * 0.35f, maxOver));
		}
		if (rotation < -limit) {
			return (-limit - Math.min((-limit - rotation) * 0.35f, maxOver));
		}
		return rotation;
	}

	/**
	 * Nha tay: vong troi tiep theo quan tinh roi BAM NAC - dung dung vao mot
	 * mon, khong dung lung chung giua hai mon.
	 *
	 * Cach tinh: lay van toc nhan {@link #FLING_COAST_SECONDS} de doan cho ngon
	 * tay "muon" dua vong toi, roi lam tron ve nac gan nhat. Mot animator duy
	 * nhat chay het doan do - re hon mo phong ma sat tung khung hinh, va vi van
	 * la noi suy theo thoi gian nen van muot.
	 */
	private void settleRotation() {
		float predicted = (this.ringRotation + (this.rotationVelocity * FLING_COAST_SECONDS));
		int index = Math.round(ringCenter() - (predicted / STEP_DEGREES));
		index = Math.max(0, Math.min(index, RING1.length - 1));
		this.rotationVelocity = 0f;
		this.animateRotationTo(this.rotationForIndex(index));
	}

	/** Mon dang o dinh cung TRO THANH mon dang chon. */
	private void commitApex() {
		int kind = RING1[this.apexIndex()];
		if (kind > 0 && kind != this.selectedDuration) {
			this.selectedDuration = kind;
		}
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

		// Keo RA NGOAI (theo ban kinh) hay di DOC THEO CUNG (tiep tuyen)? Hai cu
		// chi deu bat dau bang "ngon tay roi khoi mon", chi khac huong. Thieu
		// phep so nay thi cu xoay nuot mat cu keo not.
		float tangential = Math.abs(normalizeDegrees(
				this.offsetDegreesAt(x, y) - this.downOffsetDegrees))
				* (float) Math.toRadians(1d) * this.dp(RING_DP);
		float radial = Math.abs(distance - this.downDistance);

		if (this.rotating) {
			this.dragRotate(x, y);
			return;
		}

		// Keo mon DANG CAM ra khoi ray cua no -> chen not vao ban nhac.
		//
		// Do bang "da roi khoi ray cua CHINH MON DO bao xa", khong do bang mot
		// ban kinh cung: ban kinh cung thi mon cua vong 2 (190dp) nam ngoai
		// nguong cua vong 1 (175dp), keo tu vong 2 se khong bao gio chay.
		float outward = (distance - this.carriedDistance);
		if (this.carriedKind != 0 && outward > (this.dp(ITEM_DP) * 1.0f)) {
			// Vua roi khoi ray: khoa mon lai, dung de vong ngoai cuop mat.
			this.carriedLocked = true;
		}
		if (!this.rotating && this.carriedKind != 0
				&& outward > (this.dp(ITEM_DP) * 1.6f) && radial > tangential) {
			if (this.beginNoteDrag(this.carriedKind)) {
				this.forwardToDrag(event, x, y);
				return;
			}
			// Dau noi khong keo ra duoc - bo cam de khoi thu lai moi khung hinh.
			this.carriedKind = 0;
		}

		if (this.rotateCandidate && Math.hypot(dx, dy) > slop && tangential >= radial) {
			this.rotating = true;
			this.handler.removeCallbacks(this.longPressRunnable);
			this.highlightRing = -1;
			this.highlightIndex = -1;
			this.lastDragOffset = this.offsetDegreesAt(x, y);
			this.lastDragTime = System.nanoTime();
			this.dragRotate(x, y);
			return;
		}

		this.updateHighlight(x, y, distance);
	}

	private void updateHighlight(float x, float y, float distance) {
		int ring = -1;
		int index = -1;
		float best = Float.MAX_VALUE;

		if (this.ring2Progress > 0.5f && this.isRing3Enabled()) {
			int shown = this.visibleRecentCount();
			for (int i = 0; i < shown; i++) {
				float d = (float) Math.hypot(x - this.xAt(this.angleOfRing3(i), this.dp(RING3_DP)),
						y - this.yAt(this.angleOfRing3(i), this.dp(RING3_DP)));
				if (d < best && d < (this.dp(ITEM3_DP) * 2f)) {
					best = d;
					ring = 3;
					index = i;
				}
			}
		}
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
			if (visibility(this.itemOffset(i)) <= 0.35f) {
				// Mon dang mo gan nhu an thi KHONG duoc chon: nguoi dung khong
				// thay ro no, cham trung la mot tai nan.
				continue;
			}
			float d = (float) Math.hypot(x - this.xAt(this.angleOf(i), this.dp(RING_DP)),
					y - this.yAt(this.angleOf(i), this.dp(RING_DP)));
			if (d < best && d < (this.dp(ITEM_DP) * 2f)) {
				best = d;
				ring = 1;
				index = i;
			}
		}
		if (this.carriedLocked) {
			// Da khoa mon dang cam: dung doi o sang nua, neu khong mat se thay
			// mon khac sang len trong khi tay dang cam mon nay.
			return;
		}
		if (ring != this.highlightRing || index != this.highlightIndex) {
			this.highlightRing = ring;
			this.highlightIndex = index;
			if (index >= 0) {
				this.handler.removeCallbacks(this.longPressRunnable);
			}
			this.invalidate();
		}
		if (index >= 0) {
			// Cam mon nay len, va ghi lai ban kinh cua ray no dang nam: do la
			// moc de biet ngon tay da keo no RA KHOI ray bao xa.
			this.carriedKind = this.itemKind(ring, index);
			this.carriedDistance = this.dp(this.ringRadiusDp(ring));
		}
	}

	private void onUp(MotionEvent event, float x, float y) {
		this.handler.removeCallbacks(this.longPressRunnable);
		this.gestureOwned = false;
		this.rotateCandidate = false;

		if (this.rotating) {
			// Van vong xong: troi tiep theo quan tinh roi bam nac. KHONG dong
			// vong - van vong la de TIM, nguoi dung chua chon xong.
			this.rotating = false;
			this.settleRotation();
			this.openLatched = true;
			return;
		}
		if (this.draggingNote) {
			this.forwardToDrag(event, x, y);
			this.getDragController().endDrag();
			this.draggingNote = false;
			this.carriedKind = 0;
			this.carriedLocked = false;
			// Soan nhac la keo lien tuc hang chuc lan. Dong vong sau moi lan
			// tha la bat nguoi dung mo lai hang chuc lan - dung cai chu du an
			// keu. Neu dang chot mo thi MO LAI NGAY.
			if (this.openLatched) {
				this.setOpen(true);
				this.setRing2Shown(true);
				this.scheduleIdleDim();
			} else {
				this.closeMenu();
			}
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
			int kind = this.itemKind(this.highlightRing, this.highlightIndex);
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
		this.pushRecent(kind);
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
		this.pushRecent(kind);
		controller.startDrag(duration, dragDotted, dragRest);
		this.draggingNote = true;
		this.highlightRing = -1;
		this.highlightIndex = -1;
		// Thu vong lai TRONG LUC keo de nguoi dung nhin ro cho minh dang tha,
		// nhung KHONG bo trang thai chot mo: tha xong no se tu no ra lai.
		this.setOpen(false);
		this.setRing2Shown(false);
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
		this.animateRotationTo(this.targetRotation());
	}

	/**
	 * Xoay toi mot goc cu the, co noi suy theo thoi gian.
	 *
	 * Thoi luong tinh theo quang duong chu khong cung {@link #ROTATE_MS}: bam
	 * nac mot nac thi phai nhanh, con troi theo quan tinh qua nhieu mon thi phai
	 * du cham de mat theo kip, neu khong no chi la mot cu nhay.
	 */
	private void animateRotationTo(float target) {
		float delta = Math.abs(target - this.ringRotation);
		this.cancel(this.rotateAnimator);
		if (delta < 0.05f) {
			this.ringRotation = target;
			this.commitApex();
			this.saveState();
			this.invalidate();
			return;
		}
		int duration = (int) Math.max(150f, Math.min((140f + (delta * 4.5f)), 520f));
		this.rotateAnimator = ValueAnimator.ofFloat(this.ringRotation, target);
		this.rotateAnimator.setDuration(duration);
		this.rotateAnimator.setInterpolator(new DecelerateInterpolator(1.7f));
		this.rotateAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
			public void onAnimationUpdate(ValueAnimator animation) {
				ringRotation = ((Float) animation.getAnimatedValue()).floatValue();
				commitApex();
				invalidate();
			}
		});
		this.rotateAnimator.addListener(new android.animation.AnimatorListenerAdapter() {
			@Override
			public void onAnimationEnd(android.animation.Animator animation) {
				commitApex();
				saveState();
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
