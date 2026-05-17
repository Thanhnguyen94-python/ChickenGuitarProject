package app.chickenguitar.android.view.dialog.measure;

import androidx.appcompat.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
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
import app.chickenguitar.android.view.util.TGDialogUIUtils;
import app.chickenguitar.android.view.util.TGSelectableItem;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.measure.TGAddMeasureListAction;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.song.models.TGSong;

import java.util.ArrayList;
import java.util.List;

public class TGMeasureAddDialogController implements TGDialogController {

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGSong song = TGSongViewController.getInstance(activity.findContext()).getSong();
		if (song == null) return;

		final TGMeasureHeader currentHeader = TGSongViewController.getInstance(activity.findContext()).getCaret().getMeasure().getHeader();
		if (currentHeader == null) return;

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_measure_add_dialog, null);

		final Spinner countSpinner = view.findViewById(R.id.measure_add_dlg_count_value);
		final RadioGroup optionsGroup = view.findViewById(R.id.measure_add_dlg_options_group);

		// Spinner values 1..100
		List<TGSelectableItem> countItems = new ArrayList<>();
		for (int i = 1; i <= 100; i++) {
			countItems.add(new TGSelectableItem(i, String.valueOf(i)));
		}
		ArrayAdapter<TGSelectableItem> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, countItems);
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		countSpinner.setAdapter(adapter);
		countSpinner.setSelection(0); // default 1

		// Set tags for radio buttons (insertion positions)
		RadioButton beforeBtn = view.findViewById(R.id.measure_add_dlg_options_before_position);
		RadioButton afterBtn = view.findViewById(R.id.measure_add_dlg_options_after_position);
		RadioButton atEndBtn = view.findViewById(R.id.measure_add_dlg_options_at_end);
		beforeBtn.setTag(currentHeader.getNumber());
		afterBtn.setTag(currentHeader.getNumber() + 1);
		atEndBtn.setTag(song.countMeasureHeaders() + 1);
		atEndBtn.setChecked(true);  // default selection

		// Build dialog (no title from builder, no default buttons)
		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view);
		builder.setOnDismissListener(dialog -> activity.resetDialogState());
		AlertDialog dialog = builder.create();

		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}
		Button okButton = view.findViewById(R.id.btn_ok);

		okButton.setOnClickListener(v -> {
			int count = (Integer) ((TGSelectableItem) countSpinner.getSelectedItem()).getItem();
			int position = getSelectedPosition(optionsGroup);

			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGAddMeasureListAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG, song);
			processor.setAttribute(TGAddMeasureListAction.ATTRIBUTE_MEASURE_NUMBER, position);
			processor.setAttribute(TGAddMeasureListAction.ATTRIBUTE_MEASURE_COUNT, count);
			processor.processOnNewThread();

			activity.resetDialogState();
			dialog.dismiss();
		});

		dialog.show();
		TGDialogUIUtils.applyStandardSize(activity, dialog);
	}

	private int getSelectedPosition(RadioGroup group) {
		int checkedId = group.getCheckedRadioButtonId();
		if (checkedId != -1) {
			RadioButton rb = group.findViewById(checkedId);
			if (rb != null && rb.getTag() != null) {
				return (int) rb.getTag();
			}
		}
		return 1;
	}
}