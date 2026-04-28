package app.chickenguitar.android.view.dialog.chord;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.gridlayout.widget.GridLayout;
import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.note.TGInsertChordAction;
import app.chickenguitar.editor.action.note.TGRemoveChordAction;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGChord;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.song.models.TGVoice;

public class TGChordDialogController implements TGDialogController {

    private int[] currentFrets = new int[]{-1, -1, -1, -1, -1, -1};

    @Override
    public void showDialog(TGActivity activity, TGDialogContext context) {
        TGMeasure measure = (TGMeasure) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE);
        TGBeat beat = (TGBeat) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT);
        TGTrack track = (TGTrack) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK);
        TGVoice voice = (TGVoice) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_VOICE);
        if (measure == null || beat == null || track == null || voice == null) return;

        int stringCount = track.stringCount();
        TGChord existingChord = beat.getChord();
        
        LayoutInflater inflater = LayoutInflater.from(activity);
        View view = inflater.inflate(R.layout.view_chord_dialog, null);

        EditText nameEdit = view.findViewById(R.id.chord_name_edit);
        EditText firstFretEdit = view.findViewById(R.id.first_fret_edit);
        GridLayout chordGrid = view.findViewById(R.id.chord_grid);
        View btnSaveLibrary = view.findViewById(R.id.btn_save_to_library);

        // Reset frets
        for(int i = 0; i < 6; i++) currentFrets[i] = -1;

        if (existingChord != null) {
            nameEdit.setText(existingChord.getName());
            firstFretEdit.setText(String.valueOf(existingChord.getFirstFret()));
            for (int i = 0; i < 6 && i < stringCount; i++) {
                currentFrets[i] = existingChord.getFretValue(stringCount - 1 - i);
            }
        }

        refreshFretboard(activity, chordGrid, stringCount);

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
            String chordName = nameEdit.getText().toString().trim();
            int firstFret = 1;
            try { firstFret = Integer.parseInt(firstFretEdit.getText().toString()); } catch (NumberFormatException e) {}
            
            TGChord newChord = TGSongViewController.getInstance(activity.findContext()).getSongManager().getFactory().newChord(stringCount);
            newChord.setName(chordName);
            newChord.setFirstFret(firstFret);
            
            for (int i = 0; i < 6 && i < stringCount; i++) {
                newChord.addFretValue(stringCount - 1 - i, currentFrets[i]);
            }

            TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGInsertChordAction.NAME);
            processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
            processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
            processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
            processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_VOICE, voice);
            processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_CHORD, newChord);
            processor.processOnNewThread();

            TGSongViewController.getInstance(activity.findContext()).updateTablature();
            TGSongViewController.getInstance(activity.findContext()).redraw();
            activity.resetDialogState();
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
        builder.show();
    }

    private void refreshFretboard(TGActivity activity, GridLayout grid, int stringCount) {
        grid.removeAllViews();
        grid.setColumnCount(stringCount);
        grid.setRowCount(5); // 1 hàng X/O + 4 hàng ngăn đàn

        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < stringCount; col++) {
                final int stringIdx = col;
                final int fretPos = row; 

                TextView cell = new TextView(activity);
                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.width = 0;
                params.height = 0;
                params.columnSpec = GridLayout.spec(col, 1f);
                params.rowSpec = GridLayout.spec(row, 1f);
                params.setGravity(Gravity.FILL);
                cell.setLayoutParams(params);
                cell.setGravity(Gravity.CENTER);

                if (row == 0) {
                    // X/O Indicator
                    if (currentFrets[stringIdx] == -1) {
                        cell.setText("✕");
                        cell.setTextColor(Color.parseColor("#FFAB91")); // Màu cam nhạt nổi trên Teal
                        cell.setTypeface(null, Typeface.BOLD);
                    } else if (currentFrets[stringIdx] == 0) {
                        cell.setText("◯");
                        cell.setTextColor(Color.parseColor("#FFFFFF"));
                        cell.setTypeface(null, Typeface.BOLD);
                    }
                    cell.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
                } else {
                    // Chấm nốt nhạc (Finger dot)
                    if (currentFrets[stringIdx] == fretPos) {
                        cell.setBackground(createFingerDrawable());
                        cell.setText(String.valueOf(fretPos));
                        cell.setTextColor(Color.parseColor("#00796B"));
                        cell.setTypeface(null, Typeface.BOLD);
                        cell.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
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
                    refreshFretboard(activity, grid, stringCount);
                });

                grid.addView(cell);
            }
        }
    }

    private GradientDrawable createFingerDrawable() {
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(Color.WHITE); // Nốt bấm màu trắng nổi trên nền xanh ngọc
        shape.setStroke(2, Color.parseColor("#B2DFDB"));
        
        int size = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 36, null);
        shape.setSize(size, size);
        return shape;
    }
}