package app.chickenguitar.android.view.radial;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

import app.chickenguitar.song.models.TGDuration;

/**
 * Ve hinh not nhac bang Canvas, quanh mot diem giua cho truoc.
 *
 * <p>Tach rieng vi hai cho can dung chung hinh: vong chon not va (sau nay) phan
 * nhan dang net but cua T4. Tu ve chu khong dung anh: hinh phai net o moi mat
 * do diem anh, va bo anh cho tat ca truong do x hai trang thai la hang chuc file
 * phai bao tri.
 *
 * <p>Moi kich thuoc deu tinh theo {@code size} (duong kinh o danh cho hinh not),
 * nen cung mot ham dung duoc cho ca nut to lan nut nho.
 */
public final class TGNoteGlyph {

	/** Dau lang - khong phai mot truong do nao. */
	public static final int KIND_REST = -1;
	/** Dau cham doi. */
	public static final int KIND_DOTTED = -2;
	/** Dau noi hai not. */
	public static final int KIND_TIE = -3;
	/** Xoa not da co. */
	public static final int KIND_DELETE = -4;
	/** Nang not len nua cung. */
	public static final int KIND_SEMI_UP = -5;
	/** Ha not xuong nua cung. */
	public static final int KIND_SEMI_DOWN = -6;

	// ---- vong 2: lien ba + 11 ky thuat dan ---------------------------------
	//
	// Nguyen tac ve o day, vi 25dp la rat nho: KY HIEU NHAC truoc, neu ky hieu
	// do khong doc duoc o co nho thi dung CHU VIET TAT, tuyet doi khong dung
	// mot hinh ta thuc bi thu nho thanh dom. "H" cho hammer-on va "PM" cho palm
	// mute chinh la ky hieu that trong ban tablature, khong phai giai phap tam.
	//
	// Ca bo hinh nay chi ve bang hai Paint do nguoi goi dua vao, khong he co mot
	// mau nao viet cung trong file. Nho the mot bo hinh dung chung duoc cho moi
	// bo giao dien - bo giao dien chi doi mau/nen/vien, khong phai ve lai hinh.

	/** Lien ba / chia nhip. */
	public static final int KIND_DIVISION = -7;
	/** Hammer-on / pull-off. */
	public static final int KIND_HAMMER = -8;
	/** Vuot (slide). */
	public static final int KIND_SLIDE = -9;
	/** Keo day (bend). */
	public static final int KIND_BEND = -10;
	/** Rung day (vibrato). */
	public static final int KIND_VIBRATO = -11;
	/** Chan tieng bang ban tay (palm mute). */
	public static final int KIND_PALM_MUTE = -12;
	/** Not cam (dead note). */
	public static final int KIND_DEAD = -13;
	/** Not mo (ghost note). */
	public static final int KIND_GHOST = -14;
	/** Boi am (harmonic). */
	public static final int KIND_HARMONIC = -15;
	/** Ve tremolo. */
	public static final int KIND_TREMOLO = -16;
	/** Not hoa my (grace note). */
	public static final int KIND_GRACE = -17;
	/** Nhan manh (accent). */
	public static final int KIND_ACCENT = -18;

	private static final RectF RECT = new RectF();
	private static final Path PATH = new Path();

	private TGNoteGlyph() {
	}

