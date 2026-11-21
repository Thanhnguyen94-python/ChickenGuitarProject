package app.chickenguitar.android.view.tablature;

import java.util.List;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.DisplayMetrics;
import android.view.View;

import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.graphics.control.TGHitTester;
import app.chickenguitar.graphics.control.TGLayout;
import app.chickenguitar.graphics.control.TGNoteImpl;
import app.chickenguitar.graphics.control.TGScoreSelection;
import app.chickenguitar.ui.resource.UIRectangle;

/**
 * Quet chon hinh chu nhat tren khuon nhac (T35).
 *
 * <h3>Mo hinh thao tac (chu du an chot, khong duoc doi)</h3>
 * <ul>
 * <li>Keo tu <b>vung trong</b> cua khuon nhac = quet chon hinh chu nhat.
 * <li>Keo tu <b>tren mot not</b> = danh cho viec di chuyen/sua not do.
 * <li>Keo tu <b>vong tron chon not</b> = dat not ({@link TGNoteDragController}).
 * <li><b>Khong co quy uoc trai&rarr;phai / phai&rarr;trai.</b> Hai chieu keo cho
 *     ket qua y nhau - {@link TGScoreSelection} tu chuan hoa hai dau.
 * </ul>
 *
 * <h3>Chi song o che do Soan</h3>
 * Cong duy nhat la {@link TGModeManager#canEdit()}. Hoi o {@link #begin} (de khong
 * arm) va o {@link #draw} (de khong con gi tren man hinh neu nguoi dung doi che do
 * giua duong). Hoi o hai cho vi mot cu doi che do co the xay ra giua luc dang keo.
 *
 * <h3>Ve o TANG PHAN CUNG, khong ve vao anh dem</h3>
 * {@link #draw} nhan {@code android.graphics.Canvas} cua
 * {@link TGSongView#onDraw} - tang duoc tang toc phan cung. KHONG di qua
 * {@code UIPainter} / {@code TGSongViewLayoutPainter}: anh dem ca ban nhac ve bang
 * Canvas phan mem, da do that la 40,5ms moi khung so voi 2,0ms o tang nay
 * (BAY 4 trong {@code docs/ORIENT.md}).
 *
 * <h3>Khong co hieu ung mo dan khi chot vung chon - co y</h3>
 * Mot hieu ung mo dan can mot vong {@code postInvalidateOnAnimation}, va moi
 * khung cua vong do lam {@code TGSongView.onDraw} ve lai anh dem ca ban nhac
 * (19-20ms, no T7c). Hieu ung 160ms se ra 8 khung giat. Khong co hieu ung con
 * hon hieu ung giat; ban than cu keo da la phan hoi lien tuc roi.
 *
 * <h3>Cho noi cho buoc sau (xoa / chuyen quang / doi truong do)</h3>
 * {@link #getSelection()} tra ve mot {@link TGScoreSelection} gom be, khoang
 * tick va khoang day. Lenh moi chi can doc sau gia tri do - khong can biet gi
 * ve cu chi hay ve viec ve.
 */
public class TGMarqueeController {

	/** Mau chu dao cua app (colorPrimary #FF8F00). Giu mot cho de doi mot lan. */
	private static final int ACCENT_R = 0xFF;
	private static final int ACCENT_G = 0x8F;
	private static final int ACCENT_B = 0x00;

	/** Do mo cua long khung dang keo. */
	private static final int ALPHA_DRAG_FILL = 38;
	/** Do mo cua vien khung dang keo. */
	private static final int ALPHA_DRAG_STROKE = 215;
	/** Do mo cua dai vung chon da chot. */
	private static final int ALPHA_BAND = 46;
	/** Do mo cua o to sang quanh tung not. */
	private static final int ALPHA_NOTE = 105;

	private static final float STROKE_DP = 1.8f;
	private static final float CORNER_DP = 3f;

	private TGSongViewController controller;

	private boolean dragging;
	private float anchorX;
	private float anchorY;
	private float currentX;
	private float currentY;

	/** Vung chon DA CHOT (sau khi nha tay). Dang keo thi ve theo khung tam. */
	private TGScoreSelection selection;
	/** Vung chon tam trong luc keo, de to sang not ngay khi dang keo. */
	private TGScoreSelection preview;

	private Paint dragFillPaint;
	private Paint dragStrokePaint;
	private Paint bandPaint;
	private Paint notePaint;
	private float cornerPx;

	public TGMarqueeController(TGSongViewController controller) {
		this.controller = controller;
		this.selection = new TGScoreSelection();
		this.preview = new TGScoreSelection();
	}

	/**
	 * Ngon tay vua dat xuong. Quyet dinh cu keo nay co phai quet chon khong.
	 *
	 * <p><b>Day la CHO NOI cho viec "keo not de di chuyen".</b> Hom nay chua co
	 * duong nao tu cu chi tren khuon nhac toi {@link TGNoteDragController} - da
	 * grep {@code startDrag}/{@code updateDrag}, chi vong tron chon not goi. Khi
	 * lam viec do thi thay {@code return false} duoi day bang loi goi bat dau keo
	 * not: vi tri quyet dinh chi co mot, khong phai di sua cho khac.
	 *
	 * @return true neu da arm quet chon; false thi de cu chi di duong cu (cuon)
	 */
	public boolean begin(float x, float y) {
		this.dragging = false;
		if(!this.canSelect() ) {
			return false;
		}
		TGLayout layout = this.controller.getLayout();
		if( layout == null || layout.getSong() == null ) {
			return false;
		}
		TGHitTester tester = new TGHitTester(layout);
		if(!tester.isInsideStaffArea(x, y) ) {
			// Keo bat dau o khoang trong NGOAI khuon nhac (duoi bai, ben phai o
			// nhip cuoi dong) -> van la cuon ban nhac nhu truoc T35. Khong co cai
			// nay thi che do Soan mat han duong cuon mot ngon.
			return false;
		}
		TGNoteImpl note = tester.findNoteAt(x, y);
		if( note != null ) {
			// Keo bat dau tren mot not -> danh cho viec di chuyen not do.
			return false;
		}
		this.anchorX = x;
		this.anchorY = y;
		this.currentX = x;
		this.currentY = y;
		this.preview.clear();
		this.dragging = true;
		return true;
	}

