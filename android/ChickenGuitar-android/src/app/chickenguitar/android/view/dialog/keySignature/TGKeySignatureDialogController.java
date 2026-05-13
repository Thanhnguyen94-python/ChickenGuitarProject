package app.chickenguitar.android.view.dialog.keySignature;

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
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.composition.TGChangeKeySignatureAction;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGTrack;

public class TGKeySignatureDialogController implements TGDialogController {

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGTrack track = TGSongViewController.getInstance(activity.findContext()).getCaret().getTrack();
		if (track == null) return;

		final TGMeasure measure = TGSongViewController.getInstance(activity.findContext()).getCaret().getMeasure();
		if (measure == null) return;

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_key_signature_dialog, null);

		final Spinner keySpinner = view.findViewById(R.id.key_signature_dlg_ks_value);
		final CheckBox applyToEnd = view.findViewById(R.id.key_signature_dlg_options_apply_to_end);

		// Create key signature values (0..14)
		TGSelectableItem[] keyValues = createKeyValues(activity);
		ArrayAdapter<TGSelectableItem> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, keyValues);
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		keySpinner.setAdapter(adapter);

		int currentKey = measure.getKeySignature();
		for (int i = 0; i < keyValues.length; i++) {
			if ((Integer) keyValues[i].getItem() == currentKey) {
				keySpinner.setSelection(i);
				break;
			}
		}

		applyToEnd.setChecked(true); // default as in original

		// Build dialog (no title from builder)
		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view);
		builder.setOnDismissListener(dialog -> activity.resetDialogState());
		AlertDialog dialog = builder.create();

		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		// Button handlers from layout
//		Button cancelButton = view.findViewById(R.id.btn_cancel);
		Button okButton = view.findViewById(R.id.btn_ok);
//		cancelButton.setOnClickListener(v -> {
//			activity.resetDialogState();
//			dialog.dismiss();
//		});
		okButton.setOnClickListener(v -> {
			int selectedKey = (Integer) ((TGSelectableItem) keySpinner.getSelectedItem()).getItem();
			boolean apply = applyToEnd.isChecked();

			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGChangeKeySignatureAction.NAME);
			processor.setAttribute(TGChangeKeySignatureAction.ATTRIBUTE_KEY_SIGNATURE, selectedKey);
			processor.setAttribute(TGChangeKeySignatureAction.ATTRIBUTE_APPLY_TO_END, apply);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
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

	private TGSelectableItem[] createKeyValues(TGActivity activity) {
		return new TGSelectableItem[]{
				new TGSelectableItem(0, activity.getString(R.string.key_signature_dlg_ks_value_natural)),
				new TGSelectableItem(1, activity.getString(R.string.key_signature_dlg_ks_value_sharp_1)),
				new TGSelectableItem(2, activity.getString(R.string.key_signature_dlg_ks_value_sharp_2)),
				new TGSelectableItem(3, activity.getString(R.string.key_signature_dlg_ks_value_sharp_3)),
				new TGSelectableItem(4, activity.getString(R.string.key_signature_dlg_ks_value_sharp_4)),
				new TGSelectableItem(5, activity.getString(R.string.key_signature_dlg_ks_value_sharp_5)),
				new TGSelectableItem(6, activity.getString(R.string.key_signature_dlg_ks_value_sharp_6)),
				new TGSelectableItem(7, activity.getString(R.string.key_signature_dlg_ks_value_sharp_7)),
				new TGSelectableItem(8, activity.getString(R.string.key_signature_dlg_ks_value_flat_1)),
				new TGSelectableItem(9, activity.getString(R.string.key_signature_dlg_ks_value_flat_2)),
				new TGSelectableItem(10, activity.getString(R.string.key_signature_dlg_ks_value_flat_3)),
				new TGSelectableItem(11, activity.getString(R.string.key_signature_dlg_ks_value_flat_4)),
				new TGSelectableItem(12, activity.getString(R.string.key_signature_dlg_ks_value_flat_5)),
				new TGSelectableItem(13, activity.getString(R.string.key_signature_dlg_ks_value_flat_6)),
				new TGSelectableItem(14, activity.getString(R.string.key_signature_dlg_ks_value_flat_7))
		};
	}
}