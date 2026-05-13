
package app.chickenguitar.android.view.dialog.measure;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.Spinner;
import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.util.TGSelectableItem;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.measure.TGPasteMeasureAction;
import app.chickenguitar.song.models.TGSong;

import java.util.ArrayList;
import java.util.List;

public class TGMeasurePasteDialogController implements TGDialogController {

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGSong song = TGDocumentManager.getInstance(activity.findContext()).getSong();
		if (song == null) return;

		LayoutInflater inflater = LayoutInflater.from(activity);
		// Inflate layout đã sửa (có sẵn title, content, buttons)
		View view = inflater.inflate(R.layout.view_measure_paste_dialog, null);

		final Spinner countSpinner = view.findViewById(R.id.measure_paste_dlg_count_value);
		final RadioGroup optionsGroup = view.findViewById(R.id.measure_paste_dlg_options_group);

		// Tạo danh sách 1..100
		List<TGSelectableItem> countItems = new ArrayList<>();
		for (int i = 1; i <= 5; i++) {
			countItems.add(new TGSelectableItem(i, String.valueOf(i)));
		}
		ArrayAdapter<TGSelectableItem> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, countItems);
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		countSpinner.setAdapter(adapter);
		countSpinner.setSelection(0);

		// Mặc định chọn Replace
		view.findViewById(R.id.measure_paste_dlg_options_mode_replace).performClick();

		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view); // Không setTitle, không setPositiveButton/NegativeButton
		builder.setOnDismissListener(dialog -> activity.resetDialogState());
		AlertDialog dialog = builder.create();

		// Đảm bảo nền trong suốt để thấy bo góc
		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		// Xử lý nút từ layout
//		Button cancelButton = view.findViewById(R.id.btn_cancel);
		Button pasteButton = view.findViewById(R.id.btn_paste);
//		cancelButton.setOnClickListener(v -> {
//			activity.resetDialogState();
//			dialog.dismiss();
//		});
		pasteButton.setOnClickListener(v -> {
			int count = (Integer) ((TGSelectableItem) countSpinner.getSelectedItem()).getItem();
			int mode = getSelectedMode(optionsGroup);

			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGPasteMeasureAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG, song);
			processor.setAttribute(TGMeasurePasteDialog.ATTRIBUTE_PASTE_COUNT, count);
			processor.setAttribute(TGMeasurePasteDialog.ATTRIBUTE_PASTE_MODE, mode);
			processor.processOnCurrentThread();

			activity.resetDialogState();
			dialog.dismiss();
		});

		dialog.show();
	}

	private int getSelectedMode(RadioGroup group) {
		int checkedId = group.getCheckedRadioButtonId();
		if (checkedId == R.id.measure_paste_dlg_options_mode_replace) {
			return TGMeasurePasteDialog.TRANSFER_TYPE_REPLACE;
		} else if (checkedId == R.id.measure_paste_dlg_options_mode_insert) {
			return TGMeasurePasteDialog.TRANSFER_TYPE_INSERT;
		}
		return TGMeasurePasteDialog.TRANSFER_TYPE_REPLACE;
	}

}