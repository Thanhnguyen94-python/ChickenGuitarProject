package app.chickenguitar.android.view.radial;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import app.chickenguitar.song.models.TGDuration;

/**
 * O chon bo giao dien cho vong chon not.
 *
 * <h3>Vi sao khong dung danh sach xo xuong hay nut chon tron</h3>
 * Ten bo ("Co khi", "De thuong") khong noi duoc bo do TRONG THE NAO. Nguoi dung
 * phai chon xong, dong hop thoai, mo vong ra xem, khong vua y thi quay lai -
 * ba buoc cho mot quyet dinh thuan thi giac. O day ve THANG mot mon that cua
 * tung bo de ho nhin la biet.
 *
 * <h3>Ve dung CO THAT, khong phong to</h3>
 * Mon mau ve o dung {@link #SAMPLE_DP} = co that cua mot mon tren vong. Phong
 * to cho dep se noi doi: bo nao o co that khong doc ra not gi thi chinh o chon
 * nay phai lo ra dieu do, truoc khi nguoi dung chon nham.
 */
public class TGRadialThemePickerView extends View {

	/** Dung bang ITEM_DP cua vong 1. Khong duoc phong to - xem ghi chu dau file. */
	private static final float SAMPLE_DP = 25f;
	private static final float LABEL_SP = 11f;
	private static final float TILE_PAD_DP = 6f;

	private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final RectF tile = new RectF();

	private int selected = TGRadialTheme.PRESET_DEFAULT;
	private OnThemePickedListener listener;

	public interface OnThemePickedListener {
		void onThemePicked(int preset);
	}

	public TGRadialThemePickerView(Context context) {
		super(context);
		this.init();
	}

	public TGRadialThemePickerView(Context context, AttributeSet attrs) {
		super(context, attrs);
		this.init();
	}

	private void init() {
		this.stroke.setStyle(Paint.Style.STROKE);
		this.text.setTextAlign(Paint.Align.CENTER);
		this.setClickable(true);
	}

	public void setSelected(int preset) {
		this.selected = preset;
		this.invalidate();
	}

	public void setOnThemePickedListener(OnThemePickedListener listener) {
		this.listener = listener;
	}

	private float dp(float value) {
		return (value * this.getResources().getDisplayMetrics().density);
	}

	@Override
	protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
		// Cao vua du: mon mau (duong kinh 2 x 25dp) + le + mot dong chu. Khong
		// nhan chieu cao tu XML de khong co cho nao dat sai roi cat mat mon mau.
		int height = Math.round((this.dp(SAMPLE_DP) * 2f) + this.dp(TILE_PAD_DP * 4f)
				+ this.dp(LABEL_SP * 1.6f));
		this.setMeasuredDimension(getDefaultSize(getSuggestedMinimumWidth(), widthMeasureSpec),
				height);
	}

	@Override
	protected void onDraw(Canvas canvas) {
		int count = TGRadialTheme.PRESET_COUNT;
		float tileWidth = (this.getWidth() / (float) count);
		float pad = this.dp(TILE_PAD_DP);
		float radius = this.dp(SAMPLE_DP);
		float labelHeight = this.dp(LABEL_SP * 1.6f);
		float sampleCy = (pad + (pad * 0.5f) + radius);

		this.text.setTextSize(this.dp(LABEL_SP));

		for (int i = 0; i < count; i++) {
			TGRadialTheme theme = TGRadialTheme.of(i);
			float left = (i * tileWidth);
			float cx = (left + (tileWidth / 2f));
			boolean picked = (i == this.selected);

			this.tile.set(left + pad, pad, (left + tileWidth) - pad,
					this.getHeight() - pad);
			// Nen cua o: lay mau de cua chinh bo do lam nen nhat, de thay ca bo
			// SANG hay TOI chu khong chi thay mot mon roi roi tren nen hop thoai.
			this.fill.setStyle(Paint.Style.FILL);
			this.fill.setColor(withAlpha(theme.plateIdle, picked ? 70 : 34));
			canvas.drawRoundRect(this.tile, this.dp(12f), this.dp(12f), this.fill);
			if (picked) {
				this.stroke.setColor(withAlpha(theme.accent, 255));
				this.stroke.setStrokeWidth(this.dp(2.4f));
				canvas.drawRoundRect(this.tile, this.dp(12f), this.dp(12f), this.stroke);
			}

			// Mon mau ve DUNG duong di ma vong dung: cung drawPlate, cung
			// TGNoteGlyph. Neu ve lai bang tay o day thi o chon se dep hon vong
			// that, va do la noi doi.
			theme.drawPlate(canvas, cx, sampleCy, radius,
					(picked ? theme.plateActive : theme.plateIdle), 255,
					this.fill, this.stroke, this.dp(1.5f));
			int ink = (picked ? theme.inkActive : theme.inkIdle);
			this.fill.setStyle(Paint.Style.FILL);
			this.fill.setColor(ink);
			this.stroke.setStyle(Paint.Style.STROKE);
			this.stroke.setStrokeCap(Paint.Cap.ROUND);
			this.stroke.setColor(ink);
			this.stroke.setStrokeWidth(
					Math.max(this.dp(1.5f), radius * 0.07f) * theme.glyphStrokeBoost);
			TGNoteGlyph.draw(canvas, cx, sampleCy, (radius * 1.55f), TGDuration.QUARTER,
					this.fill, this.stroke);

			this.text.setColor(picked ? withAlpha(theme.accent, 255)
					: Color.argb(210, 255, 255, 255));
			this.text.setFakeBoldText(picked);
			canvas.drawText(theme.label, cx,
					(this.getHeight() - pad - (labelHeight * 0.25f)), this.text);
		}
	}

	@Override
	public boolean onTouchEvent(MotionEvent event) {
		if (event.getActionMasked() != MotionEvent.ACTION_UP) {
			return true;
		}
		float tileWidth = (this.getWidth() / (float) TGRadialTheme.PRESET_COUNT);
		int index = (int) Math.floor(event.getX() / Math.max(tileWidth, 1f));
		index = Math.max(0, Math.min(index, TGRadialTheme.PRESET_COUNT - 1));
		if (index != this.selected) {
			this.selected = index;
			this.invalidate();
			if (this.listener != null) {
				this.listener.onThemePicked(index);
			}
		}
		return true;
	}

	private static int withAlpha(int color, int alpha) {
		return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
	}
}
