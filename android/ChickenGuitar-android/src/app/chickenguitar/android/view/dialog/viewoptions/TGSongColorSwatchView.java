package app.chickenguitar.android.view.dialog.viewoptions;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import app.chickenguitar.android.R;

/**
 * T46 - mot HANG MON MAU bam chon duoc cho mot doi tuong tren to nhac.
 *
 * <h3>Vi sao khong phai o nhap ma hex, khong phai Spinner</h3>
 * {@code CLAUDE.md}: day la app cam ung, khong phai phan mem may tinh. Mot ma
 * hex buoc nguoi dung tu tuong tuong ra mau; mot Spinner buoc ho mo ra, doc ten
 * mau, roi dong lai. O day ho <b>nhin thay chinh cai mau</b> va bam mot lan.
 *
 * <h3>Sau mon, khong phai tam</h3>
 * O chon trai het la MAC DINH (co nhan "Goc" ben duoi), roi 5 mon cua bang mau.
 * Sau mon la con so lon nhat con giu duoc vung cham 48dp o man hep nhat ma du
 * an nham (360dp: hop thoai rong 324dp / 6 = 54dp). Tam mon se ra 40dp - duoi
 * nguong, va {@code CLAUDE.md} noi ro vung cham khong duoi 48x48dp.
 *
 * <h3>Vien chon lay mau luc VE, khong phai luc tao</h3>
 * {@code R.color.dark_orange} doc trong {@code onDraw} nen no tu dung o ca hai
 * che do (#A85C00 tren nen sang, #FFB300 tren nen toi) - cach 1 cua BAY 41,
 * khong can ai goi lai.
 */
public class TGSongColorSwatchView extends View {

	/** Mot o = 1 mon mac dinh + 5 mon cua bang. Xem ghi chu dau file. */
	private static final int CELL_COUNT = 6;
	private static final float CELL_DP = 48f;
	private static final float CELL_PAD_DP = 4f;
	private static final float LABEL_SP = 10f;
	private static final float LABEL_LINE_DP = 14f;

	private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final RectF cell = new RectF();

	/** 6 mau that de ve, [0] la mau mac dinh. */
	private int[] colors = new int[CELL_COUNT];
	/** O dang duoc chon, 0 = dang dung mac dinh. */
	private int selected = 0;
	private String defaultLabel = "";
	private OnColorPickedListener listener;

	public interface OnColorPickedListener {
		/** index 0 = tra ve mac dinh; 1..5 = mon thu index cua bang mau. */
		void onColorPicked(int index, int argb);
	}

	public TGSongColorSwatchView(Context context) {
		super(context);
		this.init();
	}

	public TGSongColorSwatchView(Context context, AttributeSet attrs) {
		super(context, attrs);
		this.init();
	}

	private void init() {
		this.stroke.setStyle(Paint.Style.STROKE);
		this.text.setTextAlign(Paint.Align.CENTER);
		this.setClickable(true);
	}

	/**
	 * @param defaultColor mau mac dinh cua doi tuong (o trai het)
	 * @param swatchColors 5 mon cua bang mau
	 * @param selectedIndex 0 neu dang dung mac dinh, nguoc lai la 1..5
	 */
	public void setColors(int defaultColor, int[] swatchColors, int selectedIndex, String defaultLabel) {
		this.colors[0] = defaultColor;
		for (int i = 0; i < (CELL_COUNT - 1); i++) {
			this.colors[i + 1] = (i < swatchColors.length ? swatchColors[i] : defaultColor);
		}
		this.selected = Math.max(0, Math.min(selectedIndex, CELL_COUNT - 1));
		this.defaultLabel = (defaultLabel != null ? defaultLabel : "");
		this.invalidate();
	}

	public void setOnColorPickedListener(OnColorPickedListener listener) {
		this.listener = listener;
	}

	private float dp(float value) {
		return (value * this.getResources().getDisplayMetrics().density);
	}

	@Override
	protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
		// Cao vua du o mau + mot dong nhan. Khong nhan chieu cao tu XML de
		// khong co cho nao dat sai roi cat mat vung cham.
		int height = Math.round(this.dp(CELL_DP) + this.dp(CELL_PAD_DP * 2f) + this.dp(LABEL_LINE_DP));
		this.setMeasuredDimension(getDefaultSize(getSuggestedMinimumWidth(), widthMeasureSpec), height);
	}

	@Override
	protected void onDraw(Canvas canvas) {
		float cellWidth = (this.getWidth() / (float) CELL_COUNT);
		float pad = this.dp(CELL_PAD_DP);
		float radius = this.dp(10f);
		float accent = 0f;
		int accentColor = this.getResources().getColor(R.color.dark_orange, null);
		int inkColor = this.getResources().getColor(R.color.song_ink, null);
		float cellBottom = this.dp(CELL_DP) + pad;

		this.text.setTextSize(this.dp(LABEL_SP));

		for (int i = 0; i < CELL_COUNT; i++) {
			float left = (i * cellWidth);
			boolean picked = (i == this.selected);
			this.cell.set(left + pad, pad, (left + cellWidth) - pad, cellBottom);

			this.fill.setStyle(Paint.Style.FILL);
			this.fill.setColor(this.colors[i]);
			canvas.drawRoundRect(this.cell, radius, radius, this.fill);

			// Vien manh mau muc: mon giay gan trang nam tren the hop thoai sang
			// thi khong co vien se khong thay o dau den o dau.
			this.stroke.setColor(inkColor);
			this.stroke.setStrokeWidth(this.dp(1f));
			canvas.drawRoundRect(this.cell, radius, radius, this.stroke);

			if( picked ) {
				accent = this.dp(3f);
				this.stroke.setColor(accentColor);
				this.stroke.setStrokeWidth(accent);
				this.cell.inset(-accent, -accent);
				canvas.drawRoundRect(this.cell, radius + accent, radius + accent, this.stroke);
			}

			if( i == 0 && this.defaultLabel.length() > 0 ) {
				this.text.setColor(accentColor);
				this.text.setFakeBoldText(picked);
				canvas.drawText(this.defaultLabel, (left + (cellWidth / 2f)),
						(this.getHeight() - this.dp(3f)), this.text);
			}
		}
	}

	@Override
	public boolean onTouchEvent(MotionEvent event) {
		if( event.getActionMasked() != MotionEvent.ACTION_UP ) {
			return true;
		}
		float cellWidth = (this.getWidth() / (float) CELL_COUNT);
		int index = (int) Math.floor(event.getX() / Math.max(cellWidth, 1f));
		index = Math.max(0, Math.min(index, CELL_COUNT - 1));
		if( index != this.selected ) {
			this.selected = index;
			this.invalidate();
			if( this.listener != null ) {
				this.listener.onColorPicked(index, this.colors[index]);
			}
		}
		return true;
	}
}
