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
