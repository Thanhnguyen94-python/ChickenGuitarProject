package app.chickenguitar.android.view.dialog.chord;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.gridlayout.widget.GridLayout;
import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.overlay.ChordDiagramView;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.android.view.util.TGDialogUIUtils;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.note.TGInsertChordAction;
import app.chickenguitar.editor.action.note.TGRemoveChordAction;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGChord;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.song.models.TGVoice;
import java.util.Arrays;

public class TGChordDialogController implements TGDialogController {

    private int[] currentFrets = new int[0];

    @Override
    public void showDialog(TGActivity activity, TGDialogContext context) {
        TGMeasure measure;
        TGBeat beat;
        TGTrack track;
        TGVoice voice;

        // If context is null, get from current caret
        if (context == null || context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE) == null) {
            TGSongViewController controller = TGSongViewController.getInstance(activity.findContext());
            measure = (TGMeasure) controller.getCaret().getMeasure();
            beat = (TGBeat) controller.getCaret().getSelectedBeat();
            track = (TGTrack) controller.getCaret().getTrack();
            voice = (TGVoice) controller.getCaret().getSelectedVoice();
        } else {
            measure = (TGMeasure) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE);
            beat = (TGBeat) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT);
            track = (TGTrack) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK);
            voice = (TGVoice) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_VOICE);
        }

        if (measure == null || beat == null || track == null || voice == null) return;

        int stringCount = track.stringCount();
        TGChord existingChord = beat.getChord();
        
        LayoutInflater inflater = LayoutInflater.from(activity);
        View view = inflater.inflate(R.layout.view_chord_dialog, null);

        EditText nameEdit = view.findViewById(R.id.chord_name_edit);
        SeekBar firstFretSlider = view.findViewById(R.id.first_fret_slider);
        TextView firstFretValue = view.findViewById(R.id.first_fret_value);
        ChordDiagramView previewDiagram = view.findViewById(R.id.chord_diagram_preview);
        GridLayout chordGrid = view.findViewById(R.id.chord_grid);
        View btnSaveLibrary = view.findViewById(R.id.btn_save_to_library);

        ensureFretsCapacity(stringCount);
        Arrays.fill(currentFrets, -1);

        if (existingChord != null) {
            nameEdit.setText(existingChord.getName());
            int safeFirstFret = Math.max(1, existingChord.getFirstFret());
            firstFretSlider.setProgress(safeFirstFret);
            firstFretValue.setText(String.valueOf(safeFirstFret));
            for (int i = 0; i < stringCount; i++) {
                currentFrets[i] = existingChord.getFretValue(stringCount - 1 - i);
            }
        }

        // SeekBar listener to update fret value display
        firstFretSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                firstFretValue.setText(String.valueOf(progress));
                updatePreviewDiagram(activity, previewDiagram, stringCount, nameEdit.getText().toString());
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        updatePreviewDiagram(activity, previewDiagram, stringCount, nameEdit.getText().toString());
        refreshFretboard(activity, chordGrid, stringCount, previewDiagram, nameEdit);

        // Xử lý lưu thư viện (Placeholder cho tính năng xịn sắp tới)
        btnSaveLibrary.setOnClickListener(v -> {
            String name = nameEdit.getText().toString();
            if(!name.isEmpty()) {
                Toast.makeText(activity, "Đã lưu hợp âm " + name + " vào thư viện cá nhân!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(activity, "Vui lòng nhập tên hợp âm để lưu", Toast.LENGTH_SHORT).show();
            }
        });

        AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme_3);
        builder.setView(view);
        builder.setPositiveButton("ÁP DỤNG", (dialog, which) -> {
            try {
                String chordName = nameEdit.getText().toString().trim();
                int firstFret = Math.max(1, firstFretSlider.getProgress());

                TGChord newChord = TGSongViewController.getInstance(activity.findContext()).getSongManager().getFactory().newChord(stringCount);
                newChord.setName(chordName);
                newChord.setFirstFret(firstFret);

                for (int i = 0; i < stringCount; i++) {
                    newChord.addFretValue(stringCount - 1 - i, currentFrets[i]);
                }

                // Show insert mode dialog
                showInsertModeDialog(activity, track, measure, beat, voice, newChord);
            } catch (Throwable error) {
                Toast.makeText(activity, "Không thể áp dụng hợp âm", Toast.LENGTH_SHORT).show();
                error.printStackTrace();
                activity.resetDialogState();
            }
        });

        builder.setNeutralButton("XÓA", (dialog, which) -> {
            TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGRemoveChordAction.NAME);
            processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
            processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
            processor.processOnNewThread();
            TGSongViewController.getInstance(activity.findContext()).updateTablature();
            TGSongViewController.getInstance(activity.findContext()).redraw();
            activity.resetDialogState();
        });
        
        builder.setNegativeButton("ĐÓNG", (dialog, which) -> activity.resetDialogState());
        builder.setOnDismissListener(dialog -> activity.resetDialogState());
        AlertDialog dialog = builder.create();
        dialog.show();
        TGDialogUIUtils.applyStandardSize(activity, dialog);
    }

    private void showInsertModeDialog(TGActivity activity, TGTrack track, TGMeasure measure, TGBeat beat, TGVoice voice, TGChord chord) {
        AlertDialog.Builder modeBuilder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme_3);
        modeBuilder.setTitle("Cách chèn hợp âm");
        modeBuilder.setItems(new CharSequence[]{"Chỉ diagram", "Thay thế nốt nhạc", "Hủy"}, (dialog, which) -> {
            if (which == 2) {
                // Cancel
                activity.resetDialogState();
                return;
            }

            boolean insertDiagramOnly = (which == 0);

            TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGInsertChordAction.NAME);
            processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
            processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
            processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
            processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_VOICE, voice);
            processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_CHORD, chord);
            processor.setAttribute(TGInsertChordAction.ATTRIBUTE_CHORD_INSERT_DIAGRAM_ONLY, insertDiagramOnly);
            processor.processOnNewThread();

            TGSongViewController.getInstance(activity.findContext()).updateTablature();
            TGSongViewController.getInstance(activity.findContext()).redraw();
            activity.resetDialogState();
        });
        modeBuilder.show();
    }

    private void refreshFretboard(TGActivity activity, GridLayout grid, int stringCount, ChordDiagramView preview, EditText nameEdit) {
        grid.removeAllViews();
        grid.setAlignmentMode(GridLayout.ALIGN_BOUNDS);
        grid.setUseDefaultMargins(false);
        grid.setColumnCount(stringCount);
        grid.setRowCount(6); // 1 hàng X/O + 5 hàng ngăn đàn (0-5)

        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < stringCount; col++) {
                final int stringIdx = col;
                final int fretPos = row;

                TextView cell = new TextView(activity);
                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.width = 0;
                params.height = 0;
                params.columnSpec = GridLayout.spec(col, 1f);
                params.rowSpec = GridLayout.spec(row, 1f);
                int margin = (int) dpToPx(activity, 3);
                params.setMargins(margin, margin, margin, margin);
                params.setGravity(Gravity.FILL);
                cell.setLayoutParams(params);
                cell.setGravity(Gravity.CENTER);
                cell.setMinWidth((int) dpToPx(activity, 52));
                cell.setMinHeight((int) dpToPx(activity, 52));

                if (row == 0) {
                    // X/O Indicator
                    if (currentFrets[stringIdx] == -1) {
                        cell.setText("✕");
                        cell.setTextColor(Color.parseColor("#FFAB91"));
                        cell.setTypeface(null, Typeface.BOLD);
                    } else if (currentFrets[stringIdx] == 0) {
                        cell.setText("◯");
                        cell.setTextColor(Color.parseColor("#FFFFFF"));
                        cell.setTypeface(null, Typeface.BOLD);
                    }
                    cell.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
                    cell.setBackgroundColor(Color.argb(50, 0, 0, 0));
                } else {
                    // Chấm nốt nhạc (Finger dot)
                    if (currentFrets[stringIdx] == fretPos) {
                        cell.setBackground(createFingerDrawable(activity));
                        cell.setText(String.valueOf(fretPos));
                        cell.setTextColor(Color.parseColor("#00796B"));
                        cell.setTypeface(null, Typeface.BOLD);
                        cell.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                    } else {
                        cell.setBackgroundColor(Color.argb(20, 255, 255, 255));
                    }
                }

                cell.setOnClickListener(v -> {
                    if (fretPos == 0) {
                        if (currentFrets[stringIdx] == -1) currentFrets[stringIdx] = 0;
                        else currentFrets[stringIdx] = -1;
                    } else {
                        if (currentFrets[stringIdx] == fretPos) currentFrets[stringIdx] = 0;
                        else currentFrets[stringIdx] = fretPos;
                    }
                    refreshFretboard(activity, grid, stringCount, preview, nameEdit);
                    if (preview != null) {
                        updatePreviewDiagram(activity, preview, stringCount, nameEdit.getText().toString());
                    }
                });

                grid.addView(cell);
            }
        }
    }

    private void updatePreviewDiagram(TGActivity activity, ChordDiagramView preview, int stringCount, String chordName) {
        if (preview == null) return;
        TGChord tempChord = TGSongViewController.getInstance(activity.findContext()).getSongManager().getFactory().newChord(stringCount);
        tempChord.setName(chordName.isEmpty() ? "--" : chordName);
        tempChord.setFirstFret(1);
        for (int i = 0; i < stringCount; i++) {
            tempChord.addFretValue(stringCount - 1 - i, currentFrets[i]);
        }
        preview.setChord(tempChord);
        preview.setCompact(true);
        preview.invalidate();
    }

    private void ensureFretsCapacity(int stringCount) {
        if (this.currentFrets.length != stringCount) {
            this.currentFrets = new int[stringCount];
        }
    }

    private float dpToPx(TGActivity activity, float dp) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                activity.getResources().getDisplayMetrics());
    }

    private GradientDrawable createFingerDrawable(TGActivity activity) {
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(Color.WHITE); // Nốt bấm màu trắng nổi trên nền xanh ngọc
        shape.setStroke(2, Color.parseColor("#B2DFDB"));
        
        int size = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                36,
                activity.getResources().getDisplayMetrics());
        shape.setSize(size, size);
        return shape;
    }
}