	/**
	 * @param kind {@code TGDuration.WHOLE/HALF/...} hoac mot trong cac
	 *             {@code KIND_*} o tren
	 * @param size duong kinh o danh cho hinh, tinh bang diem anh
	 */
	public static void draw(Canvas canvas, float cx, float cy, float size, int kind,
			Paint fill, Paint stroke) {
		float unit = (size / 48f);
		if (kind == KIND_REST) {
			drawRest(canvas, cx, cy, unit, stroke);
		} else if (kind == KIND_TIE) {
			drawTie(canvas, cx, cy, unit, fill, stroke);
		} else if (kind == KIND_DOTTED) {
			drawNote(canvas, cx, cy, unit, TGDuration.QUARTER, true, fill, stroke);
		} else if (kind == KIND_DELETE) {
			drawDelete(canvas, cx, cy, unit, stroke);
		} else if (kind == KIND_SEMI_UP || kind == KIND_SEMI_DOWN) {
			drawSemitone(canvas, cx, cy, unit, (kind == KIND_SEMI_UP), fill, stroke);
		} else if (kind == KIND_DIVISION) {
			drawDivision(canvas, cx, cy, unit, fill, stroke);
		} else if (kind == KIND_HAMMER) {
			drawLabel(canvas, cx, cy, unit, "H", 30f, fill);
		} else if (kind == KIND_PALM_MUTE) {
			drawLabel(canvas, cx, cy, unit, "PM", 20f, fill);
		} else if (kind == KIND_SLIDE) {
			drawSlide(canvas, cx, cy, unit, stroke);
		} else if (kind == KIND_BEND) {
			drawBend(canvas, cx, cy, unit, stroke);
		} else if (kind == KIND_VIBRATO) {
			drawVibrato(canvas, cx, cy, unit, stroke);
		} else if (kind == KIND_DEAD) {
			drawDead(canvas, cx, cy, unit, stroke);
		} else if (kind == KIND_GHOST) {
			drawGhost(canvas, cx, cy, unit, fill, stroke);
		} else if (kind == KIND_HARMONIC) {
			drawHarmonic(canvas, cx, cy, unit, stroke);
		} else if (kind == KIND_TREMOLO) {
			drawTremolo(canvas, cx, cy, unit, stroke);
		} else if (kind == KIND_GRACE) {
			drawGrace(canvas, cx, cy, unit, fill, stroke);
		} else if (kind == KIND_ACCENT) {
			drawAccent(canvas, cx, cy, unit, stroke);
		} else {
			drawNote(canvas, cx, cy, unit, kind, false, fill, stroke);
		}
	}

	/** Dau not + duoi + moc. Not tron khong co duoi, trang/tron thi dau rong. */
	private static void drawNote(Canvas canvas, float cx, float cy, float unit, int duration,
			boolean withDot, Paint fill, Paint stroke) {
		float headWidth = (13f * unit);
		float headHeight = (9.5f * unit);
		float headX = (cx - (3f * unit));
		float headY = (cy + (7f * unit));

		RECT.set(headX - (headWidth / 2f), headY - (headHeight / 2f),
				headX + (headWidth / 2f), headY + (headHeight / 2f));
		canvas.save();
		canvas.rotate(-20f, headX, headY);
		canvas.drawOval(RECT, (duration <= TGDuration.HALF ? stroke : fill));
		canvas.restore();

		if (duration > TGDuration.WHOLE) {
			float stemX = (headX + (headWidth / 2f) - (0.8f * unit));
			float stemTop = (cy - (16f * unit));
			canvas.drawLine(stemX, headY - unit, stemX, stemTop, stroke);

			for (int i = 0; i < countFlags(duration); i++) {
				float y = (stemTop + (i * (6f * unit)));
				PATH.reset();
				PATH.moveTo(stemX, y);
				PATH.quadTo(stemX + (8f * unit), y + (3f * unit),
						stemX + (6f * unit), y + (10f * unit));
				canvas.drawPath(PATH, stroke);
			}
			if (withDot) {
				canvas.drawCircle(stemX + (6f * unit), headY, (2.2f * unit), fill);
			}
		}
	}

	private static int countFlags(int duration) {
		switch (duration) {
		case TGDuration.EIGHTH:
			return 1;
		case TGDuration.SIXTEENTH:
			return 2;
		case TGDuration.THIRTY_SECOND:
			return 3;
		case TGDuration.SIXTY_FOURTH:
			return 4;
		default:
			return 0;
		}
	}

	/** Dau lang den - hinh ziczac quy uoc. */
	private static void drawRest(Canvas canvas, float cx, float cy, float unit, Paint stroke) {
		float top = (cy - (13f * unit));
		PATH.reset();
		PATH.moveTo(cx - (4f * unit), top);
		PATH.lineTo(cx + (3f * unit), top + (7f * unit));
		PATH.lineTo(cx - (3f * unit), top + (13f * unit));
		PATH.quadTo(cx + (6f * unit), top + (16f * unit), cx + (2f * unit), top + (26f * unit));
		float width = stroke.getStrokeWidth();
		stroke.setStrokeWidth(2.4f * unit);
		canvas.drawPath(PATH, stroke);
		stroke.setStrokeWidth(width);
	}

