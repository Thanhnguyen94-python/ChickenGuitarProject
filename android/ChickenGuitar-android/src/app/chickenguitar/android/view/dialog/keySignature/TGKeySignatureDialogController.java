package app.chickenguitar.android.view.dialog.keySignature;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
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

		// Tạo danh sách các giá trị key signature (0..14)
		TGSelectableItem[] keyValues = createKeyValues(activity);
		ArrayAdapter<TGSelectableItem> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, keyValues);
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		keySpinner.setAdapter(adapter);

		// Đặt giá trị hiện tại
		int currentKey = measure.getKeySignature();
		for (int i = 0; i < keyValues.length; i++) {
			if ((Integer) keyValues[i].getItem() == currentKey) {
				keySpinner.setSelection(i);
				break;
			}
		}

		applyToEnd.setChecked(true); // mặc định như cũ

		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setTitle(R.string.key_signature_dlg_title);
		builder.setView(view);
		builder.setPositiveButton(R.string.global_button_ok, (dialog, which) -> {
			int selectedKey = (Integer) ((TGSelectableItem) keySpinner.getSelectedItem()).getItem();
			boolean apply = applyToEnd.isChecked();

			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGChangeKeySignatureAction.NAME);
			processor.setAttribute(TGChangeKeySignatureAction.ATTRIBUTE_KEY_SIGNATURE, selectedKey);
			processor.setAttribute(TGChangeKeySignatureAction.ATTRIBUTE_APPLY_TO_END, apply);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
			processor.processOnNewThread();

			activity.resetDialogState();
		});
		builder.setNegativeButton(R.string.global_button_cancel, (dialog, which) -> activity.resetDialogState());
		builder.setOnDismissListener(dialog -> activity.resetDialogState());
		AlertDialog dialog = builder.create();

		// Thiết lập nền cửa sổ thành trong suốt để thấy được góc bo của drawable
		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		dialog.show();
	}

	private TGSelectableItem[] createKeyValues(TGActivity activity) {
		return new TGSelectableItem[] {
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