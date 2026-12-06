package app.chickenguitar.android.view.tablature;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;

import app.chickenguitar.graphics.control.TGLayout;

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
	private final Matrix inverse;
	private final float[] source;
	private final float[] destination;

	/**
	 * T87a: phep bop cua khung hinh VUA DAN LEN MAN HINH co nghich dao san
	 * trong {@link #inverse} hay khong.
	 *
	 * <p>false nghia la khung vua ve KHONG di qua phoi canh (che do dang tat,
	 * chua co anh dem, hoac {@code setPolyToPoly} tu choi) - luc do toa do ngon
	 * tay dung y nguyen. Phai xoa o MOI duong {@code compose} tra false: giu
	 * lai ma tran cu la cham lech dung vao luc nguoi dung vua tat phoi canh.
	 */
	private boolean inverseReady;

	public TGDepthRenderer(TGSongViewController controller) {
		this.controller = controller;

		this.paint = new Paint();
		this.paint.setFilterBitmap(true);
		this.paint.setAntiAlias(true);
		this.paint.setDither(true);

		this.matrix = new Matrix();
		this.inverse = new Matrix();
		this.source = new float[8];
		this.destination = new float[8];
	}

	/**
	 * Dan anh dem len man hinh theo phoi canh.
	 *
	 * PHAI goi tren lop ve CUOI CUNG cua TGSongView - lop do duoc tang toc
	 * phan cung. Da do tren may that: dan cung mot anh do bang Canvas PHAN MEM
	 * (tuc o TGSongViewLayoutPainter, noi ban nhac duoc ve vao Bitmap) ton
	 * 40ms moi khung hinh, vi phep bien doi phoi canh khong phai affine nen
	 * Skia phai lay mau tung diem anh. Cung phep do tren Canvas phan cung thi
	 * GPU lam, CPU gan nhu khong ton gi. Day la ly do duy nhat ham nay nam o
	 * TGSongView chu khong nam cung cho voi phan ve ban nhac.
	 *
	 * @param pointY goc Y cua ban nhac tren man hinh (= -gia tri cuon doc).
	 * @return true neu da dan xong; false neu khong lam gi (ben goi tu dan theo
	 *         cach phang).
	 */
	public boolean compose(Canvas canvas, Bitmap bitmap, float pointY, float rightScale) {
		if( canvas == null || bitmap == null || bitmap.isRecycled() ) {
			return this.forget();
		}
		float width = bitmap.getWidth();
		float height = bitmap.getHeight();
		if( width < 2f || height < 2f || rightScale >= 0.999f ) {
			return this.forget();
		}

		// Tam thu nho: giua KHUONG NHAC, khong phai giua khung nhin. Lay giua
		// khung nhin thi o bo cuc ngang (khuong nhac nam o nua tren, nua duoi
		// de trong) ban nhac se nhu bi keo xuong duoi khi bat che do.
		float pivotY = this.findContentCenterY(pointY, height);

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
			return this.forget();
		}
		canvas.drawBitmap(bitmap, this.matrix, this.paint);

		// T87a: nho nghich dao cua DUNG ma tran vua dan. Phai lam o day, ngay
		// sau drawBitmap, chu khong tinh lai luc cham: pivotY phu thuoc pointY
		// (= -gia tri cuon doc) va layout.getHeight() - hai thu doi theo tung
		// khung hinh. Tinh lai luc cham la lay so cua MOT KHUNG KHAC voi khung
		// nguoi dung dang nhin.
		this.inverseReady = this.matrix.invert(this.inverse);
		return true;
	}

	/** Quen phep bop da nho, va tra ve false cho {@link #compose}. */
	private boolean forget() {
		this.inverseReady = false;
		return false;
	}

	/**
	 * T87a: ngon tay roi vao dau tren ban nhac CHUA BOP.
	 *
	 * <p>Vi sao can: {@link #compose} dan anh dem qua mot phep bop hinh thang,
	 * nhung moi lop do toa do ({@code TGSongViewAxisSelector}, {@code
	 * TGHitTester}) van tinh theo toa do CHUA bop. Chay diem cham qua nghich
	 * dao cua dung phep bop do la dua hai ben ve cung mot he toa do - khong
	 * phai phep xap xi, ma la dao nguoc dung phep bien doi da ap.
	 *
	 * <p>Chi lop cu chi duoc goi ham nay, va chi mot lan ngay truoc khi hoi o
	 * nhip. Dung rai phep tinh phoi canh ra noi khac.
	 *
	 * @param point mang hai phan tu {x, y} theo toa do man hinh; duoc SUA TAI
	 *              CHO thanh toa do ban nhac.
	 * @return true neu da doi toa do; false neu khung vua ve khong co phoi canh
	 *         (point khong bi dong toi).
	 */
	public boolean mapTouchToScore(float[] point) {
		if( !this.inverseReady || point == null || point.length < 2 ) {
			return false;
		}
		this.inverse.mapPoints(point);
		return true;
	}

	/** Giua phan co noi dung cua ban nhac, tinh theo toa do man hinh. */
	private float findContentCenterY(float pointY, float height) {
		TGLayout layout = this.controller.getLayout();
		if( layout == null || layout.getHeight() <= 0f ) {
			return (height / 2f);
		}
		float top = pointY;
		float bottom = (pointY + layout.getHeight());
		// Bo cuc doc (dang trang) cao hon man hinh -> lay giua man hinh.
		if( (bottom - top) >= height ) {
			return (height / 2f);
		}
		float center = ((top + bottom) / 2f);
		return Math.max(0f, Math.min(center, height));
	}
}
