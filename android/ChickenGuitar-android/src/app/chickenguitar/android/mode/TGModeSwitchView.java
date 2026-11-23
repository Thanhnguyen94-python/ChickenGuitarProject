package app.chickenguitar.android.mode;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.animation.DecelerateInterpolator;
import android.widget.Toast;

import app.chickenguitar.android.R;
import app.chickenguitar.android.application.TGApplicationUtil;
import app.chickenguitar.util.TGContext;

/**
 * Chip doi che do (T24): mot vien thuoc noi, ba o - Xem / Soan / Phat.
 *
 * <h3>Vi sao la chip noi chu khong phai thanh cong cu, cung khong phai toast</h3>
 * <ul>
 * <li><b>Phai o lai tren man hinh.</b> Da co tien le dat gia: che do phoi canh
 *     chan soan nhac ma chi noi bang toast troi qua vai giay - chu du an tuong
 *     app mat han luoi cong cu. Mot che do tat bot chuc nang thi khong duoc im
 *     lang, va cung khong duoc chi noi mot lan roi bien mat.
 * <li><b>Mot cu cham la doi.</b> Ba o deu hien san, cham thang vao o nao la vao
 *     che do do - khong phai mo bang chon roi chon tiep, cung khong phai di tim
 *     trong cai dat.
 * <li><b>Khong an cho cua ban nhac.</b> No DE LEN tren ban nhac, cao 38dp, rong
 *     khoang 1/8 be ngang may tinh bang. Thanh cong cu thuong tru thi chu du an
 *     da bac mot lan roi.
 * <li><b>Mau nhan dien.</b> Xem xanh ngoc, Soan vang, Phat xanh la - nhin mot
 *     cai la biet dang o dau, khong phai doc chu.
 * </ul>
 *
 * <h3>Muot</h3>
 * O dang chon la mot vien sang TRUOT giua ba o bang {@link ValueAnimator} co noi
 * suy, khong nhay. View chi ve vai hinh bo goc nen mot khung ton phan nghin giay.
 * Do bong lam bang {@code setElevation} (GPU), KHONG dung {@code setShadowLayer}
 * vi cai do bat ve bang CPU.
 */
public class TGModeSwitchView extends View implements TGModeListener {

	private static final TGAppMode[] MODES = { TGAppMode.VIEW, TGAppMode.EDIT, TGAppMode.PLAY };

	/** Thoi gian vien sang truot sang o khac. */
	private static final int SLIDE_MS = 220;
	/** Mot nhip nhap nhay khi thao tac sua bi tu choi. */
	private static final int PULSE_MS = 240;

	/*
	 * T45b: ba mau nay truoc day ghi cung o day (vien thuoc xam lanh
	 * #1C2024, chu xam lam #B9C2C9). Hai cai dau lac khoi bang mau go/ho phach
	 * cua app, va vi la so cung nen khong the doi theo che do sang/toi: o che
	 * do toi to giay CUNG la go cam nen vien thuoc den gan nhu tan vao nen,
	 * ba o che do nhin ra thanh mot mang mo - dung cai chu du an bao. Nay lay
	 * tu res/values(-night)/colors.xml, doc tai luc ve nen doi che do la doi
	 * theo ngay (BAY 40: Activity khong bi dung lai).
	 */

	private Paint backgroundPaint;
	private Paint highlightPaint;
	private Paint labelPaint;
	private Paint glyphPaint;
	private Paint pulsePaint;
	private RectF rect;
	private Path glyph;

	/** Vi tri vien sang, tinh theo chi so o (co the la 1.4 luc dang truot). */
	private float highlightIndex;
	private ValueAnimator slideAnimator;

	/** 0 = khong nhap nhay, 1 = dam nhat. */
	private float pulse;
	private ValueAnimator pulseAnimator;

	private int selected;

	/** Khong hien lai loi nhan lien tuc khi nguoi dung cham nhieu lan. */
	private static final long TOAST_INTERVAL_MS = 2500L;
	private long lastToastTime;

	public TGModeSwitchView(Context context) {
		super(context);
		this.init();
	}

	public TGModeSwitchView(Context context, AttributeSet attrs) {
		super(context, attrs);
		this.init();
	}

	private void init() {
		this.backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

		this.highlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

		this.labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
		this.labelPaint.setTextAlign(Paint.Align.CENTER);
		this.labelPaint.setTextSize(this.dp(12.5f));
		this.labelPaint.setFakeBoldText(true);

		this.glyphPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
		this.glyphPaint.setStyle(Paint.Style.STROKE);
		this.glyphPaint.setStrokeWidth(this.dp(1.6f));
		this.glyphPaint.setStrokeCap(Paint.Cap.ROUND);

		this.pulsePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
		this.pulsePaint.setStyle(Paint.Style.STROKE);
		this.pulsePaint.setStrokeWidth(this.dp(2f));

		this.rect = new RectF();
		this.glyph = new Path();

		this.setElevation(this.dp(6f));
		this.setOutlineProvider(new ViewOutlineProvider() {
			public void getOutline(View view, Outline outline) {
				float radius = (view.getHeight() / 2f);
				outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
			}
		});
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		TGModeManager manager = this.findManager();
		if( manager != null ) {
			manager.addListener(this);
			this.selected = this.indexOf(manager.getMode());
			this.highlightIndex = this.selected;
			this.invalidate();
		}
	}

