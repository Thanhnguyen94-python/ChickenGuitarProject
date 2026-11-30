package app.chickenguitar.android.view.compose;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.Toast;

import app.chickenguitar.android.R;
import app.chickenguitar.android.action.impl.note.TGDropNoteAction;
import app.chickenguitar.android.application.TGApplicationUtil;
import app.chickenguitar.android.view.dialog.viewoptions.TGViewOptionsPrefs;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.song.models.TGString;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.TGMusicKeyUtils;

/**
 * CAN DAN NAM NGANG trong cua so soan nhac (T79) - tu ve bang Canvas.
 *
 * <h3>Vi sao nam ngang</h3>
 * Chu du an da xem ca hai ban mau va chon ban NGANG. Ly do cua chu du an: nam
 * ngang thi 6 day cua can dan trung dung chieu voi 6 dong tab tren ban nhac
 * (day 1 o TREN), nen khong phai doi chieu trong dau; va no chi cao ~170dp nen
 * con nhin thay ban nhac, trong khi ban nam doc cao 330dp che gan het.
 *
 * <h3>Vi sao KHONG dung lai {@code FretboardView} cua hop hop am</h3>
 * {@code FretboardView} buoc cung {@code ChordShape.COLUMNS = 6} (xem
 * {@code FretboardView:171,319,350,384}), ma so day KHONG phai luon la 6 - bass
 * 4-5 day va guitar 7 day deu co that. View nay doc {@code TGTrack.stringCount()}
 * va {@code TGString.getValue()} cua track dang soan, nen hop moi kieu len day.
 * Can dan cua hop hop am cung nam DOC va mang mot bo mau go rieng, khong lien
 * quan. Nen day la view MOI; {@code FretboardView} chi duoc doc de hoc cach ve.
 *
 * <h3>Chieu day trung voi ban nhac - da kiem bang ma</h3>
 * Engine ve not tab tai {@code y = tabTop + (soDay * stringSpacing) - stringSpacing}
 * ({@code TGNoteImpl:38}, va {@code TGHitTester.getStringY}), nen day so 1 nam
 * tren cung. View nay xep day 1 o hang TREN cung - cung chieu, khong lat.
 *
 * <h3>Cham mot ngan = dat ngay mot not</h3>
 * Khac voi keo-tha: can dan KHONG do cham tren ban nhac. Vi tri (nhip, phach,
 * moc thoi gian, truong do, giong) lay tu CON TRO dang dung, do
 * {@code TGActionContextFactoryImpl} dien san tu caret; view nay chi ghi de
 * STRING va FRET. Da kiem: {@code TGActionProcessor.fillActionContext} dan cac
 * thuoc tinh cua processor LEN TREN context do factory dung, nen ghi de thang.
 *
 * <p>Di qua {@link TGDropNoteAction} (duong ma cu cham tren ban nhac va keo-tha
 * dang dung) chu KHONG qua {@code TGSetNoteFretNumberAction}: action do GOP hai
 * chu so trong 1 giay ({@code DELAY = 1000}), nen cham ngan 1 roi ngan 2 trong
 * mot giay se thanh ngan 12. Can dan dat nguyen so ngan mot lan, khong duoc gop.
 *
 * <h3>Vung cham - luat 48dp khong the giu theo chieu DOC</h3>
 * Chu du an chot chieu cao ~170dp de con thay ban nhac. Tru hang so ngan o tren,
 * 6 day chia nhau ~150dp = ~25dp mot day - nho hon 48dp va khong co cach nao
 * khac trong 170dp. Bu lai bang ba thu:
 * <ul>
 * <li><b>Chia het, khong co ke</b>: moi diem cua ban can deu thuoc ve mot day -
 *     hang tren cung va duoi cung an ra tan mep view. Khong bao gio cham truot
 *     vao khoang trong, chi co the cham sang day BEN CANH.
 * <li><b>Theo be ngang thi du rong</b>: moi ngan >= 48dp - so ngan hien duoc tu
 *     co lai theo be rong that ({@link #computeVisibleFrets}), chu khong cung 5.
 * <li><b>Nhay den o vua cham</b> + rung nhe: cham sai day thi thay ngay, khong
 *     phai doi doc lai ban nhac.
 * </ul>
 */
public class TGNeckView extends View {

	/** So ngan hien mot luc - thich 5 (vua mot tam ban tay), tran duoi 3. */
	private static final int PREFERRED_VISIBLE_FRETS = 5;
	private static final int MIN_VISIBLE_FRETS = 3;
	/** Mot ngan khong bao gio duoc hep hon vung cham toi thieu cua du an. */
	private static final float MIN_FRET_DP = 48f;

