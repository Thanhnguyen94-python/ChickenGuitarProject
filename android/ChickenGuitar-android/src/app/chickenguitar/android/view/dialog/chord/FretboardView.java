package app.chickenguitar.android.view.dialog.chord;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import java.util.Random;

import app.chickenguitar.android.chord.ChordShape;

/**
 * Can dan guitar CLASSIC tu ve bang Canvas.
 *
 * Vi sao khong xep chong View nhu ban cu: xep View khong kiem soat duoc ti le,
 * khong ve duoc van go, khong cho day day mong khac nhau, va khong lam duoc
 * phan truot doc. Tu ve thi kiem soat het.
 *
 * Quy uoc cot: cot 0 ben TRAI = day 6 (Mi tram, to nhat). Dung chuan sach nhac
 * va trung voi cach TGChordImpl ve len ban nhac. Xem ChordShape de biet chi tiet.
 *
 * Chi hien WINDOW_FRETS (5) ngan mot luc. Keo doc tren can dan hoac keo thanh
 * truot ben canh de doi cua so nhin.
 */
public class FretboardView extends View {

    public interface Listener {
        /** The bam vua doi. */
        void onShapeChanged(ChordShape shape);
        /** Cua so nhin vua doi, topFret co the la so le khi dang keo. */
        void onWindowChanged(float topFret);
        /** Khong nhan duoc thao tac, kem ly do de hien Toast. */
        void onRejected(String reason);
    }

    // --- Mau go / kim loai / day nylon, lay theo can dan classic that ---
    private static final int WOOD_EDGE    = 0xFF1A0D04;   // canh can, go toi
    private static final int WOOD_MID     = 0xFF55331C;   // giua can, go nau do
    private static final int WOOD_MID2    = 0xFF694124;
    private static final int BINDING      = 0xFFD8C39A;   // vien nep mau nga
    private static final int FRET_HI      = 0xFFFFFFFF;   // anh kim tren phim
    private static final int FRET_LO      = 0xFF8D9296;   // phan toi cua phim
    private static final int FRET_SHADOW  = 0x66000000;
    private static final int NUT_COLOR    = 0xFFEDE3CC;   // luoc dan (xuong)
    private static final int INLAY        = 0xFFEDE7D6;   // dau cham dinh vi
    private static final int STR_WOUND    = 0xFFC3C7CB;   // day tram boc kim loai
    private static final int STR_NYLON    = 0xFFF4EBD2;   // day cao bang nylon
    private static final int DOT_FILL     = 0xFFFBF6E9;   // cham ngon tay
    private static final int DOT_RING     = 0xFFC9962E;
    private static final int DOT_TEXT     = 0xFF2B1A0E;
    private static final int MARK_MUTE    = 0xFFE4674B;   // dau X
    private static final int MARK_OPEN    = 0xFFF4EBD2;   // dau O
    private static final int FRETNUM_TEXT = 0xFFD9CCB4;

    /** Be rong tuong doi cua 6 day, tu day 6 (trai) den day 1 (phai), don vi dp. */
    private static final float[] STRING_DP = {4.6f, 4.0f, 3.4f, 2.9f, 2.4f, 2.0f};
    /** Ngan co cham dinh vi tren can dan that. */
    private static final int[] INLAY_SINGLE = {3, 5, 7, 9, 15, 17, 19, 21};
    private static final int[] INLAY_DOUBLE = {12, 24};

    private ChordShape shape = new ChordShape("");
    private float topFret = 1f;
    private Listener listener;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path path = new Path();
    private final float[] grainOffsets = new float[18];
    private final float[] grainWidths = new float[18];

    private float density;
    private float markerRowH;
    private float gutterW;
    private float neckTop, neckBottom, neckLeft, neckRight;
    private float fretSpacing;
    private float stringSpacing;

    private float downX, downY, lastY;
    private boolean dragging;
    private int touchSlop;
    private ValueAnimator settleAnim;

    public FretboardView(Context context) { super(context); init(); }
    public FretboardView(Context context, AttributeSet attrs) { super(context, attrs); init(); }
    public FretboardView(Context context, AttributeSet attrs, int def) { super(context, attrs, def); init(); }

