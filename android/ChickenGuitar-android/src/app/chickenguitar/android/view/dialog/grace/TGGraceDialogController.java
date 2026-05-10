package app.chickenguitar.android.view.dialog.grace;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.android.view.util.TGSelectableItem;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.effect.TGChangeGraceNoteAction;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGString;
import app.chickenguitar.song.models.TGVelocities;
import app.chickenguitar.song.models.effects.TGEffectGrace;

import java.util.ArrayList;
import java.util.List;

public class TGGraceDialogController implements TGDialogController {

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGMeasure measure = TGSongViewController.getInstance(activity.findContext()).getCaret().getMeasure();
		final TGBeat beat = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedBeat();
		final TGNote note = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedNote();
		final TGString string = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedString();
		final TGSongManager songManager = TGDocumentManager.getInstance(activity.findContext()).getSongManager();
		if (measure == null || beat == null || note == null || string == null || songManager == null) return;

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_grace_dialog, null);

		final Spinner fretSpinner = view.findViewById(R.id.grace_dlg_fret_value);
		final CheckBox deadNoteCheck = view.findViewById(R.id.grace_dlg_dead_note_option);
		final RadioGroup positionGroup = view.findViewById(R.id.grace_dlg_position_group);
		final RadioGroup durationGroup = view.findViewById(R.id.grace_dlg_duration_group);
		final RadioGroup dynamicGroup = view.findViewById(R.id.grace_dlg_dynamic_group);
		final RadioGroup transitionGroup = view.findViewById(R.id.grace_dlg_transition_group);

		// --- Fret spinner (0..100) ---
		List<TGSelectableItem> fretItems = new ArrayList<>();
		for (int i = 0; i <= 100; i++) {
			fretItems.add(new TGSelectableItem(i, String.valueOf(i)));
		}
		ArrayAdapter<TGSelectableItem> fretAdapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, fretItems);
		fretAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		fretSpinner.setAdapter(fretAdapter);

		// Lấy giá trị hiện tại của grace note
		TGEffectGrace currentGrace = note.getEffect().isGrace() ? note.getEffect().getGrace() : null;

		int defaultFret = (currentGrace != null) ? currentGrace.getFret() : note.getValue();
		int fretPosition = 0;
		for (int i = 0; i < fretItems.size(); i++) {
			if ((Integer) fretItems.get(i).getItem() == defaultFret) {
				fretPosition = i;
				break;
			}
		}
		fretSpinner.setSelection(fretPosition);

		deadNoteCheck.setChecked(currentGrace != null && currentGrace.isDead());

		// Position
		RadioButton beforeBeat = view.findViewById(R.id.grace_dlg_position_before_beat);
		RadioButton onBeat = view.findViewById(R.id.grace_dlg_position_on_beat);
		boolean isOnBeat = (currentGrace != null && currentGrace.isOnBeat());
		beforeBeat.setChecked(!isOnBeat);
		onBeat.setChecked(isOnBeat);
		beforeBeat.setTag(false);
		onBeat.setTag(true);

		// Duration
		setRadioTags(durationGroup, new int[]{
				TGEffectGrace.DURATION_SIXTEENTH,
				TGEffectGrace.DURATION_THIRTY_SECOND,
				TGEffectGrace.DURATION_SIXTY_FOURTH
		});
		int currentDuration = (currentGrace != null) ? currentGrace.getDuration() : TGEffectGrace.DURATION_SIXTEENTH;
		selectRadioByValue(durationGroup, currentDuration);

		// Dynamic
		setRadioTags(dynamicGroup, new int[]{
				TGVelocities.PIANO_PIANISSIMO,
				TGVelocities.PIANISSIMO,
				TGVelocities.PIANO,
				TGVelocities.MEZZO_PIANO,
				TGVelocities.MEZZO_FORTE,
				TGVelocities.FORTE,
				TGVelocities.FORTISSIMO,
				TGVelocities.FORTE_FORTISSIMO
		});
		int currentDynamic = (currentGrace != null) ? currentGrace.getDynamic() : TGVelocities.DEFAULT;
		selectRadioByValue(dynamicGroup, currentDynamic);

		// Transition
		setRadioTags(transitionGroup, new int[]{
				TGEffectGrace.TRANSITION_NONE,
				TGEffectGrace.TRANSITION_BEND,
				TGEffectGrace.TRANSITION_SLIDE,
				TGEffectGrace.TRANSITION_HAMMER
		});
		int currentTransition = (currentGrace != null) ? currentGrace.getTransition() : TGEffectGrace.TRANSITION_NONE;
		selectRadioByValue(transitionGroup, currentTransition);

		// Tạo dialog với theme custom
		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view);
		builder.setOnDismissListener(dialog -> activity.resetDialogState());
		AlertDialog dialog = builder.create();

		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		// Xử lý nút từ layout
		Button cancelButton = view.findViewById(R.id.btn_cancel);
		Button cleanButton = view.findViewById(R.id.btn_clean);
		Button saveButton = view.findViewById(R.id.btn_save);

		cancelButton.setOnClickListener(v -> {
			activity.resetDialogState();
			dialog.dismiss();
		});

		cleanButton.setOnClickListener(v -> {
			updateEffect(activity, measure, beat, string, null);
			activity.resetDialogState();
			dialog.dismiss();
		});

		saveButton.setOnClickListener(v -> {
			int fret = (Integer) ((TGSelectableItem) fretSpinner.getSelectedItem()).getItem();
			boolean dead = deadNoteCheck.isChecked();
			boolean onBeatValue = getSelectedBoolean(positionGroup);
			int duration = getSelectedInt(durationGroup);
			int dynamic = getSelectedInt(dynamicGroup);
			int transition = getSelectedInt(transitionGroup);

			TGEffectGrace grace = songManager.getFactory().newEffectGrace();
			grace.setFret(fret);
			grace.setDead(dead);
			grace.setOnBeat(onBeatValue);
			grace.setDuration(duration);
			grace.setDynamic(dynamic);
			grace.setTransition(transition);

			updateEffect(activity, measure, beat, string, grace);
			activity.resetDialogState();
			dialog.dismiss();
		});

		dialog.show();

		// Dim amount
		if (dialog.getWindow() != null) {
			WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
			params.dimAmount = 0.55f;
			dialog.getWindow().setAttributes(params);
		}
	}

	// ---------- Các phương thức tiện ích giữ nguyên ----------
	private void setRadioTags(RadioGroup group, int[] values) {
		for (int i = 0; i < group.getChildCount() && i < values.length; i++) {
			View child = group.getChildAt(i);
			if (child instanceof RadioButton) {
				child.setTag(values[i]);
			}
		}
	}

	private void selectRadioByValue(RadioGroup group, int value) {
		for (int i = 0; i < group.getChildCount(); i++) {
			View child = group.getChildAt(i);
			if (child instanceof RadioButton) {
				RadioButton rb = (RadioButton) child;
				if (rb.getTag() != null && (Integer) rb.getTag() == value) {
					rb.setChecked(true);
					return;
				}
			}
		}
		if (group.getChildCount() > 0) {
			((RadioButton) group.getChildAt(0)).setChecked(true);
		}
	}

	private int getSelectedInt(RadioGroup group) {
		int id = group.getCheckedRadioButtonId();
		if (id != -1) {
			RadioButton rb = group.findViewById(id);
			if (rb != null && rb.getTag() != null) {
				return (Integer) rb.getTag();
			}
		}
		return 0;
	}

	private boolean getSelectedBoolean(RadioGroup group) {
		int id = group.getCheckedRadioButtonId();
		if (id != -1) {
			RadioButton rb = group.findViewById(id);
			if (rb != null && rb.getTag() != null) {
				return (Boolean) rb.getTag();
			}
		}
		return false;
	}

	private void updateEffect(TGActivity activity, TGMeasure measure, TGBeat beat, TGString string, TGEffectGrace effect) {
		TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGChangeGraceNoteAction.NAME);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_STRING, string);
		processor.setAttribute(TGChangeGraceNoteAction.ATTRIBUTE_EFFECT, effect);
		processor.processOnNewThread();
	}
}