package app.chickenguitar.android.view.dialog.measure;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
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
import app.chickenguitar.editor.action.measure.TGCopyMeasureAction;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.song.models.TGTrack;

import java.util.ArrayList;
import java.util.List;

public class TGMeasureCopyDialogController implements TGDialogController {

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGSong song = TGDocumentManager.getInstance(activity.findContext()).getSong();
		if (song == null) return;

		final TGTrack track = TGSongViewController.getInstance(activity.findContext()).getCaret().getTrack();
		if (track == null) return;

		final int measureCount = track.countMeasures();
		if (measureCount == 0) return;

		LayoutInflater inflater = LayoutInflater.from(activity);
		// Inflate layout đã sửa (có title, content, buttons)
		View view = inflater.inflate(R.layout.view_measure_copy_dialog, null);

		final Spinner fromSpinner = view.findViewById(R.id.measure_copy_dlg_from_value);
		final Spinner toSpinner = view.findViewById(R.id.measure_copy_dlg_to_value);
		final CheckBox allTracksCheckbox = view.findViewById(R.id.measure_copy_dlg_options_all_tracks);

		// Tạo danh sách số ô nhịp (1..measureCount)
		List<TGSelectableItem> items = new ArrayList<>();
		for (int i = 1; i <= measureCount; i++) {
			items.add(new TGSelectableItem(i, String.valueOf(i)));
		}
		ArrayAdapter<TGSelectableItem> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, items);
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		fromSpinner.setAdapter(adapter);
		toSpinner.setAdapter(adapter);

		int currentMeasure = TGSongViewController.getInstance(activity.findContext()).getCaret().getMeasure().getNumber();
		int position = 0;
		for (int i = 0; i < items.size(); i++) {
			if ((int) items.get(i).getItem() == currentMeasure) {
				position = i;
				break;
			}
		}
		fromSpinner.setSelection(position);
		toSpinner.setSelection(position);

		allTracksCheckbox.setChecked(true);
		allTracksCheckbox.setEnabled(song.countTracks() > 1);

		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view); // Không setTitle, không setPositiveButton/NegativeButton
		builder.setOnDismissListener(dialog -> activity.resetDialogState());
		AlertDialog dialog = builder.create();

		// Nền trong suốt để hiện bo góc
		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		// Xử lý nút từ layout
		Button cancelButton = view.findViewById(R.id.btn_cancel);
		Button copyButton = view.findViewById(R.id.btn_copy);
		cancelButton.setOnClickListener(v -> {
			activity.resetDialogState();
			dialog.dismiss();
		});
		copyButton.setOnClickListener(v -> {
			int from = ((Integer) ((TGSelectableItem) fromSpinner.getSelectedItem()).getItem());
			int to = ((Integer) ((TGSelectableItem) toSpinner.getSelectedItem()).getItem());
			boolean allTracks = allTracksCheckbox.isChecked();

			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGCopyMeasureAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG, song);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
			processor.setAttribute(TGCopyMeasureAction.ATTRIBUTE_MEASURE_NUMBER_1, from);
			processor.setAttribute(TGCopyMeasureAction.ATTRIBUTE_MEASURE_NUMBER_2, to);
			processor.setAttribute(TGCopyMeasureAction.ATTRIBUTE_ALL_TRACKS, allTracks);
			processor.processOnCurrentThread();

			activity.resetDialogState();
			dialog.dismiss();
		});

		dialog.show();

		// Set dim amount (làm mờ nền sau dialog)
//		if (dialog.getWindow() != null) {
//			WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
//			params.dimAmount = 0.6f;
//			dialog.getWindow().setAttributes(params);
//		}
	}
}