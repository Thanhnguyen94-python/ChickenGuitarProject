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
import app.chickenguitar.android.view.util.TGGlassWindow;
import app.chickenguitar.android.view.util.TGSelectableItem;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.measure.TGCleanMeasureListAction;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGTrack;

import java.util.ArrayList;
import java.util.List;

public class TGMeasureCleanDialogController implements TGDialogController {

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGTrack track = TGSongViewController.getInstance(activity.findContext()).getCaret().getTrack();
		if (track == null) return;
		final TGMeasure currentMeasure = TGSongViewController.getInstance(activity.findContext()).getCaret().getMeasure();
		if (currentMeasure == null) return;
		final int measureCount = track.countMeasures();
		if (measureCount == 0) return;

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_measure_clean_dialog, null);

		final Spinner fromSpinner = view.findViewById(R.id.measure_clean_dlg_from_value);
		final Spinner toSpinner = view.findViewById(R.id.measure_clean_dlg_to_value);

		// Create list 1..measureCount
		List<TGSelectableItem> measureItems = new ArrayList<>();
		for (int i = 1; i <= measureCount; i++) {
			measureItems.add(new TGSelectableItem(i, String.valueOf(i)));
		}
		ArrayAdapter<TGSelectableItem> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, measureItems);
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		fromSpinner.setAdapter(adapter);
		toSpinner.setAdapter(adapter);

		int currentNumber = currentMeasure.getNumber();
		fromSpinner.setSelection(currentNumber - 1);
		toSpinner.setSelection(currentNumber - 1);

		// Validation logic (unchanged)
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

		// Handle buttons from layout
//		Button cancelButton = view.findViewById(R.id.btn_cancel);
		Button okButton = view.findViewById(R.id.btn_ok);
//		cancelButton.setOnClickListener(v -> {
//			activity.resetDialogState();
//			dialog.dismiss();
//		});
		okButton.setOnClickListener(v -> {
			int from = (Integer) ((TGSelectableItem) fromSpinner.getSelectedItem()).getItem();
			int to = (Integer) ((TGSelectableItem) toSpinner.getSelectedItem()).getItem();

			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGCleanMeasureListAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
			processor.setAttribute(TGCleanMeasureListAction.ATTRIBUTE_MEASURE_NUMBER_1, from);
			processor.setAttribute(TGCleanMeasureListAction.ATTRIBUTE_MEASURE_NUMBER_2, to);
			processor.processOnNewThread();

			activity.resetDialogState();
			dialog.dismiss();
		});

		dialog.show();

		// CHAN THAO TAC: xoa noi dung ca mot dai o nhip. Lam mo + phu toi o
		// day la CO ICH - no bat nguoi dung dung lai doc lai dai so o nhip
		// truoc khi bam. (T60: mac dinh cua app nay la KHONG lam mo; day la
		// mot trong nam hop thoai xin lai. Xem TGGlassWindow.)
		TGGlassWindow.applyBlocking(activity, dialog);
	}
}