	@Override
	protected void onDetachedFromWindow() {
		TGModeManager manager = this.findManager();
		if( manager != null ) {
			manager.removeListener(this);
		}
		this.stop(this.slideAnimator);
		this.stop(this.pulseAnimator);
		super.onDetachedFromWindow();
	}

	@Override
	protected void onMeasure(int widthSpec, int heightSpec) {
		int height = Math.round(this.dp(38f));
		int width = Math.round(this.segmentWidth() * MODES.length);
		this.setMeasuredDimension(width, height);
	}

	/**
	 * Be rong mot o: du cho chu dai nhat + hinh ve, va khong duoi 52dp cho du
	 * vung cham (quy tac cam ung cua du an: khong duoi 48dp).
	 */
	private float segmentWidth() {
		float widest = 0f;
		for(TGAppMode mode : MODES) {
			widest = Math.max(widest, this.labelPaint.measureText(this.getContext().getString(mode.getLabelRes())));
		}
		return Math.max(this.dp(52f), (widest + this.dp(34f)));
	}

	@Override
	protected void onDraw(Canvas canvas) {
		float w = this.getWidth();
		float h = this.getHeight();
		float radius = (h / 2f);
		float segment = (w / MODES.length);

		this.rect.set(0f, 0f, w, h);
		this.backgroundPaint.setColor(this.color(R.color.mode_chip_bg));
		canvas.drawRoundRect(this.rect, radius, radius, this.backgroundPaint);

		// Vien sang cua o dang chon. Mau lay theo che do DANG CHON (khong theo vi
		// tri truot) nen luc truot mau doi ngay, chi hinh la di chuyen.
		float inset = this.dp(3f);
		float left = ((this.highlightIndex * segment) + inset);
		this.rect.set(left, inset, (left + segment - (inset * 2f)), (h - inset));
		this.highlightPaint.setColor(this.color(MODES[this.selected].getAccentColorRes()));
		canvas.drawRoundRect(this.rect, (radius - inset), (radius - inset), this.highlightPaint);

		int colorActive = this.color(R.color.mode_chip_label_active);
		int colorIdle = this.color(R.color.mode_chip_label_idle);
		for(int i = 0; i < MODES.length; i++) {
			boolean active = (i == this.selected);
			float centerX = ((i + 0.5f) * segment);
			int color = (active ? colorActive : colorIdle);

			this.labelPaint.setColor(color);
			this.glyphPaint.setColor(color);

			this.drawGlyph(canvas, MODES[i], centerX, (h * 0.36f), this.dp(6.5f));

			String label = this.getContext().getString(MODES[i].getLabelRes());
			canvas.drawText(label, centerX, (h * 0.86f), this.labelPaint);
		}

		if( this.pulse > 0f ) {
			// Nhap nhay o RIA chip: mat nguoi dung bi keo ve dung cho giai thich
			// vi sao thao tac vua roi khong an.
			this.pulsePaint.setColor(this.color(MODES[this.selected].getAccentColorRes()));
			this.pulsePaint.setAlpha(Math.round(255f * this.pulse));
			float p = this.dp(1.5f);
			this.rect.set(p, p, (w - p), (h - p));
			canvas.drawRoundRect(this.rect, radius, radius, this.pulsePaint);
		}
	}

	/**
	 * Ba hinh nhan dien che do, ve bang duong net chu khong dung anh: o cho chi
	 * 13dp thi anh bitmap nhoe, con duong net thi ro o moi mat do diem anh.
	 */
	private void drawGlyph(Canvas canvas, TGAppMode mode, float cx, float cy, float r) {
		this.glyph.reset();
		if( mode == TGAppMode.VIEW ) {
			// Con mat
			this.glyph.moveTo((cx - r), cy);
			this.glyph.quadTo(cx, (cy - (r * 1.25f)), (cx + r), cy);
			this.glyph.quadTo(cx, (cy + (r * 1.25f)), (cx - r), cy);
			canvas.drawPath(this.glyph, this.glyphPaint);
			canvas.drawCircle(cx, cy, (r * 0.34f), this.glyphPaint);
		} else if( mode == TGAppMode.EDIT ) {
			// But chi
			this.glyph.moveTo((cx - (r * 0.85f)), (cy + (r * 0.85f)));
			this.glyph.lineTo((cx - (r * 0.4f)), (cy + (r * 0.95f)));
			this.glyph.lineTo((cx + (r * 0.95f)), (cy - (r * 0.6f)));
			this.glyph.lineTo((cx + (r * 0.5f)), (cy - r));
			this.glyph.close();
			canvas.drawPath(this.glyph, this.glyphPaint);
		} else {
			// Tam giac phat
			this.glyph.moveTo((cx - (r * 0.6f)), (cy - (r * 0.9f)));
			this.glyph.lineTo((cx + (r * 0.95f)), cy);
			this.glyph.lineTo((cx - (r * 0.6f)), (cy + (r * 0.9f)));
			this.glyph.close();
			canvas.drawPath(this.glyph, this.glyphPaint);
		}
	}

