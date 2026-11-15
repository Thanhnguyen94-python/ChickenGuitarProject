package app.chickenguitar.android.view.palette;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.LinearLayout;

import app.chickenguitar.android.application.TGApplicationUtil;
import app.chickenguitar.android.view.tablature.TGNoteDragController;
import app.chickenguitar.android.view.tablature.TGSongView;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.util.TGContext;

/**
 * Bang mau not de KEO vao ban nhac - T11.
 *
 * <p>Thiet ke theo muc "Nguyen tac giao dien" trong CLAUDE.md:
 * <ul>
 * <li>Khong co o nhap so nao. Truong do chon bang cach keo chinh hinh not do.
 * <li>Moi dich cham 56dp, tren muc toi thieu 48dp.
 * <li>Chi mot dai mong o tren, khong an cho ban nhac nhu ban phim so (T11 nguyen
 *     ban: ban phim chiem 1/4 man hinh).
 * <li>"Cham doi" va "Lang" la CONG TAC GAT (bam sang/toi), khong phai o danh dau:
 *     ca hai la thuoc tinh cua not sap keo, khong phai mot not rieng.
 * </ul>
 *
 * <p>Vi sao tu ve bang Canvas chu khong dung anh: hinh not phai net o moi mat do
 * diem anh, va bo anh cho 4 truong do x 2 trang thai la 8 file phai bao tri.
 *
 * <p>Cach bat su kien: con view bat tu {@code ACTION_DOWN} va GIU luong su kien
 * cho tung nguoi dung tha tay, ke ca khi ngon tay da ra ngoai bang mau. Nho vay
 * khong can dung khung keo-tha cua Android (no chi bao vi tri theo tung buoc
 * roi rac, va khong cho ve not mo theo y minh).
 */
public class TGNotePaletteView extends LinearLayout {

	/** Dich cham, tinh theo dp. Tren muc toi thieu 48dp cua CLAUDE.md. */
	private static final float ITEM_DP = 56f;
	private static final float PADDING_DP = 6f;

	private TGNoteDragController dragController;

	/** Cac nut truong do, de to dam cai dang chon. */
	private Item[] durationItems;
	private Item dottedItem;
	private Item restItem;

	private int selectedDuration = TGDuration.QUARTER;
	private boolean dotted;
	private boolean rest;

	public TGNotePaletteView(Context context) {
		super(context);
	}

