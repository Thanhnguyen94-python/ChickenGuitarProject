package app.chickenguitar.android.view.overlay;

import app.chickenguitar.android.R;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGChord;

public class TGChordPlaybackOverlayPanel extends FrameLayout {

    private LinearLayout contentLayout;
    private LinearLayout headerLayout;
    private ImageButton closeButton;
    private TextView headerTitle;

    private LinearLayout currentLayout;
    private TextView currentChordName;
    private ChordDiagramView currentChordDiagram;

    private LinearLayout nextLayout;
    private TextView nextChordLabel;
    private TextView nextChordName;
    private ChordDiagramView nextChordDiagram;

    private TGBeat currentBeat;
    private TGBeat nextBeat;

    private boolean isDragging = false;
    private boolean isResizing = false;
    private float lastX, lastY;
    private int startPosX, startPosY;
    private int startWidth, startHeight;

    private int panelWidth;
    private int panelHeight;
    private static final int MIN_SIZE = 80;

    private static final String PREFS_NAME = "ChordOverlay";
    private static final String PREF_POS_X = "pos_x";
    private static final String PREF_POS_Y = "pos_y";
    private static final String PREF_WIDTH = "width";
    private static final String PREF_HEIGHT = "height";

    private static final float RESIZE_HANDLE_SIZE = 30f;

    public TGChordPlaybackOverlayPanel(Context context) {
        super(context);
        initUI(context);
    }

    public TGChordPlaybackOverlayPanel(Context context, AttributeSet attrs) {
        super(context, attrs);
        initUI(context);
    }

    public TGChordPlaybackOverlayPanel(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initUI(context);
    }

    private void initUI(Context context) {
        // Calculate 12% of screen width as initial size
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int screenHeight = getResources().getDisplayMetrics().heightPixels;
        panelWidth = (int)(screenWidth * 0.12f);
        panelHeight = (int)(panelWidth * 1.2f);
        panelWidth = Math.max(panelWidth, 120);
        panelHeight = Math.max(panelHeight, 140);

        // Set semi-transparent dark background with rounded corners
        GradientDrawable bgDrawable = new GradientDrawable();
        bgDrawable.setColor(Color.argb(220, 15, 15, 25));
        bgDrawable.setCornerRadius(dpToPx(12));
        setBackground(bgDrawable);
        setLayoutParams(new FrameLayout.LayoutParams(panelWidth, panelHeight));

        // Main content
        contentLayout = new LinearLayout(context);
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.setLayoutParams(new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ));

