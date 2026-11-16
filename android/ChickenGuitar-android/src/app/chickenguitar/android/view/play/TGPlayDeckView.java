package app.chickenguitar.android.view.play;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.animation.DecelerateInterpolator;

import app.chickenguitar.android.R;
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
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.player.base.MidiPlayerMode;
import app.chickenguitar.song.models.TGMeasureHeader;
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

	private Paint backgroundPaint;
	private Paint buttonPaint;
	private Paint glyphPaint;
	private Paint textPaint;
	private RectF rect;
	private Path path;

	private float pulse;
	private ValueAnimator pulseAnimator;
	private ValueAnimator slideAnimator;

	private boolean playing;
	private boolean metronome;
	private int pressedButton = -1;

	/** T31: trang thai cua hang toc do + hang doan lap. */
	private int speedPercent = 100;
	private boolean speedDragging;
	private int songTempo = 120;
	private int focusMeasure = 1;
	private int loopStart = -1;
	private int loopEnd = -1;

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

		this.setVisibility(GONE);
		// Do bong bang elevation (GPU). setShadowLayer bat ve bang CPU - dat hon
		// ma nhin khong khac gi o kich thuoc nay.
		this.setElevation(this.dp(10f));
		this.setOutlineProvider(new ViewOutlineProvider() {
			public void getOutline(View view, Outline outline) {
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
	}

	@Override
	protected void onDetachedFromWindow() {
		TGModeManager manager = this.findManager();
		if( manager != null ) {
			manager.removeListener(this);
		}
		this.handler.removeCallbacks(this.poll);
		this.stop(this.pulseAnimator);
		this.stop(this.slideAnimator);
		super.onDetachedFromWindow();
	}

	@Override
	protected void onMeasure(int widthSpec, int heightSpec) {
		this.setMeasuredDimension(Math.round(this.deckWidth()), Math.round(this.deckHeight()));
	}

	/**
	 * Be rong: du cho ba nut, VA du cho dong chu khoa. Khong lay rieng be rong
	 * cua nut - dong chu dai hon o vai ngon ngu va se bi cat cut (da dinh that o
	 * ban dau tien, tieng Viet dai hon tieng Anh).
	 */
	private float deckWidth() {
		float buttons = (this.pad() * 2f) + this.mainButton() + (this.sideButton() * 4f) + (this.gap() * 4f);
		float text = (this.pad() * 2f) + this.lockRowWidth() + this.dp(120f);
		return Math.max(buttons, text);
	}

	private float lockRowWidth() {
		float glyphSize = this.dp(7f);
		return (this.textPaint.measureText(this.getContext().getString(R.string.app_mode_play_locked)) + (glyphSize * 2f) + this.dp(8f));
	}

	private float deckHeight() {
		return this.pad() + this.lockRowHeight() + this.dp(6f) + this.speedRowHeight() + this.dp(6f) + this.mainButton() + this.pad();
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

	private float lockRowHeight() {
		return this.dp(20f);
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
		return (this.speedRowTop() + this.speedRowHeight() + this.dp(6f) + (this.mainButton() / 2f));
	}

	@Override
	protected void onDraw(Canvas canvas) {
		float w = this.getWidth();
		float h = this.getHeight();

		this.rect.set(0f, 0f, w, h);
		canvas.drawRoundRect(this.rect, this.dp(26f), this.dp(26f), this.backgroundPaint);

		this.drawLockRow(canvas, w);
		this.drawSpeedRow(canvas);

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

	/** Dang lap doan nao, hoac se bat dau phat tu dau. */
	private String statusText() {
		if( this.loopStart > 0 && this.loopEnd > 0 ) {
			return this.getContext().getString(R.string.play_deck_loop_range, this.loopStart, this.loopEnd);
		}
		if( this.loopStart > 0 ) {
			return this.getContext().getString(R.string.play_deck_loop_open, this.loopStart);
		}
		if( this.loopEnd > 0 ) {
			return this.getContext().getString(R.string.play_deck_loop_range, 1, this.loopEnd);
		}
		if( this.playing ) {
			return this.getContext().getString(R.string.play_deck_playing_at, this.focusMeasure);
		}
		return this.getContext().getString(R.string.play_deck_start_at, this.focusMeasure);
	}

	/**
	 * Dong "da khoa cham". Luc binh thuong la chu xam nhat - no la thong tin nen,
	 * khong phai thu dang duoc chu y. Khi nguoi dung vua cham vao ban nhac thi
	 * sang len mau cam roi mo dan ve: dung luc do no MOI la thu dang duoc chu y.
	 */
	private void drawLockRow(Canvas canvas, float w) {
		int color = COLOR_LOCK;
		if( this.pulse > 0f ) {
			color = blend(COLOR_LOCK, 0xFFFFB300, this.pulse);
		}
		this.textPaint.setColor(color);

		String label = this.getContext().getString(R.string.app_mode_play_locked);
		float glyphSize = this.dp(7f);
		float left = this.pad();
		float cy = (this.pad() + (this.lockRowHeight() / 2f));

		this.drawLockGlyph(canvas, (left + glyphSize), cy, glyphSize, color);
		canvas.drawText(label, (left + (glyphSize * 2f) + this.dp(8f)), (cy + this.dp(4.5f)), this.textPaint);

		// Ben phai cung hang: dang lap o nhip nao, hoac bam phat se bat dau tu
		// dau. Truoc T31 khong cho nao noi dieu nay nen chu du an tuong app
		// khong biet phat tu cho con tro - thuc ra engine lam dung tu dau.
		this.textPaint.setColor(this.isLoopOn() ? COLOR_ACCENT : COLOR_LOCK);
		this.textPaint.setTextAlign(Paint.Align.RIGHT);
		canvas.drawText(this.statusText(), (w - this.pad()), (cy + this.dp(4.5f)), this.textPaint);
		this.textPaint.setTextAlign(Paint.Align.LEFT);
	}

	private boolean isLoopOn() {
		return (this.loopStart > 0 || this.loopEnd > 0);
	}

	private void drawLockGlyph(Canvas canvas, float cx, float cy, float r, int color) {
		this.glyphPaint.setColor(color);
		this.glyphPaint.setStyle(Paint.Style.FILL);
		this.rect.set((cx - r), (cy - (r * 0.15f)), (cx + r), (cy + (r * 1.1f)));
		canvas.drawRoundRect(this.rect, (r * 0.3f), (r * 0.3f), this.glyphPaint);

		this.glyphPaint.setStyle(Paint.Style.STROKE);
		this.glyphPaint.setStrokeWidth(this.dp(1.5f));
		this.path.reset();
		this.path.moveTo((cx - (r * 0.55f)), (cy - (r * 0.1f)));
		this.path.lineTo((cx - (r * 0.55f)), (cy - (r * 0.75f)));
		this.path.quadTo(cx, (cy - (r * 1.7f)), (cx + (r * 0.55f)), (cy - (r * 0.75f)));
		this.path.lineTo((cx + (r * 0.55f)), (cy - (r * 0.1f)));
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
				this.path.reset();
				this.path.moveTo((cx - (g * 0.7f)), (cy - g));
				this.path.lineTo((cx + g), cy);
				this.path.lineTo((cx - (g * 0.7f)), (cy + g));
				this.path.close();
				canvas.drawPath(this.path, this.glyphPaint);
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

	@Override
	public boolean onTouchEvent(MotionEvent event) {
		int action = event.getActionMasked();
		if( action == MotionEvent.ACTION_DOWN ) {
			// Ca hang toc do (cao 34dp, tu mep trai toi so phan tram) deu bat
			// duoc cu keo, khong phai nham dung vao dau keo.
			if( this.isInSpeedRow(event.getY()) ) {
				this.speedDragging = true;
				this.updateSpeedFromTouch(event.getX());
				return true;
			}
			this.pressedButton = this.findButton(event.getX(), event.getY());
			this.invalidate();
			return true;
		}
		if( action == MotionEvent.ACTION_MOVE ) {
			if( this.speedDragging ) {
				this.updateSpeedFromTouch(event.getX());
			}
			return true;
		}
		if( action == MotionEvent.ACTION_UP ) {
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
			this.speedDragging = false;
			this.pressedButton = -1;
			this.invalidate();
		}
		return true;
	}

	private boolean isInSpeedRow(float y) {
		return (y >= this.speedRowTop() && y <= (this.speedRowTop() + this.speedRowHeight()));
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

	public void onModeChanged(TGAppMode mode) {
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
		try {
			TGTransport transport = TGTransport.getInstance(context);
			measure = transport.getFocusMeasureNumber();
			TGMeasureHeader header = transport.getSong().getMeasureHeader(measure - 1);
			if( header != null && header.getTempo() != null ) {
				tempo = header.getTempo().getQuarterValue();
			}
		} catch (Throwable throwable) {
			// Ban nhac co the dang bi thay giua chung - khong duoc de mot dong
			// chu hong lam chet ban dieu khien.
		}
		if( running != this.playing || metronomeOn != this.metronome || measure != this.focusMeasure
				|| tempo != this.songTempo || start != this.loopStart || end != this.loopEnd
				|| (!this.speedDragging && percent != this.speedPercent) ) {
			this.playing = running;
			this.metronome = metronomeOn;
			this.focusMeasure = measure;
			this.songTempo = tempo;
			this.loopStart = start;
			this.loopEnd = end;
			if(!this.speedDragging ) {
				this.speedPercent = percent;
			}
			this.invalidate();
		}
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

	private float dp(float value) {
		return (value * this.getResources().getDisplayMetrics().density);
	}
}
