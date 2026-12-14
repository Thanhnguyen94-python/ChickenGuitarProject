package app.chickenguitar.android.view.play;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;

import app.chickenguitar.android.R;
import app.chickenguitar.android.action.impl.transport.TGTransportLoopUtil;
import app.chickenguitar.android.action.impl.transport.TGTransportPlayAction;
import app.chickenguitar.android.action.impl.transport.TGTransportSetLoopEHeaderAction;
import app.chickenguitar.android.action.impl.transport.TGTransportSetLoopSHeaderAction;
import app.chickenguitar.android.action.impl.transport.TGTransportStopAction;
import app.chickenguitar.android.application.TGApplicationUtil;
import app.chickenguitar.android.mode.TGAppMode;
import app.chickenguitar.android.mode.TGModeListener;
import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.transport.TGTransportMetronomeAction;
import app.chickenguitar.android.transport.TGTransport;
import app.chickenguitar.android.view.dialog.viewoptions.TGViewOptionsPrefs;
import app.chickenguitar.android.view.tablature.TGSongView;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.player.base.MidiPlayerMode;
import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.song.models.TGTimeSignature;
import app.chickenguitar.util.TGContext;

/**
 * Ban dieu khien cua che do Phat (T24b). Chi song o che do Phat.
 *
 * <h3>Vi sao can mot ban rieng chu khong dung thanh cong cu san co</h3>
 * O che do Phat nguoi dung DANG CAM DAN. Nut phat hien nay la mot icon 40dp lan
 * giua 17 icon khac cung co tren thanh cong cu - voi mot tay dang giu can dan thi
 * do la vung cham khong bam trung. Ba nut o day 56-76dp, cach nhau 14dp, nam o
 * day man hinh (gan nguoi nhat) va o GIUA (voi duoc bang ca hai tay).
 *
 * <h3>Dong chu khoa noi ro man hinh dang khoa</h3>
 * Luat cua T24: che do tat bot chuc nang thi phai NOI TREN MAN HINH, khong duoc
 * noi bang toast troi qua. Nen dong chu khoa nam ngay tren cac nut va o lai suot
 * thoi gian o che do Phat. Cham vao ban nhac thi dong do SANG LEN (xem
 * {@link #pulseLock()}) - nguoi dung thay ngay cau tra loi nam o dau, khong phai
 * doan xem app co hong khong.
 */
public class TGPlayDeckView extends View implements TGModeListener {

	private static final int COLOR_BACKGROUND = 0xF21C2024;
	private static final int COLOR_ACCENT = 0xFF66BB6A;
	private static final int COLOR_LOCK = 0xFFBFC8CF;
	private static final int COLOR_GLYPH = 0xFF10161A;
	private static final int COLOR_GLYPH_SECONDARY = 0xFFE6EDF2;

	/** Mot nhip sang len khi nguoi dung cham vao ban nhac da khoa. */
	private static final int PULSE_MS = 260;
	/** Vao/ra che do Phat: truot len/xuong thay vi hien ra dot ngot. */
	private static final int SLIDE_MS = 260;
	/** Nhip hoi "dang phat hay khong" de doi hinh nut phat sang tam dung. */
	private static final long POLL_MS = 200L;

	private static final int BTN_LOOP_A = 0;
	private static final int BTN_STOP = 1;
	private static final int BTN_PLAY = 2;
	private static final int BTN_LOOP_B = 3;
	private static final int BTN_METRONOME = 4;
	private static final int BTN_COUNT = 5;

	/** Toc do tap: cham nhat 25%, nhanh nhat 200%, buoc 5%. */
	private static final int SPEED_MIN = 25;
	private static final int SPEED_MAX = 200;
	private static final int SPEED_STEP = 5;

	/** Dang keo dau nao cua thanh truot doan lap. */
	private static final int HANDLE_NONE = 0;
	private static final int HANDLE_A = 1;
	private static final int HANDLE_B = 2;

	/**
	 * Nhich bang nut − / + lam doi chuoi MIDI, ma doi chuoi la tam dung roi phat
	 * lai. Bam lien 5 cai thi gom thanh MOT lan ap, khong phai 5 lan dut quang.
	 */
	private static final long NUDGE_COMMIT_MS = 350L;

	/**
	 * T88 - nho trang thai gap qua cac lan mo app. Dung CHUNG kho cua
	 * {@link TGViewOptionsPrefs} ("app_prefs"), khong tao co che luu thu hai:
	 * y nhu cua so soan nhac lam voi "compose_window_collapsed" (T79).
	 */
	private static final String KEY_COLLAPSED = "play_deck_collapsed";

	/** T88 - duong kinh dia nhac luc gap. */
	private static final int COLLAPSED_SIZE_DP = 56;
	/**
	 * Ca o view luc gap, RONG HON cai dia.
	 *
	 * <p>Vong "tho" lan ra toi 1.45 lan ban kinh dia (= 40.6dp). View cua
	 * Android bi cat dung theo be rong/cao cua chinh no, nen neu do view dung
	 * 56dp thi vong tho bi CAT mot vanh im lang - khong loi, khong log, chi
	 * nhin ky moi thay no vuong. Nen do 84dp va ve dia 56dp vao GIUA: phan
	 * con lai la le trong suot danh cho vong tho.
	 */
	private static final int COLLAPSED_BOX_DP = 84;

	/** Vach tay cam: hinh ve 32x4dp, nhung vung cham rong 56dp (xem isInGrip). */
	private static final int GRIP_BAR_WIDTH_DP = 32;
	private static final int GRIP_BAR_HEIGHT_DP = 4;
	private static final int GRIP_TOUCH_WIDTH_DP = 56;

	/** Mot vong ranh dia quay het mot vong trong bao lau. */
	private static final long GROOVE_SPIN_MS = 3400L;
	/** Chu ky dap bi kep trong khoang nay: nhanh hon thi nhay, cham hon thi nhu treo. */
	private static final long BEAT_MIN_MS = 200L;
	/**
	 * T126b: 3000 chu KHONG phai 2000. Tran nay sinh ra de dia khong trong nhu
	 * dang treo, nhung dap SAI NHIP con te hon dap cham - nguoi ta nhin dia de
	 * dem phach, dap lech la dem lech. Ma o nhip ghep nhan chu ky mot phach len
	 * 1.5 lan (6/8 dap theo dotted-quarter) con nhip cat nhan len 2 lan (2/2 dap
	 * theo not trang), nen cai tran nao cung keo HAI loai nhip do vao vung sai
	 * nhip som hon 4/4. O 2000ms, 2/2 cham tran ngay tu tempo not den 60 o toc do
	 * 100% - toc do cuc thuong. O 3000ms thi 2/2 phai xuong tempo <= 40 va 6/8
	 * phai xuong bpm hieu dung <= 30 (dotted-quarter = 20) moi cham, deu la
	 * ngoai vung ai do choi that.
	 */
	private static final long BEAT_MAX_MS = 3000L;
	/** Phan dau chu ky danh cho cu phong: 18%, phan con lai dung yen. */
	private static final float BEAT_ATTACK = 0.18f;
	private static final float BEAT_SCALE = 0.085f;

	private Paint backgroundPaint;
	private Paint buttonPaint;
	private Paint glyphPaint;
	private Paint textPaint;
	private RectF rect;
	private Path path;
	/** T88 - net ranh dia (net dut). Rieng mot Paint vi no giu DashPathEffect. */
	private Paint groovePaint;
	private Path groovePath;

	private float pulse;
	private ValueAnimator pulseAnimator;
	private ValueAnimator slideAnimator;

	private boolean playing;
	private boolean metronome;
	private int pressedButton = -1;
	/** T87b: ngon tay dang de tren hang khoa (chi de ve phan hoi cham). */
	private boolean lockPressed;

	/** T31: trang thai cua hang toc do + hang doan lap. */
	private int speedPercent = 100;
	private boolean speedDragging;
	private int songTempo = 120;
	private int focusMeasure = 1;
	private int loopStart = -1;
	private int loopEnd = -1;

	/** T31b: hang thanh truot hai dau tren truc o nhip cua ca bai. */
	private int measureCount = 1;
	private int dragHandle = HANDLE_NONE;
	/** Dau dang duoc chu y - hai nut − / + nhich chinh dau nay. */
	private int activeHandle = HANDLE_A;
	private int pressedNudge = 0;
	/** Da nhich nhung chua ap vao trinh phat (dang gom cac cu bam lien tiep). */
	private boolean loopCommitPending;

	/** Co the bi thu nho de vua man hinh hep (xem onMeasure). */
	private float metricScale = 1f;

	/** T88 - dang gap thanh dia nhac 56dp hay dang mo day du. */
	private boolean collapsed;
	/** Ngon tay dang de tren vach tay cam (chi de ve phan hoi cham). */
	private boolean gripPressed;
	/** Ngon tay dang de tren dia nhac luc gap. */
	private boolean collapsedPressed;
	/**
	 * Vong lap khung hinh cua nhip dap. CHI de xin khung hinh - pha cua nhip
	 * tinh tu dong ho ({@link #beatPhase}), khong tinh tu gia tri cua animator.
	 *
	 * <p>Vi sao: he so hoat anh cua may (Animator duration scale) NHAN vao
	 * {@code setDuration}. Neu lay pha tu animator thi may dat he so 0.5 se dap
	 * nhanh gap doi bai hat - sai nhip ma khong ai thay vi sao. Lay pha tu
	 * {@code uptimeMillis} thi chu ky luon dung tempo that, he so chi doi so
	 * khung hinh ve ra.
	 */
	private ValueAnimator beatAnimator;
	/** Chu ky dap dang chay (ms). Doi tempo/toc do/o nhip thi dat lai moc. */
	private long beatPeriodMs;
	private long beatAnchorMs;
	/**
	 * T126: do dai MOT PHACH cua o nhip dang tro, do bang don vi "not den".
	 *
	 * <p>Tempo trong ban nhac la so NOT DEN moi phut, nhung dia phai dap theo
	 * PHACH chu khong phai theo not den. Hai cai do chi trung nhau o nhip co mau
	 * so 4 (4/4, 3/4, 2/4...). Nhip ghep 6/8 co cam giac nhac la 2 phach, moi
	 * phach mot not den co cham doi = 1.5 not den; nhip cat 2/2 co 2 phach, moi
	 * phach mot not trang = 2.0 not den.
	 *
	 * <p>Du phong 4/4 (= 1.0) cho ban nhac moi hoac ban nhac doc loi.
	 */
	private float beatInQuarters = 1f;