	/**
	 * Xoa not: dau cheo DAY.
	 *
	 * Khong ve "dau not co gach cheo" - o co 25dp hai hinh long nhau thanh mot
	 * dom. Mot dau cheo tron tron la hinh de doc nhat o co nho.
	 */
	private static void drawDelete(Canvas canvas, float cx, float cy, float unit, Paint stroke) {
		float arm = (11f * unit);
		float width = stroke.getStrokeWidth();
		stroke.setStrokeWidth(3.6f * unit);
		canvas.drawLine(cx - arm, cy - arm, cx + arm, cy + arm, stroke);
		canvas.drawLine(cx + arm, cy - arm, cx - arm, cy + arm, stroke);
		stroke.setStrokeWidth(width);
	}

	/**
	 * Nang / ha nua cung: mot dau not nho o duoi va mot mui ten chi len/xuong.
	 *
	 * Khong dung dau thang (#) hay dau giang (b): nang nua cung KHONG phai dat
	 * dau hoa, no doi cao do that cua not. Dung dau nhac se noi sai viec.
	 */
	private static void drawSemitone(Canvas canvas, float cx, float cy, float unit,
			boolean up, Paint fill, Paint stroke) {
		float headSize = (6.2f * unit);
		float headX = (cx - (7f * unit));
		float headY = (cy + (8f * unit));
		RECT.set(headX - headSize, headY - (headSize * 0.72f),
				headX + headSize, headY + (headSize * 0.72f));
		canvas.save();
		canvas.rotate(-20f, headX, headY);
		canvas.drawOval(RECT, fill);
		canvas.restore();

		float shaftX = (cx + (6f * unit));
		float top = (cy - (13f * unit));
		float bottom = (cy + (13f * unit));
		float width = stroke.getStrokeWidth();
		stroke.setStrokeWidth(3f * unit);
		canvas.drawLine(shaftX, top, shaftX, bottom, stroke);
		float tipY = (up ? top : bottom);
		float dir = (up ? 1f : -1f);
		canvas.drawLine(shaftX, tipY, shaftX - (5f * unit), tipY + (dir * 6f * unit), stroke);
		canvas.drawLine(shaftX, tipY, shaftX + (5f * unit), tipY + (dir * 6f * unit), stroke);
		stroke.setStrokeWidth(width);
	}

	/**
	 * Chu viet tat, can giua o.
	 *
	 * Paint o day do NGUOI GOI dua vao (de bo giao dien quyet dinh mau) nen phai
	 * muon tam roi TRA LAI NGUYEN TRANG - view ve lai moi khung hinh, de sot mot
	 * thuoc tinh la khung sau ve sai.
	 */
	private static void drawLabel(Canvas canvas, float cx, float cy, float unit,
			String text, float sizeUnits, Paint fill) {
		Paint.Style style = fill.getStyle();
		Paint.Align align = fill.getTextAlign();
		float size = fill.getTextSize();
		boolean fake = fill.isFakeBoldText();

		fill.setStyle(Paint.Style.FILL);
		fill.setTextAlign(Paint.Align.CENTER);
		fill.setTextSize(sizeUnits * unit);
		fill.setFakeBoldText(true);
		Paint.FontMetrics metrics = fill.getFontMetrics();
		// Can giua theo PHAN THAN CHU chu khong theo duong co so: chu in hoa
		// khong co phan thong xuong, can theo duong co so se bi lech len tren.
		float baseline = (cy - ((metrics.ascent + metrics.descent) / 2f));
		canvas.drawText(text, cx, baseline, fill);

		fill.setStyle(style);
		fill.setTextAlign(align);
		fill.setTextSize(size);
		fill.setFakeBoldText(fake);
	}

	/** Lien ba: so 3 voi dau moc om duoi, dung ky hieu cua ban nhac. */
	private static void drawDivision(Canvas canvas, float cx, float cy, float unit,
			Paint fill, Paint stroke) {
		drawLabel(canvas, cx, cy - (4f * unit), unit, "3", 26f, fill);
		float width = stroke.getStrokeWidth();
		stroke.setStrokeWidth(2.2f * unit);
		float arm = (10f * unit);
		float y = (cy + (12f * unit));
		canvas.drawLine(cx - arm, y - (4f * unit), cx - arm, y, stroke);
		canvas.drawLine(cx - arm, y, cx + arm, y, stroke);
		canvas.drawLine(cx + arm, y, cx + arm, y - (4f * unit), stroke);
		stroke.setStrokeWidth(width);
	}

