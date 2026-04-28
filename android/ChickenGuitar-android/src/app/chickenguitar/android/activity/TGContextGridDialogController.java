package app.chickenguitar.android.activity;

import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.document.TGDocumentContextAttributes;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.gridlayout.widget.GridLayout;
import app.chickenguitar.action.TGActionManager;
import app.chickenguitar.android.R;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.dialog.bend.TGBendDialogController;
import app.chickenguitar.android.view.dialog.chord.TGChordDialogController;
import app.chickenguitar.android.view.dialog.clef.TGClefDialogController;
import app.chickenguitar.android.view.dialog.grace.TGGraceDialogController;
import app.chickenguitar.android.view.dialog.harmonic.TGHarmonicDialogController;
import app.chickenguitar.android.view.dialog.info.TGSongInfoDialogController;
import app.chickenguitar.android.view.dialog.keySignature.TGKeySignatureDialogController;
import app.chickenguitar.android.view.dialog.repeat.TGRepeatAlternativeDialogController;
import app.chickenguitar.android.view.dialog.repeat.TGRepeatCloseDialogController;
import app.chickenguitar.android.view.dialog.stroke.TGStrokeDialogController;
import app.chickenguitar.android.view.dialog.tempo.TGTempoDialogController;
import app.chickenguitar.android.view.dialog.text.TGTextDialogController;
import app.chickenguitar.android.view.dialog.timeSignature.TGTimeSignatureDialogController;
import app.chickenguitar.android.view.dialog.track.TGLyricsDialogController;
import app.chickenguitar.android.view.dialog.tremoloBar.TGTremoloBarDialogController;
import app.chickenguitar.android.view.dialog.tremoloPicking.TGTremoloPickingDialogController;
import app.chickenguitar.android.view.dialog.trill.TGTrillDialogController;
import app.chickenguitar.android.view.dialog.tripletFeel.TGTripletFeelDialogController;
import app.chickenguitar.android.view.dialog.track.TGTrackNameDialogController;
import app.chickenguitar.android.view.dialog.track.TGTrackTuningDialogController;
import app.chickenguitar.android.view.dialog.track.TGTrackChannelDialogController;
import app.chickenguitar.android.view.dialog.track.TGTrackStringCountDialogController;
import app.chickenguitar.android.view.dialog.measure.TGMeasureAddDialogController;
import app.chickenguitar.android.view.dialog.measure.TGMeasureCleanDialogController;
import app.chickenguitar.android.view.dialog.measure.TGMeasureCopyDialogController;
import app.chickenguitar.android.view.dialog.measure.TGMeasurePasteDialogController;
import app.chickenguitar.android.view.dialog.measure.TGMeasureRemoveDialogController;
import app.chickenguitar.editor.action.composition.*;
import app.chickenguitar.editor.action.track.*;
import app.chickenguitar.editor.action.note.*;
import app.chickenguitar.editor.action.duration.*;
import app.chickenguitar.editor.action.effect.*;


import java.util.ArrayList;
import java.util.List;

public class TGContextGridDialogController implements TGDialogController {

    private static final String PREFS_NAME = "context_menu_prefs";
    private static final String RECENT_ACTIONS = "recent_actions";
    private static final int MAX_RECENT = 15;

    private List<GridMenuItem> compositionItems = new ArrayList<>();
    private List<GridMenuItem> trackItems = new ArrayList<>();
    private List<GridMenuItem> measureItems = new ArrayList<>();
    private List<GridMenuItem> beatItems = new ArrayList<>();
    private List<GridMenuItem> durationItems = new ArrayList<>();
    private List<GridMenuItem> dynamicItems = new ArrayList<>();
    private List<GridMenuItem> effectItems = new ArrayList<>();
    
    private List<GridMenuItem> allItems = new ArrayList<>();
    private AlertDialog dialog;

    public TGContextGridDialogController() {
        initItems();
    }

