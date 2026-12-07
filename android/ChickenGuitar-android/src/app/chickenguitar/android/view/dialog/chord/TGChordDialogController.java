package app.chickenguitar.android.view.dialog.chord;

import android.graphics.Color;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import java.util.ArrayList;
import java.util.List;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.chord.ChordShape;
import app.chickenguitar.android.chord.repository.ChordLibraryRepository;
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

/**
 * Hop thoai chen hop am (T8).
 *
 * Toan bo phan ve can dan nam o FretboardView, phan doi cua so nhin nam o
 * FretSliderView, lop nay chi noi hai thu do voi nhau va voi engine.
 *
 * BAY: thu tu day bi lat giua luoi giao dien va TGChord. Viec lat chi lam duy
 * nhat trong ChordShape.toChordStrings() - khong lat them lan nua o day.
 */
public class TGChordDialogController implements TGDialogController {

    private FretboardView fretboard;
    private FretSliderView slider;
    private TextView hint;
    private EditText nameEdit;
    private LinearLayout libraryRow;
    private ChordLibraryRepository repository;

    @Override
    public void showDialog(TGActivity activity, TGDialogContext context) {
        TGMeasure measure = (TGMeasure) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE);
        TGBeat beat = (TGBeat) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT);
        TGTrack track = (TGTrack) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK);
        TGVoice voice = (TGVoice) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_VOICE);
        if (measure == null || beat == null || track == null || voice == null) return;

        final int stringCount = track.stringCount();

        LayoutInflater inflater = LayoutInflater.from(activity);
        View view = inflater.inflate(R.layout.view_chord_dialog, null);

        this.repository = new ChordLibraryRepository(activity);
        this.nameEdit = view.findViewById(R.id.chord_name_edit);
        this.fretboard = view.findViewById(R.id.fretboard);
        this.slider = view.findViewById(R.id.fret_slider);
        this.hint = view.findViewById(R.id.chord_hint);
        this.libraryRow = view.findViewById(R.id.chord_library_row);
        View btnSaveLibrary = view.findViewById(R.id.btn_save_to_library);

        // Doc hop am dang co san tren phach nay, neu co.
        ChordShape shape;
        TGChord existingChord = beat.getChord();
        if (existingChord != null) {
            shape = ChordShape.fromChordStrings(existingChord.getName(), existingChord.getStrings());
            nameEdit.setText(existingChord.getName());
        } else {
            shape = new ChordShape("");
        }

        fretboard.setShape(shape);
        fretboard.scrollToShape();
        slider.setTopFret(fretboard.getTopFret());
        updateHint(fretboard.getTopFret());

        fretboard.setListener(new FretboardView.Listener() {
            @Override
            public void onShapeChanged(ChordShape s) {
                updateHint(fretboard.getTopFret());
            }

            @Override
            public void onWindowChanged(float topFret) {
                slider.setTopFret(topFret);
                updateHint(topFret);
            }

            @Override
            public void onRejected(String reason) {
                Toast.makeText(activity, reason, Toast.LENGTH_SHORT).show();
            }
        });

        slider.setListener(topFret -> {
            fretboard.setTopFret(topFret);
            updateHint(topFret);
        });

        buildLibraryRow(activity);

        btnSaveLibrary.setOnClickListener(v -> saveCurrentToLibrary(activity));

        AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme_3);
        builder.setView(view);
        builder.setPositiveButton(R.string.chord_dialog_apply, (dialog, which) -> {
            ChordShape current = fretboard.getShape();
            current.name = nameEdit.getText().toString().trim();

            TGChord newChord = TGSongViewController.getInstance(activity.findContext())
                    .getSongManager().getFactory().newChord(stringCount);
            newChord.setName(current.name);
            newChord.setFirstFret(current.computeFirstFret());

            // Cho DUY NHAT lat thu tu day. Xem ChordShape de biet vi sao.
            int[] strings = current.toChordStrings(stringCount);
            for (int i = 0; i < stringCount; i++) {
                newChord.addFretValue(i, strings[i]);
            }

            TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGInsertChordAction.NAME);
            processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
            processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
            processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
            processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_VOICE, voice);
            processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_CHORD, newChord);
            // TGInsertChordAction doc thuoc tinh nay de dat do manh cho cac not no them
            // vao tablature. Khong dat thi no nhan gia tri null.
            processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_VELOCITY,
                    Integer.valueOf(app.chickenguitar.song.models.TGVelocities.FORTE));
            // BAY: ca process() LAN processOnNewThread() deu chay o luong khac
            // (xem TGActionProcessor: process() goi thang processOnNewThread()).
            // Goi updateTablature() ngay sau do thi bo cuc duoc tinh TRUOC khi hop am
            // kip them vao: so do khong hien, va TGBeatImpl.paintExtraLines() con nem
            // NullPointerException vi beat da het la dau lang nhung chua co minNote.
            // Phai doi action xong roi moi tinh lai bo cuc.
            // BAY: ca process() LAN processOnNewThread() deu chay o LUONG KHAC
            // (TGActionProcessor.process() goi thang processOnNewThread()). Goi
            // updateTablature() ngay sau do thi bo cuc duoc tinh TRUOC khi hop am kip
            // them vao: so do khong hien ra, va TGBeatImpl.paintExtraLines() con nem
            // NullPointerException vi beat da het la dau lang nhung chua co minNote.
            // Phai doi action xong roi moi tinh lai bo cuc.
            processor.setOnFinish(() -> activity.runOnUiThread(() -> refreshScore(activity)));
            processor.process();
            activity.resetDialogState();
        });

        builder.setNeutralButton(R.string.chord_dialog_delete, (dialog, which) -> {
            TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGRemoveChordAction.NAME);
            processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
            processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
            processor.setOnFinish(() -> activity.runOnUiThread(() -> refreshScore(activity)));
            processor.process();
            activity.resetDialogState();
        });

        builder.setNegativeButton(R.string.chord_dialog_close, (dialog, which) -> activity.resetDialogState());
        builder.setOnDismissListener(dialog -> activity.resetDialogState());
        builder.show();
    }

    /**
     * Tinh lai bo cuc va ve lai ban nhac sau khi hop am da duoc them/xoa xong.
     *
     * BAY QUAN TRONG: redraw() mot minh KHONG DU. TGSongViewLayoutPainter giu mot
     * anh dem cua ca ban nhac va chi ve lai khi co refreshBuffer(); redraw() chi
     * bao View ve lai, ma View thi dan nguyen anh dem cu len. Ket qua: hop am da
     * vao model that nhung man hinh van y nguyen, phai cham vao ban nhac (lam doi
     * vi tri cuon) moi thay no hien ra - dung kieu loi "chay roi ma nhin khong thay".
     */
    private void refreshScore(TGActivity activity) {
        TGSongViewController controller = TGSongViewController.getInstance(activity.findContext());
        controller.updateTablature();
        controller.refreshLayoutPainter();
        controller.redraw();
    }

    private void updateHint(float topFret) {
        int first = Math.round(topFret);
        hint.setText(hint.getContext().getString(R.string.chord_fret_range_format,
                first, first + ChordShape.WINDOW_FRETS - 1));
    }

    // ------------------------------------------------------------ thu vien

    /** Thu vien = the bam co san + the bam nguoi dung da tu luu. */
    private List<ChordShape> allShapes() {
        List<ChordShape> list = new ArrayList<>(ChordShape.builtInLibrary());
        try {
            for (ChordLibraryRepository.ChordEntry e : repository.loadChords()) {
                list.add(ChordLibraryRepository.toShape(e));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return list;
    }

    private void buildLibraryRow(TGActivity activity) {
        libraryRow.removeAllViews();
        for (ChordShape s : allShapes()) {
            libraryRow.addView(createChip(activity, s));
        }
    }

    private View createChip(TGActivity activity, ChordShape s) {
        LinearLayout chip = new LinearLayout(activity);
        chip.setOrientation(LinearLayout.VERTICAL);
        chip.setGravity(Gravity.CENTER);
        chip.setBackgroundResource(s.userDefined ? R.drawable.chord_chip_bg_user : R.drawable.chord_chip_bg);
        int padH = dp(activity, 12);
        int padV = dp(activity, 4);
        chip.setPadding(padH, padV, padH, padV);

        // Vung cham cao 48dp theo nguyen tac giao dien trong CLAUDE.md.
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(activity, 48));
        lp.setMarginEnd(dp(activity, 8));
        chip.setLayoutParams(lp);
        chip.setMinimumWidth(dp(activity, 48));

        TextView title = new TextView(activity);
        title.setText(s.name);
        title.setTextColor(Color.parseColor("#FFF6E7"));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, Typeface.BOLD);
        chip.addView(title);

        TextView sub = new TextView(activity);
        sub.setText(s.toCompactString());
        sub.setTextColor(Color.parseColor("#BFAE8C"));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9);
        sub.setGravity(Gravity.CENTER);
        chip.addView(sub);

        chip.setOnClickListener(v -> applyShape(s));
        chip.setOnLongClickListener(v -> {
            if (!s.userDefined) {
                Toast.makeText(activity, activity.getString(R.string.chord_builtin_cannot_delete), Toast.LENGTH_SHORT).show();
                return true;
            }
            confirmDelete(activity, s);
            return true;
        });
        return chip;
    }

    private void applyShape(ChordShape s) {
        fretboard.setShape(s.copy());
        fretboard.scrollToShape();
        slider.setTopFret(fretboard.getTopFret());
        updateHint(fretboard.getTopFret());
        nameEdit.setText(s.name);
    }

    private void confirmDelete(TGActivity activity, ChordShape s) {
        new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme_3)
                .setTitle(R.string.chord_delete_confirm_title)
                .setMessage(activity.getString(R.string.chord_delete_confirm_message, s.name))
                .setNegativeButton(R.string.chord_delete_cancel, null)
                .setPositiveButton(R.string.chord_delete_confirm_button, (d, w) -> {
                    repository.removeChord(s.name);
                    repository.clearCache();
                    buildLibraryRow(activity);
                    Toast.makeText(activity, activity.getString(R.string.chord_deleted_toast, s.name), Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void saveCurrentToLibrary(TGActivity activity) {
        String name = nameEdit.getText().toString().trim();
        ChordShape current = fretboard.getShape();
        if (TextUtils.isEmpty(name)) {
            Toast.makeText(activity, activity.getString(R.string.chord_name_required_to_save), Toast.LENGTH_SHORT).show();
            return;
        }
        if (current.isEmpty()) {
            Toast.makeText(activity, activity.getString(R.string.chord_shape_empty), Toast.LENGTH_SHORT).show();
            return;
        }
        current.name = name;
        // Trung ten thi ghi de, khong de thu vien day nhung ban trung nhau.
        repository.removeChord(name);
        repository.addChord(ChordLibraryRepository.toEntry(current));
        repository.clearCache();
        buildLibraryRow(activity);
        Toast.makeText(activity, activity.getString(R.string.chord_saved_named_toast, name), Toast.LENGTH_SHORT).show();
    }

    private int dp(TGActivity activity, float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                activity.getResources().getDisplayMetrics());
    }
}