	@Override
	public boolean onTouchEvent(MotionEvent event) {
		if( event.getActionMasked() != MotionEvent.ACTION_UP ) {
			// Giu lai ca chuoi cu cham: tra false o ACTION_DOWN thi cac su kien
			// sau khong den nua va chip se khong bao gio nhan duoc cu cham.
			return true;
		}
		float x = event.getX();
		if( x < 0f || x > this.getWidth() || event.getY() < 0f || event.getY() > this.getHeight() ) {
			return true;
		}
		int index = (int) (x / (this.getWidth() / (float) MODES.length));
		index = Math.max(0, Math.min(index, (MODES.length - 1)));

		TGModeManager manager = this.findManager();
		if( manager != null ) {
			manager.setMode(MODES[index]);
		}
		return true;
	}

	public void onModeChanged(final TGAppMode mode) {
		// Co the dang o luong khac: interceptor chay truoc khi lenh duoc dua ve
		// luong giao dien. ValueAnimator chi chay duoc o luong giao dien.
		if( Looper.myLooper() != Looper.getMainLooper() ) {
			this.post(new Runnable() {
				public void run() {
					TGModeSwitchView.this.onModeChanged(mode);
				}
			});
			return;
		}
		int index = this.indexOf(mode);
		if( index == this.selected ) {
			return;
		}
		this.selected = index;
		this.stop(this.slideAnimator);
		this.slideAnimator = ValueAnimator.ofFloat(this.highlightIndex, index);
		this.slideAnimator.setDuration(SLIDE_MS);
		this.slideAnimator.setInterpolator(new DecelerateInterpolator());
		this.slideAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
			public void onAnimationUpdate(ValueAnimator animation) {
				TGModeSwitchView.this.highlightIndex = ((Float) animation.getAnimatedValue()).floatValue();
				TGModeSwitchView.this.invalidate();
			}
		});
		this.slideAnimator.start();
	}

	public void onEditBlocked(final TGAppMode mode) {
		if( Looper.myLooper() != Looper.getMainLooper() ) {
			this.post(new Runnable() {
				public void run() {
					TGModeSwitchView.this.onEditBlocked(mode);
				}
			});
			return;
		}
		this.explain(mode);
		this.stop(this.pulseAnimator);
		this.pulseAnimator = ValueAnimator.ofFloat(0f, 1f, 0f, 1f, 0f);
		this.pulseAnimator.setDuration(PULSE_MS * 2);
		this.pulseAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
			public void onAnimationUpdate(ValueAnimator animation) {
				TGModeSwitchView.this.pulse = ((Float) animation.getAnimatedValue()).floatValue();
				TGModeSwitchView.this.invalidate();
			}
		});
		this.pulseAnimator.start();
	}

	/**
	 * Noi RO vi sao thao tac khong an. Loi nhan nay chi la THEM VAO cho nhip nhap
	 * nhay va cho chinh cai chip - chip moi la thu o lai tren man hinh. Da co
	 * tien le: chi co toast thi nguoi dung tuong app mat chuc nang.
	 */
	private void explain(TGAppMode mode) {
		long now = System.currentTimeMillis();
		if( (now - this.lastToastTime) < TOAST_INTERVAL_MS ) {
			return;
		}
		this.lastToastTime = now;
		Toast.makeText(this.getContext(), mode.getHintRes(), Toast.LENGTH_SHORT).show();
	}

	private void stop(ValueAnimator animator) {
		if( animator != null && animator.isRunning() ) {
			animator.cancel();
		}
	}

	private int indexOf(TGAppMode mode) {
		for(int i = 0; i < MODES.length; i++) {
			if( MODES[i] == mode ) {
				return i;
			}
		}
		return 0;
	}

	private TGModeManager findManager() {
		TGContext context = TGApplicationUtil.findContext(this);
		return (context != null ? TGModeManager.getInstance(context) : null);
	}

	/**
	 * Doc mau tai LUC VE, khong nho lai. Doi che do sang/toi khong dung lai
	 * Activity (BAY 40), nhung {@code Resources} thi da doi roi - nen doc o day
	 * la tu dung, khong can ai goi lai. Mot lan ve la ba bon lan tra bang,
	 * khong dang ke.
	 */
	private int color(int colorRes) {
		return this.getResources().getColor(colorRes, null);
	}

	private float dp(float value) {
		return (value * this.getResources().getDisplayMetrics().density);
	}
}
