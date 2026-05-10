package app.chickenguitar.android.activity;

import app.chickenguitar.android.action.impl.dialog.TGOpenBendDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenClefDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenDivisionTypeDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenGraceDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenHarmonicDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenKeySignatureDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenMeasureAddDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenMeasureCleanDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenMeasureCopyDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenMeasurePasteDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenMeasureRemoveDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenRepeatAlternativeDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenRepeatCloseDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenSongInfoDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenStrokeDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTempoDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTextDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTimeSignatureDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTrackNameDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTremoloBarDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTremoloPickingDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTrillDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTripletFeelDialogAction;
import app.chickenguitar.android.action.impl.track.TGOpenLyricsDialogAction;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.document.TGDocumentContextAttributes;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.gridlayout.widget.GridLayout;
import app.chickenguitar.action.TGActionManager;
import app.chickenguitar.android.R;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.dialog.bend.TGBendDialogController;
import app.chickenguitar.android.view.dialog.chord.TGChordDialogController;
import app.chickenguitar.android.view.dialog.grace.TGGraceDialogController;
import app.chickenguitar.android.view.dialog.harmonic.TGHarmonicDialogController;
import app.chickenguitar.android.view.dialog.stroke.TGStrokeDialogController;
import app.chickenguitar.android.view.dialog.text.TGTextDialogController;
import app.chickenguitar.android.view.dialog.tremoloBar.TGTremoloBarDialogController;
import app.chickenguitar.android.view.dialog.tremoloPicking.TGTremoloPickingDialogController;
import app.chickenguitar.android.view.dialog.trill.TGTrillDialogController;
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
        compositionItems.add(new GridMenuItem(R.drawable.cg_user_list, "Thông tin", TGOpenSongInfoDialogAction.NAME));
        compositionItems.add(new GridMenuItem(R.drawable.cg_speedometer, "Tempo", TGOpenTempoDialogAction.NAME));
        compositionItems.add(new GridMenuItem(R.drawable.ic_time_signature_24dp, "Số chỉ nhịp", TGOpenTimeSignatureDialogAction.NAME));
        compositionItems.add(new GridMenuItem(R.drawable.cg_g_clef_musical, "Khóa nhạc",TGOpenClefDialogAction.NAME));
        compositionItems.add(new GridMenuItem(R.drawable.cg_hash, "Hóa biểu", TGOpenKeySignatureDialogAction.NAME));
        compositionItems.add(new GridMenuItem(R.drawable.ic_repeat_open_24dp, "Mở lặp", TGRepeatOpenAction.NAME));
        compositionItems.add(new GridMenuItem(R.drawable.ic_repeat_close_24dp, "Đóng lặp", TGOpenRepeatCloseDialogAction.NAME));
        compositionItems.add(new GridMenuItem(R.drawable.ic_repeat_alternative_24dp, "Lặp thay thế", TGOpenRepeatAlternativeDialogAction.NAME));
        compositionItems.add(new GridMenuItem(R.drawable.ic_music_triplet_24dp, "Triplet Feel",  TGOpenTripletFeelDialogAction.NAME));

        // --- Track ---
        trackItems.add(new GridMenuItem(R.drawable.cg_stack, "Tên Track", TGOpenTrackNameDialogAction.NAME));
        trackItems.add(new GridMenuItem(R.drawable.cg_stack_plus, "Nhân bản", TGAddNewTrackAction.NAME));
        trackItems.add(new GridMenuItem(R.drawable.cg_stack_minus, "Xóa Track", TGRemoveTrackAction.NAME));
        trackItems.add(new GridMenuItem(R.drawable.cg_arrow_line_up, "Lên trên", TGMoveTrackUpAction.NAME));
        trackItems.add(new GridMenuItem(R.drawable.cg_arrow_line_down, "Xuống dưới", TGMoveTrackDownAction.NAME));
        trackItems.add(new GridMenuItem(R.drawable.cg_lyrics, "Lời nhạc", TGOpenLyricsDialogAction.NAME));
        trackItems.add(new GridMenuItem(R.drawable.bass_guitar_image, "Nhạc cụ", TGTrackChannelDialogController.class.getName()));//TODO change to call with action
        trackItems.add(new GridMenuItem(R.drawable.tunning_image, "Tuning", TGTrackTuningDialogController.class.getName()));//TODO change to call with action
        trackItems.add(new GridMenuItem(R.drawable.string_count_image, "Số dây", TGTrackStringCountDialogController.class.getName()));//TODO change to call with action

        // --- Measure ---
        measureItems.add(new GridMenuItem(R.drawable.cg_copy, "Sao chép", TGOpenMeasureCopyDialogAction.NAME));
        measureItems.add(new GridMenuItem(R.drawable.cg_paste, "Dán", TGOpenMeasurePasteDialogAction.NAME));
        measureItems.add(new GridMenuItem(R.drawable.cg_plus, "Thêm ô nhịp", TGOpenMeasureAddDialogAction.NAME));
        measureItems.add(new GridMenuItem(R.drawable.cg_eraser, "Làm sạch", TGOpenMeasureCleanDialogAction.NAME));
        measureItems.add(new GridMenuItem(R.drawable.cg_cut, "Xóa ô nhịp", TGOpenMeasureRemoveDialogAction.NAME));

        // --- Beat ---
        beatItems.add(new GridMenuItem(R.drawable.ic_tiednote_24dp, "Nối nốt", TGChangeTiedNoteAction.NAME));
        beatItems.add(new GridMenuItem(R.drawable.ic_delete_note_24dp, "Xóa nốt", TGDeleteNoteOrRestAction.NAME));
        beatItems.add(new GridMenuItem(R.drawable.cg_thirty_second_note_rest, "Dấu nghỉ", TGInsertRestBeatAction.NAME));
        beatItems.add(new GridMenuItem(R.drawable.cg_text_t, "Văn bản", TGOpenTextDialogAction.NAME));
        beatItems.add(new GridMenuItem(R.drawable.cg_broom, "Dọn phách", TGCleanBeatAction.NAME));
        beatItems.add(new GridMenuItem(R.drawable.cg_arrows_down_up, "Stroke", TGOpenStrokeDialogAction.NAME));
        beatItems.add(new GridMenuItem(R.drawable.cg_hash, "Nâng nốt", TGIncrementNoteSemitoneAction.NAME));
        beatItems.add(new GridMenuItem(R.drawable.cg_music_flat, "Giáng nốt", TGDecrementNoteSemitoneAction.NAME));
        beatItems.add(new GridMenuItem(R.drawable.cg_piano_keys, "Lên quãng", TGShiftNoteUpAction.NAME));
        beatItems.add(new GridMenuItem(R.drawable.cg_piano_keys, "Xuống quãng", TGShiftNoteDownAction.NAME));


        // --- Duration ---
        durationItems.add(new GridMenuItem(R.drawable.duration_1, "Tròn", TGSetWholeDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.duration_2, "Trắng", TGSetHalfDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.duration_4, "Đen", TGSetQuarterDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.duration_8, "Móc đơn", TGSetEighthDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.duration_16, "Móc kép", TGSetSixteenthDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.duration_32, "Móc ba", TGSetThirtySecondDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.duration_64, "Móc bốn", TGSetSixtyFourthDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.cg_dot_bold, "Dấu chấm", TGChangeDottedDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.ic_two_dotes, "Hai chấm", TGChangeDoubleDottedDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.ic_music_triplet_24dp, "Tuplet", TGOpenDivisionTypeDialogAction.NAME));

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
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_vibrato_24dp, "Rung dây", TGChangeVibratoNoteAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_bend_24dp, "Bend", TGOpenBendDialogAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_tremolo_bar_24dp, "Whammy", TGOpenTremoloBarDialogAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_slide_24dp, "Slide", TGChangeSlideNoteAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_dead_24dp, "Nốt câm", TGChangeDeadNoteAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_hammer_24dp, "H-on/P-off", TGChangeHammerNoteAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_ghost_24dp, "Nốt ma", TGChangeGhostNoteAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_accentuated_24dp, "Nhấn", TGChangeAccentuatedNoteAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_heavy_accentuated_24dp, "Nhấn mạnh", TGChangeHeavyAccentuatedNoteAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.let_ring_image, "Let Ring", TGChangeLetRingAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_harmonic_24dp, "Hammer", TGOpenHarmonicDialogAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.cg_magic_wand, "Grace", TGOpenGraceDialogAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_trill_24dp, "Trill", TGOpenTrillDialogAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_tremolo_picking_24dp, "Tremolo", TGOpenTremoloPickingDialogAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_palm_mute_24dp, "Palm Mute", TGChangePalmMuteAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_staccato_24dp, "Staccato", TGChangeStaccatoAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_tapping_24dp, "Tapping", TGChangeTappingAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_slapping_24dp, "Slapping", TGChangeSlappingAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_popping_24dp, "Popping", TGChangePoppingAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_fade_in_24dp, "Fade In", TGChangeFadeInAction.NAME));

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

        // Populate grids (giữ nguyên)
        populateGrid(view.findViewById(R.id.recent_grid), getRecentItems(activity), activity);
        populateGrid(view.findViewById(R.id.grid_composition), compositionItems, activity);
        populateGrid(view.findViewById(R.id.grid_track), trackItems, activity);
        populateGrid(view.findViewById(R.id.grid_measure), measureItems, activity);
        populateGrid(view.findViewById(R.id.grid_beat), beatItems, activity);
        populateGrid(view.findViewById(R.id.grid_duration), durationItems, activity);
        populateGrid(view.findViewById(R.id.grid_dynamic), dynamicItems, activity);
        populateGrid(view.findViewById(R.id.grid_effect), effectItems, activity);

        AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
        builder.setView(view);
        builder.setOnDismissListener(dialog -> activity.resetDialogState());
        AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        dialog.show();

        // Dim amount
        if (dialog.getWindow() != null) {
            WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
            params.dimAmount = 0.75f;
            dialog.getWindow().setAttributes(params);
        }

        // Lưu dialog reference để có thể dismiss sau khi chọn item
        this.dialog = dialog;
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
