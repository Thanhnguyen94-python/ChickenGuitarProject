package app.chickenguitar.android.view.compose;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.Toast;

import app.chickenguitar.android.R;
import app.chickenguitar.android.action.TGActionProcessorListener;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.android.application.TGApplicationUtil;
import app.chickenguitar.android.view.dialog.viewoptions.TGViewOptionsPrefs;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.editor.action.duration.TGChangeDottedDurationAction;
import app.chickenguitar.editor.action.duration.TGSetDivisionTypeDurationAction;
import app.chickenguitar.editor.action.duration.TGSetEighthDurationAction;
import app.chickenguitar.editor.action.duration.TGSetHalfDurationAction;
import app.chickenguitar.editor.action.duration.TGSetQuarterDurationAction;
import app.chickenguitar.editor.action.duration.TGSetSixteenthDurationAction;
import app.chickenguitar.editor.action.duration.TGSetWholeDurationAction;
import app.chickenguitar.song.models.TGDivisionType;
import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.util.TGContext;

/**
 * HANG TRUONG DO - luon hien tren noc cua so soan nhac (T77).
 *
 * <p>Thu THAY THE vong chon not nua hinh tron. Vong bi bo, nhung viec cua no
 * khong bo theo: nguoi dung doi tron / trang / den / moc don / moc kep / cham
 * doi / dau lang gan nhu moi not mot lan, nen hang nay khong duoc giau sau mot
 * the - giau la bat bam hai lan cho moi not.
 *
 * <h3>Mot cu bam ghi vao HAI cho, co y</h3>
 * <ul>
 * <li><b>Con tro soan</b> - qua cac action co san ({@code TGSetQuarterDurationAction}
 *     ...). Day la cai ban phim so dung khi dat not.
 * <li><b>Kho tuy chon</b> - khoa {@code radial_duration} / {@code radial_dotted}.
 *     Day la cai {@code TGTapNoteController} doc khi nguoi dung cham thang len
 *     ban nhac. GIU NGUYEN ten khoa cu de khong mat cai nguoi dung da chon.
 * </ul>
 * Ghi mot cho thoi thi hai duong nhap lieu lech truong do nhau - da la loi that
 * cua vong chon not cu.
 *
 * <h3>Dau lang CO duoc luu</h3>
 * Vong cu giu {@code restMode} trong bo nho View va khong luu xuong prefs, nen
 * cu cham len ban nhac khong bao gio dat duoc dau lang (xem bao cao T69). Hang
 * nay luu, khoa {@code radial_rest}.
 *
 * <h3>Tu ve chu khong dung ImageButton</h3>
 * Bay o danh cho bay hinh not x hai trang thai = 14 tep anh phai bao tri, va
 * o che do toi mau trong XML chi duoc tra MOT lan luc thoi layout (BAY 41 /
 * T59). {@link TGNoteGlyph} ve san moi hinh bang Canvas, doc mau LUC VE.
 */
public class TGDurationRowView extends View {

	/** Trung voi {@code TGTapNoteController.KEY_DURATION}. */
	public static final String KEY_DURATION = "radial_duration";
	/** Trung voi {@code TGTapNoteController.KEY_DOTTED}. */
	public static final String KEY_DOTTED = "radial_dotted";
	/** Moi o T77 - vong chon not cu KHONG luu cai nay. */
	public static final String KEY_REST = "radial_rest";

	/** Vung cham toi thieu cho MOT o, theo luat 48dp cua du an. */
	private static final float MIN_CELL_DP = 48f;

	private static final int[] CELL_KINDS = new int[] {
		TGDuration.WHOLE,
		TGDuration.HALF,
		TGDuration.QUARTER,
		TGDuration.EIGHTH,
		TGDuration.SIXTEENTH,
		TGNoteGlyph.KIND_DOTTED,
		TGNoteGlyph.KIND_DIVISION,
		TGNoteGlyph.KIND_REST,
	};

	private static final int[] CELL_NAMES = new int[] {
		R.string.compose_duration_whole,
		R.string.compose_duration_half,
		R.string.compose_duration_quarter,
		R.string.compose_duration_eighth,
		R.string.compose_duration_sixteenth,
		R.string.compose_duration_dotted,
		// Dung lai dung cai ten cua khai niem nay trong app ("Lien ba") thay vi
		// de ra mot khoa chuoi thu hai cho cung mot thu - xem docs/TU-NGU.md.
		R.string.action_set_duration_division_type_3,
		R.string.compose_duration_rest,
	};

