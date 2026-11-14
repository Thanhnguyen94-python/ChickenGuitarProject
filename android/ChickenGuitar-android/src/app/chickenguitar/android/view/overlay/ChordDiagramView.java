package app.chickenguitar.android.view.overlay;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import app.chickenguitar.song.models.TGChord;

public class ChordDiagramView extends View {

    private TGChord chord;
    private Paint linePaint;
    private Paint dotPaint;
    private Paint textPaint;
    private Paint xyPaint;
    private boolean isCompact = false;

    private static final int STRINGS = 6;
    private static final int FRETS = 5;
    private static final float STRING_SPACING = 40f;
    private static final float FRET_SPACING = 40f;
    private static final float START_X = 20f;
    private static final float START_Y = 20f;
    private static final float NUT_HEIGHT = 12f;
    private static final float DOT_RADIUS = 12f;

    public ChordDiagramView(Context context) {
        super(context);
        init();
    }

    public ChordDiagramView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ChordDiagramView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        linePaint.setColor(Color.WHITE);
        linePaint.setStrokeWidth(2f);
        linePaint.setStyle(Paint.Style.STROKE);

        dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dotPaint.setColor(Color.WHITE);
        dotPaint.setStyle(Paint.Style.FILL);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(14f);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        textPaint.setTextAlign(Paint.Align.CENTER);

        xyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        xyPaint.setColor(Color.parseColor("#FFAB91"));
        xyPaint.setTextSize(16f);
        xyPaint.setTypeface(Typeface.DEFAULT_BOLD);
        xyPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setChord(TGChord chord) {
        this.chord = chord;
        invalidate();
    }

    public void setCompact(boolean compact) {
        this.isCompact = compact;
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        float width = START_X * 2 + (STRINGS - 1) * STRING_SPACING + 20f;
        float height = START_Y * 2 + NUT_HEIGHT + FRETS * FRET_SPACING + 40f;
        setMeasuredDimension((int)width, (int)height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (chord == null) {
            return;
        }

        // Calculate scaling factor based on available width
        int viewWidth = getWidth();
        int viewHeight = getHeight();
        if (viewWidth <= 0 || viewHeight <= 0) return;

        float scale = isCompact ? 0.6f : 1.0f;
        float stringSpacing = STRING_SPACING * scale;
        float fretSpacing = FRET_SPACING * scale;
        float dotRadius = DOT_RADIUS * scale;
        float nutHeight = NUT_HEIGHT * scale;

        // Center diagram in view
        float totalWidth = (STRINGS - 1) * stringSpacing + 60f;
        float totalHeight = nutHeight + FRETS * fretSpacing + 60f;
        float startX = (viewWidth - totalWidth) / 2;
        float startY = (viewHeight - totalHeight) / 2;

        startX = Math.max(startX, START_X);
        startY = Math.max(startY, START_Y);

        // Draw nut (if firstFret <= 1)
        if (chord.getFirstFret() <= 1) {
            canvas.drawRect(startX, startY, startX + (STRINGS - 1) * stringSpacing, startY + nutHeight, linePaint);
        }

        // Draw strings (vertical lines)
        for (int i = 0; i < STRINGS; i++) {
            float x = startX + i * stringSpacing;
            canvas.drawLine(x, startY, x, startY + nutHeight + FRETS * fretSpacing, linePaint);
        }

        // Draw frets (horizontal lines)
        for (int i = 0; i <= FRETS; i++) {
            float y = startY + nutHeight + i * fretSpacing;
            canvas.drawLine(startX, y, startX + (STRINGS - 1) * stringSpacing, y, linePaint);
        }

        // Draw fret numbers on the left
        if (!isCompact) {
            for (int i = 1; i <= FRETS; i++) {
                float y = startY + nutHeight + (i - 1) * fretSpacing + fretSpacing / 2;
                textPaint.setTextSize(14f * scale);
                canvas.drawText(String.valueOf(chord.getFirstFret() + i - 1), startX - 15f, y, textPaint);
            }
        }

        // Draw finger dots and X/O indicators
        for (int string = 0; string < STRINGS; string++) {
            int fret = chord.getFretValue(string);
            float x = startX + string * stringSpacing;

            // X (muted) or O (open) at top
            xyPaint.setTextSize(16f * scale);
            if (fret == -1) {
                canvas.drawText("✕", x, startY - 5f, xyPaint);
            } else if (fret == 0) {
                canvas.drawText("◯", x, startY - 5f, xyPaint);
            }

            // Finger dot for fretted notes
            if (fret > 0 && fret <= FRETS) {
                float y = startY + nutHeight + (fret - 1) * fretSpacing + fretSpacing / 2;
                canvas.drawCircle(x, y, dotRadius, dotPaint);
                // Draw fret number inside circle
                textPaint.setTextSize(14f * scale);
                canvas.drawText(String.valueOf(fret), x, y + 4f, textPaint);
            }
        }

        // Draw chord name at bottom
        if (!isCompact) {
            String chordName = chord.getName();
            if (chordName != null && !chordName.isEmpty()) {
                float y = startY + nutHeight + FRETS * fretSpacing + 30f;
                textPaint.setTextSize(16f * scale);
                canvas.drawText(chordName, startX + (STRINGS - 1) * stringSpacing / 2, y, textPaint);
            }
        }
    }
}