	/** Vuot: mot vach cheo day - ky hieu slide trong tablature. */
	private static void drawSlide(Canvas canvas, float cx, float cy, float unit, Paint stroke) {
		float arm = (12f * unit);
		float width = stroke.getStrokeWidth();
		stroke.setStrokeWidth(4.2f * unit);
		canvas.drawLine(cx - arm, cy + arm, cx + arm, cy - arm, stroke);
		stroke.setStrokeWidth(width);
	}

	/** Keo day: mui ten di len roi be sang phai - ky hieu bend. */
	private static void drawBend(Canvas canvas, float cx, float cy, float unit, Paint stroke) {
		float width = stroke.getStrokeWidth();
		stroke.setStrokeWidth(2.8f * unit);
		float left = (cx - (8f * unit));
		float bottom = (cy + (13f * unit));
		float top = (cy - (9f * unit));
		PATH.reset();
		PATH.moveTo(left, bottom);
		PATH.quadTo(left, top, cx + (7f * unit), top);
		canvas.drawPath(PATH, stroke);
		canvas.drawLine(cx + (7f * unit), top, cx + (1f * unit), top - (5f * unit), stroke);
		canvas.drawLine(cx + (7f * unit), top, cx + (1f * unit), top + (5f * unit), stroke);
		stroke.setStrokeWidth(width);
	}

	/** Rung day: duong luon song - ky hieu vibrato. */
	private static void drawVibrato(Canvas canvas, float cx, float cy, float unit, Paint stroke) {
		float width = stroke.getStrokeWidth();
		stroke.setStrokeWidth(3f * unit);
		float step = (5f * unit);
		float amp = (5f * unit);
		float x0 = (cx - (10f * unit));
		PATH.reset();
		PATH.moveTo(x0, cy);
		for (int i = 0; i < 2; i++) {
			float b = (x0 + (i * 2f * step));
			PATH.quadTo(b + (step / 2f), cy - amp, b + step, cy);
			PATH.quadTo(b + step + (step / 2f), cy + amp, b + (2f * step), cy);
		}
		canvas.drawPath(PATH, stroke);
		stroke.setStrokeWidth(width);
	}

	/** Not cam: dau not hinh chu thap tren mot duoi - ky hieu dead note. */
	private static void drawDead(Canvas canvas, float cx, float cy, float unit, Paint stroke) {
		float arm = (8f * unit);
		float headY = (cy + (6f * unit));
		float width = stroke.getStrokeWidth();
		stroke.setStrokeWidth(3.4f * unit);
		canvas.drawLine(cx - arm, headY - arm, cx + arm, headY + arm, stroke);
		canvas.drawLine(cx + arm, headY - arm, cx - arm, headY + arm, stroke);
		stroke.setStrokeWidth(2.2f * unit);
		canvas.drawLine(cx + arm, headY - arm, cx + arm, cy - (15f * unit), stroke);
		stroke.setStrokeWidth(width);
	}

	/** Not mo: dau not dac nam giua hai dau ngoac - ky hieu ghost note. */
	private static void drawGhost(Canvas canvas, float cx, float cy, float unit,
			Paint fill, Paint stroke) {
		RECT.set(cx - (6f * unit), cy - (4.5f * unit), cx + (6f * unit), cy + (4.5f * unit));
		canvas.save();
		canvas.rotate(-20f, cx, cy);
		canvas.drawOval(RECT, fill);
		canvas.restore();

		float width = stroke.getStrokeWidth();
		stroke.setStrokeWidth(2.4f * unit);
		float gap = (12f * unit);
		float h = (9f * unit);
		PATH.reset();
		PATH.moveTo(cx - gap + (3f * unit), cy - h);
		PATH.quadTo(cx - gap - (3f * unit), cy, cx - gap + (3f * unit), cy + h);
		canvas.drawPath(PATH, stroke);
		PATH.reset();
		PATH.moveTo(cx + gap - (3f * unit), cy - h);
		PATH.quadTo(cx + gap + (3f * unit), cy, cx + gap - (3f * unit), cy + h);
		canvas.drawPath(PATH, stroke);
		stroke.setStrokeWidth(width);
	}