	/** Ten action dat truong do cho con tro. null = o bat/tat, khong co action. */
	private static final String[] CELL_ACTIONS = new String[] {
		TGSetWholeDurationAction.NAME,
		TGSetHalfDurationAction.NAME,
		TGSetQuarterDurationAction.NAME,
		TGSetEighthDurationAction.NAME,
		TGSetSixteenthDurationAction.NAME,
		TGChangeDottedDurationAction.NAME,
		// Lien 3 KHONG co action "dao qua lai" nhu cham doi - phai goi
		// TGSetDivisionTypeDurationAction voi mot ti le CU THE, xem activate().
		null,
		null,
	};

	private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint plate = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final RectF cellRect = new RectF();

	private int inkIdle;
	private int inkActive;
	private int plateActive;
	private int plateTouch;

	private int selectedDuration = TGDuration.QUARTER;
	private boolean dotted;
	/**
	 * O lien 3 dang bat? KHONG co khoa trong kho tuy chon, co y - xem
	 * {@link #syncFromCaret()}.
	 */
	private boolean triplet;
	private boolean restMode;

	/** O dang bi ngon tay de len - de "nen chi sang len luc cham" (T77 muc 4). */
	private int touchedCell = -1;
	private boolean longPressFired;

	/**
	 * Dem gio nhan giu, TU HEN chu khong dung bo nhan giu cua {@link View}.
	 *
	 * <p>Bo cua View nam trong {@code View.onTouchEvent}, ma o day
	 * {@link #onTouchEvent(MotionEvent)} khong goi {@code super} cho
	 * {@code ACTION_DOWN} (phai tu quan ly o nao dang bi de). Khong goi super
	 * thi khong ai hen gio, va nhan giu se khong bao gio no.
	 */
	private final Runnable longPressTask = new Runnable() {
		public void run() {
			TGDurationRowView.this.fireLongPress();
		}
	};

	public TGDurationRowView(Context context, AttributeSet attrs) {
		super(context, attrs);
		this.stroke.setStyle(Paint.Style.STROKE);
		this.setLongClickable(true);
		this.reloadColors();
		this.loadState();
	}

	// ------------------------------------------------------------------ mau

	/**
	 * Doc lai mau tu theme. Phai goi khi doi che do sang/toi: mau da tra mot lan
	 * thi khong ai tra lai lan hai (BAY 41).
	 */
	public void reloadColors() {
		this.inkIdle = this.themeColor(com.google.android.material.R.attr.colorOnSurface, 0xFF202020);
		this.inkActive = this.themeColor(com.google.android.material.R.attr.colorOnPrimary, 0xFFFFFFFF);
		this.plateActive = this.themeColor(com.google.android.material.R.attr.colorPrimary, 0xFF8B2635);
		// Vet sang luc cham: cung mau muc nhung rat mo - khong them mot mau moi
		// vao bo mau cua du an.
		this.plateTouch = ((this.inkIdle & 0x00FFFFFF) | 0x33000000);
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

	// --------------------------------------------------------------- trang thai

	private void loadState() {
		Context context = this.getContext();
		this.selectedDuration = TGViewOptionsPrefs.getInt(context, KEY_DURATION, TGDuration.QUARTER);
		this.dotted = TGViewOptionsPrefs.getBoolean(context, KEY_DOTTED, false);
		this.restMode = TGViewOptionsPrefs.getBoolean(context, KEY_REST, false);
	}

	private boolean isCellActive(int index) {
		int kind = CELL_KINDS[index];
		if( kind == TGNoteGlyph.KIND_DOTTED ) {
			return this.dotted;
		}
		if( kind == TGNoteGlyph.KIND_DIVISION ) {
			return this.triplet;
		}
		if( kind == TGNoteGlyph.KIND_REST ) {
			return this.restMode;
		}
		return (kind == this.selectedDuration);
	}

	// --------------------------------------------------------------------- do

	@Override
	protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
		float minCell = (MIN_CELL_DP * this.getResources().getDisplayMetrics().density);
		int minWidth = (int) Math.ceil(minCell * CELL_KINDS.length);
		int minHeight = (int) Math.ceil(minCell);
		this.setMeasuredDimension(
			resolveSizeAndState(minWidth, widthMeasureSpec, 0),
			resolveSizeAndState(minHeight, heightMeasureSpec, 0));
	}

	// --------------------------------------------------------------------- ve