	/** Cot ten day o le trai (E B G D A E...). */
	private static final float LABEL_WIDTH_DP = 30f;
	/** Cot ngan 0 = DAY BUONG. Phai co: so 0 la so hay gap nhat tren ban tab. */
	private static final float OPEN_WIDTH_DP = 36f;
	/** Hang so ngan o tren noc. */
	private static final float HEADER_HEIGHT_DP = 20f;
	/** Mot day khong can cao hon the - track 4 day thi lam can thap lai. */
	private static final float ROW_MAX_DP = 28f;
	/** Tran chieu cao phan ban can, khong tinh hang so ngan. */
	private static final float BOARD_MAX_HEIGHT_DP = 150f;

	/** Ngan co cham dinh vi tren can dan that. */
	private static final int[] INLAY_SINGLE = { 3, 5, 7, 9, 15, 17, 19, 21 };
	private static final int[] INLAY_DOUBLE = { 12, 24 };

	/** Dung khi chua co bai nao mo - can dan van phai ve ra cai gi do. */
	private static final int FALLBACK_STRINGS = 6;
	private static final int FALLBACK_MAX_FRET = 24;
	/** Len day chuan: E4 B3 G3 D3 A2 E2, day 1 truoc. */
	private static final int[] FALLBACK_TUNING = { 64, 59, 55, 50, 45, 40 };

	/** Nhay o vua cham trong bao lau (ms). */
	private static final long FLASH_MS = 180L;
	/** Thoi gian truot ve dung mot ngan sau khi tha tay - y nhu FretboardView. */
	private static final long SETTLE_MS = 170L;

	private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint platePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final RectF cellRect = new RectF();

	// --- mau, doc lai moi lan thoi layout (BAY 41 / T59) ---
	private int ink;
	private int inkDim;
	private int accent;
	/** Nen cua so - dung lam mang lot sau ten not. */
	private int surface;

	// --- hinh dang track dang soan ---
	private int stringCount = FALLBACK_STRINGS;
	private int maxFret = FALLBACK_MAX_FRET;
	private int[] tuning = FALLBACK_TUNING;

	// --- do dac, tinh lai o onSizeChanged ---
	private float labelWidth;
	private float openWidth;
	private float headerHeight;
	private float rowHeight;
	private float boardLeft;
	private float boardRight;
	private float fretWidth;
	private int visibleFrets = PREFERRED_VISIBLE_FRETS;

	/** Ngan ngoai cung ben trai cua cua so nhin. So le khi dang keo. */
	private float firstFret = 1f;

	// --- tuy chon "ten not tren can dan" (T79), doc tu TGViewOptionsPrefs ---
	private boolean showNoteNames;
	private int noteNameStyle = TGViewOptionsPrefs.NECK_NOTE_STYLE_LETTERS;
	private String[] solfegeNames;

	private float downX;
	private float downY;
	private float lastX;
	private boolean dragging;
	private int touchSlop;
	private ValueAnimator settleAnim;

	/** O dang nhay sau cu cham: {so day, so ngan}. -1 = khong co. */
	private int flashString = -1;
	private int flashFret = -1;

	private final Runnable clearFlash = new Runnable() {
		public void run() {
			TGNeckView.this.flashString = -1;
			TGNeckView.this.flashFret = -1;
			TGNeckView.this.invalidate();
		}
	};

	public TGNeckView(Context context) {
		super(context);
		this.init();
	}

	public TGNeckView(Context context, AttributeSet attrs) {
		super(context, attrs);
		this.init();
	}

	private void init() {
		this.touchSlop = ViewConfiguration.get(this.getContext()).getScaledTouchSlop();
		this.textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
		this.textPaint.setTextAlign(Paint.Align.CENTER);
		this.platePaint.setStyle(Paint.Style.FILL);
		this.reloadColors();
		this.reloadOptions();
		this.refreshFromCaret();
	}

	private float dp(float value) {
		return (value * this.getResources().getDisplayMetrics().density);
	}

	// ------------------------------------------------------------------- mau