	private final Runnable commitLoopTask = new Runnable() {
		public void run() {
			TGPlayDeckView.this.commitLoop();
		}
	};

	private final Handler handler = new Handler(Looper.getMainLooper());
	private final Runnable poll = new Runnable() {
		public void run() {
			TGPlayDeckView.this.refreshState();
			TGPlayDeckView.this.handler.postDelayed(this, POLL_MS);
		}
	};

	public TGPlayDeckView(Context context) {
		super(context);
		this.init();
	}

	public TGPlayDeckView(Context context, AttributeSet attrs) {
		super(context, attrs);
		this.init();
	}

	private void init() {
		this.backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
		this.backgroundPaint.setColor(COLOR_BACKGROUND);

		this.buttonPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

		this.glyphPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

		this.textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
		this.textPaint.setTextAlign(Paint.Align.LEFT);
		this.textPaint.setTextSize(this.dp(12.5f));

		this.rect = new RectF();
		this.path = new Path();

		// T88: ve net dut bang Path (addCircle) chu khong bang drawCircle - hieu
		// ung net dut tren drawCircle khong duoc bao dam o moi trinh ve.
		this.groovePath = new Path();
		this.groovePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
		this.groovePaint.setStyle(Paint.Style.STROKE);
		this.groovePaint.setColor(0x55FFFFFF);
		this.groovePaint.setPathEffect(new DashPathEffect(
				new float[] { this.dp(5f), this.dp(4f) }, 0f));

		this.collapsed = TGViewOptionsPrefs.getBoolean(this.getContext(), KEY_COLLAPSED, false);

		this.setVisibility(GONE);
		// Do bong bang elevation (GPU). setShadowLayer bat ve bang CPU - dat hon
		// ma nhin khong khac gi o kich thuoc nay.
		this.setElevation(this.dp(10f));
		this.setOutlineProvider(new ViewOutlineProvider() {
			public void getOutline(View view, Outline outline) {
				// T88: luc gap, bong phai la bong cua HINH TRON 56dp o giua o view 84dp.
				// De nguyen roundRect ca o view thi bong ra hinh vuong quanh cai tron.
				if( TGPlayDeckView.this.collapsed ) {
					float r = (TGPlayDeckView.this.dp(COLLAPSED_SIZE_DP) / 2f);
					float cx = (view.getWidth() / 2f);
					float cy = (view.getHeight() / 2f);
					outline.setOval(Math.round(cx - r), Math.round(cy - r),
							Math.round(cx + r), Math.round(cy + r));
					return;
				}
				outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), Math.round(TGPlayDeckView.this.dp(26f)));
			}
		});
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		TGModeManager manager = this.findManager();
		if( manager != null ) {
			manager.addListener(this);
			this.applyMode(manager.getMode(), false);
		}
		// Dat nhan doc man hinh theo trang thai gap da nho tu lan truoc.
		this.setContentDescription(this.getResources().getString(this.collapsed
				? R.string.play_deck_expand : R.string.play_deck_collapse));
	}

	@Override
	protected void onDetachedFromWindow() {
		TGModeManager manager = this.findManager();
		if( manager != null ) {
			manager.removeListener(this);
		}
		this.handler.removeCallbacks(this.poll);
		this.handler.removeCallbacks(this.commitLoopTask);
		this.stop(this.pulseAnimator);
		this.stop(this.slideAnimator);
		this.stop(this.beatAnimator);
		this.beatAnimator = null;
		super.onDetachedFromWindow();
	}

	/**
	 * T31b: ban dieu khien TU THU NHO cho vua man hinh.
	 *
	 * <p>Be rong mong muon la ~388dp (nam nut + hai khoang le). Dien thoai hep
	 * nhat con ban la 360dp, nen ban day du se bi CAT MAT nut ngoai cung - va cat
	 * im lang, khong log gi. Thay vi viet hai bo kich thuoc cho hai co man hinh,
	 * tat ca kich thuoc deu di qua {@link #dp(float)} va {@code dp} nhan them mot
	 * he so thu nho. Han 48dp cua vung cham van giu duoc: nut be nhat 56dp co thu
	 * con ~50dp thi vung cham (cong 6dp moi ben) van vuot 48dp.
	 */
	@Override
	protected void onMeasure(int widthSpec, int heightSpec) {
		this.metricScale = 1f;
		// T88: gap lai thi khong co hang nao de do - ca ban la mot o vuong
		// 84dp chua cai dia 56dp. Khong ap he so thu nho: 84dp vua moi man hinh.
		if( this.collapsed ) {
			int size = Math.round(this.dp(COLLAPSED_BOX_DP));
			this.setMeasuredDimension(size, size);
			return;
		}
		// Da do that o 360dp: cha truyen AT_MOST 1080px, dung bang be rong man.
		// Van chan them bang be rong man hinh that, phong khi co duong nao do do
		// ban bang UNSPECIFIED - luc do getSize() vo nghia va ban se do ra rong
		// hon man roi bi cat im lang.
		float limit = this.getResources().getDisplayMetrics().widthPixels;
		if( MeasureSpec.getMode(widthSpec) != MeasureSpec.UNSPECIFIED ) {
			limit = Math.min(limit, MeasureSpec.getSize(widthSpec));
		}
		float available = (limit - this.dp(16f));
		float wanted = this.deckWidth();
		if( available > 0f && wanted > available ) {
			this.metricScale = (available / wanted);
		}
		this.setMeasuredDimension(Math.round(this.deckWidth()), Math.round(this.deckHeight()));
	}

	/**
	 * Be rong: du cho ba nut, VA du cho dong chu khoa. Khong lay rieng be rong
	 * cua nut - dong chu dai hon o vai ngon ngu va se bi cat cut (da dinh that o
	 * ban dau tien, tieng Viet dai hon tieng Anh).
	 */
	private float deckWidth() {
		this.syncTextSize();
		float buttons = (this.pad() * 2f) + this.mainButton() + (this.sideButton() * 4f) + (this.gap() * 4f);
		float text = (this.pad() * 2f) + this.lockRowWidth() + this.dp(120f);
		// T88: vach tay cam nam GIUA dai tren cung, giua dong chu khoa (ben trai)
		// va dong chu trang thai (ben phai). De no khong bao gio de len chu o bat
		// ky ngon ngu nao: do THAT ca hai ben, lay ben dai hon, cong khe 10dp va
		// nua be rong vung cham cua tay cam, roi nhan hai (vi tay cam can giua).
		// Khong doan bang mot con so cung - do la dung cai bay da lam
		// lockRowWidth() phai do CA HAI dong chu khoa.
		float grip = (this.pad() + Math.max(this.lockRowWidth(), this.statusWidth()) + this.dp(10f)
				+ (this.dp(GRIP_TOUCH_WIDTH_DP) / 2f)) * 2f;
		return Math.max(buttons, Math.max(text, grip));
	}

	/**
	 * T87b: do CA HAI dong chu (dang khoa / da mo khoa) va lay dong dai hon.
	 * Do mot dong roi bam mo khoa la dong kia dai ra va bi cat cut - dung loi ma
	 * logcat khong he bao.
	 */
	private float lockRowWidth() {
		float glyphSize = this.dp(7f);
		float locked = this.textPaint.measureText(this.getContext().getString(R.string.play_deck_lock_on));
		float unlocked = this.textPaint.measureText(this.getContext().getString(R.string.play_deck_lock_off));
		return (Math.max(locked, unlocked) + (glyphSize * 2f) + this.dp(8f));
	}

	/**
	 * T88 - be rong dong chu trang thai, do o truong hop DAI NHAT co the: moi
	 * so trong chuoi thay bang so o nhip cuoi bai (so lon nhat ma hai chuoi nay
	 * bao gio in ra). Do mot chuoi voi so hien tai la sai: dang o o nhip 9 thi
	 * do ra ngan, toi o nhip 128 thi chu dai ra va de len tay cam.
	 */
	private float statusWidth() {
		int widest = Math.max(1, this.measureCount);
		float playing = this.textPaint.measureText(
				this.getContext().getString(R.string.play_deck_playing_at, widest));
		float start = this.textPaint.measureText(
				this.getContext().getString(R.string.play_deck_start_at, widest));
		return Math.max(playing, start);
	}

	private float deckHeight() {
		return this.pad() + this.lockRowHeight() + this.dp(6f) + this.speedRowHeight()
				+ this.dp(6f) + this.loopRowHeight() + this.dp(6f) + this.mainButton() + this.pad();
	}

	/** Chu cung phai thu nho theo, neu khong no tran ra ngoai ban da thu nho. */
	private void syncTextSize() {
		this.textPaint.setTextSize(this.dp(12.5f));
	}

	/** Hang thanh truot toc do. */
	private float speedRowHeight() {
		return this.dp(34f);
	}

	private float speedRowTop() {
		return (this.pad() + this.lockRowHeight() + this.dp(6f));
	}

	/** Truc cua thanh truot, chua ke dau keo. */
	private float speedTrackLeft() {
		return (this.pad() + this.dp(6f));
	}

	private float speedTrackRight() {
		return (this.getWidth() - this.pad() - this.dp(92f));
	}

	private float speedTrackY() {
		return (this.speedRowTop() + (this.speedRowHeight() / 2f));
	}

	/** Hang doan lap: mot dong chu doc duoc + truc o nhip co hai dau keo. */
	private float loopRowTop() {
		return (this.speedRowTop() + this.speedRowHeight() + this.dp(6f));
	}

	private float loopRowHeight() {
		return (this.loopTextHeight() + this.loopTrackHeight());
	}

	private float loopTextHeight() {
		return this.dp(18f);
	}

	private float loopTrackHeight() {
		return this.dp(40f);
	}

	private float loopTrackCy() {
		return (this.loopRowTop() + this.loopTextHeight() + (this.loopTrackHeight() / 2f));
	}

	/** Ban kinh ve cua hai nut nhich − / +. Vung cham rong hon, xem findNudge. */
	private float nudgeRadius() {
		return this.dp(16f);
	}

	private float nudgeCx(int direction) {
		return (direction < 0
				? (this.pad() + this.nudgeRadius())
				: (this.getWidth() - this.pad() - this.nudgeRadius()));
	}

	private float loopTrackLeft() {
		return (this.nudgeCx(-1) + this.nudgeRadius() + this.dp(14f));
	}

	private float loopTrackRight() {
		return (this.nudgeCx(1) - this.nudgeRadius() - this.dp(14f));
	}

	private float pad() {
		return this.dp(16f);
	}

	private float gap() {
		return this.dp(14f);
	}

	/** Nut phat: to nhat vi dung nhieu nhat va vi dang cam dan thi kho bam. */
	private float mainButton() {
		return this.dp(76f);
	}

	private float sideButton() {
		return this.dp(56f);
	}

	/**
	 * T87b - 20dp -> 26dp. Hang khoa gio la mot NUT BAM, nen vung cham phai du
	 * 48dp (luat app-ui-touch). Vung cham la ca dai tu mep tren ban xuong het
	 * khoang trong truoc hang toc do: {@code pad(16) + 26 + khe(6) = 48dp}
	 * (xem {@link #isInLockRow}).
	 *
	 * <p>Chi KHOANG CHO cao len 6dp - hinh o khoa van {@code dp(7f)} va chu van
	 * 12.5dp, khong phong to mot net nao. Lam the vi phong hinh ve len cho du
	 * 48dp se bien dong thong tin nen thanh thu to nhat tren ban dieu khien.
	 *
	 * <p><b>Vung cham khong phu thuoc vao do dai cua chu.</b> Chu rut con
	 * "Khoá"/"Mở khoá" lam {@link #lockRowWidth()} ngan di, nhung chieu CAO
	 * va be rong vung cham (ca be ngang ban) khong doi - do la ly do 48dp duoc
	 * tinh bang chieu cao hang chu khong phai bang o chu nhat bao quanh chu.
	 */
	private float lockRowHeight() {
		return this.dp(26f);
	}

	private float buttonSize(int index) {
		return (index == BTN_PLAY ? this.mainButton() : this.sideButton());
	}

	private float buttonCenterX(int index) {
		// Can giua hang nut theo be rong THAT cua ban dieu khien: be rong co the
		// bi hang chu doan lap keo rong ra, luc do hang nut phai van o giua.
		float total = this.mainButton() + (this.sideButton() * 4f) + (this.gap() * 4f);
		float x = ((this.getWidth() - total) / 2f);
		for(int i = 0; i < index; i++) {
			x += this.buttonSize(i) + this.gap();
		}
		return (x + (this.buttonSize(index) / 2f));
	}

	private float buttonRadius(int index) {
		return (this.buttonSize(index) / 2f);
	}

	private float buttonCenterY() {
		return (this.loopRowTop() + this.loopRowHeight() + this.dp(6f) + (this.mainButton() / 2f));
	}

	@Override
	protected void onDraw(Canvas canvas) {
		float w = this.getWidth();
		float h = this.getHeight();

		if( this.collapsed ) {
			this.drawCollapsed(canvas, w, h);
			return;
		}

		this.syncTextSize();
		this.rect.set(0f, 0f, w, h);
		canvas.drawRoundRect(this.rect, this.dp(26f), this.dp(26f), this.backgroundPaint);

		this.drawLockRow(canvas, w);
		// Ve SAU hang khoa: vet nen phan hoi cham cua hang khoa phu ca be ngang
		// ban, ve tay cam truoc thi no bi vet do trum len.
		this.drawGrip(canvas, w);
		this.drawSpeedRow(canvas);
		this.drawLoopRow(canvas);

		float cy = this.buttonCenterY();
		for(int i = 0; i < BTN_COUNT; i++) {
			this.drawButton(canvas, i, cy);
		}
	}

	/**
	 * Hang toc do: thanh truot + so phan tram + NHIP THAT (so not den mot phut).
	 *
	 * <p>Vi sao la thanh truot chu khong phai o nhap so: nguoi dung dang om dan,
	 * mot tay, khong go so duoc. Va vi sao hien ca nhip that: "80%" khong noi
	 * duoc gi voi nguoi tap - ho tap theo so nhip tren may danh nhip.
	 */
	private void drawSpeedRow(Canvas canvas) {
		float left = this.speedTrackLeft();
		float right = this.speedTrackRight();
		float cy = this.speedTrackY();
		if( right <= left ) {
			return;
		}
		float ratio = ((float)(this.speedPercent - SPEED_MIN) / (float)(SPEED_MAX - SPEED_MIN));
		float knobX = (left + ((right - left) * ratio));

		this.buttonPaint.setStyle(Paint.Style.FILL);
		this.buttonPaint.setColor(0x552F3A42);
		this.rect.set(left, (cy - this.dp(3f)), right, (cy + this.dp(3f)));
		canvas.drawRoundRect(this.rect, this.dp(3f), this.dp(3f), this.buttonPaint);

		this.buttonPaint.setColor(COLOR_ACCENT);
		this.rect.set(left, (cy - this.dp(3f)), knobX, (cy + this.dp(3f)));
		canvas.drawRoundRect(this.rect, this.dp(3f), this.dp(3f), this.buttonPaint);
		// Dau keo to 13dp: vung cham that la ca hang cao 34dp (xem onTouchEvent),
		// nen khong can ve to bang 48dp moi bam trung.
		canvas.drawCircle(knobX, cy, this.dp(this.speedDragging ? 15f : 13f), this.buttonPaint);

		this.textPaint.setColor(COLOR_GLYPH_SECONDARY);
		this.textPaint.setTextAlign(Paint.Align.RIGHT);
		canvas.drawText(this.speedText(), (this.getWidth() - this.pad()), (cy + this.dp(4.5f)), this.textPaint);
		this.textPaint.setTextAlign(Paint.Align.LEFT);
	}

	private String speedText() {
		int bpm = Math.max(1, Math.round((this.songTempo * this.speedPercent) / 100f));
		return this.getContext().getString(R.string.play_deck_speed, this.speedPercent, bpm);
	}

	// ---------------------------------------------------------------- doan lap
	//
	// T31b. Chu du an bac cach dat doan lap chi bang hai nut A/B: "khong le toi
	// phai doi nhac phat den doan can lap toi moi bam A, B thi hoi lau va bat
	// tien". Dung - va lap luan cu cua T31 sai o cho KHI NAO: dat doan lap la
	// viec lam TRUOC khi phat, luc do nguoi dung chua om dan, mat con ranh nen
	// nham trung thoai mai. Lap luan "mat nhin ban nhac nen nham la hong" chi
	// dung trong luc DANG DANH - va do la luc A/B phuc vu.
	//
	// Nen GIU CA HAI, nhung chi mot trang thai: MidiPlayerMode.loopSHeader /
	// loopEHeader la nguon su that duy nhat. Thanh truot ghi vao do qua dung
	// TGTransportLoopUtil.armAndReapply ma hai action A/B dung. Keo thanh truot
	// thi A/B sang len theo; bam A/B thi dau keo nhay theo (vong hoi 200ms cua
	// refreshState doc lai tu mode). Khong co ban sao thu hai nao.

	/** Dau doan lap dang hien - chua dat thi coi la o nhip 1. */
	private int rangeStart() {
		int start = (this.loopStart > 0 ? this.loopStart : 1);
		return Math.max(1, Math.min(start, this.measureCount));
	}

	/** Cuoi doan lap dang hien - chua dat thi coi la o nhip cuoi bai. */
	private int rangeEnd() {
		int end = (this.loopEnd > 0 ? this.loopEnd : this.measureCount);
		return Math.max(this.rangeStart(), Math.min(end, this.measureCount));
	}

	private float measureX(int measure) {
		float left = this.loopTrackLeft();
		float right = this.loopTrackRight();
		if( this.measureCount <= 1 || right <= left ) {
			return left;
		}
		float ratio = ((measure - 1f) / (this.measureCount - 1f));
		return (left + ((right - left) * Math.max(0f, Math.min(1f, ratio))));
	}

	/**
	 * Toa do -> o nhip NGUYEN. Khong bao gio tra ve "giua hai o nhip": ranh gioi
	 * doan lap nam giua o nhip thi khong co nghia gi ca.
	 */
	private int measureAtX(float x) {
		float left = this.loopTrackLeft();
		float right = this.loopTrackRight();
		if( this.measureCount <= 1 || right <= left ) {
			return 1;
		}
		float ratio = Math.max(0f, Math.min(1f, ((x - left) / (right - left))));
		return (1 + Math.round(ratio * (this.measureCount - 1)));
	}

	/**
	 * Hang doan lap: dong chu doc duoc + truc o nhip hai dau + hai nut nhich.
	 *
	 * <p>Vi sao co hai nut − / +: bai 150 o nhip tren truc rong ~240dp la 1,6dp
	 * moi o - khong ngon tay nao bam trung mot o cu the. Chum ve o nhip nguyen
	 * va dong chu doc duoc giai quyet phan lon, nhung muon dung o nhip 73 thi
	 * van phai co duong nhich tung o mot. Hai nut do nhich DAU DANG DUOC CHU Y
	 * (dau vua cham vao gan nhat), nen khong can them bo chon dau nao.
	 */
	private void drawLoopRow(Canvas canvas) {
		float left = this.loopTrackLeft();
		float right = this.loopTrackRight();
		float cy = this.loopTrackCy();
		boolean on = this.isLoopOn();

		this.textPaint.setColor(on ? COLOR_ACCENT : COLOR_LOCK);
		this.textPaint.setTextAlign(Paint.Align.LEFT);
		canvas.drawText(this.loopText(), this.pad(),
				(this.loopRowTop() + this.loopTextHeight() - this.dp(4f)), this.textPaint);

		if( right <= left ) {
			return;
		}
		float ax = this.measureX(this.rangeStart());
		float bx = this.measureX(this.rangeEnd());

		this.buttonPaint.setStyle(Paint.Style.FILL);
		this.buttonPaint.setColor(0x552F3A42);
		this.rect.set(left, (cy - this.dp(3f)), right, (cy + this.dp(3f)));
		canvas.drawRoundRect(this.rect, this.dp(3f), this.dp(3f), this.buttonPaint);

		this.buttonPaint.setColor(on ? COLOR_ACCENT : 0x66FFFFFF);
		this.rect.set(Math.min(ax, bx), (cy - this.dp(3f)), Math.max(ax, bx), (cy + this.dp(3f)));
		canvas.drawRoundRect(this.rect, this.dp(3f), this.dp(3f), this.buttonPaint);

		this.drawLoopHandle(canvas, ax, cy, "A", (this.activeHandle == HANDLE_A), on);
		this.drawLoopHandle(canvas, bx, cy, "B", (this.activeHandle == HANDLE_B), on);

		this.drawNudge(canvas, -1, cy);
		this.drawNudge(canvas, 1, cy);
	}

	private void drawLoopHandle(Canvas canvas, float cx, float cy, String label, boolean active, boolean on) {
		float r = this.dp(active ? 15f : 13f);
		this.buttonPaint.setStyle(Paint.Style.FILL);
		this.buttonPaint.setColor(on ? COLOR_ACCENT : 0xFFB9C4CC);
		canvas.drawCircle(cx, cy, r, this.buttonPaint);
		if( active ) {
			this.buttonPaint.setStyle(Paint.Style.STROKE);
			this.buttonPaint.setStrokeWidth(this.dp(2f));
			this.buttonPaint.setColor(0xFFFFFFFF);
			canvas.drawCircle(cx, cy, (r + this.dp(3f)), this.buttonPaint);
		}
		// Chu A / B tren dau keo: noi thang no voi hai nut A/B o hang duoi, de
		// khong ai phai doan hai thu do co phai mot khong.
		this.textPaint.setColor(COLOR_GLYPH);
		this.textPaint.setTextAlign(Paint.Align.CENTER);
		this.textPaint.setTextSize(r * 1.05f);
		canvas.drawText(label, cx, (cy + (r * 0.37f)), this.textPaint);
		this.syncTextSize();
		this.textPaint.setTextAlign(Paint.Align.LEFT);
	}

	private void drawNudge(Canvas canvas, int direction, float cy) {
		float cx = this.nudgeCx(direction);
		float r = this.nudgeRadius();
		boolean pressed = (this.pressedNudge == direction);
		this.buttonPaint.setStyle(Paint.Style.FILL);
		this.buttonPaint.setColor(pressed ? 0x66FFFFFF : 0x4D2F3A42);
		canvas.drawCircle(cx, cy, r, this.buttonPaint);
		this.buttonPaint.setStyle(Paint.Style.STROKE);
		this.buttonPaint.setStrokeWidth(this.dp(1.4f));
		this.buttonPaint.setColor(0x55FFFFFF);
		canvas.drawCircle(cx, cy, r, this.buttonPaint);

		this.glyphPaint.setColor(COLOR_GLYPH_SECONDARY);
		this.glyphPaint.setStyle(Paint.Style.STROKE);
		this.glyphPaint.setStrokeWidth(this.dp(2f));
		float g = (r * 0.45f);
		canvas.drawLine((cx - g), cy, (cx + g), cy, this.glyphPaint);
		if( direction > 0 ) {
			canvas.drawLine(cx, (cy - g), cx, (cy + g), this.glyphPaint);
		}
	}

	private String loopText() {
		if( this.isLoopOn() ) {
			return this.getContext().getString(R.string.play_deck_loop_range_total,
					this.rangeStart(), this.rangeEnd(), this.measureCount);
		}
		return this.getContext().getString(R.string.play_deck_loop_none, this.measureCount);
	}

	/** Dang phat o dau, hoac se bat dau phat tu dau. */
	private String statusText() {
		if( this.playing ) {
			return this.getContext().getString(R.string.play_deck_playing_at, this.focusMeasure);
		}
		return this.getContext().getString(R.string.play_deck_start_at, this.startMeasure());
	}

	/**
	 * O nhip ma bam Phat se bat dau that su.
	 *
	 * <p>Khong phai lúc nào cũng là ô có con trỏ: khi đã đặt đoạn lặp mà con trỏ
	 * nằm NGOÀI đoạn đó thì bộ phát nhảy vào đầu đoạn lặp. Đã kiểm trên máy:
	 * con trỏ ở ô 1, lặp 3-6, bấm Phát thì nhạc chạy từ ô 3 trong khi dòng chữ
	 * vẫn ghi "Bắt đầu từ ô 1". Dòng chữ nói sai thì người dùng mất tin vào nó.
	 */
	private int startMeasure() {
		if(!this.isLoopOn() ) {
			return this.focusMeasure;
		}
		int start = this.rangeStart();
		int end = this.rangeEnd();
		if( this.focusMeasure < start || this.focusMeasure > end ) {
			return start;
		}
		return this.focusMeasure;
	}

	/**
	 * Dong "da khoa cham". Luc binh thuong la chu xam nhat - no la thong tin nen,
	 * khong phai thu dang duoc chu y. Khi nguoi dung vua cham vao ban nhac thi
	 * sang len mau cam roi mo dan ve: dung luc do no MOI la thu dang duoc chu y.
	 */
	private void drawLockRow(Canvas canvas, float w) {
		boolean unlocked = this.isUnlocked();
		int color = (unlocked ? COLOR_ACCENT : COLOR_LOCK);
		if( this.pulse > 0f ) {
			color = blend(color, 0xFFFFB300, this.pulse);
		}

		// T87b: hang nay bam duoc, nen luc ngon tay de len phai co phan hoi.
		// Ve mot vet nen mo thay vi doi mau chu: doi mau chu o day se danh nhau
		// voi hai mau da co y nghia (xam = dang khoa, xanh = da mo khoa).
		if( this.lockPressed ) {
			this.buttonPaint.setStyle(Paint.Style.FILL);
			this.buttonPaint.setColor(0x332F3A42);
			this.rect.set(this.dp(8f), this.dp(6f), (w - this.dp(8f)), (this.pad() + this.lockRowHeight() + this.dp(6f)));
			canvas.drawRoundRect(this.rect, this.dp(10f), this.dp(10f), this.buttonPaint);
		}

		this.textPaint.setColor(color);

		String label = this.getContext().getString(unlocked
				? R.string.play_deck_lock_off : R.string.play_deck_lock_on);
		float glyphSize = this.dp(7f);
		float left = this.pad();
		float cy = (this.pad() + (this.lockRowHeight() / 2f));

		this.drawLockGlyph(canvas, (left + glyphSize), cy, glyphSize, color, unlocked);
		canvas.drawText(label, (left + (glyphSize * 2f) + this.dp(8f)), (cy + this.dp(4.5f)), this.textPaint);

		// Ben phai cung hang: dang lap o nhip nao, hoac bam phat se bat dau tu
		// dau. Truoc T31 khong cho nao noi dieu nay nen chu du an tuong app
		// khong biet phat tu cho con tro - thuc ra engine lam dung tu dau.
		this.textPaint.setColor(COLOR_LOCK);
		this.textPaint.setTextAlign(Paint.Align.RIGHT);
		canvas.drawText(this.statusText(), (w - this.pad()), (cy + this.dp(4.5f)), this.textPaint);
		this.textPaint.setTextAlign(Paint.Align.LEFT);
	}

	private boolean isLoopOn() {
		return (this.loopStart > 0 || this.loopEnd > 0);
	}

	/**
	 * Hinh o khoa. Than khoa khong doi; chi CAI QUAI doi (T87b).
	 *
	 * <p>Khoa dong: quai cam hai dau xuong than. Khoa mo: quai bat ra, chan
	 * phai nhac len khoi than va nghieng sang trai - dung ky hieu o khoa mo moi
	 * nguoi doc duoc, khong phai mot icon moi phai hoc.
	 */
	private void drawLockGlyph(Canvas canvas, float cx, float cy, float r, int color, boolean unlocked) {
		this.glyphPaint.setColor(color);
		this.glyphPaint.setStyle(Paint.Style.FILL);
		this.rect.set((cx - r), (cy - (r * 0.15f)), (cx + r), (cy + (r * 1.1f)));
		canvas.drawRoundRect(this.rect, (r * 0.3f), (r * 0.3f), this.glyphPaint);

		this.glyphPaint.setStyle(Paint.Style.STROKE);
		this.glyphPaint.setStrokeWidth(this.dp(1.5f));
		this.path.reset();
		if( unlocked ) {
			// Quai mo: chan trai van cam vao than, than quai keo cao hon va chan
			// phai dung lai tren than, lech sang trai.
			this.path.moveTo((cx - (r * 0.55f)), (cy - (r * 0.1f)));
			this.path.lineTo((cx - (r * 0.55f)), (cy - (r * 0.95f)));
			this.path.quadTo((cx - (r * 0.15f)), (cy - (r * 2.1f)), (cx + (r * 0.3f)), (cy - (r * 1.25f)));
		} else {
			this.path.moveTo((cx - (r * 0.55f)), (cy - (r * 0.1f)));
			this.path.lineTo((cx - (r * 0.55f)), (cy - (r * 0.75f)));
			this.path.quadTo(cx, (cy - (r * 1.7f)), (cx + (r * 0.55f)), (cy - (r * 0.75f)));
			this.path.lineTo((cx + (r * 0.55f)), (cy - (r * 0.1f)));
		}
		canvas.drawPath(this.path, this.glyphPaint);
	}

	private void drawButton(Canvas canvas, int index, float cy) {
		float cx = this.buttonCenterX(index);
		float r = this.buttonRadius(index);
		boolean primary = (index == BTN_PLAY);

		int fill;
		if( primary ) {
			fill = COLOR_ACCENT;
		} else if( index == BTN_METRONOME && this.metronome ) {
			fill = 0xFFFFB300;
		} else if( (index == BTN_LOOP_A && this.loopStart > 0) || (index == BTN_LOOP_B && this.loopEnd > 0) ) {
			fill = COLOR_ACCENT;
		} else {
			fill = 0x4D2F3A42;
		}
		this.buttonPaint.setStyle(Paint.Style.FILL);
		this.buttonPaint.setColor(fill);
		if( this.pressedButton == index ) {
			// Phan hoi cham: chi thu nho mot chut, du de mat thay ma khong lam
			// vung cham be di (vung cham tinh rieng, xem findButton).
			r = (r * 0.94f);
		}
		canvas.drawCircle(cx, cy, r, this.buttonPaint);

		if(!primary ) {
			this.buttonPaint.setStyle(Paint.Style.STROKE);
			this.buttonPaint.setStrokeWidth(this.dp(1.4f));
			this.buttonPaint.setColor(0x55FFFFFF);
			canvas.drawCircle(cx, cy, r, this.buttonPaint);
		}

		boolean filled = (primary || (index == BTN_METRONOME && this.metronome)
				|| (index == BTN_LOOP_A && this.loopStart > 0) || (index == BTN_LOOP_B && this.loopEnd > 0));
		int glyphColor = (filled ? COLOR_GLYPH : COLOR_GLYPH_SECONDARY);
		this.glyphPaint.setColor(glyphColor);
		this.glyphPaint.setStyle(Paint.Style.FILL);

		float g = (r * 0.42f);
		if( index == BTN_LOOP_A || index == BTN_LOOP_B ) {
			// Chu A / B: ky hieu bam doan lap ma nguoi choi dan nao cung biet
			// (bo lap A-B tren may tap). Khong can hoc gi them.
			this.textPaint.setColor(glyphColor);
			this.textPaint.setTextAlign(Paint.Align.CENTER);
			this.textPaint.setTextSize(r * 0.95f);
			canvas.drawText((index == BTN_LOOP_A ? "A" : "B"), cx, (cy + (r * 0.34f)), this.textPaint);
			this.textPaint.setTextSize(this.dp(12.5f));
			this.textPaint.setTextAlign(Paint.Align.LEFT);
			return;
		}
		if( index == BTN_PLAY ) {
			if( this.playing ) {
				this.rect.set((cx - g), (cy - g), (cx - (g * 0.25f)), (cy + g));
				canvas.drawRoundRect(this.rect, this.dp(2f), this.dp(2f), this.glyphPaint);
				this.rect.set((cx + (g * 0.25f)), (cy - g), (cx + g), (cy + g));
				canvas.drawRoundRect(this.rect, this.dp(2f), this.dp(2f), this.glyphPaint);
			} else {
				this.drawPlayTriangle(canvas, cx, cy, g, glyphColor);
			}
		} else if( index == BTN_STOP ) {
			this.rect.set((cx - (g * 0.8f)), (cy - (g * 0.8f)), (cx + (g * 0.8f)), (cy + (g * 0.8f)));
			canvas.drawRoundRect(this.rect, this.dp(3f), this.dp(3f), this.glyphPaint);
		} else {
			// Nhip (metronome): hinh thang + kim
			this.path.reset();
			this.path.moveTo((cx - (g * 0.85f)), (cy + g));
			this.path.lineTo((cx - (g * 0.3f)), (cy - g));
			this.path.lineTo((cx + (g * 0.3f)), (cy - g));
			this.path.lineTo((cx + (g * 0.85f)), (cy + g));
			this.path.close();
			canvas.drawPath(this.path, this.glyphPaint);
			this.glyphPaint.setStyle(Paint.Style.STROKE);
			this.glyphPaint.setStrokeWidth(this.dp(1.8f));
			canvas.drawLine((cx - (g * 0.45f)), (cy + (g * 0.6f)), (cx + (g * 0.6f)), (cy - (g * 0.6f)), this.glyphPaint);
		}
	}

	/**
	 * T88 - tam giac PHAT. Mot hinh, mot cho: nut Phat lon va dia nhac luc gap
	 * deu goi ham nay. Hai ban sao cua cung mot hinh la dung loai rac ma
	 * app-intake cam - sua mot ben quen ben kia la chuyen chac chan se xay ra.
	 */
	private void drawPlayTriangle(Canvas canvas, float cx, float cy, float g, int color) {
		this.glyphPaint.setColor(color);
		this.glyphPaint.setStyle(Paint.Style.FILL);
		this.path.reset();
		this.path.moveTo((cx - (g * 0.7f)), (cy - g));
		this.path.lineTo((cx + g), cy);
		this.path.lineTo((cx - (g * 0.7f)), (cy + g));
		this.path.close();
		canvas.drawPath(this.path, this.glyphPaint);
	}

	// ------------------------------------------------------- T88: gap / mo lai

	/**
	 * Vach tay cam o GIUA dai tren cung cua ban.
	 *
	 * <p>Ve o {@code cy = 9dp} - trong khoang le 16dp sat mep tren, dung cho ma
	 * tay cam cua cua so soan nhac (T78) dung, de hai noi trong app nhin giong
	 * nhau. Vung cham thi cao het dai tren cung 48dp (xem {@link #isInGrip}).
	 */
	private void drawGrip(Canvas canvas, float w) {
		float cx = (w / 2f);
		float half = (this.dp(GRIP_TOUCH_WIDTH_DP) / 2f);
		if( this.gripPressed ) {
			this.buttonPaint.setStyle(Paint.Style.FILL);
			this.buttonPaint.setColor(0x44FFFFFF);
			this.rect.set((cx - half), this.dp(4f), (cx + half), (this.speedRowTop() - this.dp(4f)));
			canvas.drawRoundRect(this.rect, this.dp(10f), this.dp(10f), this.buttonPaint);
		}
		float bw = this.dp(GRIP_BAR_WIDTH_DP);
		float bh = this.dp(GRIP_BAR_HEIGHT_DP);
		float cy = this.dp(9f);
		this.buttonPaint.setStyle(Paint.Style.FILL);
		this.buttonPaint.setColor(COLOR_LOCK);
		this.rect.set((cx - (bw / 2f)), (cy - (bh / 2f)), (cx + (bw / 2f)), (cy + (bh / 2f)));
		canvas.drawRoundRect(this.rect, (bh / 2f), (bh / 2f), this.buttonPaint);
	}

	/**
	 * Dia nhac luc gap: nen xanh dac, hai vong ranh net dut quay cham, tam giac
	 * phat trang o giua. Dang phat thi ca dia dap theo nhip that cua bai.
	 */
	private void drawCollapsed(Canvas canvas, float w, float h) {
		float cx = (w / 2f);
		float cy = (h / 2f);
		float r = (this.dp(COLLAPSED_SIZE_DP) / 2f);
		boolean beating = (this.beatAnimator != null);
		float phase = this.beatPhase();

		if( beating ) {
			// "Nut tho": mot vong xanh mo lan ra ngoai roi tan, cung mot chu ky
			// voi cu phong - nen mat doc ra MOT nhip, khong phai hai thu roi nhau.
			float ring = (r * (0.72f + (phase * (1.45f - 0.72f))));
			int alpha = Math.round(255f * 0.55f * (1f - phase));
			this.buttonPaint.setStyle(Paint.Style.STROKE);
			this.buttonPaint.setStrokeWidth(this.dp(2f));
			this.buttonPaint.setColor((alpha << 24) | (COLOR_ACCENT & 0x00FFFFFF));
			canvas.drawCircle(cx, cy, ring, this.buttonPaint);
		}

		float scale = 1f;
		if( beating && phase < BEAT_ATTACK ) {
			scale = (1f + (BEAT_SCALE * (float) Math.sin(Math.PI * (phase / BEAT_ATTACK))));
		}
		float dr = (r * scale);

		this.buttonPaint.setStyle(Paint.Style.FILL);
		this.buttonPaint.setColor(this.collapsedPressed
				? blend(COLOR_ACCENT, 0xFF000000, 0.14f) : COLOR_ACCENT);
		canvas.drawCircle(cx, cy, dr, this.buttonPaint);

		// Hai vong ranh dia. Net dut + quay = mat thay no DANG QUAY; net lien
		// quay thi khong khac gi dung yen.
		this.groovePaint.setStrokeWidth(this.dp(1.2f));
		canvas.save();
		canvas.rotate(this.grooveAngle(), cx, cy);
		this.groovePath.reset();
		this.groovePath.addCircle(cx, cy, (dr * 0.62f), Path.Direction.CW);
		this.groovePath.addCircle(cx, cy, (dr * 0.48f), Path.Direction.CW);
		canvas.drawPath(this.groovePath, this.groovePaint);
		canvas.restore();

		this.drawPlayTriangle(canvas, cx, cy, (dr * 0.42f), 0xFFFFFFFF);
	}

	/** Dang gap hay khong - cho ben ngoai hoi, khong de ai giu ban sao thu hai. */
	public boolean isCollapsed() {
		return this.collapsed;
	}

	private void setCollapsed(boolean value) {
		if( this.collapsed == value ) {
			return;
		}
		this.collapsed = value;
		TGViewOptionsPrefs.save(this.getContext(), KEY_COLLAPSED, value);
		// Nha moi trang thai cham dang treo: gap roi ma con "dang keo dau lap"
		// thi vong hoi 200ms se khong bao gio doc lai tu mode.
		this.gripPressed = false;
		this.collapsedPressed = false;
		this.lockPressed = false;
		this.speedDragging = false;
		this.pressedButton = -1;
		this.pressedNudge = 0;
		this.dragHandle = HANDLE_NONE;
		this.applyCollapsed();
	}

	private void applyCollapsed() {
		this.setContentDescription(this.getResources().getString(this.collapsed
				? R.string.play_deck_expand : R.string.play_deck_collapse));
		this.requestLayout();
		this.invalidateOutline();
		this.invalidate();
		this.syncBeat();
		this.notifyScoreRelayout();
	}

	/**
	 * Ban nhac TU lay lai cho (xem {@code TGSongView.getPlayDeckInset}) - nhung
	 * chi o lan VE TOI. Luc dung nhac khong co gi ve lai ban nhac ca, nen doi
	 * trang thai gap roi khong cuon tay thi ban nhac dung im o cho cu. Day la
	 * cai dap toi thieu: sau khi bo cuc xong thi xin ban nhac ve lai MOT lan.
	 */
	private void notifyScoreRelayout() {
		this.post(new Runnable() {
			public void run() {
				View root = TGPlayDeckView.this.getRootView();
				if( root == null ) {
					return;
				}
				View found = root.findViewById(R.id.tgSongView);
				if( found instanceof TGSongView ) {
					((TGSongView) found).redraw();
				}
			}
		});
	}

	/**
	 * T126: do dai mot PHACH tinh ra don vi "not den", theo o nhip.
	 *
	 * <p>{@code quartersPerDenominator = TGDuration.QUARTER / denominator} - mau
	 * so 8 cho 0.5, mau so 4 cho 1.0, mau so 2 cho 2.0.
	 *
	 * <p>Nhip GHEP (6/8, 9/8, 12/8) co mot phach = BA don vi mau so, tuc la mot
	 * not co cham doi. Dieu kien: tu so chia het cho 3, tu so tu 6 tro len, va
	 * mau so tu 8 tro len.
	 * <ul>
	 * <li>{@code numerator >= 6} de 3/8 KHONG bi coi la ghep: 3/8 duoc dem 3
	 *     phach moc don. Mot so sach coi 3/8 nhanh la nhip ghep mot phach, nhung
	 *     dap nhieu thi con dem duoc, dap it qua thi mat nhip.
	 * <li>{@code denominator >= 8} de 6/4 KHONG bi coi la ghep - cung ly do an
	 *     toan. (Nhac co dien thuong dem 6/4 la 2 phach; day la lua chon co y.)
	 * </ul>
	 *
	 * <p>Nhip le (5/4, 7/8) khong gop duoc thanh nhom ba deu nen dap thang theo
	 * mau so.
	 */
	private static float beatInQuarters(TGTimeSignature signature) {
		int numerator = signature.getNumerator();
		TGDuration denominator = signature.getDenominator();
		int value = (denominator != null ? denominator.getValue() : TGDuration.QUARTER);
		if( value <= 0 ) {
			// Ban nhac hong: khong duoc chia cho 0, du phong mau so 4.
			value = TGDuration.QUARTER;
		}
		float quartersPerDenominator = (TGDuration.QUARTER / (float) value);
		boolean compound = ((numerator % 3) == 0 && numerator >= 6 && value >= TGDuration.EIGHTH);
		return (compound ? (3f * quartersPerDenominator) : quartersPerDenominator);
	}

	/**
	 * Chu ky mot PHACH theo tempo + o nhip cua O NHIP DANG TRO va thanh toc do.
	 *
	 * <p>Khoang kep {@code BEAT_MIN_MS}/{@code BEAT_MAX_MS} ap SAU CUNG. Luu y:
	 * nhip ghep nhan chu ky len 1.5 lan nen cham tran 3000ms som hon 4/4 - 6/8
	 * cham tran khi {@code songTempo * speedPercent / 100 <= 30}, con nhip cat
	 * 2/2 (nhan 2 lan) cham tran khi bpm hieu dung {@code <= 40}; 4/4 phai xuong
	 * {@code <= 20} (xem bao cao T126b).
	 */
	private long beatPeriodMs() {
		float bpm = ((this.songTempo * this.speedPercent) / 100f);
		if( bpm <= 0f ) {
			return BEAT_MAX_MS;
		}
		float beats = this.beatInQuarters;
		if( beats <= 0f ) {
			beats = 1f;
		}
		long period = Math.round((60000f / bpm) * beats);
		return Math.max(BEAT_MIN_MS, Math.min(BEAT_MAX_MS, period));
	}

	/** 0 -> 1 trong mot nhip. Khong dap thi luon 0 (dia dung im). */
	private float beatPhase() {
		if( this.beatAnimator == null || this.beatPeriodMs <= 0L ) {
			return 0f;
		}
		long elapsed = (SystemClock.uptimeMillis() - this.beatAnchorMs);
		if( elapsed < 0L ) {
			return 0f;
		}
		return ((elapsed % this.beatPeriodMs) / (float) this.beatPeriodMs);
	}

	private float grooveAngle() {
		if( this.beatAnimator == null ) {
			return 0f;
		}
		return (((SystemClock.uptimeMillis() % GROOVE_SPIN_MS) / (float) GROOVE_SPIN_MS) * 360f);
	}

	/**
	 * Bat / tat / dat lai vong lap khung hinh cua nhip dap.
	 *
	 * <p>Chi dap khi DANG GAP va DANG PHAT. Dung nhac hay mo ban ra la huy
	 * animator - khong de no chay khong tai (view nay da co tien le huy trong
	 * {@code onDetachedFromWindow}).
	 *
	 * <p>May tat hoat anh (Animator duration scale = Off) thi khong chay vong
	 * nao ca: ve tinh.
	 */
	private void syncBeat() {
		boolean wanted = (this.collapsed && this.playing && this.getVisibility() == VISIBLE
				&& this.animationsEnabled());
		if(!wanted ) {
			this.stopBeat();
			return;
		}
		long period = this.beatPeriodMs();
		if( this.beatAnimator != null && this.beatAnimator.isRunning() ) {
			if( period == this.beatPeriodMs ) {
				return;
			}
			// Tempo, phan tram hoac O NHIP (T126) vua doi: dat lai chu ky va moc
			// ngay, neu khong bai cham van dap theo nhip cu.
			this.beatPeriodMs = period;
			this.beatAnchorMs = SystemClock.uptimeMillis();
			return;
		}
		this.stopBeat();
		this.beatPeriodMs = period;
		this.beatAnchorMs = SystemClock.uptimeMillis();
		this.beatAnimator = ValueAnimator.ofFloat(0f, 1f);
		this.beatAnimator.setDuration(1000L);
		this.beatAnimator.setRepeatCount(ValueAnimator.INFINITE);
		this.beatAnimator.setInterpolator(new LinearInterpolator());
		this.beatAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
			public void onAnimationUpdate(ValueAnimator animation) {
				TGPlayDeckView.this.invalidate();
			}
		});
		this.beatAnimator.start();
	}

	private void stopBeat() {
		this.stop(this.beatAnimator);
		if( this.beatAnimator != null ) {
			this.beatAnimator = null;
			this.invalidate();
		}
	}

	private boolean animationsEnabled() {
		try {
			return (Settings.Global.getFloat(this.getContext().getContentResolver(),
					Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f);
		} catch (Throwable throwable) {
			return true;
		}
	}

	@Override
	public boolean onTouchEvent(MotionEvent event) {
		int action = event.getActionMasked();
		if( this.collapsed ) {
			return this.onCollapsedTouch(action, event.getX(), event.getY());
		}
		if( action == MotionEvent.ACTION_DOWN ) {
			// T88: tay cam hoi TRUOC hang khoa. No nam trong dai 48dp cua hang khoa
			// theo chieu doc, nen thu tu nay la ca co che tach hai vung cham.
			if( this.isInGrip(event.getX(), event.getY()) ) {
				this.gripPressed = true;
				this.invalidate();
				return true;
			}
			// T87b: hang khoa hoi TRUOC. No la hang tren cung va khong cham
			// vung nao cua hai hang kia (isInSpeedRow bat dau dung o
			// speedRowTop), nen them vao day khong lam hong hang toc do hay
			// thanh doan lap.
			if( this.isInLockRow(event.getX(), event.getY()) ) {
				this.lockPressed = true;
				this.invalidate();
				return true;
			}
			// Ca hang toc do (cao 34dp, tu mep trai toi so phan tram) deu bat
			// duoc cu keo, khong phai nham dung vao dau keo.
			if( this.isInSpeedRow(event.getY()) ) {
				this.speedDragging = true;
				this.updateSpeedFromTouch(event.getX());
				return true;
			}
			int nudge = this.findNudge(event.getX(), event.getY());
			if( nudge != 0 ) {
				this.pressedNudge = nudge;
				this.nudgeActiveHandle(nudge);
				return true;
			}
			if( this.isInLoopTrack(event.getY()) ) {
				this.dragHandle = this.pickHandle(event.getX());
				this.activeHandle = this.dragHandle;
				this.updateLoopFromTouch(event.getX());
				return true;
			}
			this.pressedButton = this.findButton(event.getX(), event.getY());
			this.invalidate();
			return true;
		}
		if( action == MotionEvent.ACTION_MOVE ) {
			if( this.speedDragging ) {
				this.updateSpeedFromTouch(event.getX());
			} else if( this.dragHandle != HANDLE_NONE ) {
				this.updateLoopFromTouch(event.getX());
			}
			return true;
		}
		if( action == MotionEvent.ACTION_UP ) {
			if( this.gripPressed ) {
				this.gripPressed = false;
				// Nha tay NGOAI tay cam thi huy - duong thoat cua nguoi bam nham,
				// y nhu hang khoa va cac nut lam.
				if( this.isInGrip(event.getX(), event.getY()) ) {
					this.setCollapsed(true);
					return true;
				}
				this.invalidate();
				return true;
			}
			if( this.lockPressed ) {
				this.lockPressed = false;
				// Nha tay NGOAI hang khoa thi huy, giong cach cac nut lam: do la
				// duong thoat cua nguoi bam nham.
				if( this.isInLockRow(event.getX(), event.getY()) ) {
					this.toggleLock();
				}
				this.invalidate();
				return true;
			}
			if( this.pressedNudge != 0 ) {
				this.pressedNudge = 0;
				this.invalidate();
				return true;
			}
			if( this.dragHandle != HANDLE_NONE ) {
				this.updateLoopFromTouch(event.getX());
				this.dragHandle = HANDLE_NONE;
				// Ap luc NHA TAY, giong hang toc do: moi lan ap la mot lan dung
				// lai chuoi MIDI (BAY 18), lam 30 lan trong mot cu keo la nhac
				// dut quang lien tuc.
				this.commitLoop();
				this.invalidate();
				return true;
			}
			if( this.speedDragging ) {
				this.speedDragging = false;
				this.updateSpeedFromTouch(event.getX());
				// Ap luc NHA TAY, khong ap moi buoc keo: moi lan ap la mot lan
				// dung chuoi MIDI roi dung lai (xem TGTransport.reapplyPlayerMode),
				// lam viec do 30 lan trong mot cu keo la nhac dut quang lien tuc.
				this.applySpeed();
				return true;
			}
			int index = this.findButton(event.getX(), event.getY());
			if( index >= 0 && index == this.pressedButton ) {
				this.runButton(index);
			}
			this.pressedButton = -1;
			this.invalidate();
			return true;
		}
		if( action == MotionEvent.ACTION_CANCEL ) {
			this.gripPressed = false;
			this.lockPressed = false;
			this.speedDragging = false;
			this.pressedButton = -1;
			this.pressedNudge = 0;
			this.dragHandle = HANDLE_NONE;
			this.invalidate();
		}
		return true;
	}

	/**
	 * Vung cham cua hang khoa: tu mep TREN cua ban xuong het khe truoc hang toc
	 * do. Do la {@code pad(16) + lockRowHeight(26) + khe(6) = 48dp} - vua dung
	 * han toi thieu cua luat app-ui-touch. Lay ca phan {@code pad} o tren chu
	 * khong chi lay dung hang chu: khoang le do khong co ai dung, va lay no
	 * khong phai phong to hinh ve len.
	 */
	private boolean isInLockRow(float x, float y) {
		// T88: tru ra vung cham cua tay cam o GIUA dai. Khong doi gi khac cua
		// hang khoa T87b: hinh o khoa + chu o ben trai va dong chu trang thai o
		// ben phai deu con bam duoc, va deckWidth() bao dam cho trong o giua
		// khong bao gio an vao chu o ngon ngu nao.
		return (y >= 0f && y < this.speedRowTop() && !this.isInGrip(x, y));
	}

	/**
	 * Vung cham cua tay cam: rong 56dp o GIUA, cao het dai tren cung (48dp).
	 *
	 * <p><b>Vi sao khong them mot hang tay cam rieng phia tren.</b> Hai vung
	 * cham xep DOC, moi cai 48dp, la 96dp - ban dieu khien se cao them 48dp
	 * (244dp -> 292dp) va che them ban nhac dung o trang thai MAC DINH (gap
	 * mac dinh la tat). Viec nay la de ban che IT hon, nen lam ban cao hon de
	 * doi lay cho gap la di nguoc muc dich. Xep NGANG thi khong ton them mot
	 * dp chieu cao nao, va cho trong o giua dai tren cung von da co san (hai
	 * dong chu hai ben chi an hai dau).
	 */
	private boolean isInGrip(float x, float y) {
		if( y < 0f || y >= this.speedRowTop() ) {
			return false;
		}
		float half = (this.dp(GRIP_TOUCH_WIDTH_DP) / 2f);
		float cx = (this.getWidth() / 2f);
		return (x >= (cx - half) && x <= (cx + half));
	}

	/**
	 * Cham vao dia nhac luc gap thi mo ban ra.
	 *
	 * <p>Tra {@code false} khi cham NGOAI hinh tron: o view luc gap la hinh
	 * vuong 84dp, bon goc cua no trong suot va nam tren ban nhac. An cu cham o
	 * do la nguoi dung cham vao ban nhac ma khong co gi xay ra.
	 */
	private boolean onCollapsedTouch(int action, float x, float y) {
		float cx = (this.getWidth() / 2f);
		float cy = (this.getHeight() / 2f);
		// Vung cham rong them 4dp: duong kinh 64dp, vuot han 48dp.
		float r = ((this.dp(COLLAPSED_SIZE_DP) / 2f) + this.dp(4f));
		float dx = (x - cx);
		float dy = (y - cy);
		boolean inside = (((dx * dx) + (dy * dy)) <= (r * r));
		if( action == MotionEvent.ACTION_DOWN ) {
			if(!inside ) {
				return false;
			}
			this.collapsedPressed = true;
			this.invalidate();
			return true;
		}
		if( action == MotionEvent.ACTION_UP ) {
			boolean pressed = this.collapsedPressed;
			this.collapsedPressed = false;
			if( pressed && inside ) {
				this.setCollapsed(false);
			} else {
				this.invalidate();
			}
			return true;
		}
		if( action == MotionEvent.ACTION_CANCEL ) {
			this.collapsedPressed = false;
			this.invalidate();
		}
		return true;
	}

	private boolean isInSpeedRow(float y) {
		return (y >= this.speedRowTop() && y <= (this.speedRowTop() + this.speedRowHeight()));
	}

	/** Ca chieu cao cua truc (40dp) deu bat duoc cu keo, khong phai nham dau keo. */
	private boolean isInLoopTrack(float y) {
		float top = (this.loopRowTop() + this.loopTextHeight());
		return (y >= top && y <= (top + this.loopTrackHeight()));
	}

	/** Dau nao gan ngon tay hon thi keo dau do. Trung nhau thi uu tien keo B. */
	private int pickHandle(float x) {
		float da = Math.abs(x - this.measureX(this.rangeStart()));
		float db = Math.abs(x - this.measureX(this.rangeEnd()));
		return (da < db ? HANDLE_A : HANDLE_B);
	}

	/** Vung cham cua nut nhich: 24dp ban kinh, vuot 48dp duong kinh. */
	private int findNudge(float x, float y) {
		if(!this.isInLoopTrack(y) ) {
			return 0;
		}
		float r = (this.nudgeRadius() + this.dp(8f));
		float cy = this.loopTrackCy();
		for(int direction = -1; direction <= 1; direction += 2) {
			float dx = (x - this.nudgeCx(direction));
			float dy = (y - cy);
			if(((dx * dx) + (dy * dy)) <= (r * r) ) {
				return direction;
			}
		}
		return 0;
	}

	private void updateLoopFromTouch(float x) {
		int measure = this.measureAtX(x);
		this.setHandle(this.dragHandle, measure);
	}

	private void nudgeActiveHandle(int direction) {
		int current = (this.activeHandle == HANDLE_A ? this.rangeStart() : this.rangeEnd());
		this.setHandle(this.activeHandle, (current + direction));
		// Gom nhieu cu bam lien tiep thanh mot lan dung lai chuoi MIDI.
		this.loopCommitPending = true;
		this.handler.removeCallbacks(this.commitLoopTask);
		this.handler.postDelayed(this.commitLoopTask, NUDGE_COMMIT_MS);
	}

	/** Dat mot dau, day dau kia ra neu bi vuot qua. Luon la o nhip nguyen. */
	private void setHandle(int handle, int measure) {
		measure = Math.max(1, Math.min(measure, this.measureCount));
		int start = this.rangeStart();
		int end = this.rangeEnd();
		if( handle == HANDLE_B ) {
			end = measure;
			start = Math.min(start, end);
		} else {
			start = measure;
			end = Math.max(end, start);
		}
		this.loopStart = start;
		this.loopEnd = end;
		this.invalidate();
	}

	/**
	 * Ghi doan lap vao {@code MidiPlayerMode} - CUNG mot duong ma hai nut A/B di
	 * (xem {@link TGTransportLoopUtil#armAndReapply}), nen dat doan lap la tu bat
	 * vong lap, khong con canh "dat xong ma khong lap gi".
	 *
	 * <p>Keo phu CA BAI (o nhip 1 den o nhip cuoi) = khong lap: xoa ca hai dau
	 * nen vong lap tu tat. Do la duong xoa, khong can them mot nut ✕ nua.
	 */
	private void commitLoop() {
		this.loopCommitPending = false;
		this.handler.removeCallbacks(this.commitLoopTask);
		TGContext context = this.findContext();
		if( context == null ) {
			return;
		}
		MidiPlayerMode mode = MidiPlayer.getInstance(context).getMode();
		int start = this.rangeStart();
		int end = this.rangeEnd();
		if( start <= 1 && end >= this.measureCount ) {
			mode.setLoopSHeader(-1);
			mode.setLoopEHeader(-1);
		} else {
			mode.setLoopSHeader(start);
			mode.setLoopEHeader(end);
		}
		TGTransportLoopUtil.armAndReapply(context, mode);
		this.loopStart = mode.getLoopSHeader();
		this.loopEnd = mode.getLoopEHeader();
		this.invalidate();
	}

	private void updateSpeedFromTouch(float x) {
		float left = this.speedTrackLeft();
		float right = this.speedTrackRight();
		if( right <= left ) {
			return;
		}
		float ratio = Math.max(0f, Math.min(1f, ((x - left) / (right - left))));
		int value = (int) Math.round((SPEED_MIN + (ratio * (SPEED_MAX - SPEED_MIN))) / SPEED_STEP) * SPEED_STEP;
		value = Math.max(SPEED_MIN, Math.min(SPEED_MAX, value));
		if( value != this.speedPercent ) {
			this.speedPercent = value;
		}
		this.invalidate();
	}

	/**
	 * Dat toc do thang vao {@code MidiPlayerMode}, khong qua he lenh.
	 *
	 * <p>Co y: toc do phat KHONG sua ban nhac (tempo ghi trong bai khong doi,
	 * chi trinh phat chay cham hon), nen khong can hoan tac, khong can cong chan
	 * sua cua che do. Hop thoai tuy chon phat cu cung lam dung the. Va
	 * {@code TGTransportModeAction} - lenh duy nhat cho viec nay - chua tung
	 * duoc dang ky trong TGActionInstaller nen goi no se khong co gi chay.
	 */
	private void applySpeed() {
		TGContext context = this.findContext();
		if( context == null ) {
			return;
		}
		MidiPlayerMode mode = MidiPlayer.getInstance(context).getMode();
		mode.setType(MidiPlayerMode.TYPE_SIMPLE);
		mode.setSimplePercent(this.speedPercent);
		TGTransport.getInstance(context).reapplyPlayerMode();
	}

	/** Vung cham la hinh tron rong them 6dp: ngon tay khong bam chinh xac duoc. */
	private int findButton(float x, float y) {
		float cy = this.buttonCenterY();
		for(int i = 0; i < BTN_COUNT; i++) {
			float cx = this.buttonCenterX(i);
			float r = (this.buttonRadius(i) + this.dp(6f));
			float dx = (x - cx);
			float dy = (y - cy);
			if(((dx * dx) + (dy * dy)) <= (r * r) ) {
				return i;
			}
		}
		return -1;
	}

	private void runButton(int index) {
		TGContext context = this.findContext();
		if( context == null ) {
			return;
		}
		String name;
		if( index == BTN_PLAY ) {
			name = TGTransportPlayAction.NAME;
		} else if( index == BTN_STOP ) {
			name = TGTransportStopAction.NAME;
		} else if( index == BTN_LOOP_A ) {
			name = TGTransportSetLoopSHeaderAction.NAME;
		} else if( index == BTN_LOOP_B ) {
			name = TGTransportSetLoopEHeaderAction.NAME;
		} else {
			name = TGTransportMetronomeAction.NAME;
		}
		new TGActionProcessor(context, name).processOnNewThread();
		// Hinh nut doi ngay chu khong doi vong hoi 200ms toi - bam xong phai thay
		// phan hoi lien, do la cho de lo cam giac cham chap nhat.
		this.handler.postDelayed(new Runnable() {
			public void run() {
				TGPlayDeckView.this.refreshState();
			}
		}, 60L);
	}

	/**
	 * T87b - bam hang khoa: khoa <-> mo khoa.
	 *
	 * <p>Khong co bien trang thai nao o lop nay. Nguon su that duy nhat la
	 * {@link TGModeManager}, vi chinh no la noi bang cu chi doc ra - giu them
	 * mot ban sao o day la mo ra canh "ban dieu khien ve khoa mo ma cu chi van
	 * bi chan".
	 */
	private void toggleLock() {
		TGModeManager manager = this.findManager();
		if( manager == null ) {
			return;
		}
		manager.togglePlayUnlocked();
		this.invalidate();
	}

	/** Dang mo khoa? Hoi {@link TGModeManager}, khong nho o day. */
	private boolean isUnlocked() {
		TGModeManager manager = this.findManager();
		return (manager != null && manager.isPlayUnlocked());
	}

	public void onModeChanged(TGAppMode mode) {
		// Doi che do la {@code TGModeManager} tu xoa trang thai mo khoa - ve lai
		// de hinh o khoa khong con dang mo trong khi that ra da khoa tro lai.
		this.lockPressed = false;
		this.invalidate();
		this.applyMode(mode, true);
	}

	public void onEditBlocked(TGAppMode mode) {
		// Chip che do tu lo viec giai thich.
	}

	/**
	 * Nguoi dung vua cham vao ban nhac trong luc dang khoa. Khong dung toast:
	 * lam dong chu khoa sang len, vi do la cho da noi san cau tra loi.
	 */
	public void pulseLock() {
		if( this.getVisibility() != VISIBLE ) {
			return;
		}
		// T88: dang gap thi hang khoa KHONG duoc ve - nhay cai dia xanh len la
		// mot cau tra loi vo nghia. Cau tra loi nam o hang khoa, nen mo ban ra
		// truoc roi moi chay pulse: nguoi dung thay ngay cho noi "dang khoa".
		if( this.collapsed ) {
			this.setCollapsed(false);
		}
		if( this.pulseAnimator != null && this.pulseAnimator.isRunning() ) {
			return;
		}
		this.pulseAnimator = ValueAnimator.ofFloat(0f, 1f, 1f, 0f);
		this.pulseAnimator.setDuration(PULSE_MS * 3);
		this.pulseAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
			public void onAnimationUpdate(ValueAnimator animation) {
				TGPlayDeckView.this.pulse = ((Float) animation.getAnimatedValue()).floatValue();
				TGPlayDeckView.this.invalidate();
			}
		});
		this.pulseAnimator.start();
	}

	/**
	 * Vao che do Phat: ban dieu khien TRUOT LEN tu day man hinh. Ra: truot xuong.
	 * Khong bat/tat dot ngot - vao Phat phai co cam giac doi trang thai chu khong
	 * phai doi mot cai nhan.
	 */
	private void applyMode(TGAppMode mode, boolean animate) {
		boolean wanted = (mode == TGAppMode.PLAY);
		if( wanted ) {
			this.refreshState();
			this.handler.removeCallbacks(this.poll);
			this.handler.postDelayed(this.poll, POLL_MS);
		} else {
			this.handler.removeCallbacks(this.poll);
			// Ra khoi Phat: khong de vong lap khung hinh chay khong tai sau mot
			// ban da an.
			this.stopBeat();
		}
		if( wanted == (this.getVisibility() == VISIBLE) ) {
			return;
		}
		this.stop(this.slideAnimator);
		if(!animate || this.getHeight() == 0 ) {
			this.setVisibility(wanted ? VISIBLE : GONE);
			this.setTranslationY(0f);
			this.setAlpha(1f);
			return;
		}
		final float travel = (this.getHeight() + this.dp(24f));
		final boolean show = wanted;
		if( wanted ) {
			this.setVisibility(VISIBLE);
			this.setTranslationY(travel);
			this.setAlpha(0f);
			this.slideAnimator = ValueAnimator.ofFloat(travel, 0f);
		} else {
			this.slideAnimator = ValueAnimator.ofFloat(0f, travel);
		}
		this.slideAnimator.setDuration(SLIDE_MS);
		this.slideAnimator.setInterpolator(new DecelerateInterpolator());
		this.slideAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
			public void onAnimationUpdate(ValueAnimator animation) {
				float value = ((Float) animation.getAnimatedValue()).floatValue();
				TGPlayDeckView.this.setTranslationY(value);
				TGPlayDeckView.this.setAlpha(Math.max(0f, Math.min(1f, (1f - (value / travel)))));
				if(!show && value >= (travel - 0.5f) ) {
					TGPlayDeckView.this.setVisibility(GONE);
				}
			}
		});
		this.slideAnimator.start();
	}

	/**
	 * Hoi lai trang thai moi 200ms. KHONG hoi {@code TGTransportCache} (BAY 17):
	 * o nhip dang phat lay tu tick cua trinh phat qua {@code TGTransport}.
	 */
	private void refreshState() {
		TGContext context = this.findContext();
		if( context == null ) {
			return;
		}
		MidiPlayer player = MidiPlayer.getInstance(context);
		MidiPlayerMode mode = player.getMode();
		boolean running = player.isRunning();
		boolean metronomeOn = player.isMetronomeEnabled();
		int percent = mode.getSimplePercent();
		int start = mode.getLoopSHeader();
		int end = mode.getLoopEHeader();
		int measure = this.focusMeasure;
		int tempo = this.songTempo;
		int count = this.measureCount;
		// T126: du phong 4/4 khi doc o nhip that bai hoac header khong co o nhip,
		// chu KHONG giu lai gia tri cu - ban nhac vua bi thay thi gia tri cu la
		// cua bai khac.
		float beats = 1f;
		try {
			TGTransport transport = TGTransport.getInstance(context);
			measure = transport.getFocusMeasureNumber();
			count = Math.max(1, transport.getSong().countMeasureHeaders());
			TGMeasureHeader header = transport.getSong().getMeasureHeader(measure - 1);
			if( header != null && header.getTempo() != null ) {
				tempo = header.getTempo().getQuarterValue();
			}
			// T126: o nhip phai doc CUNG CHO, CUNG VONG HOI voi tempo. Doc o cho
			// khac thi chay tu doan 4/4 sang doan 6/8 giua bai la dia van dap
			// theo o nhip cu.
			if( header != null && header.getTimeSignature() != null ) {
				beats = beatInQuarters(header.getTimeSignature());
			}
		} catch (Throwable throwable) {
			// Ban nhac co the dang bi thay giua chung - khong duoc de mot dong
			// chu hong lam chet ban dieu khien.
		}
		// Dang keo dau lap (hoac vua bam nut nhich, chua kip ap) thi KHONG doc
		// nguoc tu mode: doc nguoc luc do la giat dau keo ve cho cu ngay duoi
		// ngon tay. Mode van la nguon su that - chi hoan lai toi luc nha tay.
		boolean editingLoop = (this.dragHandle != HANDLE_NONE || this.loopCommitPending);
		if( running != this.playing || metronomeOn != this.metronome || measure != this.focusMeasure
				|| tempo != this.songTempo || beats != this.beatInQuarters
				|| count != this.measureCount
				|| (!editingLoop && (start != this.loopStart || end != this.loopEnd))
				|| (!this.speedDragging && percent != this.speedPercent) ) {
			this.playing = running;
			this.metronome = metronomeOn;
			this.focusMeasure = measure;
			this.songTempo = tempo;
			this.beatInQuarters = beats;
			this.measureCount = count;
			if(!editingLoop ) {
				this.loopStart = start;
				this.loopEnd = end;
			}
			if(!this.speedDragging ) {
				this.speedPercent = percent;
			}
			this.invalidate();
		}
		// T88: goi MOI vong hoi, khong chi khi co gi doi. Ham tu so sanh chu ky
		// roi tra ve ngay neu khong can lam gi. Dat o day chu khong them mot
		// vong poll thu hai: nhip that da nam san trong vong nay.
		this.syncBeat();
	}

	private static int blend(int from, int to, float ratio) {
		int a = (int) (((from >>> 24) & 0xFF) + ((((to >>> 24) & 0xFF) - ((from >>> 24) & 0xFF)) * ratio));
		int r = (int) (((from >> 16) & 0xFF) + ((((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * ratio));
		int g = (int) (((from >> 8) & 0xFF) + ((((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * ratio));
		int b = (int) ((from & 0xFF) + (((to & 0xFF) - (from & 0xFF)) * ratio));
		return ((a << 24) | (r << 16) | (g << 8) | b);
	}

	private void stop(ValueAnimator animator) {
		if( animator != null && animator.isRunning() ) {
			animator.cancel();
		}
	}

	private TGModeManager findManager() {
		TGContext context = this.findContext();
		return (context != null ? TGModeManager.getInstance(context) : null);
	}

	private TGContext findContext() {
		return TGApplicationUtil.findContext(this);
	}

	/**
	 * dp -> px, NHAN THEM he so thu nho tinh trong {@link #onMeasure}.
	 *
	 * <p>Phep nhan {@code metricScale} nay la TOAN BO co che "ban tu thu nho cho
	 * vua man hep". Ban dau no bi quen: {@code metricScale} duoc tinh trong
	 * onMeasure roi khong doc o dau ca, nen ban van do rong 388dp tren man 360dp
	 * va bi FrameLayout cat deu hai dau. Dung green, logcat sach, chi nhin anh
	 * chup o 360dp moi thay nut nhip va nut − bi cat mot nua.
	 */
	private float dp(float value) {
		return (value * this.metricScale * this.getResources().getDisplayMetrics().density);
	}
}
