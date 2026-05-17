package app.chickenguitar.android.view.dialog.keySignature;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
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

	private AlertDialog dialog;

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGTrack track = TGSongViewController.getInstance(activity.findContext()).getCaret().getTrack();
		if (track == null) return;

		final TGMeasure measure = TGSongViewController.getInstance(activity.findContext()).getCaret().getMeasure();
		if (measure == null) return;

		final int originalKeySignature = measure.getKeySignature();   // Lưu giá trị gốc
		final boolean[] isConfirmed = {false};                         // Cờ kiểm soát OK/Cancel

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_key_signature_dialog, null);

		final Spinner keySpinner = view.findViewById(R.id.key_signature_dlg_ks_value);
		final CheckBox applyToEnd = view.findViewById(R.id.key_signature_dlg_options_apply_to_end);

		// Create key signature values (0..14)
		TGSelectableItem[] keyValues = createKeyValues(activity);
		ArrayAdapter<TGSelectableItem> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, keyValues);
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		keySpinner.setAdapter(adapter);

		// Đặt giá trị hiện tại lên spinner
		for (int i = 0; i < keyValues.length; i++) {
			if ((Integer) keyValues[i].getItem() == originalKeySignature) {
				keySpinner.setSelection(i);
				break;
			}
		}

		applyToEnd.setChecked(true); // Mặc định như cũ

		// --- Live Preview: khi thay đổi key signature -> cập nhật ngay giao diện ---
		keySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
			@Override
			public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
				updateLivePreview(activity, measure, keySpinner);
			}

			@Override
			public void onNothingSelected(AdapterView<?> parent) {
				// Không làm gì
			}
		});

		// --- Xây dựng dialog ---
		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view);
		builder.setOnDismissListener(d -> {
			activity.resetDialogState();
			// Nếu không phải do OK đóng (Cancel, back, click ra ngoài) thì revert về giá trị gốc
			if (!isConfirmed[0]) {
				measure.setKeySignature(originalKeySignature);
				TGSongViewController controller = TGSongViewController.getInstance(activity.findContext());
				controller.resetLayout();
				controller.redraw();
			}
		});

		dialog = builder.create();

		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		// --- Xử lý nút OK ---
		Button okButton = view.findViewById(R.id.btn_ok);
		okButton.setOnClickListener(v -> {
			isConfirmed[0] = true;

			int selectedKey = (Integer) ((TGSelectableItem) keySpinner.getSelectedItem()).getItem();
			boolean apply = applyToEnd.isChecked();

			// Rất quan trọng: khôi phục lại giá trị gốc trước khi gửi action
			// để Undo/Redo ghi nhận chính xác sự thay đổi từ original -> new
			measure.setKeySignature(originalKeySignature);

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

		// Điều chỉnh kích thước dialog (giữ nguyên logic cũ)
		if (dialog.getWindow() != null) {
			WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
			android.view.Display display = dialog.getWindow().getWindowManager().getDefaultDisplay();
			android.graphics.Point size = new android.graphics.Point();
			display.getSize(size);
			int screenWidth = size.x;
			float density = dialog.getContext().getResources().getDisplayMetrics().density;
			float thresholdX = 420 * density;
			if (screenWidth < thresholdX) {
				params.width = (int) (screenWidth * 0.85f);
			} else {
				params.width = (int) (screenWidth * 0.50f);
			}
			params.height = WindowManager.LayoutParams.WRAP_CONTENT;
			params.dimAmount = 0.55f;
			dialog.getWindow().setAttributes(params);
		}
	}

	/**
	 * Cập nhật trực tiếp key signature của measure hiện tại và vẽ lại giao diện
	 * (không ghi vào lịch sử Undo, không lưu file)
	 */
	private void updateLivePreview(TGActivity activity, TGMeasure measure, Spinner keySpinner) {
		if (keySpinner.getSelectedItem() == null) return;

		int newKey = (Integer) ((TGSelectableItem) keySpinner.getSelectedItem()).getItem();
		measure.setKeySignature(newKey);

		TGSongViewController controller = TGSongViewController.getInstance(activity.findContext());
		controller.resetLayout();
		controller.redraw();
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