	/**
	 * Doc lai mau tu theme. Giong {@code TGDurationRowView.reloadColors} va vi
	 * cung mot ly do: mau khai trong XML chi duoc tra MOT lan luc thoi layout,
	 * ma app khai {@code uiMode} trong {@code configChanges} nen doi sang/toi
	 * khong dung lai Activity (BAY 41 / T59).
	 *
	 * <p>Ve bang mau cua THEME chu khong bang bo mau go cua
	 * {@code FretboardView}: cua so soan nhac la mot tam nen theo che do sang/
	 * toi, dat mot tam go that vao giua no la lech. Va ly do chu du an chon ban
	 * nam ngang la "no giong dung 6 dong tab tren ban nhac" - nen no phai nhin
	 * ra dong tab, khong phai nhin ra cai can dan trong hop hop am.
	 */
	public void reloadColors() {
		this.ink = this.themeColor(com.google.android.material.R.attr.colorOnSurface, 0xFF202020);
		this.accent = this.themeColor(com.google.android.material.R.attr.colorPrimary, 0xFF8B2635);
		this.surface = this.themeColor(com.google.android.material.R.attr.colorSurface, 0xFFFFFFFF);
		// Khong them mau moi vao bo mau du an: lay chinh mau muc roi lam mo di.
		this.inkDim = ((this.ink & 0x00FFFFFF) | 0x55000000);
		this.invalidate();
	}

	private int themeColor(int attr, int fallback) {
		TypedArray values = this.getContext().getTheme().obtainStyledAttributes(new int[] { attr });
		try {
			return values.getColor(0, fallback);
		} finally {
			values.recycle();
		}
	}

	// ----------------------------------------------------------- tuy chon

	/**
	 * Doc lai tuy chon "ten not tren can dan" (T79). <b>Mac dinh TAT.</b>
	 *
	 * <p>Goi tu {@code TGComposeWindowController.reloadNeckOptions} khi nguoi
	 * dung vua gat cong tac trong hop Tuy chon hien thi, va mot lan luc dung
	 * view - hop thoai nam o nhanh giao dien khac han, khong co duong nao khac.
	 */
	public void reloadOptions() {
		Context context = this.getContext();
		this.showNoteNames = TGViewOptionsPrefs.getBoolean(context,
			TGViewOptionsPrefs.KEY_NECK_NOTE_NAMES, TGViewOptionsPrefs.DEFAULT_NECK_NOTE_NAMES);
		this.noteNameStyle = TGViewOptionsPrefs.getInt(context,
			TGViewOptionsPrefs.KEY_NECK_NOTE_STYLE, TGViewOptionsPrefs.NECK_NOTE_STYLE_LETTERS);
		this.invalidate();
	}

	/**
	 * Ten not cua mot o ngan, hoac {@code null} khi o do roi vao not thang/giang.
	 *
	 * <p><b>Chi not TU NHIEN.</b> Chu du an chot khong thiet ke cho #/b, nen cu
	 * 12 ngan thi 5 ngan de trong. Do la kieu quen thuoc cua bang hoc can dan,
	 * khong sai nhac ly - va ngan de trong VAN bam duoc binh thuong.
	 *
	 * <p><b>Tinh tu DAY BUONG THAT cua track</b> ({@code TGString.getValue()} =
	 * cao do MIDI) cong so ngan. Khong viet cung EADGBE: du an co bass 4-5 day,
	 * guitar 7 day, va nguoi dung len day lech (drop D) deu that - viet cung thi
	 * doi track hay len lai day la ten not sai het.
	 *
	 * <p>Chi lay TEN not (lop cao do, chia du 12), KHONG dung toi quang tam -
	 * quy uoc quang tam cua ban nhac khong lien quan va khong duoc dong vao.
	 */
	private String noteNameAt(int stringNumber, int fret) {
		int index = (stringNumber - 1);
		if( this.tuning == null || index < 0 || index >= this.tuning.length ) {
			return null;
		}
		int pitchClass = (((this.tuning[index] + fret) % 12) + 12) % 12;
		int natural = naturalIndex(pitchClass);
		if( natural < 0 ) {
			return null;
		}
		if( this.noteNameStyle == TGViewOptionsPrefs.NECK_NOTE_STYLE_SOLFEGE ) {
			String[] names = this.solfegeNames();
			return (natural < names.length ? names[natural] : null);
		}
		return TGMusicKeyUtils.sharpKeyNames[pitchClass];
	}

	/** 0..6 cho C D E F G A B; -1 cho cac lop cao do thang/giang. */
	private static int naturalIndex(int pitchClass) {
		switch(pitchClass) {
		case 0: return 0;   // C
		case 2: return 1;   // D
		case 4: return 2;   // E
		case 5: return 3;   // F
		case 7: return 4;   // G
		case 9: return 5;   // A
		case 11: return 6;  // B
		default: return -1;
		}
	}