    private void initItems() {
        // --- Composition ---
        compositionItems.add(new GridMenuItem(R.drawable.properties_edit_image, "Thông tin", TGSongInfoDialogController.class.getName()));
        compositionItems.add(new GridMenuItem(R.drawable.tempo_speed_image, "Tempo", TGTempoDialogController.class.getName()));
        compositionItems.add(new GridMenuItem(R.drawable.ic_time_signature_white_24dp, "Số chỉ nhịp", TGTimeSignatureDialogController.class.getName()));
        compositionItems.add(new GridMenuItem(R.drawable.g_clef_musical_image, "Khóa nhạc", TGClefDialogController.class.getName(),Color.WHITE));
        compositionItems.add(new GridMenuItem(R.drawable.music_shape_image, "Hóa biểu", TGKeySignatureDialogController.class.getName(),Color.WHITE));
        compositionItems.add(new GridMenuItem(R.drawable.ic_repeat_open_white_24dp, "Mở lặp", TGRepeatOpenAction.NAME));
        compositionItems.add(new GridMenuItem(R.drawable.ic_repeat_close_white_24dp, "Đóng lặp", TGRepeatCloseDialogController.class.getName()));
        compositionItems.add(new GridMenuItem(R.drawable.ic_repeat_alternative_white_24dp, "Lặp thay thế", TGRepeatAlternativeDialogController.class.getName()));
        compositionItems.add(new GridMenuItem(R.drawable.ic_music_triplet_white_24dp, "Triplet Feel", TGTripletFeelDialogController.class.getName(),Color.WHITE));

        // --- Track ---
        trackItems.add(new GridMenuItem(R.drawable.track_name_edit_image, "Tên Track", TGTrackNameDialogController.class.getName()));
//        trackItems.add(new GridMenuItem(R.drawable.add_track_image, "Thêm Track", TGAddTrackAction.NAME,Color.WHITE));//TODO chưa options thêm nhiều track nhạc cụ khác nhau
        trackItems.add(new GridMenuItem(R.drawable.cloning_track_image, "Nhân bản", TGCloneTrackAction.NAME));
        trackItems.add(new GridMenuItem(R.drawable.dustbin_image, "Xóa Track", TGRemoveTrackAction.NAME));
        trackItems.add(new GridMenuItem(R.drawable.move_up_image, "Lên trên", TGMoveTrackUpAction.NAME));
        trackItems.add(new GridMenuItem(R.drawable.move_down_image, "Xuống dưới", TGMoveTrackDownAction.NAME));
        trackItems.add(new GridMenuItem(R.drawable.lyrics_image, "Lời nhạc", TGLyricsDialogController.class.getName(),Color.WHITE));
        trackItems.add(new GridMenuItem(R.drawable.bass_guitar_image, "Nhạc cụ", TGTrackChannelDialogController.class.getName()));
        trackItems.add(new GridMenuItem(R.drawable.tunning_image, "Tuning", TGTrackTuningDialogController.class.getName()));
        trackItems.add(new GridMenuItem(R.drawable.string_count_image, "Số dây", TGTrackStringCountDialogController.class.getName()));

        // --- Measure ---
        measureItems.add(new GridMenuItem(R.drawable.copy_image, "Sao chép", TGMeasureCopyDialogController.class.getName()));
        measureItems.add(new GridMenuItem(R.drawable.ic_paste, "Dán", TGMeasurePasteDialogController.class.getName()));
        measureItems.add(new GridMenuItem(R.drawable.ic_add_white_24dp, "Thêm ô nhịp", TGMeasureAddDialogController.class.getName()));
        measureItems.add(new GridMenuItem(R.drawable.eraser_image, "Làm sạch", TGMeasureCleanDialogController.class.getName()));
        measureItems.add(new GridMenuItem(R.drawable.cutting_image, "Xóa ô nhịp", TGMeasureRemoveDialogController.class.getName()));

        // --- Beat ---
        beatItems.add(new GridMenuItem(R.drawable.ic_tiednote_white_24dp, "Nối nốt", TGChangeTiedNoteAction.NAME));
        beatItems.add(new GridMenuItem(R.drawable.ic_delete_note_24dp, "Xóa nốt", TGDeleteNoteOrRestAction.NAME));
        beatItems.add(new GridMenuItem(R.drawable.thirty_second_note_rest, "Dấu nghỉ", TGInsertRestBeatAction.NAME,Color.WHITE));
        beatItems.add(new GridMenuItem(R.drawable.text_image, "Văn bản", TGTextDialogController.class.getName(),Color.WHITE));
        beatItems.add(new GridMenuItem(R.drawable.eraser_image, "Dọn phách", TGCleanBeatAction.NAME));
        beatItems.add(new GridMenuItem(R.drawable.up_down_image, "Stroke", TGStrokeDialogController.class.getName(),Color.WHITE));
        beatItems.add(new GridMenuItem(R.drawable.music_shape_image, "Nâng nốt", TGIncrementNoteSemitoneAction.NAME,Color.WHITE));
        beatItems.add(new GridMenuItem(R.drawable.music_flat_image, "Giáng nốt", TGDecrementNoteSemitoneAction.NAME,Color.WHITE));
        beatItems.add(new GridMenuItem(R.drawable.octave_up_image, "Lên quãng", TGShiftNoteUpAction.NAME));
        beatItems.add(new GridMenuItem(R.drawable.octave_down_image, "Xuống quãng", TGShiftNoteDownAction.NAME));


        // --- Duration ---
        durationItems.add(new GridMenuItem(R.drawable.duration_1, "Tròn", TGSetWholeDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.duration_2, "Trắng", TGSetHalfDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.duration_4, "Đen", TGSetQuarterDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.duration_8, "Móc đơn", TGSetEighthDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.duration_16, "Móc kép", TGSetSixteenthDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.duration_32, "Móc ba", TGSetThirtySecondDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.duration_64, "Móc bốn", TGSetSixtyFourthDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.doted_note_image, "Dấu chấm", TGChangeDottedDurationAction.NAME,Color.GRAY));
        durationItems.add(new GridMenuItem(R.drawable.ic_two_dotes, "Hai chấm", TGChangeDoubleDottedDurationAction.NAME,Color.GRAY));
        durationItems.add(new GridMenuItem(R.drawable.ic_music_triplet_white_24dp, "Tuplet", TGDivisionTypeDialogController.class.getName()));

        // --- Dynamic ---
        dynamicItems.add(new GridMenuItem(R.drawable.dynamic_ppp, "ppp", TGChangeVelocityAction.NAME));
        dynamicItems.add(new GridMenuItem(R.drawable.dynamic_pp, "pp", TGChangeVelocityAction.NAME));
        dynamicItems.add(new GridMenuItem(R.drawable.dynamic_p, "p", TGChangeVelocityAction.NAME));
        dynamicItems.add(new GridMenuItem(R.drawable.dynamic_mp, "mp", TGChangeVelocityAction.NAME));
        dynamicItems.add(new GridMenuItem(R.drawable.dynamic_mf, "mf", TGChangeVelocityAction.NAME));
        dynamicItems.add(new GridMenuItem(R.drawable.dynamic_f, "f", TGChangeVelocityAction.NAME));
        dynamicItems.add(new GridMenuItem(R.drawable.dynamic_ff, "ff", TGChangeVelocityAction.NAME));
        dynamicItems.add(new GridMenuItem(R.drawable.dynamic_fff, "fff", TGChangeVelocityAction.NAME));

        // --- Effect ---
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_vibrato_white_24dp, "Rung dây", TGChangeVibratoNoteAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_bend_white_24dp, "Bend", TGBendDialogController.class.getName()));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_tremolo_bar_white_24dp, "Whammy", TGTremoloBarDialogController.class.getName()));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_slide_white_24dp, "Slide", TGChangeSlideNoteAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_dead_white_24dp, "Nốt câm", TGChangeDeadNoteAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_hammer_white_24dp, "H-on/P-off", TGChangeHammerNoteAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_ghost_white_24dp, "Nốt ma", TGChangeGhostNoteAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_accentuated_white_24dp, "Nhấn", TGChangeAccentuatedNoteAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_heavy_accentuated_white_24dp, "Nhấn mạnh", TGChangeHeavyAccentuatedNoteAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.let_ring_image, "Let Ring", TGChangeLetRingAction.NAME,Color.WHITE));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_harmonic_white_24dp, "Hammer", TGHarmonicDialogController.class.getName()));
        effectItems.add(new GridMenuItem(R.drawable.grace_note_image, "Grace", TGGraceDialogController.class.getName(),Color.WHITE));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_trill_white_24dp, "Trill", TGTrillDialogController.class.getName(),Color.WHITE));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_tremolo_picking_white_24dp, "Tremolo", TGTremoloPickingDialogController.class.getName()));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_palm_mute_white_24dp, "Palm Mute", TGChangePalmMuteAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_staccato_white_24dp, "Staccato", TGChangeStaccatoAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_tapping_white_24dp, "Tapping", TGChangeTappingAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_slapping_white_24dp, "Slapping", TGChangeSlappingAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_popping_white_24dp, "Popping", TGChangePoppingAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_fade_in_white_24dp, "Fade In", TGChangeFadeInAction.NAME));

        allItems.addAll(compositionItems);
        allItems.addAll(trackItems);
        allItems.addAll(measureItems);
        allItems.addAll(beatItems);
        allItems.addAll(durationItems);
        allItems.addAll(dynamicItems);
        allItems.addAll(effectItems);
    }

    @Override
    public void showDialog(TGActivity activity, TGDialogContext context) {
        LayoutInflater inflater = LayoutInflater.from(activity);
        View view = inflater.inflate(R.layout.dialog_context_grid, null);

        populateGrid(view.findViewById(R.id.recent_grid), getRecentItems(activity), activity);
        populateGrid(view.findViewById(R.id.grid_composition), compositionItems, activity);
        populateGrid(view.findViewById(R.id.grid_track), trackItems, activity);
        populateGrid(view.findViewById(R.id.grid_measure), measureItems, activity);
        populateGrid(view.findViewById(R.id.grid_beat), beatItems, activity);
        populateGrid(view.findViewById(R.id.grid_duration), durationItems, activity);
        populateGrid(view.findViewById(R.id.grid_dynamic), dynamicItems, activity);
        populateGrid(view.findViewById(R.id.grid_effect), effectItems, activity);

//        this.dialog = new AlertDialog.Builder(activity)
//
//                .setView(view)
////                .setNegativeButton("Close", (d, w) -> activity.resetDialogState())
//                .create();
//                if (this.dialog.getWindow() != null) {
//                    this.dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
//                }
//
//        this.dialog.show();
        AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme_2);
        builder.setView(view);
        this.dialog = builder.create();
        this.dialog.show();
    }

    private void populateGrid(GridLayout grid, List<GridMenuItem> items, TGActivity activity) {
        grid.removeAllViews();
        if (items.isEmpty()) {
            grid.setVisibility(View.GONE);
            return;
        }
        grid.setVisibility(View.VISIBLE);
        
        for (GridMenuItem item : items) {
            View cell = LayoutInflater.from(activity).inflate(R.layout.grid_menu_item, grid, false);
            ImageView icon = cell.findViewById(R.id.icon);
            TextView label = cell.findViewById(R.id.label);
            
            icon.setImageResource(item.getIconResId());
            
            // Xử lý màu sắc: 
            // - Ưu tiên màu riêng biệt của item nếu có
            // - Nếu không có, gỡ bỏ setColorFilter hoàn toàn để hiện màu gốc (ảnh thực tế)
            if (item.getColor() != null) {
                icon.setColorFilter(item.getColor());
            } else {
                icon.clearColorFilter();
            }
            
            label.setText(item.getLabel());
            
            cell.setOnClickListener(v -> executeAction(activity, item.getActionName()));
            grid.addView(cell);
        }
    }


