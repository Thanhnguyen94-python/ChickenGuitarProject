package app.chickenguitar.android.view.tablature;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;

import app.chickenguitar.android.graphics.TGImageImpl;
import app.chickenguitar.android.graphics.TGPainterImpl;
import app.chickenguitar.graphics.control.TGLayout;
import app.chickenguitar.ui.resource.UIImage;
import app.chickenguitar.ui.resource.UIPainter;
import app.chickenguitar.ui.resource.UIPosition;
import app.chickenguitar.ui.resource.UIRectangle;

/**
 * T16 muc B - phoi canh: ban nhac lon o mep trai, nho dan ve mep phai nhu nhin
 * ra xa.
 *
 * Lam o dau: {@link TGSongViewLayoutPainter} da ve ca ban nhac vao MOT anh dem
 * roi moi dan len man hinh. Phep bien doi duoc ap dung dung luc DAN - mot lenh
 * {@code drawBitmap(bitmap, matrix, paint)}. Engine ve nhac khong bi dong toi
 * mot dong nao, va khi tat che do thi moi thu tro lai y het nhu cu.
 *
 * Thuan HINH HOC. Khong nhoe, khong loang sang, khong do bong - hai thu do da
 * duoc thu va bi chu du an bac (15/11): dat len chinh ban nhac dang doc, chung
 * trong giong loi hien thi hon la hieu ung.
 *
 * Hai thu bat buoc, thieu la trong nhu loi:
 *
 *   - LOC ANH ({@code setFilterBitmap}) + khu rang cua. Thieu thi luc cuon,
 *     net chu va dong ke se rung lap lanh theo tung diem anh.
 *   - CO SAN DOC DUOC: mep phai khong duoc co lai qua muc, xem
 *     {@link app.chickenguitar.android.view.dialog.viewoptions.TGDepthPrefs}.
 *
 * Vi sao dung {@code setPolyToPoly} chu khong dung {@code Camera.rotateY}:
 * Camera cho goc quay, khong cho biet mep phai se con lai bao nhieu phan - ma
 * day moi la con so quyet dinh chu con doc duoc hay khong. setPolyToPoly nhan
 * thang bon goc, nen ty le mep phai la tham so dat truc tiep.
 */
public class TGDepthRenderer {

	private final TGSongViewController controller;

	private final Paint paint;
	private final Matrix matrix;
	private final float[] source;
	private final float[] destination;

	public TGDepthRenderer(TGSongViewController controller) {
		this.controller = controller;

		this.paint = new Paint();
		this.paint.setFilterBitmap(true);
		this.paint.setAntiAlias(true);
		this.paint.setDither(true);

		this.matrix = new Matrix();
		this.source = new float[8];
		this.destination = new float[8];
	}

	/**
	 * Dan anh dem len man hinh theo phoi canh.
	 *
	 * @return true neu da dan xong; false neu khong lam gi (ben goi tu dan theo
	 *         cach phang).
	 */
	public boolean compose(UIPainter target, UIImage buffer, UIPosition point, float rightScale) {
		if( !(target instanceof TGPainterImpl) || !(buffer instanceof TGImageImpl) ) {
			return false;
		}
		Canvas canvas = ((TGPainterImpl) target).getCanvas();
		Bitmap bitmap = ((TGImageImpl) buffer).getHandle();
		if( canvas == null || bitmap == null || bitmap.isRecycled() ) {
			return false;
		}
		float width = bitmap.getWidth();
		float height = bitmap.getHeight();
		if( width < 2f || height < 2f || rightScale >= 0.999f ) {
			return false;
		}

		// Tam thu nho: giua KHUONG NHAC, khong phai giua khung nhin. Lay giua
		// khung nhin thi o bo cuc ngang (khuong nhac nam o nua tren, nua duoi
		// de trong) ban nhac se nhu bi keo xuong duoi khi bat che do.
		float pivotY = this.findContentCenterY(point, height);

		this.source[0] = 0f;        this.source[1] = 0f;
		this.source[2] = width;     this.source[3] = 0f;
		this.source[4] = width;     this.source[5] = height;
		this.source[6] = 0f;        this.source[7] = height;

		// Mep trai giu nguyen, mep phai co lai quanh pivotY.
		this.destination[0] = 0f;    this.destination[1] = 0f;
		this.destination[2] = width; this.destination[3] = (pivotY + ((0f - pivotY) * rightScale));
		this.destination[4] = width; this.destination[5] = (pivotY + ((height - pivotY) * rightScale));
		this.destination[6] = 0f;    this.destination[7] = height;

		if( !this.matrix.setPolyToPoly(this.source, 0, this.destination, 0, 4) ) {
			return false;
		}
		canvas.drawBitmap(bitmap, this.matrix, this.paint);
		return true;
	}

	/** Giua phan co noi dung cua ban nhac, tinh theo toa do man hinh. */
	private float findContentCenterY(UIPosition point, float height) {
		TGLayout layout = this.controller.getLayout();
		if( layout == null || layout.getHeight() <= 0f || point == null ) {
			return (height / 2f);
		}
		float top = point.getY();
		float bottom = (point.getY() + layout.getHeight());
		// Bo cuc doc (dang trang) cao hon man hinh -> lay giua man hinh.
		if( (bottom - top) >= height ) {
			return (height / 2f);
		}
		float center = ((top + bottom) / 2f);
		return Math.max(0f, Math.min(center, height));
	}
}