	/** Boi am: dau not hinh thoi rong - ky hieu harmonic. */
	private static void drawHarmonic(Canvas canvas, float cx, float cy, float unit, Paint stroke) {
		float w = (11f * unit);
		float h = (8f * unit);
		float width = stroke.getStrokeWidth();
		stroke.setStrokeWidth(2.8f * unit);
		PATH.reset();
		PATH.moveTo(cx, cy - h);
		PATH.lineTo(cx + w, cy);
		PATH.lineTo(cx, cy + h);
		PATH.lineTo(cx - w, cy);
		PATH.close();
		canvas.drawPath(PATH, stroke);
		stroke.setStrokeWidth(width);
	}

	/** Ve tremolo: mot duoi voi ba vach cheo cat ngang. */
	private static void drawTremolo(Canvas canvas, float cx, float cy, float unit, Paint stroke) {
		float width = stroke.getStrokeWidth();
		stroke.setStrokeWidth(2.4f * unit);
		canvas.drawLine(cx, cy - (14f * unit), cx, cy + (14f * unit), stroke);
		stroke.setStrokeWidth(3.2f * unit);
		for (int i = -1; i <= 1; i++) {
			float y = (cy + (i * 7f * unit));
			canvas.drawLine(cx - (8f * unit), y + (3f * unit),
					cx + (8f * unit), y - (3f * unit), stroke);
		}
		stroke.setStrokeWidth(width);
	}

	/** Not hoa my: not nho co vach cheo gach qua duoi - ky hieu grace note. */
	private static void drawGrace(Canvas canvas, float cx, float cy, float unit,
			Paint fill, Paint stroke) {
		float headX = (cx - (4f * unit));
		float headY = (cy + (9f * unit));
		RECT.set(headX - (6f * unit), headY - (4.4f * unit),
				headX + (6f * unit), headY + (4.4f * unit));
		canvas.save();
		canvas.rotate(-20f, headX, headY);
		canvas.drawOval(RECT, fill);
		canvas.restore();

		float stemX = (headX + (5.4f * unit));
		float top = (cy - (14f * unit));
		float width = stroke.getStrokeWidth();
		stroke.setStrokeWidth(2.2f * unit);
		canvas.drawLine(stemX, headY - unit, stemX, top, stroke);
		PATH.reset();
		PATH.moveTo(stemX, top);
		PATH.quadTo(stemX + (7f * unit), top + (3f * unit),
				stemX + (5f * unit), top + (9f * unit));
		canvas.drawPath(PATH, stroke);
		// Vach cheo gach qua duoi - thu DUY NHAT phan biet not hoa my voi not
		// thuong o co nho, nen no phai day hon net duoi.
		stroke.setStrokeWidth(2.8f * unit);
		canvas.drawLine(stemX - (7f * unit), top + (12f * unit),
				stemX + (6f * unit), top + (1f * unit), stroke);
		stroke.setStrokeWidth(width);
	}

	/** Nhan manh: dau > cua ban nhac. */
	private static void drawAccent(Canvas canvas, float cx, float cy, float unit, Paint stroke) {
		float width = stroke.getStrokeWidth();
		stroke.setStrokeWidth(3.6f * unit);
		float w = (10f * unit);
		float h = (9f * unit);
		canvas.drawLine(cx - w, cy - h, cx + w, cy, stroke);
		canvas.drawLine(cx + w, cy, cx - w, cy + h, stroke);
		stroke.setStrokeWidth(width);
	}

	/** Dau noi: hai dau not nho va mot duong cong noi chung. */
	private static void drawTie(Canvas canvas, float cx, float cy, float unit, Paint fill, Paint stroke) {
		float gap = (9f * unit);
		float headSize = (6.5f * unit);
		float y = (cy + (4f * unit));
		for (int side = -1; side <= 1; side += 2) {
			RECT.set(cx + (side * gap) - headSize, y - (headSize * 0.72f),
					cx + (side * gap) + headSize, y + (headSize * 0.72f));
			canvas.drawOval(RECT, fill);
		}
		PATH.reset();
		PATH.moveTo(cx - gap, y - (6f * unit));
		PATH.quadTo(cx, y - (16f * unit), cx + gap, y - (6f * unit));
		canvas.drawPath(PATH, stroke);
	}
}