//    private void executeAction(TGActivity activity, String actionName) {
//        try {
//            // Xử lý đặc biệt cho DivisionTypeDialog
//            if (actionName.equals(TGDivisionTypeDialogController.class.getName())) {
//                new TGDivisionTypeDialogController().showDialog(activity, null);
//            }
//            else if (actionName.contains("DialogController")) {
//                try {
//                    Class<?> clazz = Class.forName(actionName);
//                    TGDialogController controller = (TGDialogController) clazz.newInstance();
//                    activity.openDialog(controller);
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//            } else {
//                TGActionManager.getInstance(activity.findContext()).execute(actionName);
//            }
//
//            // Lưu lịch sử (chỉ lưu tên action của item được bấm, không phải từng giá trị tuplet)
//            saveRecentAction(activity, actionName);
//
//            if (this.dialog != null && this.dialog.isShowing()) {
//                this.dialog.dismiss();
//            }
//            activity.resetDialogState();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
    private void executeAction(TGActivity activity, String actionName) {
        try {
            // Xử lý đặc biệt cho ChordDialog (cần context)
            if (actionName.equals(TGChordDialogController.class.getName())) {
                TGDialogContext chordContext = new TGDialogContext();
                TGSongViewController controller = TGSongViewController.getInstance(activity.findContext());
                chordContext.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, controller.getCaret().getTrack());
                chordContext.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, controller.getCaret().getMeasure());
                chordContext.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, controller.getCaret().getSelectedBeat());
                chordContext.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_VOICE, controller.getCaret().getSelectedVoice());
                new TGChordDialogController().showDialog(activity, chordContext);
            }
            // Xử lý đặc biệt cho DivisionTypeDialog (không cần context)
            else if (actionName.equals(TGDivisionTypeDialogController.class.getName())) {
                new TGDivisionTypeDialogController().showDialog(activity, null);
            }
            else if (actionName.contains("DialogController")) {
                try {
                    Class<?> clazz = Class.forName(actionName);
                    TGDialogController controller = (TGDialogController) clazz.newInstance();
                    activity.openDialog(controller);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                TGActionManager.getInstance(activity.findContext()).execute(actionName);
            }

            saveRecentAction(activity, actionName);
            if (this.dialog != null && this.dialog.isShowing()) {
                this.dialog.dismiss();
            }
            activity.resetDialogState();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private List<GridMenuItem> getRecentItems(TGActivity activity) {
        SharedPreferences prefs = activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String saved = prefs.getString(RECENT_ACTIONS, "");
        List<GridMenuItem> recent = new ArrayList<>();
        for (String actionName : saved.split(",")) {
            if (!actionName.isEmpty()) {
                for (GridMenuItem item : allItems) {
                    if (item.getActionName().equals(actionName)) {
                        recent.add(item);
                        break;
                    }
                }
            }
        }
        return recent;
    }

    private void saveRecentAction(TGActivity activity, String actionName) {
        SharedPreferences prefs = activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String saved = prefs.getString(RECENT_ACTIONS, "");
        List<String> actions = new ArrayList<>();
        for (String a : saved.split(",")) {
            if (!a.isEmpty() && !a.equals(actionName)) actions.add(a);
        }
        actions.add(0, actionName);
        if (actions.size() > MAX_RECENT) actions = actions.subList(0, MAX_RECENT);
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < actions.size(); i++) {
            sb.append(actions.get(i)).append(i < actions.size() - 1 ? "," : "");
        }
        prefs.edit().putString(RECENT_ACTIONS, sb.toString()).apply();
    }
}