	private String[] solfegeNames() {
		if( this.solfegeNames == null ) {
			this.solfegeNames = this.getResources().getStringArray(R.array.neck_note_names_solfege);
		}
		return this.solfegeNames;
	}

	// --------------------------------------------------------------- track

	/**
	 * Doc lai hinh dang track dang soan: so day, cao do day buong, ngan cao nhat.
	 *
	 * <p>Phai doc lai that chu khong nho mot lan: doi sang track bass 4 day thi
	 * can dan phai con 4 day, va ten day phai doi theo cach len day cua track do
	 * (capo / drop D / len day la). Goi khi: gan vao cua so, cua so vao che do
	 * Soan, va NGAY TRUOC moi cu cham - de khong bao gio ban mot so day cua
	 * track cu vao track moi.
	 */
	public void refreshFromCaret() {
		TGTrack track = this.findCaretTrack();
		int count = FALLBACK_STRINGS;
		int highest = FALLBACK_MAX_FRET;
		int[] values = FALLBACK_TUNING;

		if( track != null && track.stringCount() > 0 ) {
			count = track.stringCount();
			highest = Math.max(1, track.getMaxFret());
			values = new int[count];
			for(int i = 0; i < count; i ++) {
				TGString string = track.getString(i + 1);
				values[i] = (string != null ? string.getValue() : 0);
			}
		}

		boolean shapeChanged = (count != this.stringCount);
		this.stringCount = count;
		this.maxFret = highest;
		this.tuning = values;
		this.firstFret = this.clampFirstFret(this.firstFret);

		if( shapeChanged ) {
			// So day doi -> chieu cao can dan doi -> phai do lai ca cua so.
			this.requestLayout();
		}
		this.invalidate();
	}

	private TGTrack findCaretTrack() {
		TGContext context = TGApplicationUtil.findContext(this);
		if( context == null ) {
			return null;
		}
		TGSongViewController controller = TGSongViewController.getInstance(context);
		if( controller == null || controller.isDisposed() || controller.getCaret() == null ) {
			return null;
		}
		return controller.getCaret().getTrack();
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		this.refreshFromCaret();
	}

	@Override
	protected void onDetachedFromWindow() {
		this.cancelSettle();
		this.removeCallbacks(this.clearFlash);
		super.onDetachedFromWindow();
	}

	// ---------------------------------------------------------------- do dac