	/** Ngon tay dang keo. Khung tu chuan hoa nen chieu keo khong co y nghia. */
	public void update(float x, float y) {
		if(!this.dragging ) {
			return;
		}
		if(!this.canSelect() ) {
			this.cancel();
			return;
		}
		this.currentX = x;
		this.currentY = y;
		TGLayout layout = this.controller.getLayout();
		if( layout != null && layout.getSong() != null ) {
			new TGHitTester(layout).buildSelection(this.preview, this.anchorX, this.anchorY, x, y);
		}
	}

	/** Nha tay: giu lai vung chon vua quet. */
	public void end() {
		if(!this.dragging ) {
			return;
		}
		this.dragging = false;
		this.selection.copyFrom(this.preview);
		this.preview.clear();
	}

	/** Huy cu keo, khong chot gi. Vung chon cu (neu co) duoc giu nguyen. */
	public void cancel() {
		this.dragging = false;
		this.preview.clear();
	}

	/** Cham ra ngoai, doi che do, hoac dong ban nhac -> bo chon. */
	public void clearSelection() {
		this.dragging = false;
		this.preview.clear();
		this.selection.clear();
	}

	public boolean isDragging() {
		return this.dragging;
	}

	public boolean hasSelection() {
		return this.selection.isActive();
	}

	/** Vung chon da chot. Day la cho cac lenh sau (xoa, chuyen quang...) doc vao. */
	public TGScoreSelection getSelection() {
		return this.selection;
	}

	/**
	 * Ve khung dang keo + vung chon da chot. Goi tu {@link TGSongView#onDraw},
	 * tren Canvas cua tang phan cung.
	 */
	public void draw(Canvas canvas) {
		if( canvas == null || this.controller == null || this.controller.isDisposed() ) {
			return;
		}
		if(!this.canSelect() ) {
			// Doi che do giua luc dang keo: khong de lai gi tren man hinh.
			return;
		}
		TGLayout layout = this.controller.getLayout();
		if( layout == null || layout.getSong() == null ) {
			return;
		}
		this.loadPaints();

		TGScoreSelection shown = (this.dragging ? this.preview : this.selection);
		if( shown.isActive() ) {
			TGHitTester tester = new TGHitTester(layout);
			this.drawRectangles(canvas, tester.collectSelectionBands(shown), this.bandPaint);
			this.drawRectangles(canvas, tester.collectNoteMarks(shown), this.notePaint);
		}
		if( this.dragging ) {
			float x1 = Math.min(this.anchorX, this.currentX);
			float y1 = Math.min(this.anchorY, this.currentY);
			float x2 = Math.max(this.anchorX, this.currentX);
			float y2 = Math.max(this.anchorY, this.currentY);
			canvas.drawRect(x1, y1, x2, y2, this.dragFillPaint);
			canvas.drawRect(x1, y1, x2, y2, this.dragStrokePaint);
		}
	}

	private void drawRectangles(Canvas canvas, List<UIRectangle> rectangles, Paint paint) {
		for(UIRectangle rectangle : rectangles) {
			canvas.drawRoundRect(rectangle.getX(), rectangle.getY(),
					rectangle.getX() + rectangle.getWidth(), rectangle.getY() + rectangle.getHeight(),
					this.cornerPx, this.cornerPx, paint);
		}
	}

	/** Cong duy nhat: chi che do Soan moi duoc quet chon. */
	private boolean canSelect() {
		if( this.controller == null || this.controller.isDisposed() || this.controller.getContext() == null ) {
			return false;
		}
		return TGModeManager.getInstance(this.controller.getContext()).canEdit();
	}

	private void loadPaints() {
		if( this.dragFillPaint != null ) {
			return;
		}
		float density = 1f;
		View view = this.controller.getSongView();
		if( view != null && view.getResources() != null ) {
			DisplayMetrics metrics = view.getResources().getDisplayMetrics();
			if( metrics != null ) {
				density = metrics.density;
			}
		}
		this.cornerPx = (CORNER_DP * density);

		this.dragFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
		this.dragFillPaint.setStyle(Paint.Style.FILL);
		this.dragFillPaint.setColor(Color.argb(ALPHA_DRAG_FILL, ACCENT_R, ACCENT_G, ACCENT_B));

		this.dragStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
		this.dragStrokePaint.setStyle(Paint.Style.STROKE);
		this.dragStrokePaint.setStrokeWidth(STROKE_DP * density);
		this.dragStrokePaint.setColor(Color.argb(ALPHA_DRAG_STROKE, ACCENT_R, ACCENT_G, ACCENT_B));

		this.bandPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
		this.bandPaint.setStyle(Paint.Style.FILL);
		this.bandPaint.setColor(Color.argb(ALPHA_BAND, ACCENT_R, ACCENT_G, ACCENT_B));

		this.notePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
		this.notePaint.setStyle(Paint.Style.FILL);
		this.notePaint.setColor(Color.argb(ALPHA_NOTE, ACCENT_R, ACCENT_G, ACCENT_B));
	}
}
