package app.chickenguitar.android.view.radial;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/**
 * Bo giao dien cua vong chon not. MOT cho duy nhat quyet dinh mau va hinh dang.
 *
 * <h3>Vi sao khong cho nap anh tuy y</h3>
 * Neu mo cho nguoi dung nap anh rieng cho tung mon thi moi lan them mot mon moi
 * (them truong do, them hieu ung) lai phai ve lai anh cho MOI bo giao dien. Ba bo
 * x hon muoi mon = hang chuc file phai bao tri, va bo nao thieu anh thi hien ra
 * mot o trong. Nen bo giao dien chi doi MAU + HINH DANG DE, con hinh not van do
 * {@link TGNoteGlyph} tu ve.
 *
 * <h3>Rang buoc cung: phai doc duoc o co that</h3>
 * Mon tren vong chi 25dp. O co do, net map + nhieu mau + bo tron se thanh mot dom
 * khong doc ra not gi. Nen MOI bo deu phai giu:
 * <ul>
 * <li>De va muc TUONG PHAN MANH (de sang thi muc gan den, de toi thi muc gan trang).
 *     Khong bo nao dung muc pastel tren de pastel.
 * <li>Net hinh not khong duoc manh hon {@link #glyphStrokeBoost} 1.25 lan - day
 *     khong phai so chon cho dep ma la gioi han: hon nua thi hai moc cua not mon
 *     (16 phan) dinh vao nhau thanh mot khoi den.
 * <li>Trang tri (vat sang, vien kep, tai) ve BEN NGOAI ban kinh de, khong ve len
 *     cho hinh not nam.
 * </ul>
 */
public final class TGRadialTheme {

	public static final int PRESET_MECHANICAL = 0;
	public static final int PRESET_CUTE = 1;
	public static final int PRESET_MINIMAL = 2;

	public static final int PRESET_DEFAULT = PRESET_MECHANICAL;
	public static final int PRESET_COUNT = 3;

	/** De tron - ban goc. */
	private static final int SHAPE_CIRCLE = 0;
	/** De luc giac - cam giac co khi / game. */
	private static final int SHAPE_HEX = 1;
	/** De vuong bo tron rat nhieu - cam giac mem, de thuong. */
	private static final int SHAPE_SQUIRCLE = 2;

	// ----- cac gia tri mot bo giao dien quyet dinh --------------------------

	/** Mau de cua mon thuong. */
	public int plateIdle;
	/** Mau de cua mon DANG AP DUNG. */
	public int plateActive;
	/** Mau muc (hinh not) tren de thuong. */
	public int inkIdle;
	/** Mau muc tren de dang ap dung. */
	public int inkActive;
	/** Mau nhan - vien mon dang tro toi, dau chi dinh cung. */
	public int accent;
	/** Vien ngoai de. 0 = khong ve vien. */
	public int bezel;
	/** Vat sang phia tren de. 0 = khong ve. */
	public int bezelHighlight;
	/** Mau cung nen chay qua cac mon. */
	public int railColor;
	/** Do day cung nen, tinh theo ban kinh mon. */
	public float railWidthFactor;
	/** Mau mau nua tron luc dong. */
	public int handlePlate;
	/** Mau mui ten tren mau. */
	public int handleInk;
	/** Do dam bong do, 0..255. */
	public int shadowAlpha;
	/** He so net hinh not. Toi da 1.25 - xem ghi chu dau file. */
	public float glyphStrokeBoost;
	/** Ten hien cho nguoi dung chon. */
	public String label;

	private int shape;

	private final Path path = new Path();
	private final RectF rect = new RectF();

	private static TGRadialTheme[] cache;

	private TGRadialTheme() {
	}

	public static TGRadialTheme of(int preset) {
		if (cache == null) {
			cache = new TGRadialTheme[]{mechanical(), cute(), minimal()};
		}
		int index = ((preset < 0 || preset >= cache.length) ? PRESET_DEFAULT : preset);
		return cache[index];
	}

	public static String[] labels() {
		return new String[]{
				of(PRESET_MECHANICAL).label,
				of(PRESET_CUTE).label,
				of(PRESET_MINIMAL).label,
		};
	}