    private void init() {
        this.density = getResources().getDisplayMetrics().density;
        this.markerRowH = dp(42);
        this.gutterW = dp(26);
        this.touchSlop = ViewConfiguration.get(getContext()).getScaledTouchSlop();
        this.textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        this.textPaint.setTextAlign(Paint.Align.CENTER);
        // Van go co dinh (khong doi moi lan ve lai) nen dung hat giong co dinh.
        Random rnd = new Random(20261115L);
        for (int i = 0; i < grainOffsets.length; i++) {
            grainOffsets[i] = rnd.nextFloat();
            grainWidths[i] = 0.6f + rnd.nextFloat() * 1.8f;
        }
        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    private float dp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    public void setListener(Listener l) { this.listener = l; }

    public ChordShape getShape() { return this.shape; }

    public void setShape(ChordShape s) {
        this.shape = (s != null ? s : new ChordShape(""));
        invalidate();
    }

    public float getTopFret() { return this.topFret; }

    public void setTopFret(float f) {
        float clamped = clampTop(f);
        if (clamped != this.topFret) {
            this.topFret = clamped;
            invalidate();
        }
    }

    private float clampTop(float f) {
        float max = ChordShape.MAX_FRET - ChordShape.WINDOW_FRETS + 1;
        return Math.max(1f, Math.min(max, f));
    }

    /** Doi cua so nhin sao cho thay het cac cham cua the bam hien tai. */
    public void scrollToShape() {
        int low = this.shape.lowestPressedFret();
        if (low <= 0) {
            setTopFret(1f);
        } else {
            setTopFret(this.shape.computeFirstFret());
        }
    }

    // ------------------------------------------------------------------ do dac

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int w = resolveSize((int) dp(300), widthSpec);
        int h = resolveSize((int) (markerRowH + dp(56) * ChordShape.WINDOW_FRETS), heightSpec);
        setMeasuredDimension(w, h);
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        this.neckLeft = gutterW;
        this.neckRight = w;
        this.neckTop = markerRowH;
        this.neckBottom = h;
        this.fretSpacing = (neckBottom - neckTop) / ChordShape.WINDOW_FRETS;
        this.stringSpacing = (neckRight - neckLeft) / (float) (ChordShape.COLUMNS + 1);
    }

    /** Tam cot k (0 = day 6, ben trai). */
    private float columnX(int k) {
        return neckLeft + stringSpacing * (k + 1);
    }

    /** Doi so ngan (toa do doc theo can dan) sang toa do man hinh. */
    private float fretToY(float fretPos) {
        return neckTop + (fretPos - (topFret - 1f)) * fretSpacing;
    }

    // ------------------------------------------------------------------- ve

    @Override
    protected void onDraw(Canvas canvas) {
        if (fretSpacing <= 0) return;

        drawNeck(canvas);
        drawInlays(canvas);
        drawFrets(canvas);
        drawFretNumbers(canvas);
        drawStrings(canvas);
        drawFingerDots(canvas);
        drawMarkers(canvas);
    }