        // Header with close button
        headerLayout = new LinearLayout(context);
        headerLayout.setOrientation(LinearLayout.HORIZONTAL);
        headerLayout.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            (int)dpToPx(32)
        ));
        headerLayout.setBackgroundColor(Color.argb(100, 0, 0, 0));
        headerLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);
        headerLayout.setPadding((int)dpToPx(4), 0, (int)dpToPx(4), 0);

        headerTitle = new TextView(context);
        headerTitle.setTextColor(Color.WHITE);
        headerTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        headerTitle.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        headerTitle.setText(R.string.chord_overlay_title);
        headerTitle.setLayoutParams(new LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.MATCH_PARENT, 1f
        ));
        headerTitle.setGravity(android.view.Gravity.CENTER_VERTICAL);

        closeButton = new ImageButton(context);
        closeButton.setLayoutParams(new LinearLayout.LayoutParams(
            (int)dpToPx(24), (int)dpToPx(24)
        ));
        closeButton.setBackgroundColor(Color.TRANSPARENT);
        closeButton.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        closeButton.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
        closeButton.setColorFilter(Color.WHITE);
        closeButton.setOnClickListener(v -> toggleVisibility());

        headerLayout.addView(headerTitle);
        headerLayout.addView(closeButton);

        // Current chord (main view)
        currentLayout = new LinearLayout(context);
        currentLayout.setOrientation(LinearLayout.VERTICAL);
        currentLayout.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            0, 1f
        ));
        currentLayout.setGravity(android.view.Gravity.CENTER);
        currentLayout.setPadding((int)dpToPx(4), (int)dpToPx(4), (int)dpToPx(4), (int)dpToPx(4));

        currentChordName = new TextView(context);
        currentChordName.setTextColor(Color.WHITE);
        currentChordName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        currentChordName.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        currentChordName.setText("--");
        currentChordName.setGravity(android.view.Gravity.CENTER);
        currentChordName.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            (int)dpToPx(20)
        ));

        currentChordDiagram = new ChordDiagramView(context);
        currentChordDiagram.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            0, 1f
        ));
        currentChordDiagram.setCompact(false);

        currentLayout.addView(currentChordName);
        currentLayout.addView(currentChordDiagram);

        // Next chord (compact preview)
        nextLayout = new LinearLayout(context);
        nextLayout.setOrientation(LinearLayout.HORIZONTAL);
        nextLayout.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        nextLayout.setBackgroundColor(Color.argb(80, 0, 0, 0));
        nextLayout.setPadding((int)dpToPx(4), (int)dpToPx(3), (int)dpToPx(4), (int)dpToPx(3));
        nextLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);

        nextChordLabel = new TextView(context);
        nextChordLabel.setTextColor(Color.parseColor("#BDBDBD"));
        nextChordLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        nextChordLabel.setText(R.string.chord_overlay_next);
        nextChordLabel.setGravity(android.view.Gravity.CENTER_VERTICAL);
        nextChordLabel.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        nextChordName = new TextView(context);
        nextChordName.setTextColor(Color.parseColor("#E1BEE7"));
        nextChordName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        nextChordName.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        nextChordName.setText("--");
        nextChordName.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        nextChordDiagram = new ChordDiagramView(context);
        nextChordDiagram.setLayoutParams(new LinearLayout.LayoutParams(
            (int)dpToPx(40), (int)dpToPx(45)
        ));
        nextChordDiagram.setCompact(true);

        nextLayout.addView(nextChordLabel);
        nextLayout.addView(nextChordName);
        nextLayout.addView(nextChordDiagram);

        contentLayout.addView(headerLayout);
        contentLayout.addView(currentLayout);
        contentLayout.addView(nextLayout);

        addView(contentLayout);

        // Load saved position
        loadPosition();
    }

    private float dpToPx(float dp) {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, dp,
            getResources().getDisplayMetrics()
        );
    }

    public void updateChords(TGBeat current, TGBeat next) {
        this.currentBeat = current;
        this.nextBeat = next;

        if (current != null && current.isChordBeat()) {
            TGChord chord = current.getChord();
            currentChordName.setText(chord.getName() != null ? chord.getName() : "--");
            currentChordDiagram.setChord(chord);
        } else {
            currentChordName.setText("--");
            currentChordDiagram.setChord(null);
        }

        if (next != null && next.isChordBeat()) {
            TGChord chord = next.getChord();
            nextChordName.setText(chord.getName() != null ? chord.getName() : "--");
            nextChordDiagram.setChord(chord);
        } else {
            nextChordName.setText("--");
            nextChordDiagram.setChord(null);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getRawX();
        float y = event.getRawY();

        // Check resize handle (bottom-right corner)
        float resizeThreshold = dpToPx(RESIZE_HANDLE_SIZE);
        boolean isInResizeZone = (x >= getX() + getWidth() - resizeThreshold &&
                                   y >= getY() + getHeight() - resizeThreshold);

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                if (isInResizeZone) {
                    isResizing = true;
                    lastX = x;
                    lastY = y;
                    startWidth = getWidth();
                    startHeight = getHeight();
                } else {
                    isDragging = true;
                    lastX = x;
                    lastY = y;
                    startPosX = (int) getX();
                    startPosY = (int) getY();
                }
                return true;

            case MotionEvent.ACTION_MOVE:
                if (isResizing) {
                    float deltaX = x - lastX;
                    float deltaY = y - lastY;
                    int newWidth = Math.max(MIN_SIZE, (int)(startWidth + deltaX));
                    int newHeight = Math.max(MIN_SIZE, (int)(startHeight + deltaY));
                    applySize(newWidth, newHeight);
                    this.panelWidth = newWidth;
                    this.panelHeight = newHeight;
                } else if (isDragging) {
                    float deltaX = x - lastX;
                    float deltaY = y - lastY;
                    setX(startPosX + deltaX);
                    setY(startPosY + deltaY);
                }
                return true;

            case MotionEvent.ACTION_UP:
                if (isDragging || isResizing) {
                    isDragging = false;
                    isResizing = false;
                    savePosition();
                    return true;
                }
                break;
        }
        return super.onTouchEvent(event);
    }

    @Override
    public void setVisibility(int visibility) {
        super.setVisibility(visibility);
        if (visibility == VISIBLE) {
            loadPosition();
        }
    }

    private void savePosition() {
        SharedPreferences prefs = getContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
            .putFloat(PREF_POS_X, getX())
            .putFloat(PREF_POS_Y, getY())
            .putInt(PREF_WIDTH, getWidth())
            .putInt(PREF_HEIGHT, getHeight())
            .apply();
    }

    private void loadPosition() {
        SharedPreferences prefs = getContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        float x = prefs.getFloat(PREF_POS_X, dpToPx(16));
        float y = prefs.getFloat(PREF_POS_Y, dpToPx(100));
        int w = prefs.getInt(PREF_WIDTH, panelWidth);
        int h = prefs.getInt(PREF_HEIGHT, panelHeight);

        setX(x);
        setY(y);
        applySize(w, h);
        panelWidth = w;
        panelHeight = h;
    }

    /**
     * Doi kich thuoc panel ma KHONG thay doi kieu LayoutParams.
     *
     * Panel nay duoc gan vao root_layout - mot DrawerLayout. Neu gan de
     * new FrameLayout.LayoutParams() thi DrawerLayout.onMeasure ep kieu that bai
     * va app crash ngay khi panel hien ra. Loi nay an minh vi DrawerLayout bo qua
     * con dang GONE: chi no khi so do hop am duoc bat len.
     */
    private void applySize(int w, int h) {
        ViewGroup.LayoutParams lp = getLayoutParams();
        if (lp != null) {
            lp.width = w;
            lp.height = h;
            setLayoutParams(lp);
        } else {
            setLayoutParams(new FrameLayout.LayoutParams(w, h));
        }
    }

    public void toggleVisibility() {
        setVisibility(getVisibility() == VISIBLE ? GONE : VISIBLE);
    }
}