	@Override
	protected void onDraw(Canvas canvas) {
		super.onDraw(canvas);
		int count = CELL_KINDS.length;
		float cellWidth = (this.getWidth() / (float) count);
		float height = this.getHeight();
		float glyphSize = (Math.min(cellWidth, height) * 0.74f);
		float radius = (8f * this.getResources().getDisplayMetrics().density);

		for(int i = 0; i < count; i ++) {
			float left = (i * cellWidth);
			boolean active = this.isCellActive(i);

			if( active || i == this.touchedCell ) {
				this.plate.setColor(active ? this.plateActive : this.plateTouch);
				this.cellRect.set(left + 2f, 2f, left + cellWidth - 2f, height - 2f);
				canvas.drawRoundRect(this.cellRect, radius, radius, this.plate);
			}
			int ink = (active ? this.inkActive : this.inkIdle);
			this.fill.setColor(ink);
			this.stroke.setColor(ink);
			this.stroke.setStrokeWidth(Math.max(1.5f, (glyphSize / 22f)));

			TGNoteGlyph.draw(canvas, left + (cellWidth / 2f), height / 2f, glyphSize,
					CELL_KINDS[i], this.fill, this.stroke);
		}
	}

	// ------------------------------------------------------------------- cham

	@Override
	public boolean onTouchEvent(MotionEvent event) {
		int index = this.cellAt(event.getX());
		switch(event.getActionMasked()) {
		case MotionEvent.ACTION_DOWN:
			this.touchedCell = index;
			this.longPressFired = false;
			this.invalidate();
			this.postDelayed(this.longPressTask, ViewConfiguration.getLongPressTimeout());
			return true;
		case MotionEvent.ACTION_MOVE:
			if( index != this.touchedCell ) {
				// Ngon tay da truot sang o khac -> huy, dung dat nham truong do.
				this.cancelLongPress();
				this.touchedCell = -1;
				this.invalidate();
			}
			return true;
		case MotionEvent.ACTION_UP:
			this.cancelLongPress();
			int pressed = this.touchedCell;
			this.touchedCell = -1;
			this.invalidate();
			if( pressed >= 0 && pressed == index && !this.longPressFired ) {
				this.activate(pressed);
			}
			return true;
		case MotionEvent.ACTION_CANCEL:
			this.cancelLongPress();
			this.touchedCell = -1;
			this.invalidate();
			return true;
		default:
			break;
		}
		return super.onTouchEvent(event);
	}

	@Override
	public void cancelLongPress() {
		this.removeCallbacks(this.longPressTask);
		super.cancelLongPress();
	}

	/** Nhan giu mot o thi hien ten no - cung co che voi cac nut trong cua so. */
	private void fireLongPress() {
		int index = this.touchedCell;
		if( index < 0 ) {
			return;
		}
		this.longPressFired = true;
		this.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
		Toast.makeText(this.getContext(), CELL_NAMES[index], Toast.LENGTH_SHORT).show();
	}

	private int cellAt(float x) {
		int count = CELL_KINDS.length;
		if( this.getWidth() <= 0 ) {
			return -1;
		}
		int index = (int) (x / (this.getWidth() / (float) count));
		return (index >= 0 && index < count ? index : -1);
	}

	/**
	 * Mot o vua duoc bam.
	 *
	 * <p><b>Con tro soan la nguon su that, khong phai kho tuy chon.</b> Phai
	 * doc trang thai cua con tro TRUOC khi quyet dinh goi action nao: cham doi
	 * chi co action DAO ({@code TGChangeDottedDurationAction}), nen neu hang nay
	 * tin vao cai minh nho ma con tro dang khac thi mot cu bam lat nguoc dung
	 * cai nguoi dung khong muon. Da thay that tren may: prefs nho "cham doi" tu
	 * phien truoc, con tro thi khong, bam mot cai la ca ba not ra cham doi.
	 */
	private void activate(int index) {
		int kind = CELL_KINDS[index];
		TGDuration caretDuration = this.findCaretDuration();

		if( kind == TGNoteGlyph.KIND_REST ) {
			// Dau lang khong co trang thai tuong ung tren con tro - chi la cach
			// doc cu cham tiep theo. Khong goi action nao.
			this.restMode = !this.restMode;
		} else if( kind == TGNoteGlyph.KIND_DIVISION ) {
			// Bat = 3:2, tat = 1:1. Doc con tro chu khong tin cai minh nho,
			// cung ly do voi cham doi o nhanh duoi.
			boolean wanted = !this.isCaretTriplet(caretDuration);
			this.setCaretDivision(caretDuration, wanted ? TGDivisionType.TRIPLET : TGDivisionType.NORMAL);
			this.triplet = wanted;
		} else if( kind == TGNoteGlyph.KIND_DOTTED ) {
			boolean wanted = !this.dotted;
			if( caretDuration == null || caretDuration.isDotted() != wanted ) {
				this.fireAction(CELL_ACTIONS[index]);
			}
			this.dotted = wanted;
		} else {
			// Cac {@code TGSet*DurationAction} deu XOA cham doi khi dat gia tri
			// moi - nen trang thai sau cu bam la biet truoc, khong phai doan.
			this.fireAction(CELL_ACTIONS[index]);
			this.selectedDuration = kind;
			this.dotted = false;
		}
		// Lien am KHONG bi doi truong do xoa: cac TGSet*DurationAction chi dung
		// toi value/dotted/doubleDotted (da doc tung action mot). Nen o day khong
		// phai dat lai this.triplet - va cung khong doc lai duoc, action chay o
		// luong khac, doc ngay thi van la gia tri cu.
		this.saveState();
		this.invalidate();
		this.setContentDescription(this.getResources().getString(CELL_NAMES[index]));
	}

