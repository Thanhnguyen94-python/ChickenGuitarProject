package app.chickenguitar.android.view.dialog.chord;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;

import app.chickenguitar.android.chord.ChordShape;

/**
 * Thanh truot DOC dat canh can dan. Keo len / xuong thi cua so nhin chay doc
 * theo can dan, va thay ngay dang o ngan may.
 *
 * Thay cho o nhap so "Ngan dau" cua ban cu - nguoi dung khong phai tu tinh ra
 * con so roi go vao nua.
 */
public class FretSliderView extends View {

    public interface Listener {
        void onFretWindowDragged(float topFret);
    }

    private static final int TRACK_BG   = 0x44000000;
    private static final int TRACK_FILL = 0xFF8A5A2E;   // phan da luot qua, mau go
    private static final int THUMB_TOP  = 0xFFF6E7C4;
    private static final int THUMB_BOT  = 0xFFD2A860;
    private static final int THUMB_TEXT = 0xFF3A2410;
    private static final int TICK       = 0x66FFFFFF;
    private static final int TICK_MAIN  = 0xCCFFFFFF;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    private float topFret = 1f;
    private Listener listener;
    private boolean dragging;

    private float trackTop, trackBottom, thumbH;

    public FretSliderView(Context context) { super(context); init(); }
    public FretSliderView(Context context, AttributeSet attrs) { super(context, attrs); init(); }
    public FretSliderView(Context context, AttributeSet attrs, int def) { super(context, attrs, def); init(); }

    private void init() {
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        textPaint.setTextAlign(Paint.Align.CENTER);
    }

    private float dp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    public void setListener(Listener l) { this.listener = l; }

    public void setTopFret(float f) {
        float c = clamp(f);
        if (c != topFret) { topFret = c; invalidate(); }
    }

    public float getTopFret() { return topFret; }

    private float minTop() { return 1f; }
    private float maxTop() { return ChordShape.MAX_FRET - ChordShape.WINDOW_FRETS + 1; }

    private float clamp(float f) {
        return Math.max(minTop(), Math.min(maxTop(), f));
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        // 48dp be ngang de con du vung cham theo nguyen tac giao dien.
        setMeasuredDimension(resolveSize((int) dp(48), widthSpec), resolveSize((int) dp(280), heightSpec));
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        thumbH = dp(52);
        trackTop = thumbH / 2f;
        trackBottom = h - thumbH / 2f;
    }

    private float fretToY(float fret) {
        float t = (fret - minTop()) / (maxTop() - minTop());
        return trackTop + t * (trackBottom - trackTop);
    }

    private float yToFret(float y) {
        float t = (y - trackTop) / (trackBottom - trackTop);
        return minTop() + t * (maxTop() - minTop());
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float cx = getWidth() / 2f;
        float thumbY = fretToY(topFret);

        // Duong ray
        paint.reset();
        paint.setAntiAlias(true);
        paint.setColor(TRACK_BG);
        rect.set(cx - dp(5), trackTop, cx + dp(5), trackBottom);
        canvas.drawRoundRect(rect, dp(5), dp(5), paint);

        paint.setColor(TRACK_FILL);
        rect.set(cx - dp(5), trackTop, cx + dp(5), thumbY);
        canvas.drawRoundRect(rect, dp(5), dp(5), paint);

        // Vach chia theo ngan, vach dam o cac ngan co cham dinh vi
        for (int n = 1; n <= (int) maxTop(); n++) {
            boolean main = (n == 1 || n == 3 || n == 5 || n == 7 || n == 9 || n == 12 || n == 15 || n == 17);
            paint.setColor(main ? TICK_MAIN : TICK);
            paint.setStrokeWidth(dp(main ? 2f : 1.2f));
            float y = fretToY(n);
            float len = main ? dp(9) : dp(5);
            canvas.drawLine(cx + dp(7), y, cx + dp(7) + len, y, paint);
        }

        // Con truot: hien luon so ngan dang o dau cua so nhin
        rect.set(cx - dp(17), thumbY - thumbH / 2f, cx + dp(17), thumbY + thumbH / 2f);
        paint.setColor(0x66000000);
        canvas.drawRoundRect(new RectF(rect.left + dp(1.5f), rect.top + dp(2.5f),
                rect.right + dp(1.5f), rect.bottom + dp(2.5f)), dp(10), dp(10), paint);
        paint.setShader(new LinearGradient(0, rect.top, 0, rect.bottom,
                new int[]{THUMB_TOP, THUMB_BOT}, null, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rect, dp(10), dp(10), paint);
        paint.setShader(null);

        textPaint.setColor(THUMB_TEXT);
        textPaint.setTextSize(dp(16));
        int shown = Math.round(topFret);
        canvas.drawText(String.valueOf(shown), rect.centerX(),
                rect.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f - dp(5), textPaint);
        textPaint.setTextSize(dp(8));
        canvas.drawText("NGĂN", rect.centerX(), rect.bottom - dp(7), textPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE:
                dragging = true;
                getParent().requestDisallowInterceptTouchEvent(true);
                setTopFret(yToFret(event.getY()));
                if (listener != null) listener.onFretWindowDragged(topFret);
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (dragging) {
                    dragging = false;
                    setTopFret(Math.round(topFret));
                    if (listener != null) listener.onFretWindowDragged(topFret);
                }
                return true;
        }
        return super.onTouchEvent(event);
    }
}
