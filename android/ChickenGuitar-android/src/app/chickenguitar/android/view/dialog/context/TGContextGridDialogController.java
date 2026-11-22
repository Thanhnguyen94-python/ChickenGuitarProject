package app.chickenguitar.android.view.dialog.context;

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
import app.chickenguitar.android.action.impl.dialog.TGOpenTremoloBarDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTremoloPickingDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTrillDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTripletFeelDialogAction;
import app.chickenguitar.android.action.impl.track.TGOpenLyricsDialogAction;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.measure.TGDivisionTypeDialogController;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.menu.GridMenuItem;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.android.view.util.TGDialogUIUtils;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.android.util.ViewExtensionsKt;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.gridlayout.widget.GridLayout;
import app.chickenguitar.action.TGActionManager;
import app.chickenguitar.android.R;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.dialog.chord.TGChordDialogController;
import app.chickenguitar.android.view.dialog.track.TGTrackTuningDialogController;
import app.chickenguitar.android.view.dialog.track.TGTrackChannelDialogController;
import app.chickenguitar.android.view.dialog.track.TGTrackStringCountDialogController;
import app.chickenguitar.editor.action.composition.*;
import app.chickenguitar.editor.action.track.*;
import app.chickenguitar.editor.action.note.*;
import app.chickenguitar.editor.action.duration.*;
import app.chickenguitar.editor.action.effect.*;
import app.chickenguitar.android.manager.ads.AdManager;
import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.song.models.TGVelocities;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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

    // Store the context to pass to child dialogs for live preview
    private TGDialogContext currentContext;

    public TGContextGridDialogController() {
        initItems();
    }

    private void initItems() {
        // --- Composition ---
        compositionItems.add(new GridMenuItem(R.drawable.cg_user_list, R.string.ctxgrid_song_info, TGOpenSongInfoDialogAction.NAME));
        compositionItems.add(new GridMenuItem(R.drawable.cg_speedometer, R.string.ctxgrid_tempo, TGOpenTempoDialogAction.NAME));
        compositionItems.add(new GridMenuItem(R.drawable.ic_time_signature_24dp, R.string.ctxgrid_time_signature, TGOpenTimeSignatureDialogAction.NAME));
        compositionItems.add(new GridMenuItem(R.drawable.cg_g_clef_musical, R.string.ctxgrid_clef,TGOpenClefDialogAction.NAME));
        compositionItems.add(new GridMenuItem(R.drawable.cg_flat_sharp, R.string.ctxgrid_key_signature, TGOpenKeySignatureDialogAction.NAME));
        compositionItems.add(new GridMenuItem(R.drawable.ic_repeat_open_24dp, R.string.ctxgrid_repeat_open, TGRepeatOpenAction.NAME));
        compositionItems.add(new GridMenuItem(R.drawable.ic_repeat_close_24dp, R.string.ctxgrid_repeat_close, TGOpenRepeatCloseDialogAction.NAME));
        compositionItems.add(new GridMenuItem(R.drawable.ic_repeat_alternative_24dp, R.string.ctxgrid_repeat_alternative, TGOpenRepeatAlternativeDialogAction.NAME));
        compositionItems.add(new GridMenuItem(R.drawable.ic_music_triplet_24dp, R.string.ctxgrid_triplet_feel,  TGOpenTripletFeelDialogAction.NAME));

        // --- Track ---
        trackItems.add(new GridMenuItem(R.drawable.cg_stack_plus, R.string.ctxgrid_track_add, TGAddNewTrackAction.NAME));
        trackItems.add(new GridMenuItem(R.drawable.cg_stack_minus, R.string.ctxgrid_track_remove, TGRemoveTrackAction.NAME));
        trackItems.add(new GridMenuItem(R.drawable.cg_arrow_line_up, R.string.ctxgrid_track_up, TGMoveTrackUpAction.NAME));
        trackItems.add(new GridMenuItem(R.drawable.cg_arrow_line_down, R.string.ctxgrid_track_down, TGMoveTrackDownAction.NAME));
        trackItems.add(new GridMenuItem(R.drawable.cg_lyrics, R.string.ctxgrid_lyrics, TGOpenLyricsDialogAction.NAME));
//        trackItems.add(new GridMenuItem(R.drawable.bass_guitar_image, "Nhạc cụ", TGTrackChannelDialogController.class.getName()));
//        trackItems.add(new GridMenuItem(R.drawable.tunning_image, "Tuning", TGTrackTuningDialogController.class.getName()));
//        trackItems.add(new GridMenuItem(R.drawable.string_count_image, "Số dây", TGTrackStringCountDialogController.class.getName()));

        // --- Measure ---
        measureItems.add(new GridMenuItem(R.drawable.cg_copy, R.string.ctxgrid_measure_copy, TGOpenMeasureCopyDialogAction.NAME));
        measureItems.add(new GridMenuItem(R.drawable.cg_paste, R.string.ctxgrid_measure_paste, TGOpenMeasurePasteDialogAction.NAME));
        measureItems.add(new GridMenuItem(R.drawable.cg_plus, R.string.ctxgrid_measure_add, TGOpenMeasureAddDialogAction.NAME));
        measureItems.add(new GridMenuItem(R.drawable.cg_eraser, R.string.ctxgrid_measure_clean, TGOpenMeasureCleanDialogAction.NAME));
        measureItems.add(new GridMenuItem(R.drawable.cg_cut, R.string.ctxgrid_measure_remove, TGOpenMeasureRemoveDialogAction.NAME));

        // --- Beat ---
        beatItems.add(new GridMenuItem(R.drawable.ic_tiednote_24dp, R.string.ctxgrid_tied_note, TGChangeTiedNoteAction.NAME));
        beatItems.add(new GridMenuItem(R.drawable.ic_delete_note_24dp, R.string.ctxgrid_delete_note, TGDeleteNoteOrRestAction.NAME));
        beatItems.add(new GridMenuItem(R.drawable.cg_rest_quarter, R.string.ctxgrid_rest, TGInsertRestBeatAction.NAME));
        beatItems.add(new GridMenuItem(R.drawable.cg_text_t, R.string.ctxgrid_text, TGOpenTextDialogAction.NAME));
        beatItems.add(new GridMenuItem(R.drawable.cg_broom, R.string.ctxgrid_clean_beat, TGCleanBeatAction.NAME));
        beatItems.add(new GridMenuItem(R.drawable.cg_arrows_down_up, R.string.ctxgrid_stroke, TGOpenStrokeDialogAction.NAME));
        beatItems.add(new GridMenuItem(R.drawable.ic_3_sharps, R.string.ctxgrid_semitone_up, TGIncrementNoteSemitoneAction.NAME));
        beatItems.add(new GridMenuItem(R.drawable.ic_3_flats, R.string.ctxgrid_semitone_down, TGDecrementNoteSemitoneAction.NAME));
        beatItems.add(new GridMenuItem(R.drawable.cg_piano_keys, R.string.ctxgrid_shift_up, TGShiftNoteUpAction.NAME));
        beatItems.add(new GridMenuItem(R.drawable.cg_piano_keys, R.string.ctxgrid_shift_down, TGShiftNoteDownAction.NAME));

        // --- Duration ---
        durationItems.add(new GridMenuItem(R.drawable.duration_1, R.string.ctxgrid_duration_whole, TGSetWholeDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.duration_2, R.string.ctxgrid_duration_half, TGSetHalfDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.duration_4, R.string.ctxgrid_duration_quarter, TGSetQuarterDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.duration_8, R.string.ctxgrid_duration_eighth, TGSetEighthDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.duration_16, R.string.ctxgrid_duration_sixteenth, TGSetSixteenthDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.duration_32, R.string.ctxgrid_duration_thirtysecond, TGSetThirtySecondDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.duration_64, R.string.ctxgrid_duration_sixtyfourth, TGSetSixtyFourthDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.cg_dot_bold, R.string.ctxgrid_duration_dotted, TGChangeDottedDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.ic_two_dotes, R.string.ctxgrid_duration_double_dotted, TGChangeDoubleDottedDurationAction.NAME));
        durationItems.add(new GridMenuItem(R.drawable.ic_music_triplet_24dp, R.string.ctxgrid_duration_tuplet, TGOpenDivisionTypeDialogAction.NAME));

        // --- Dynamic ---
        dynamicItems.add(GridMenuItem.withAttribute(R.drawable.dynamic_ppp, R.string.ctxgrid_dyn_ppp,
                TGChangeVelocityAction.NAME, "ppp",
                TGDocumentContextAttributes.ATTRIBUTE_VELOCITY, TGVelocities.PIANO_PIANISSIMO));
        dynamicItems.add(GridMenuItem.withAttribute(R.drawable.dynamic_pp, R.string.ctxgrid_dyn_pp,
                TGChangeVelocityAction.NAME, "pp",
                TGDocumentContextAttributes.ATTRIBUTE_VELOCITY, TGVelocities.PIANISSIMO));
        dynamicItems.add(GridMenuItem.withAttribute(R.drawable.dynamic_p, R.string.ctxgrid_dyn_p,
                TGChangeVelocityAction.NAME, "p",
                TGDocumentContextAttributes.ATTRIBUTE_VELOCITY, TGVelocities.PIANO));
        dynamicItems.add(GridMenuItem.withAttribute(R.drawable.dynamic_mp, R.string.ctxgrid_dyn_mp,
                TGChangeVelocityAction.NAME, "mp",
                TGDocumentContextAttributes.ATTRIBUTE_VELOCITY, TGVelocities.MEZZO_PIANO));
        dynamicItems.add(GridMenuItem.withAttribute(R.drawable.dynamic_mf, R.string.ctxgrid_dyn_mf,
                TGChangeVelocityAction.NAME, "mf",
                TGDocumentContextAttributes.ATTRIBUTE_VELOCITY, TGVelocities.MEZZO_FORTE));
        dynamicItems.add(GridMenuItem.withAttribute(R.drawable.dynamic_f, R.string.ctxgrid_dyn_f,
                TGChangeVelocityAction.NAME, "f",
                TGDocumentContextAttributes.ATTRIBUTE_VELOCITY, TGVelocities.FORTE));
        dynamicItems.add(GridMenuItem.withAttribute(R.drawable.dynamic_ff, R.string.ctxgrid_dyn_ff,
                TGChangeVelocityAction.NAME, "ff",
                TGDocumentContextAttributes.ATTRIBUTE_VELOCITY, TGVelocities.FORTISSIMO));
        dynamicItems.add(GridMenuItem.withAttribute(R.drawable.dynamic_fff, R.string.ctxgrid_dyn_fff,
                TGChangeVelocityAction.NAME, "fff",
                TGDocumentContextAttributes.ATTRIBUTE_VELOCITY, TGVelocities.FORTE_FORTISSIMO));

        // --- Effect ---
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_vibrato_24dp, R.string.ctxgrid_vibrato, TGChangeVibratoNoteAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_bend_24dp, R.string.ctxgrid_bend, TGOpenBendDialogAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_tremolo_bar_24dp, R.string.ctxgrid_tremolo_bar, TGOpenTremoloBarDialogAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_slide_24dp, R.string.ctxgrid_slide, TGChangeSlideNoteAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_dead_24dp, R.string.ctxgrid_dead_note, TGChangeDeadNoteAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_hammer_24dp, R.string.ctxgrid_hammer, TGChangeHammerNoteAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_ghost_24dp, R.string.ctxgrid_ghost_note, TGChangeGhostNoteAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_accentuated_24dp, R.string.ctxgrid_accentuated, TGChangeAccentuatedNoteAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_heavy_accentuated_24dp, R.string.ctxgrid_heavy_accentuated, TGChangeHeavyAccentuatedNoteAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.cg_let_ring, R.string.ctxgrid_let_ring, TGChangeLetRingAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_harmonic_24dp, R.string.ctxgrid_harmonic, TGOpenHarmonicDialogAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.cg_magic_wand, R.string.ctxgrid_grace, TGOpenGraceDialogAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_trill_24dp, R.string.ctxgrid_trill, TGOpenTrillDialogAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_tremolo_picking_24dp, R.string.ctxgrid_tremolo_picking, TGOpenTremoloPickingDialogAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_palm_mute_24dp, R.string.ctxgrid_palm_mute, TGChangePalmMuteAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_staccato_24dp, R.string.ctxgrid_staccato, TGChangeStaccatoAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_tapping_24dp, R.string.ctxgrid_tapping, TGChangeTappingAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_slapping_24dp, R.string.ctxgrid_slapping, TGChangeSlappingAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_popping_24dp, R.string.ctxgrid_popping, TGChangePoppingAction.NAME));
        effectItems.add(new GridMenuItem(R.drawable.ic_effect_fade_in_24dp, R.string.ctxgrid_fade_in, TGChangeFadeInAction.NAME));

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
        // Store the context for later use in child dialogs
        this.currentContext = context;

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

        AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
        builder.setView(view);
        builder.setOnDismissListener(dialog -> activity.resetDialogState());
        AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        dialog.show();
        TGDialogUIUtils.applyStandardSize(activity, dialog);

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
            if (item.getColor() != null) {
                icon.setColorFilter(item.getColor());
            } else {
                icon.clearColorFilter();
            }

            label.setText(item.getLabelResId());

            // Áp dụng hiệu ứng nhấn (Scale + Rung + Âm thanh) cho từng ô item
            app.chickenguitar.android.util.ViewExtensionsKt.addClickEffect(cell);

            cell.setOnClickListener(v -> executeAction(activity, item));
            grid.addView(cell);
        }
    }

    private void executeAction(final TGActivity activity, final GridMenuItem item) {
        final String actionName = item.getActionName();

        // Dismiss the grid dialog immediately before executing any action
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
            dialog = null;
            activity.resetDialogState();
        }

        // Kiểm tra xem action này có thuộc danh sách cần hiện quảng cáo không
        if (isAdRequiredAction(actionName)) {
            AdManager.getInstance(activity).showInterstitialIfAvailable(activity, new Runnable() {
                @Override
                public void run() {
                    performActualAction(activity, item);
                }
            });
        } else {
            performActualAction(activity, item);
        }
    }

    private boolean isAdRequiredAction(String actionName) {
        return actionName.equals(TGOpenSongInfoDialogAction.NAME)
                || actionName.equals(TGOpenLyricsDialogAction.NAME)
                || actionName.equals(TGOpenTempoDialogAction.NAME);
    }

    private void performActualAction(TGActivity activity, GridMenuItem item) {
        String actionName = item.getActionName();
        try {
            // Special handling for ChordDialog (needs custom context with caret attributes)
            if (actionName.equals(TGChordDialogController.class.getName())) {
                TGDialogContext chordContext = new TGDialogContext();
                TGSongViewController controller = TGSongViewController.getInstance(activity.findContext());
                chordContext.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, controller.getCaret().getTrack());
                chordContext.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, controller.getCaret().getMeasure());
                chordContext.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, controller.getCaret().getSelectedBeat());
                chordContext.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_VOICE, controller.getCaret().getSelectedVoice());
                new TGChordDialogController().showDialog(activity, chordContext);
            }
            // Special handling for DivisionTypeDialog – pass the stored context (instead of null)
            else if (actionName.equals(TGOpenDivisionTypeDialogAction.NAME)) {
                new TGDivisionTypeDialogController().showDialog(activity, currentContext);
            }
            // Generic DialogController: instantiate and show with the stored context
            else if (actionName.contains("DialogController")) {
                try {
                    Class<?> clazz = Class.forName(actionName);
                    TGDialogController controller = (TGDialogController) clazz.newInstance();
                    // Pass the original context so that the child dialog can access caret, track, etc.
                    controller.showDialog(activity, currentContext);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                // Lenh thuong (khong phai hop thoai) - chay qua action manager.
                //
                // BAY 29: execute(name) tu dung ngu canh MAC DINH, ma ngu canh
                // mac dinh da dien san moi thuoc tinh theo con tro hien tai (ke
                // ca ATTRIBUTE_VELOCITY = caret.getVelocity()). O nao can mot
                // GIA TRI rieng thi phai tu dung ngu canh roi do thuoc tinh cua
                // minh vao, neu khong no dat lai dung gia tri dang co - im
                // lang, khong lam gi. Van di qua execute(name, context) nen
                // interceptor + pre/post listener (hoan tac, cap nhat giao
                // dien) khong mat gi.
                TGActionManager tgActionManager = TGActionManager.getInstance(activity.findContext());
                Map<String, Object> attributes = item.getAttributes();
                TGActionContext actionContext = attributes.isEmpty() ? null : tgActionManager.createActionContext();
                if (actionContext == null) {
                    tgActionManager.execute(actionName);
                } else {
                    for (Map.Entry<String, Object> attribute : attributes.entrySet()) {
                        actionContext.setAttribute(attribute.getKey(), attribute.getValue());
                    }
                    tgActionManager.execute(actionName, actionContext);
                }
            }

            // Save the executed action to recent list
            saveRecentAction(activity, item.getRecentKey());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private List<GridMenuItem> getRecentItems(TGActivity activity) {
        SharedPreferences prefs = activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String saved = prefs.getString(RECENT_ACTIONS, "");
        List<GridMenuItem> recent = new ArrayList<>();
        for (String recentKey : saved.split(",")) {
            if (!recentKey.isEmpty()) {
                for (GridMenuItem item : allItems) {
                    if (item.getRecentKey().equals(recentKey)) {
                        recent.add(item);
                        break;
                    }
                }
            }
        }
        return recent;
    }

    private void saveRecentAction(TGActivity activity, String recentKey) {
        SharedPreferences prefs = activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String saved = prefs.getString(RECENT_ACTIONS, "");
        List<String> actions = new ArrayList<>();
        for (String a : saved.split(",")) {
            if (!a.isEmpty() && !a.equals(recentKey)) actions.add(a);
        }
        actions.add(0, recentKey);
        if (actions.size() > MAX_RECENT) actions = actions.subList(0, MAX_RECENT);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < actions.size(); i++) {
            sb.append(actions.get(i)).append(i < actions.size() - 1 ? "," : "");
        }
        prefs.edit().putString(RECENT_ACTIONS, sb.toString()).apply();
    }
}