	private void fireAction(String actionName) {
		if( actionName == null ) {
			return;
		}
		TGContext context = TGApplicationUtil.findContext(this);
		if( context != null ) {
			new TGActionProcessorListener(context, actionName).processEvent(this, null);
		}
	}

	/** Con tro dang o lien 3 (3:2)? */
	private boolean isCaretTriplet(TGDuration caretDuration) {
		return (caretDuration != null && caretDuration.getDivision() != null
				&& caretDuration.getDivision().isEqual(TGDivisionType.TRIPLET));
	}

	/**
	 * Dat ti le lien am cho not dang chon.
	 *
	 * <p>Khong dung {@link #fireAction(String)} duoc: action nay can HAI thuoc
	 * tinh (truong do + ti le), giong cach {@code TGDivisionTypeDialogController}
	 * goi no. {@code TGChangeDivisionTypeDurationAction} co san chi dao qua lai
	 * 1:1 <-> 3:2 va se tat nham khi not dang o mot ti le khac (5:4 chang han),
	 * nen o day dat thang gia tri muon co.
	 */
	private void setCaretDivision(TGDuration caretDuration, TGDivisionType divisionType) {
		TGContext context = TGApplicationUtil.findContext(this);
		if( context == null || caretDuration == null ) {
			return;
		}
		TGActionProcessorListener processor = new TGActionProcessorListener(
				context, TGSetDivisionTypeDurationAction.NAME);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_DURATION, caretDuration);
		processor.setAttribute(TGSetDivisionTypeDurationAction.PROPERTY_DIVISION_TYPE, divisionType);
		processor.processEvent(this, null);
	}

	/**
	 * Truong do con tro soan dang giu, hoac null khi chua co bai nao mo.
	 *
	 * <p>Tra ve chinh doi tuong cua con tro (khong phai ban sao) - day cung la
	 * doi tuong ma cac action truong do sua tai cho.
	 */
	private TGDuration findCaretDuration() {
		TGContext context = TGApplicationUtil.findContext(this);
		if( context == null ) {
			return null;
		}
		TGSongViewController controller = TGSongViewController.getInstance(context);
		if( controller == null || controller.isDisposed() || controller.getCaret() == null ) {
			return null;
		}
		return controller.getCaret().getDuration();
	}

	/**
	 * Dat lai hinh hien cua hang theo con tro soan, va ghi ca hai vao kho tuy
	 * chon de duong CHAM LEN BAN NHAC dung cung mot truong do.
	 *
	 * <p>Goi moi lan cua so hien ra: con tro khong nho lai truong do qua cac lan
	 * mo app, con prefs thi co, nen hai ben bat dau lech nhau. Khong dong bo thi
	 * hang nay hien mot dang ma not ra mot neo.
	 */
	public void syncFromCaret() {
		TGDuration caretDuration = this.findCaretDuration();
		if( caretDuration == null ) {
			return;
		}
		this.selectedDuration = caretDuration.getValue();
		this.dotted = caretDuration.isDotted();
		this.triplet = this.isCaretTriplet(caretDuration);
		this.saveState();
		this.invalidate();
	}

	private void saveState() {
		Context context = this.getContext();
		TGViewOptionsPrefs.save(context, KEY_DURATION, this.selectedDuration);
		TGViewOptionsPrefs.save(context, KEY_DOTTED, this.dotted);
		TGViewOptionsPrefs.save(context, KEY_REST, this.restMode);
	}
}
