package app.chickenguitar.android.view.dialog.repeat;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.composition.TGRepeatCloseAction;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.song.models.TGSong;

public class TGRepeatCloseDialogController implements TGDialogController {

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGSong song = TGSongViewController.getInstance(activity.findContext()).getSong();
		if (song == null) return;

		final TGMeasureHeader header = TGSongViewController.getInstance(activity.findContext()).getCaret().getMeasure().getHeader();
		if (header == null) return;

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_repeat_close, null);

		final Spinner countSpinner = view.findViewById(R.id.repeat_close_dlg_count_value);

		// Create list 0..100
		Integer[] repeatValues = new Integer[101];
		for (int i = 0; i <= 100; i++) {
			repeatValues[i] = i;
		}
		ArrayAdapter<Integer> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, repeatValues);
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		countSpinner.setAdapter(adapter);

		int currentRepeat = header.getRepeatClose();
		if (currentRepeat < 1) currentRepeat = 1;
		countSpinner.setSelection(currentRepeat);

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
			int repeatCount = (Integer) countSpinner.getSelectedItem();
			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGRepeatCloseAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG, song);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_HEADER, header);
			processor.setAttribute(TGRepeatCloseAction.ATTRIBUTE_REPEAT_COUNT, repeatCount);
			processor.processOnNewThread();
			activity.resetDialogState();
			dialog.dismiss();
		});

		dialog.show();

		if (dialog.getWindow() != null) {
			WindowManager.LayoutParams params = dialog.getWindow().getAttributes();

			// 1. Lấy kích thước màn hình thực tế (pixel)
			android.view.Display display = dialog.getWindow().getWindowManager().getDefaultDisplay();
			android.graphics.Point size = new android.graphics.Point();
			display.getSize(size);
			int screenWidth = size.x;

			// 2. Thiết lập ngưỡng X = 320dp và quy đổi sang pixel
			float density = dialog.getContext().getResources().getDisplayMetrics().density;
			float thresholdX = 420 * density;

			// 3. Logic điều chỉnh Width dựa trên ngưỡng X
			if (screenWidth < thresholdX) {
				// Nếu màn hình bé hơn 320dp: Mở rộng tối đa (95%)
				params.width = (int) (screenWidth * 0.85f);
			} else {
				// Nếu màn hình lớn hơn 320dp: Chiếm 60% màn hình
				params.width = (int) (screenWidth * 0.50f);
			}

			// Giữ chiều cao tự co dãn theo nội dung
			params.height = WindowManager.LayoutParams.WRAP_CONTENT;

			// T60: KHONG phu toi nen. Hop nay khong chan thao tac gi, va phu
			// toi thi che mat ban nhac phia sau. Theme da tat
			// backgroundDimEnabled nen dat dimAmount o day la ma chet.
			dialog.getWindow().setAttributes(params);
		}
	}
}