	// -------------------------------------------------------- ba bo dung san

	/**
	 * Co khi hien dai, kieu game: de thep toi, muc gan trang, vien kep co vat
	 * sang phia tren nhu kim loai duoc vat canh, mau nhan xanh lanh phat sang.
	 *
	 * De TOI + muc SANG la cap tuong phan manh nhat trong ba bo, nen day la bo
	 * doc ro nhat o co 25dp - chon lam mac dinh vi the.
	 */
	private static TGRadialTheme mechanical() {
		TGRadialTheme t = new TGRadialTheme();
		t.label = "Co khi (kieu game)";
		t.shape = SHAPE_HEX;
		t.plateIdle = Color.rgb(0x26, 0x2D, 0x38);
		t.plateActive = Color.rgb(0x16, 0x7C, 0xD4);
		t.inkIdle = Color.rgb(0xEC, 0xF4, 0xFF);
		t.inkActive = Color.WHITE;
		t.accent = Color.rgb(0x3F, 0xE0, 0xFF);
		t.bezel = Color.rgb(0x4C, 0x58, 0x68);
		t.bezelHighlight = Color.rgb(0x8E, 0x9E, 0xB2);
		// Cung nen la NEN, khong phai noi dung: do mo do ngang voi ban nhac ben
		// duoi thi vong doc duoc nhung ban nhac thi khong. Da thu 0x5C tren may
		// that - no thanh mot dai xam dac che mat khuong nhac.
		t.railColor = Color.argb(0x30, 0x0C, 0x12, 0x1C);
		t.railWidthFactor = 2.5f;
		t.handlePlate = Color.rgb(0x2B, 0x33, 0x40);
		t.handleInk = Color.rgb(0x3F, 0xE0, 0xFF);
		t.shadowAlpha = 0x50;
		t.glyphStrokeBoost = 1f;
		return t;
	}

	/**
	 * De thuong cho tre nho: de kem am, muc NAU DAM (khong phai pastel), mau
	 * nhan hong - cam.
	 *
	 * Cho mem nam o hinh de (vuong bo rat tron) va o mau, KHONG nam o net hinh
	 * not: lam net mem/mo di la mat luon kha nang doc ra not gi.
	 */
	private static TGRadialTheme cute() {
		TGRadialTheme t = new TGRadialTheme();
		t.label = "De thuong (cho be)";
		t.shape = SHAPE_SQUIRCLE;
		t.plateIdle = Color.rgb(0xFF, 0xF6, 0xE4);
		t.plateActive = Color.rgb(0xFF, 0x7D, 0xA8);
		t.inkIdle = Color.rgb(0x46, 0x2A, 0x1E);
		t.inkActive = Color.WHITE;
		t.accent = Color.rgb(0xFF, 0xB0, 0x2E);
		t.bezel = Color.rgb(0xFF, 0xC8, 0x8A);
		t.bezelHighlight = 0;
		t.railColor = Color.argb(0x33, 0xFF, 0xA8, 0x6B);
		t.railWidthFactor = 2.6f;
		t.handlePlate = Color.rgb(0xFF, 0xE0, 0xB2);
		t.handleInk = Color.rgb(0xC9, 0x50, 0x6E);
		t.shadowAlpha = 0x34;
		t.glyphStrokeBoost = 1.2f;
		return t;
	}

	/** Toi gian: de trang, muc den, khong trang tri. Bo nhe nhat ve thi giac. */
	private static TGRadialTheme minimal() {
		TGRadialTheme t = new TGRadialTheme();
		t.label = "Toi gian";
		t.shape = SHAPE_CIRCLE;
		t.plateIdle = Color.rgb(0xFC, 0xFC, 0xFE);
		t.plateActive = Color.rgb(0x1C, 0x5E, 0xB4);
		t.inkIdle = Color.rgb(0x1A, 0x1E, 0x26);
		t.inkActive = Color.WHITE;
		t.accent = Color.rgb(0x1C, 0x5E, 0xB4);
		t.bezel = 0;
		t.bezelHighlight = 0;
		t.railColor = Color.argb(0x26, 0x14, 0x28, 0x50);
		t.railWidthFactor = 2.5f;
		t.handlePlate = Color.rgb(0xFF, 0xFF, 0xFF);
		t.handleInk = Color.rgb(0x1E, 0x3C, 0x6E);
		t.shadowAlpha = 0x2E;
		t.glyphStrokeBoost = 1f;
		return t;
	}