	public TGNotePaletteView(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	@Override
	protected void onFinishInflate() {
		super.onFinishInflate();
		this.setOrientation(HORIZONTAL);
		int padding = this.dp(PADDING_DP);
		this.setPadding(padding, padding, padding, padding);
		this.buildItems();
	}

	private void buildItems() {
		this.durationItems = new Item[]{
				this.addItem(Item.KIND_DURATION, TGDuration.HALF, "Not trang"),
				this.addItem(Item.KIND_DURATION, TGDuration.QUARTER, "Not den"),
				this.addItem(Item.KIND_DURATION, TGDuration.EIGHTH, "Moc don"),
				this.addItem(Item.KIND_DURATION, TGDuration.SIXTEENTH, "Moc kep"),
		};
		this.dottedItem = this.addItem(Item.KIND_DOTTED, 0, "Cham doi");
		this.restItem = this.addItem(Item.KIND_REST, 0, "Dau lang");
		this.refreshItems();
	}

	private Item addItem(int kind, int durationValue, String description) {
		Item item = new Item(this.getContext(), kind, durationValue);
		item.setContentDescription(description);
		int size = this.dp(ITEM_DP);
		LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
		params.rightMargin = this.dp(4f);
		this.addView(item, params);
		return item;
	}

	private void refreshItems() {
		for (Item item : this.durationItems) {
			item.setActive(item.durationValue == this.selectedDuration);
		}
		this.dottedItem.setActive(this.dotted);
		this.restItem.setActive(this.rest);
	}

	private int dp(float value) {
		return Math.round(value * this.getResources().getDisplayMetrics().density);
	}

	private TGContext findContext() {
		return TGApplicationUtil.findContext(this);
	}

	private TGNoteDragController getDragController() {
		if (this.dragController == null) {
			this.dragController = TGSongViewController.getInstance(this.findContext()).getNoteDragController();
		}
		return this.dragController;
	}

	private TGSongView getSongView() {
		return TGSongViewController.getInstance(this.findContext()).getSongView();
	}

	/**
	 * Quy doi toa do tu mot con view cua bang mau sang he toa do cua
	 * {@code TGSongView}. Hai view nam o hai cho khac nhau trong cung mot cua so
	 * nen phai di qua toa do man hinh.
	 */
	private float[] toSongViewCoords(View source, MotionEvent event) {
		TGSongView songView = this.getSongView();
		if (songView == null) {
			return null;
		}
		int[] sourceLocation = new int[2];
		int[] targetLocation = new int[2];
		source.getLocationOnScreen(sourceLocation);
		songView.getLocationOnScreen(targetLocation);
		return new float[]{
				(sourceLocation[0] + event.getX()) - targetLocation[0],
				(sourceLocation[1] + event.getY()) - targetLocation[1],
		};
	}

	// ------------------------------------------------------------- mot o nut

	/** Mot nut trong bang mau. Tu ve hinh not, tu bat su kien keo. */
	private class Item extends View {

		static final int KIND_DURATION = 0;
		static final int KIND_DOTTED = 1;
		static final int KIND_REST = 2;

		private final int kind;
		private final int durationValue;

		private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
		private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
		private final Paint plate = new Paint(Paint.ANTI_ALIAS_FLAG);
		private final Path path = new Path();
		private final RectF rect = new RectF();

		private boolean active;
		private boolean dragStarted;
		private float downX;
		private float downY;

		Item(Context context, int kind, int durationValue) {
			super(context);
			this.kind = kind;
			this.durationValue = durationValue;

			this.stroke.setStyle(Paint.Style.STROKE);
			this.plate.setStyle(Paint.Style.FILL);
			this.setClickable(true);
			// Do bong (setShadowLayer) chi hoat dong khi ve bang CPU. Phai dat o
			// day, KHONG dat trong onDraw: doi lop ve trong onDraw se lam view tu
			// goi ve lai lien tuc.
			this.setLayerType(LAYER_TYPE_SOFTWARE, null);
		}

		void setActive(boolean active) {
			if (this.active != active) {
				this.active = active;
				this.invalidate();
			}
		}

		@Override
		protected void onDraw(Canvas canvas) {
			float w = this.getWidth();
			float h = this.getHeight();
			float density = this.getResources().getDisplayMetrics().density;

			// Lop noi: nen bo goc + do bong nhe, theo tham my chu du an muon.
			this.plate.setColor(this.active ? Color.argb(235, 28, 94, 180) : Color.argb(235, 250, 250, 252));
			this.plate.setShadowLayer(3f * density, 0f, 1.5f * density, Color.argb(70, 0, 0, 0));
			this.rect.set(2f * density, 2f * density, w - (2f * density), h - (2f * density));
			canvas.drawRoundRect(this.rect, 10f * density, 10f * density, this.plate);

			int ink = (this.active ? Color.WHITE : Color.argb(255, 28, 32, 40));
			this.fill.setColor(ink);
			this.fill.setStyle(Paint.Style.FILL);
			this.stroke.setColor(ink);
			this.stroke.setStrokeWidth(1.6f * density);

			if (this.kind == KIND_REST) {
				this.drawRest(canvas, w, h, density);
			} else if (this.kind == KIND_DOTTED) {
				this.drawNote(canvas, w, h, density, TGDuration.QUARTER, true);
			} else {
				this.drawNote(canvas, w, h, density, this.durationValue, false);
			}
		}

		/** Hinh not: dau not, duoi, va moc theo truong do. */
		private void drawNote(Canvas canvas, float w, float h, float density, int duration, boolean withDot) {
			float headWidth = (13f * density);
			float headHeight = (9.5f * density);
			float centerX = ((w / 2f) - (3f * density));
			float centerY = ((h / 2f) + (7f * density));

			this.rect.set(centerX - (headWidth / 2f), centerY - (headHeight / 2f),
					centerX + (headWidth / 2f), centerY + (headHeight / 2f));
			canvas.save();
			canvas.rotate(-20f, centerX, centerY);
			if (duration <= TGDuration.HALF) {
				canvas.drawOval(this.rect, this.stroke);
			} else {
				canvas.drawOval(this.rect, this.fill);
			}
			canvas.restore();

			float stemX = (centerX + (headWidth / 2f) - (0.8f * density));
			float stemTop = ((h / 2f) - (16f * density));
			canvas.drawLine(stemX, centerY - (1f * density), stemX, stemTop, this.stroke);

			int flags = (duration == TGDuration.EIGHTH ? 1 : (duration == TGDuration.SIXTEENTH ? 2 : 0));
			for (int i = 0; i < flags; i++) {
				float y = (stemTop + (i * (6f * density)));
				this.path.reset();
				this.path.moveTo(stemX, y);
				this.path.quadTo(stemX + (8f * density), y + (3f * density),
						stemX + (6f * density), y + (10f * density));
				canvas.drawPath(this.path, this.stroke);
			}

			if (withDot) {
				canvas.drawCircle(stemX + (6f * density), centerY, 2.2f * density, this.fill);
			}
		}

		/** Dau lang don: hinh ziczac quy uoc cua dau lang den. */
		private void drawRest(Canvas canvas, float w, float h, float density) {
			float x = (w / 2f);
			float top = ((h / 2f) - (13f * density));
			this.path.reset();
			this.path.moveTo(x - (4f * density), top);
			this.path.lineTo(x + (3f * density), top + (7f * density));
			this.path.lineTo(x - (3f * density), top + (13f * density));
			this.path.quadTo(x + (6f * density), top + (16f * density), x + (2f * density), top + (26f * density));
			this.stroke.setStrokeWidth(2.4f * density);
			canvas.drawPath(this.path, this.stroke);
		}

		@Override
		public boolean onTouchEvent(MotionEvent event) {
			switch (event.getActionMasked()) {
			case MotionEvent.ACTION_DOWN:
				this.downX = event.getX();
				this.downY = event.getY();
				this.dragStarted = false;
				// Bat buoc tra true de con nhan duoc MOVE/UP ke ca khi ngon tay
				// da ra ngoai o nut nay.
				return true;

			case MotionEvent.ACTION_MOVE:
				if (!this.dragStarted && this.isBeyondSlop(event)) {
					this.dragStarted = true;
					this.onDragBegin();
				}
				if (this.dragStarted) {
					this.onDragMove(event);
				}
				return true;

			case MotionEvent.ACTION_UP:
				if (this.dragStarted) {
					this.onDragMove(event);
					getDragController().endDrag();
				} else {
					this.onTapped();
				}
				this.dragStarted = false;
				return true;

			case MotionEvent.ACTION_CANCEL:
				if (this.dragStarted) {
					getDragController().cancelDrag();
				}
				this.dragStarted = false;
				return true;

			default:
				return super.onTouchEvent(event);
			}
		}

		private boolean isBeyondSlop(MotionEvent event) {
			int slop = ViewConfiguration.get(this.getContext()).getScaledTouchSlop();
			float dx = (event.getX() - this.downX);
			float dy = (event.getY() - this.downY);
			return ((dx * dx) + (dy * dy)) > (slop * slop);
		}

		/** Bam khong keo: chon truong do, hoac bat/tat cong tac. */
		private void onTapped() {
			if (this.kind == KIND_DURATION) {
				selectedDuration = this.durationValue;
			} else if (this.kind == KIND_DOTTED) {
				dotted = !dotted;
			} else {
				rest = !rest;
			}
			refreshItems();
		}

		private void onDragBegin() {
			int duration = (this.kind == KIND_DURATION ? this.durationValue : selectedDuration);
			boolean dragDotted = (this.kind == KIND_DOTTED || dotted);
			boolean dragRest = (this.kind == KIND_REST || rest);
			if (this.kind == KIND_DURATION) {
				selectedDuration = this.durationValue;
				refreshItems();
			}
			getDragController().startDrag(duration, dragDotted, dragRest);
		}

		private void onDragMove(MotionEvent event) {
			float[] point = toSongViewCoords(this, event);
			if (point != null) {
				getDragController().updateDrag(point[0], point[1]);
			}
		}
	}
}