	/**
	 * Chieu cao = hang so ngan + (so day x chieu cao mot day).
	 *
	 * <p>Be rong KHONG tu dat: {@code TGComposeWindowView.onMeasure} la cho duy
	 * nhat quyet dinh be rong cua so, nen o day chi nhan lay cho duoc chia.
	 */
	@Override
	protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
		int count = Math.max(1, this.stringCount);
		float row = Math.min(this.dp(ROW_MAX_DP), (this.dp(BOARD_MAX_HEIGHT_DP) / count));
		int height = (int) Math.ceil(this.dp(HEADER_HEIGHT_DP) + (row * count));
		this.setMeasuredDimension(
			resolveSizeAndState(MeasureSpec.getSize(widthMeasureSpec), widthMeasureSpec, 0),
			resolveSizeAndState(height, heightMeasureSpec, 0));
	}

	@Override
	protected void onSizeChanged(int w, int h, int oldw, int oldh) {
		super.onSizeChanged(w, h, oldw, oldh);
		this.labelWidth = this.dp(LABEL_WIDTH_DP);
		this.openWidth = this.dp(OPEN_WIDTH_DP);
		this.headerHeight = this.dp(HEADER_HEIGHT_DP);
		this.rowHeight = ((h - this.headerHeight) / Math.max(1, this.stringCount));
		this.boardLeft = (this.labelWidth + this.openWidth);
		this.boardRight = w;
		this.visibleFrets = this.computeVisibleFrets(this.boardRight - this.boardLeft);
		this.fretWidth = ((this.boardRight - this.boardLeft) / Math.max(1, this.visibleFrets));
		this.firstFret = this.clampFirstFret(this.firstFret);
	}

	/**
	 * Hien duoc may ngan trong cho nay.
	 *
	 * <p>Khong cung 5: be rong cua so do {@code TGComposeWindowView.onMeasure}
	 * quyet dinh (336dp khi con cho, nhung khong qua 92% be rong khung), nen o
	 * man hinh doc hep cho co the chi con ~230dp cho ban can. Cung 5 ngan thi
	 * moi ngan con 46dp - duoi vung cham toi thieu. Tha hien it ngan hon con
	 * hon la de mot ngan khong bam duoc.
	 */
	private int computeVisibleFrets(float boardWidth) {
		if( boardWidth <= 0f ) {
			return PREFERRED_VISIBLE_FRETS;
		}
		int fits = (int) Math.floor(boardWidth / this.dp(MIN_FRET_DP));
		return Math.max(MIN_VISIBLE_FRETS, Math.min(PREFERRED_VISIBLE_FRETS, fits));
	}

	private float clampFirstFret(float value) {
		float ceiling = Math.max(1f, (this.maxFret - this.visibleFrets + 1));
		return Math.max(1f, Math.min(ceiling, value));
	}

	/**
	 * Toa do man hinh cua PHIM dan so n - tuc la le PHAI cua o ngan n.
	 *
	 * <p>Lech mot o la loi de mac nhat o day, va da mac that: o ngan n nam giua
	 * phim n-1 va phim n, nen ngan dau tien cua cua so nhin ({@code firstFret})
	 * phai bat dau tu luoc dan o {@code boardLeft} - tuc la {@code fretX(firstFret)}
	 * phai cach le mot o, khong phai bang le. Tam o ngan n = {@code fretX(n - 0.5)}.
	 */
	private float fretX(float fret) {
		return (this.boardLeft + (((fret - this.firstFret) + 1f) * this.fretWidth));
	}

	/** Tam hang cua day so n (1 = tren cung, trung chieu voi dong tab). */
	private float stringY(int number) {
		return (this.headerHeight + ((number - 0.5f) * this.rowHeight));
	}

	// ------------------------------------------------------------------- ve

	@Override
	protected void onDraw(Canvas canvas) {
		super.onDraw(canvas);
		if( this.rowHeight <= 0f || this.fretWidth <= 0f ) {
			return;
		}
		this.drawInlays(canvas);
		this.drawFlash(canvas);
		this.drawFretWires(canvas);
		this.drawFretNumbers(canvas);
		this.drawStrings(canvas);
		this.drawNoteNames(canvas);
		this.drawStringLabels(canvas);
	}

	/** Cham dinh vi - rat mo, chi de mat dinh huong duoc dang o khuc nao cua can. */
	private void drawInlays(Canvas canvas) {
		float radius = Math.min(this.fretWidth, this.rowHeight) * 0.22f;
		float middle = (this.headerHeight + ((this.getHeight() - this.headerHeight) / 2f));
		this.platePaint.setColor((this.ink & 0x00FFFFFF) | 0x22000000);
		for(int fret : INLAY_SINGLE) {
			float x = this.fretX(fret - 0.5f);
			if( x > this.boardLeft && x < this.boardRight ) {
				canvas.drawCircle(x, middle, radius, this.platePaint);
			}
		}
		for(int fret : INLAY_DOUBLE) {
			float x = this.fretX(fret - 0.5f);
			if( x > this.boardLeft && x < this.boardRight ) {
				canvas.drawCircle(x, middle - this.rowHeight * 1.4f, radius, this.platePaint);
				canvas.drawCircle(x, middle + this.rowHeight * 1.4f, radius, this.platePaint);
			}
		}
	}

	/**
	 * Nhay len o vua cham.
	 *
	 * <p>Day la cai bu cho viec mot hang chi cao ~25dp (xem ghi chu dau tep):
	 * cham sai day thi nhin thay NGAY tai ngon tay, khong phai doc lai ban nhac
	 * moi biet. Ve TRUOC cac duong day de day nam tren mang mau.
	 */
	private void drawFlash(Canvas canvas) {
		if( this.flashString < 1 || this.flashFret < 0 ) {
			return;
		}
		float top = (this.headerHeight + ((this.flashString - 1) * this.rowHeight));
		float left;
		float right;
		if( this.flashFret == 0 ) {
			left = this.labelWidth;
			right = this.boardLeft;
		} else {
			left = this.fretX(this.flashFret - 1);
			right = this.fretX(this.flashFret);
		}
		this.platePaint.setColor((this.accent & 0x00FFFFFF) | 0x66000000);
		this.cellRect.set(left, top, right, top + this.rowHeight);
		canvas.drawRoundRect(this.cellRect, this.dp(4f), this.dp(4f), this.platePaint);
	}

	private void drawFretWires(Canvas canvas) {
		float top = this.headerHeight;
		float bottom = this.getHeight();

		// Luoc dan: vach day giua cot DAY BUONG va ngan 1. Chi dung o day khi
		// cua so nhin dang bat dau tu ngan 1 - keo sang ngan 5 thi khong con
		// nhin thay luoc dan nua, ve no o day la noi doi.
		this.linePaint.setColor(this.ink);
		this.linePaint.setStrokeWidth(this.dp(this.firstFret <= 1.02f ? 3f : 1.5f));
		canvas.drawLine(this.boardLeft, top, this.boardLeft, bottom, this.linePaint);

		this.linePaint.setColor(this.inkDim);
		this.linePaint.setStrokeWidth(this.dp(1.5f));
		for(int fret = (int) Math.floor(this.firstFret); fret <= this.firstFret + this.visibleFrets; fret ++) {
			if( fret < 1 || fret > this.maxFret ) {
				continue;
			}
			float x = this.fretX(fret);
			if( x > this.boardLeft && x <= this.boardRight ) {
				canvas.drawLine(x, top, x, bottom, this.linePaint);
			}
		}
		// Vach ngan cot ten day voi cot day buong.
		canvas.drawLine(this.labelWidth, top, this.labelWidth, bottom, this.linePaint);
	}

	private void drawFretNumbers(Canvas canvas) {
		this.textPaint.setTextSize(this.dp(11f));
		float baseline = ((this.headerHeight / 2f)
				- ((this.textPaint.descent() + this.textPaint.ascent()) / 2f));

		this.textPaint.setColor(this.inkDim);
		canvas.drawText("0", (this.labelWidth + this.boardLeft) / 2f, baseline, this.textPaint);

		this.textPaint.setColor(this.ink);
		for(int fret = (int) Math.floor(this.firstFret); fret <= this.firstFret + this.visibleFrets; fret ++) {
			if( fret < 1 || fret > this.maxFret ) {
				continue;
			}
			float x = this.fretX(fret - 0.5f);
			if( x > this.boardLeft && x < this.boardRight ) {
				canvas.drawText(String.valueOf(fret), x, baseline, this.textPaint);
			}
		}
	}

	/**
	 * 6 (hay 4, hay 7) duong day. Day tram o DUOI va to hon - day 1 o tren cung,
	 * mong nhat, dung chieu voi dong tab tren ban nhac.
	 */
	private void drawStrings(Canvas canvas) {
		this.linePaint.setColor(this.ink);
		for(int number = 1; number <= this.stringCount; number ++) {
			float y = this.stringY(number);
			// Day 1 mong, day cuoi to: 1.2dp -> 3.0dp, chia deu cho moi so day.
			float ratio = (this.stringCount > 1
					? ((number - 1) / (float) (this.stringCount - 1)) : 0f);
			this.linePaint.setStrokeWidth(this.dp(1.2f + (1.8f * ratio)));
			canvas.drawLine(this.labelWidth, y, this.boardRight, y, this.linePaint);
		}
	}

	/**
	 * TEN NOT tren tung o ngan (T79) - tat mac dinh.
	 *
	 * <p>Ve SAU cac duong day va co mot mang nen nho phia sau: duong day di
	 * ngang qua giua o, khong co mang nen thi no gach ngang giua chu.
	 *
	 * <p>Co chu lay theo o: kieu Viet ("Pha", "Son") dai gap doi mot chu cai,
	 * nen o hep thi chu phai thu lai. Do that be rong chu roi ep vua 78% be
	 * rong o - tha chu nho con hon chu tran sang ngan ben canh. Co san 7.5sp
	 * de khong bao gio nho den muc khong doc duoc.
	 *
	 * <p>Mau: muc tren mang nen la mau NEN CUA SO ({@code colorSurface} tren
	 * {@code colorOnSurface}) - cap mau nay da la cap tuong phan chuan cua
	 * theme o ca che do sang lan toi, nen khong tu che mot mau rieng.
	 */
	private void drawNoteNames(Canvas canvas) {
		if(!this.showNoteNames ) {
			return;
		}
		int first = Math.round(this.firstFret);
		for(int number = 1; number <= this.stringCount; number ++) {
			for(int fret = 0; fret <= (first + this.visibleFrets) - 1; fret ++) {
				if( fret > 0 && fret < first ) {
					continue; // ngoai cua so nhin - cot day buong thi luon o lai
				}
				if( fret > this.maxFret ) {
					break;
				}
				String name = this.noteNameAt(number, fret);
				if( name == null ) {
					continue; // not thang/giang - de trong, van bam duoc
				}
				float centerX;
				float width;
				if( fret == 0 ) {
					centerX = ((this.labelWidth + this.boardLeft) / 2f);
					width = this.openWidth;
				} else {
					centerX = this.fretX(fret - 0.5f);
					width = this.fretWidth;
					if( centerX <= this.boardLeft || centerX >= this.boardRight ) {
						continue;
					}
				}
				this.drawNoteName(canvas, name, centerX, this.stringY(number), width);
			}
		}
	}

	private void drawNoteName(Canvas canvas, String name, float centerX, float centerY, float cellWidth) {
		float size = this.dp(10f);
		this.textPaint.setTextSize(size);
		float measured = this.textPaint.measureText(name);
		float room = (cellWidth * 0.78f);
		if( measured > room && measured > 0f ) {
			size = Math.max(this.dp(7.5f), ((size * room) / measured));
			this.textPaint.setTextSize(size);
			measured = this.textPaint.measureText(name);
		}
		float half = ((measured / 2f) + this.dp(2f));
		float halfHeight = Math.min(((this.rowHeight / 2f) - this.dp(0.5f)), (size * 0.72f));
		this.cellRect.set(centerX - half, centerY - halfHeight, centerX + half, centerY + halfHeight);
		this.platePaint.setColor(this.surface);
		canvas.drawRoundRect(this.cellRect, this.dp(3f), this.dp(3f), this.platePaint);

		this.textPaint.setColor(this.ink);
		canvas.drawText(name, centerX,
			centerY - ((this.textPaint.descent() + this.textPaint.ascent()) / 2f), this.textPaint);
	}

	/** Ten day buong o le trai (E B G D A E... khi len day chuan). */
	private void drawStringLabels(Canvas canvas) {
		this.textPaint.setTextSize(this.dp(11f));
		this.textPaint.setColor(this.ink);
		for(int number = 1; number <= this.stringCount; number ++) {
			String name = this.stringName(number);
			float y = (this.stringY(number)
					- ((this.textPaint.descent() + this.textPaint.ascent()) / 2f));
			canvas.drawText(name, (this.labelWidth / 2f), y, this.textPaint);
		}
	}

	private String stringName(int number) {
		int index = (number - 1);
		if( this.tuning == null || index < 0 || index >= this.tuning.length ) {
			return String.valueOf(number);
		}
		return TGMusicKeyUtils.sharpNoteName(this.tuning[index]);
	}

	// ------------------------------------------------------------- cham / keo

	@Override
	public boolean onTouchEvent(MotionEvent event) {
		switch(event.getActionMasked()) {
		case MotionEvent.ACTION_DOWN:
			this.cancelSettle();
			// Doc lai track NGAY TRUOC khi tinh: nguoi dung co the vua doi sang
			// track khac ma can dan chua kip biet.
			this.refreshFromCaret();
			this.downX = event.getX();
			this.downY = event.getY();
			this.lastX = this.downX;
			this.dragging = false;
			// Cua so soan nhac nam trong main_body: khong xin thi cu keo ngang
			// cua view nay bi khung ngoai cuop mat.
			if( this.getParent() != null ) {
				this.getParent().requestDisallowInterceptTouchEvent(true);
			}
			return true;

		case MotionEvent.ACTION_MOVE:
			if(!this.dragging
					&& Math.abs(event.getX() - this.downX) > this.touchSlop
					&& Math.abs(event.getX() - this.downX) > Math.abs(event.getY() - this.downY) ) {
				this.dragging = true;
			}
			if( this.dragging && this.fretWidth > 0f ) {
				float dx = (event.getX() - this.lastX);
				this.lastX = event.getX();
				this.firstFret = this.clampFirstFret(this.firstFret - (dx / this.fretWidth));
				this.invalidate();
			}
			return true;

		case MotionEvent.ACTION_UP:
			if( this.dragging ) {
				this.settleToNearestFret();
			} else {
				this.handleTap(this.downX, this.downY);
			}
			this.dragging = false;
			return true;

		case MotionEvent.ACTION_CANCEL:
			if( this.dragging ) {
				this.settleToNearestFret();
			}
			this.dragging = false;
			return true;

		default:
			return super.onTouchEvent(event);
		}
	}

	private void handleTap(float x, float y) {
		if( x < this.labelWidth ) {
			// Cot ten day khong phai nut: cham vao do khong dat not nao. De no
			// dat not cua ngan 0 thi mot cu vuot truot nhe tu le vao la mot not
			// khong ai goi.
			return;
		}
		int stringNumber = this.stringAt(y);
		int fret = this.fretAt(x);
		if( stringNumber < 1 || fret < 0 ) {
			return;
		}
		if( fret > this.maxFret ) {
			Toast.makeText(this.getContext(), this.getResources().getString(
					R.string.compose_neck_fret_too_high, this.maxFret), Toast.LENGTH_SHORT).show();
			return;
		}
		this.flashString = stringNumber;
		this.flashFret = fret;
		this.invalidate();
		this.removeCallbacks(this.clearFlash);
		this.postDelayed(this.clearFlash, FLASH_MS);

		this.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
		this.setContentDescription(this.getResources().getString(
				R.string.compose_neck_cell, stringNumber, fret));
		this.dropNote(stringNumber, fret);
	}

	/**
	 * Day gan nhat voi diem cham - CHIA HET ca ban can, khong co ke.
	 *
	 * <p>Mot hang chi cao ~25dp, duoi vung cham 48dp cua du an (xem ghi chu dau
	 * tep: chieu cao 170dp la cua chu du an chon de con thay ban nhac). Nen hang
	 * tren cung va hang duoi cung an ra tan mep view: khong co diem nao tren ban
	 * can lam cu cham roi vao khoang trong.
	 */
	private int stringAt(float y) {
		if( this.rowHeight <= 0f ) {
			return -1;
		}
		int row = (int) Math.floor((y - this.headerHeight) / this.rowHeight);
		return Math.max(1, Math.min(this.stringCount, row + 1));
	}

	private int fretAt(float x) {
		if( x < this.boardLeft ) {
			return 0; // cot day buong
		}
		if( this.fretWidth <= 0f ) {
			return -1;
		}
		// Luc dang truot do do (firstFret le) thi lay cua so da lam tron, de so
		// ngan nguoi dung DOC duoc tren noc dung bang so ngan duoc dat.
		int first = Math.round(this.firstFret);
		return (first + (int) Math.floor((x - this.boardLeft) / this.fretWidth));
	}

	// ------------------------------------------------------------------ chen

	/**
	 * Dat not vao dung cho con tro dang dung.
	 *
	 * <p>Bay DUNG bo thuoc tinh cua {@code TGNoteDragController.callDropNote} va
	 * {@code TGTapNoteController.callDropNote}, tru mot khac biet co y: nhip,
	 * phach, moc thoi gian va truong do KHONG do cham tren ban nhac ma lay tu
	 * CON TRO, do {@code TGActionContextFactoryImpl} dien san. Nen o day chi dat
	 * TRACK (de chac chan cung mot track voi TGString vua lay), STRING va FRET.
	 *
	 * <p>Khong dat {@code ATTRIBUTE_REST}: cham mot ngan tren can dan la dat mot
	 * NOT, luon luon. Cong tac dau lang tren hang truong do chi doi cach doc cu
	 * cham len BAN NHAC - de no doi luon y nghia cua can dan thi cham ngan 3 lai
	 * ra mot dau lang.
	 */
	private void dropNote(int stringNumber, int fret) {
		TGContext context = TGApplicationUtil.findContext(this);
		if( context == null ) {
			return;
		}
		TGTrack track = this.findCaretTrack();
		if( track == null ) {
			return;
		}
		TGString string = track.getString(stringNumber);
		if( string == null ) {
			return;
		}
		TGActionProcessor processor = new TGActionProcessor(context, TGDropNoteAction.NAME);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_STRING, string);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_FRET, Integer.valueOf(fret));
		processor.process();
	}

	// --------------------------------------------------------------- truot

	/**
	 * Tha tay thi truot nhe ve DUNG mot ngan, khong de lung chung giua hai ngan.
	 * Mau lay tu {@code FretboardView.settleToNearestFret} - mot cai da duoc
	 * chu du an bam thu nhieu tren hop hop am.
	 */
	private void settleToNearestFret() {
		final float from = this.firstFret;
		final float to = this.clampFirstFret(Math.round(this.firstFret));
		if( Math.abs(from - to) < 0.01f ) {
			this.firstFret = to;
			this.invalidate();
			return;
		}
		this.settleAnim = ValueAnimator.ofFloat(from, to);
		this.settleAnim.setDuration(SETTLE_MS);
		this.settleAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
			public void onAnimationUpdate(ValueAnimator animation) {
				TGNeckView.this.firstFret = ((Float) animation.getAnimatedValue()).floatValue();
				TGNeckView.this.invalidate();
			}
		});
		this.settleAnim.start();
	}

	private void cancelSettle() {
		if( this.settleAnim != null && this.settleAnim.isRunning() ) {
			this.settleAnim.cancel();
		}
		this.settleAnim = null;
	}
}
