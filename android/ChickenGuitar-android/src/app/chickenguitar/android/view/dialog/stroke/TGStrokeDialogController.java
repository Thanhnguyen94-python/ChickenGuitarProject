package app.chickenguitar.android.view.dialog.stroke;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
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
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.note.TGChangeStrokeAction;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGStroke;

public class TGStrokeDialogController implements TGDialogController {

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGMeasure measure = TGSongViewController.getInstance(activity.findContext()).getCaret().getMeasure();
		final TGBeat beat = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedBeat();
		if (measure == null || beat == null) return;

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_stroke_dialog, null);

		final Spinner directionSpinner = view.findViewById(R.id.stroke_dlg_direction_value);
		final RadioGroup durationGroup = view.findViewById(R.id.stroke_dlg_duration_group);

		final RadioButton[] durationButtons = new RadioButton[]{
				view.findViewById(R.id.stroke_dlg_duration_4),
				view.findViewById(R.id.stroke_dlg_duration_8),
				view.findViewById(R.id.stroke_dlg_duration_16),
				view.findViewById(R.id.stroke_dlg_duration_32),
				view.findViewById(R.id.stroke_dlg_duration_64)
		};
		final int[] durationValues = {
				TGDuration.QUARTER,
				TGDuration.EIGHTH,
				TGDuration.SIXTEENTH,
				TGDuration.THIRTY_SECOND,
				TGDuration.SIXTY_FOURTH
		};

		// Spinner direction
		TGSelectableItem[] directionItems = new TGSelectableItem[]{
				new TGSelectableItem(TGStroke.STROKE_NONE, activity.getString(R.string.stroke_dlg_direction_none)),
				new TGSelectableItem(TGStroke.STROKE_UP, activity.getString(R.string.stroke_dlg_direction_up)),
				new TGSelectableItem(TGStroke.STROKE_DOWN, activity.getString(R.string.stroke_dlg_direction_down))
		};
		ArrayAdapter<TGSelectableItem> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, directionItems);
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		directionSpinner.setAdapter(adapter);

		int currentDirection = (beat.getStroke() != null) ? beat.getStroke().getDirection() : TGStroke.STROKE_NONE;
		for (int i = 0; i < directionItems.length; i++) {
			if ((Integer) directionItems[i].getItem() == currentDirection) {
				directionSpinner.setSelection(i);
				break;
			}
		}

		int currentDuration = (currentDirection != TGStroke.STROKE_NONE && beat.getStroke() != null)
				? beat.getStroke().getValue()
				: TGDuration.SIXTEENTH;
		for (int i = 0; i < durationButtons.length; i++) {
			durationButtons[i].setTag(durationValues[i]);
			durationButtons[i].setChecked(durationValues[i] == currentDuration);
		}

		updateDurationState(durationButtons, currentDirection != TGStroke.STROKE_NONE);

		directionSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
			@Override
			public void onItemSelected(AdapterView<?> parent, View v, int pos, long id) {
				int direction = (Integer) ((TGSelectableItem) directionSpinner.getSelectedItem()).getItem();
				updateDurationState(durationButtons, direction != TGStroke.STROKE_NONE);
			}
			@Override
			public void onNothingSelected(AdapterView<?> parent) {}
		});

		// Tạo dialog với theme custom
		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view);
		builder.setOnDismissListener(dialog -> activity.resetDialogState());
		AlertDialog dialog = builder.create();

		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		Button cancelButton = view.findViewById(R.id.btn_cancel);
		Button okButton = view.findViewById(R.id.btn_ok);

		cancelButton.setOnClickListener(v -> {
			activity.resetDialogState();
			dialog.dismiss();
		});

		okButton.setOnClickListener(v -> {
			int direction = (Integer) ((TGSelectableItem) directionSpinner.getSelectedItem()).getItem();
			int duration = TGDuration.SIXTEENTH;
			for (int i = 0; i < durationButtons.length; i++) {
				if (durationButtons[i].isChecked()) {
					duration = durationValues[i];
					break;
				}
			}

			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGChangeStrokeAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
			processor.setAttribute(TGChangeStrokeAction.ATTRIBUTE_STROKE_DIRECTION, direction);
			processor.setAttribute(TGChangeStrokeAction.ATTRIBUTE_STROKE_VALUE, duration);
			processor.processOnNewThread();

			activity.resetDialogState();
			dialog.dismiss();
		});

		dialog.show();

		if (dialog.getWindow() != null) {
			WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
			params.dimAmount = 0.55f;
			dialog.getWindow().setAttributes(params);
		}
	}

	private void updateDurationState(RadioButton[] buttons, boolean enabled) {
		for (RadioButton button : buttons) {
			button.setEnabled(enabled);
		}
	}
}