	// -------------------------------------------------------------- ve de

	/**
	 * Ve de cua mot mon (hoac cua mau nua tron).
	 *
	 * @param alpha 0..255, de hoat hinh no/thu lam mo dan
	 */
	public void drawPlate(Canvas canvas, float x, float y, float r, int color, int alpha,
			Paint fill, Paint stroke, float shadowOffset) {
		// Bong: mot hinh giong het de nhung lech xuong. Khong dung setShadowLayer -
		// no bat buoc ve bang CPU cho ca view phu toan man hinh.
		fill.setStyle(Paint.Style.FILL);
		fill.setColor(Color.argb(Math.round(this.shadowAlpha * (alpha / 255f)), 0, 0, 0));
		this.fillShape(canvas, x, y + shadowOffset, r, fill);

		fill.setColor(withAlpha(color, alpha));
		this.fillShape(canvas, x, y, r, fill);

		if (this.bezel != 0) {
			stroke.setStyle(Paint.Style.STROKE);
			stroke.setColor(withAlpha(this.bezel, alpha));
			stroke.setStrokeWidth(Math.max(1f, r * 0.08f));
			this.strokeShape(canvas, x, y, r * 0.96f, stroke);
		}
		if (this.bezelHighlight != 0) {
			// Vat sang chi o NUA TREN: mat doc ra "khoi noi len" tu huong sang.
			// Ve bang mot cung mong, khong phai mot lop phu - khong de len cho
			// hinh not nam.
			stroke.setStyle(Paint.Style.STROKE);
			stroke.setColor(withAlpha(this.bezelHighlight, Math.round(alpha * 0.85f)));
			stroke.setStrokeWidth(Math.max(1f, r * 0.07f));
			this.rect.set(x - (r * 0.93f), y - (r * 0.93f), x + (r * 0.93f), y + (r * 0.93f));
			canvas.drawArc(this.rect, 196f, 128f, false, stroke);
		}
	}

	/** Vien nhan quanh mon dang duoc tro toi / dang o dinh cung. */
	public void drawFocusRing(Canvas canvas, float x, float y, float r, int alpha,
			float width, Paint stroke) {
		stroke.setStyle(Paint.Style.STROKE);
		stroke.setColor(withAlpha(this.accent, alpha));
		stroke.setStrokeWidth(width);
		this.strokeShape(canvas, x, y, r, stroke);
	}

	private void fillShape(Canvas canvas, float x, float y, float r, Paint paint) {
		if (this.shape == SHAPE_CIRCLE) {
			canvas.drawCircle(x, y, r, paint);
		} else if (this.shape == SHAPE_SQUIRCLE) {
			this.rect.set(x - r, y - r, x + r, y + r);
			canvas.drawRoundRect(this.rect, r * 0.52f, r * 0.52f, paint);
		} else {
			this.hexPath(x, y, r);
			canvas.drawPath(this.path, paint);
		}
	}

	private void strokeShape(Canvas canvas, float x, float y, float r, Paint paint) {
		this.fillShape(canvas, x, y, r, paint);
	}

	/**
	 * Luc giac DUNG (co dinh o tren/duoi). Dinh o tren giup mat thay cac mon
	 * xep thanh mot day banh rang doc theo cung.
	 */
	private void hexPath(float x, float y, float r) {
		this.path.rewind();
		for (int i = 0; i < 6; i++) {
			double a = Math.toRadians((i * 60f) - 90f);
			float px = (x + (r * (float) Math.cos(a)));
			float py = (y + (r * (float) Math.sin(a)));
			if (i == 0) {
				this.path.moveTo(px, py);
			} else {
				this.path.lineTo(px, py);
			}
		}
		this.path.close();
	}

	private static int withAlpha(int color, int alpha) {
		int a = Math.round((Color.alpha(color) / 255f) * Math.max(0, Math.min(alpha, 255)));
		return Color.argb(a, Color.red(color), Color.green(color), Color.blue(color));
	}
}