    private void drawNeck(Canvas canvas) {
        // Than can: hoi thuon - hep o phia luoc dan, rong dan ve phia than dan.
        float taperTop = dp(7) * Math.max(0f, (6f - topFret) / 5f);
        path.reset();
        path.moveTo(neckLeft + taperTop, neckTop);
        path.lineTo(neckRight - taperTop, neckTop);
        path.lineTo(neckRight, neckBottom);
        path.lineTo(neckLeft, neckBottom);
        path.close();

        paint.reset();
        paint.setAntiAlias(true);
        paint.setShader(new LinearGradient(neckLeft, 0, neckRight, 0,
                new int[]{WOOD_EDGE, WOOD_MID, WOOD_MID2, WOOD_MID, WOOD_EDGE},
                new float[]{0f, 0.25f, 0.5f, 0.75f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawPath(path, paint);
        paint.setShader(null);

        // Van go: nhung vet doc mo, troi theo cua so nhin cho co cam giac dang truot.
        canvas.save();
        canvas.clipPath(path);
        float scrollPx = (topFret - 1f) * fretSpacing;
        for (int i = 0; i < grainOffsets.length; i++) {
            float x = neckLeft + grainOffsets[i] * (neckRight - neckLeft);
            paint.setColor((i % 3 == 0) ? 0x2EFFE3C0 : 0x33000000);
            paint.setStrokeWidth(dp(grainWidths[i]));
            float wobble = (float) Math.sin((scrollPx / dp(70)) + i) * dp(4);
            canvas.drawLine(x + wobble, neckTop, x - wobble, neckBottom, paint);
        }
        canvas.restore();

        // Vien nep (binding) mau nga doc hai canh.
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2.5f));
        paint.setColor(BINDING);
        canvas.drawLine(neckLeft + taperTop, neckTop, neckLeft, neckBottom, paint);
        canvas.drawLine(neckRight - taperTop, neckTop, neckRight, neckBottom, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawInlays(Canvas canvas) {
        paint.reset();
        paint.setAntiAlias(true);
        paint.setColor(INLAY);
        paint.setAlpha(170);
        float r = Math.min(fretSpacing, stringSpacing) * 0.20f;
        float cx = (neckLeft + neckRight) / 2f;
        for (int n : INLAY_SINGLE) {
            float y = fretToY(n - 0.5f);
            if (y > neckTop - r && y < neckBottom + r) canvas.drawCircle(cx, y, r, paint);
        }
        for (int n : INLAY_DOUBLE) {
            float y = fretToY(n - 0.5f);
            if (y > neckTop - r && y < neckBottom + r) {
                canvas.drawCircle(cx - stringSpacing * 1.4f, y, r, paint);
                canvas.drawCircle(cx + stringSpacing * 1.4f, y, r, paint);
            }
        }
        paint.setAlpha(255);
    }

    private void drawFrets(Canvas canvas) {
        int from = Math.max(0, (int) Math.floor(topFret) - 1);
        int to = (int) Math.ceil(topFret) + ChordShape.WINDOW_FRETS;
        for (int n = from; n <= to && n <= ChordShape.MAX_FRET; n++) {
            float y = fretToY(n);
            if (y < neckTop - dp(14) || y > neckBottom + dp(14)) continue;
            if (n == 0) {
                drawNut(canvas, y);
            } else {
                drawFretWire(canvas, y);
            }
        }
    }

    private void drawNut(Canvas canvas, float y) {
        float h = dp(11);
        rect.set(neckLeft - dp(2), y - h, neckRight + dp(2), y);
        paint.reset();
        paint.setAntiAlias(true);
        paint.setShader(new LinearGradient(0, rect.top, 0, rect.bottom,
                new int[]{0xFFFFF8E8, NUT_COLOR, 0xFFBFAE8C}, null, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rect, dp(2), dp(2), paint);
        paint.setShader(null);
        paint.setColor(0x55000000);
        paint.setStrokeWidth(dp(1.5f));
        canvas.drawLine(rect.left, rect.bottom, rect.right, rect.bottom, paint);
    }

    private void drawFretWire(Canvas canvas, float y) {
        paint.reset();
        paint.setAntiAlias(true);
        // bong do ngay duoi phim cho co chieu sau
        paint.setColor(FRET_SHADOW);
        paint.setStrokeWidth(dp(2.2f));
        canvas.drawLine(neckLeft, y + dp(1.8f), neckRight, y + dp(1.8f), paint);
        // than phim kim loai: toi o hai mep, loi sang o giua cho ra anh kim
        float half = dp(2.2f);
        rect.set(neckLeft, y - half, neckRight, y + half);
        paint.setShader(new LinearGradient(0, rect.top, 0, rect.bottom,
                new int[]{0xFF6E7378, FRET_LO, FRET_HI, FRET_LO, 0xFF5E6368},
                new float[]{0f, 0.28f, 0.45f, 0.68f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(rect, paint);
        paint.setShader(null);
    }

    private void drawFretNumbers(Canvas canvas) {
        textPaint.setColor(FRETNUM_TEXT);
        textPaint.setTextSize(dp(12));
        int first = (int) Math.floor(topFret);
        for (int n = first; n <= first + ChordShape.WINDOW_FRETS; n++) {
            if (n < 1 || n > ChordShape.MAX_FRET) continue;
            float y = fretToY(n - 0.5f);
            if (y < neckTop || y > neckBottom) continue;
            canvas.drawText(String.valueOf(n), gutterW / 2f,
                    y - (textPaint.descent() + textPaint.ascent()) / 2f, textPaint);
        }
    }

    private void drawStrings(Canvas canvas) {
        for (int k = 0; k < ChordShape.COLUMNS; k++) {
            float x = columnX(k);
            float w = dp(STRING_DP[k]);
            boolean wound = (k <= 2); // 3 day tram la day boc

            paint.reset();
            paint.setAntiAlias(true);
            paint.setStrokeWidth(w);
            paint.setColor(wound ? STR_WOUND : STR_NYLON);
            canvas.drawLine(x, neckTop, x, neckBottom, paint);

            if (wound) {
                // Van quan cua day boc: net dut toi chong len than day.
                paint.setColor(0x55000000);
                paint.setStrokeWidth(w);
                paint.setPathEffect(new DashPathEffect(new float[]{dp(1.1f), dp(1.4f)}, 0));
                canvas.drawLine(x, neckTop, x, neckBottom, paint);
                paint.setPathEffect(null);
            }
            // Vet sang doc than day cho ra kim loai / nylon bong.
            paint.setColor(0x66FFFFFF);
            paint.setStrokeWidth(Math.max(1f, w * 0.24f));
            canvas.drawLine(x - w * 0.26f, neckTop, x - w * 0.26f, neckBottom, paint);
            // Bong do ben phai day.
            paint.setColor(0x4D000000);
            canvas.drawLine(x + w * 0.5f, neckTop, x + w * 0.5f, neckBottom, paint);
        }
    }

    private void drawFingerDots(Canvas canvas) {
        float r = Math.min(stringSpacing, fretSpacing) * 0.34f;
        for (int k = 0; k < ChordShape.COLUMNS; k++) {
            int fret = shape.columns[k];
            if (fret <= 0) continue;
            float y = fretToY(fret - 0.5f);
            if (y < neckTop - r || y > neckBottom + r) continue;
            float x = columnX(k);

            paint.reset();
            paint.setAntiAlias(true);
            paint.setColor(0x73000000);
            canvas.drawCircle(x + dp(1.5f), y + dp(2f), r, paint);

            paint.setShader(new LinearGradient(0, y - r, 0, y + r,
                    new int[]{0xFFFFFFFF, DOT_FILL, 0xFFE2D7BC}, null, Shader.TileMode.CLAMP));
            canvas.drawCircle(x, y, r, paint);
            paint.setShader(null);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1.6f));
            paint.setColor(DOT_RING);
            canvas.drawCircle(x, y, r - dp(0.8f), paint);
            paint.setStyle(Paint.Style.FILL);

            textPaint.setColor(DOT_TEXT);
            textPaint.setTextSize(r * 1.05f);
            canvas.drawText(String.valueOf(fret), x,
                    y - (textPaint.descent() + textPaint.ascent()) / 2f, textPaint);
        }
    }

    /** Hang dau X / dau O nam ngay tren luoc dan. */
    private void drawMarkers(Canvas canvas) {
        float cy = markerRowH / 2f;
        float s = dp(9);
        for (int k = 0; k < ChordShape.COLUMNS; k++) {
            float x = columnX(k);
            int v = shape.columns[k];
            paint.reset();
            paint.setAntiAlias(true);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            if (v < 0) {
                paint.setColor(MARK_MUTE);
                paint.setStrokeWidth(dp(3.4f));
                canvas.drawLine(x - s, cy - s, x + s, cy + s, paint);
                canvas.drawLine(x + s, cy - s, x - s, cy + s, paint);
            } else if (v == 0) {
                paint.setColor(MARK_OPEN);
                paint.setStrokeWidth(dp(3f));
                canvas.drawCircle(x, cy, s, paint);
            } else {
                // Day co bam: chi mot gach ngang mo, de khong lan voi dau O buong day.
                paint.setColor(0x40FFFFFF);
                paint.setStrokeWidth(dp(2.5f));
                canvas.drawLine(x - s * 0.5f, cy, x + s * 0.5f, cy, paint);
            }
            paint.setStyle(Paint.Style.FILL);
        }
    }

    // ------------------------------------------------------------- cham / keo

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                cancelSettle();
                downX = event.getX();
                downY = event.getY();
                lastY = downY;
                dragging = false;
                getParent().requestDisallowInterceptTouchEvent(true);
                return true;

            case MotionEvent.ACTION_MOVE:
                if (!dragging && Math.abs(event.getY() - downY) > touchSlop
                        && Math.abs(event.getY() - downY) > Math.abs(event.getX() - downX)) {
                    dragging = true;
                }
                if (dragging) {
                    float dy = event.getY() - lastY;
                    lastY = event.getY();
                    setTopFret(topFret - dy / fretSpacing);
                    if (listener != null) listener.onWindowChanged(topFret);
                }
                return true;

            case MotionEvent.ACTION_UP:
                if (dragging) {
                    settleToNearestFret();
                } else {
                    handleTap(downX, downY);
                }
                return true;

            case MotionEvent.ACTION_CANCEL:
                if (dragging) settleToNearestFret();
                return true;
        }
        return super.onTouchEvent(event);
    }

    private void handleTap(float x, float y) {
        int k = columnAt(x);
        if (k < 0) return;

        if (y < markerRowH) {
            // Hang tren luoc dan: doi qua lai giua "khong danh" va "buong".
            shape.columns[k] = (shape.columns[k] == 0) ? -1 : 0;
        } else {
            float fretPos = (y - neckTop) / fretSpacing + (topFret - 1f);
            int fret = (int) Math.floor(fretPos) + 1;
            if (fret < 1 || fret > ChordShape.MAX_FRET) return;
            if (shape.columns[k] == fret) {
                shape.columns[k] = -1; // cham lai vao cham cu = bo cham do
            } else {
                int old = shape.columns[k];
                shape.columns[k] = -1;
                if (!shape.fitsInWindow(fret)) {
                    shape.columns[k] = old;
                    if (listener != null) {
                        listener.onRejected("Ban tay khong voi qua "
                                + ChordShape.WINDOW_FRETS + " ngan duoc");
                    }
                    return;
                }
                shape.columns[k] = fret;
            }
        }
        invalidate();
        if (listener != null) listener.onShapeChanged(shape);
    }

    private int columnAt(float x) {
        if (x < neckLeft - stringSpacing * 0.4f) return -1;
        int best = -1;
        float bestD = Float.MAX_VALUE;
        for (int k = 0; k < ChordShape.COLUMNS; k++) {
            float d = Math.abs(x - columnX(k));
            if (d < bestD) { bestD = d; best = k; }
        }
        return (bestD <= stringSpacing * 0.75f) ? best : -1;
    }

    /** Sau khi tha tay thi truot nhe ve dung mot ngan, khong de lung chung. */
    private void settleToNearestFret() {
        final float from = topFret;
        final float to = clampTop(Math.round(topFret));
        if (Math.abs(from - to) < 0.01f) {
            setTopFret(to);
            if (listener != null) listener.onWindowChanged(topFret);
            return;
        }
        settleAnim = ValueAnimator.ofFloat(from, to);
        settleAnim.setDuration(170);
        settleAnim.addUpdateListener(a -> {
            setTopFret((Float) a.getAnimatedValue());
            if (listener != null) listener.onWindowChanged(topFret);
        });
        settleAnim.start();
    }

    private void cancelSettle() {
        if (settleAnim != null && settleAnim.isRunning()) {
            settleAnim.cancel();
            settleAnim = null;
        }
    }
}
