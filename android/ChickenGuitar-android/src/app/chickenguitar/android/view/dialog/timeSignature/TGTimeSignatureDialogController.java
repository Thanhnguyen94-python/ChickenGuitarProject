package app.chickenguitar.android.view.dialog.timeSignature;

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
import app.chickenguitar.editor.action.composition.TGChangeTimeSignatureAction;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.song.models.TGTimeSignature;

import java.util.ArrayList;
import java.util.List;

public class TGTimeSignatureDialogController implements TGDialogController {

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGSong song = TGDocumentManager.getInstance(activity.findContext()).getSong();
		if (song == null) return;

		final TGMeasureHeader header = TGSongViewController.getInstance(activity.findContext()).getCaret().getMeasure().getHeader();
		if (header == null) return;

		final TGSongManager songManager = TGDocumentManager.getInstance(activity.findContext()).getSongManager();
		if (songManager == null) return;

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_time_signature_dialog, null);

		final Spinner numeratorSpinner = view.findViewById(R.id.time_signature_dlg_ts_numerator_value);
		final Spinner denominatorSpinner = view.findViewById(R.id.time_signature_dlg_ts_denominator_value);
		final CheckBox applyToEndCheckbox = view.findViewById(R.id.time_signature_dlg_options_apply_to_end);

		// Numerator values 1..32
		List<TGSelectableItem> numeratorItems = new ArrayList<>();
		for (int i = 1; i <= 32; i++) {
			numeratorItems.add(new TGSelectableItem(i, String.valueOf(i)));
		}
		ArrayAdapter<TGSelectableItem> numeratorAdapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, numeratorItems);
		numeratorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		numeratorSpinner.setAdapter(numeratorAdapter);

		// Denominator values 1,2,4,8,16,32
		List<TGSelectableItem> denominatorItems = new ArrayList<>();
		for (int i = 1; i <= 32; i = i * 2) {
			denominatorItems.add(new TGSelectableItem(i, String.valueOf(i)));
		}
		ArrayAdapter<TGSelectableItem> denominatorAdapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, denominatorItems);
		denominatorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		denominatorSpinner.setAdapter(denominatorAdapter);

		// Set current values
		TGTimeSignature currentTs = header.getTimeSignature();
		int currentNumerator = currentTs.getNumerator();
		int currentDenominator = currentTs.getDenominator().getValue();

		for (int i = 0; i < numeratorItems.size(); i++) {
			if ((int) numeratorItems.get(i).getItem() == currentNumerator) {
				numeratorSpinner.setSelection(i);
				break;
			}
		}
		for (int i = 0; i < denominatorItems.size(); i++) {
			if ((int) denominatorItems.get(i).getItem() == currentDenominator) {
				denominatorSpinner.setSelection(i);
				break;
			}
		}

		applyToEndCheckbox.setChecked(true);

		// Build dialog with custom theme (no title from builder)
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
			int numerator = (int) ((TGSelectableItem) numeratorSpinner.getSelectedItem()).getItem();
			int denominator = (int) ((TGSelectableItem) denominatorSpinner.getSelectedItem()).getItem();
			boolean applyToEnd = applyToEndCheckbox.isChecked();

			TGTimeSignature timeSignature = songManager.getFactory().newTimeSignature();
			timeSignature.setNumerator(numerator);
			timeSignature.getDenominator().setValue(denominator);

			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGChangeTimeSignatureAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG, song);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_HEADER, header);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TIME_SIGNATURE, timeSignature);
			processor.setAttribute(TGChangeTimeSignatureAction.ATTRIBUTE_APPLY_TO_END, applyToEnd);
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

			// Thiết lập độ mờ cho nền phía sau
			params.dimAmount = 0.55f;

			dialog.getWindow().setAttributes(params);
		}
	}
}