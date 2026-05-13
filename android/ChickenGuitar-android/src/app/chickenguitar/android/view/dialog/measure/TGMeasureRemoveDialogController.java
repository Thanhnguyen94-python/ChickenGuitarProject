package app.chickenguitar.android.view.dialog.measure;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.android.view.util.TGSelectableItem;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.measure.TGRemoveMeasureRangeAction;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.song.models.TGSong;

import java.util.ArrayList;
import java.util.List;

public class TGMeasureRemoveDialogController implements TGDialogController {

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGSong song = TGSongViewController.getInstance(activity.findContext()).getSong();
		if (song == null) return;

		final TGMeasureHeader currentHeader = TGSongViewController.getInstance(activity.findContext()).getCaret().getMeasure().getHeader();
		if (currentHeader == null) return;

		final int measureCount = song.countMeasureHeaders();
		if (measureCount == 0) return;

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_measure_remove_dialog, null);

		final Spinner fromSpinner = view.findViewById(R.id.measure_remove_dlg_from_value);
		final Spinner toSpinner = view.findViewById(R.id.measure_remove_dlg_to_value);

		// Create list 1..measureCount
		List<TGSelectableItem> measureItems = new ArrayList<>();
		for (int i = 1; i <= measureCount; i++) {
			measureItems.add(new TGSelectableItem(i, String.valueOf(i)));
		}
		ArrayAdapter<TGSelectableItem> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, measureItems);
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		fromSpinner.setAdapter(adapter);
		toSpinner.setAdapter(adapter);

		int currentNumber = currentHeader.getNumber();
		fromSpinner.setSelection(currentNumber - 1);
		toSpinner.setSelection(currentNumber - 1);

		// Validation: keep from <= to
		fromSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
			@Override
			public void onItemSelected(AdapterView<?> parent, View v, int pos, long id) {
				int from = (Integer) ((TGSelectableItem) fromSpinner.getSelectedItem()).getItem();
				int to = (Integer) ((TGSelectableItem) toSpinner.getSelectedItem()).getItem();
				if (from > to) {
					toSpinner.setSelection(pos);
				}
			}
			@Override
			public void onNothingSelected(AdapterView<?> parent) {}
		});

		toSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
			@Override
			public void onItemSelected(AdapterView<?> parent, View v, int pos, long id) {
				int from = (Integer) ((TGSelectableItem) fromSpinner.getSelectedItem()).getItem();
				int to = (Integer) ((TGSelectableItem) toSpinner.getSelectedItem()).getItem();
				if (to < from) {
					fromSpinner.setSelection(pos);
				}
			}
			@Override
			public void onNothingSelected(AdapterView<?> parent) {}
		});

		// Create dialog with custom theme
		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view);
		builder.setOnDismissListener(dialog -> activity.resetDialogState());
		AlertDialog dialog = builder.create();

		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		// Handle custom buttons
//		Button cancelButton = view.findViewById(R.id.btn_cancel);
		Button okButton = view.findViewById(R.id.btn_ok);
//		cancelButton.setOnClickListener(v -> {
//			activity.resetDialogState();
//			dialog.dismiss();
//		});
		okButton.setOnClickListener(v -> {
			int from = (Integer) ((TGSelectableItem) fromSpinner.getSelectedItem()).getItem();
			int to = (Integer) ((TGSelectableItem) toSpinner.getSelectedItem()).getItem();

			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGRemoveMeasureRangeAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG, song);
			processor.setAttribute(TGRemoveMeasureRangeAction.ATTRIBUTE_MEASURE_NUMBER_1, from);
			processor.setAttribute(TGRemoveMeasureRangeAction.ATTRIBUTE_MEASURE_NUMBER_2, to);
			processor.processOnNewThread();

			activity.resetDialogState();
			dialog.dismiss();
		});

		dialog.show();

		// Dim background
		if (dialog.getWindow() != null) {
			WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
			params.dimAmount = 0.55f;
			dialog.getWindow().setAttributes(params);
		}
	}
}