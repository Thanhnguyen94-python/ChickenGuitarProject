package app.chickenguitar.android.view.dialog.timeSignature;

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

		// Tạo danh sách tử số (1..32)
		List<TGSelectableItem> numeratorItems = new ArrayList<>();
		for (int i = 1; i <= 32; i++) {
			numeratorItems.add(new TGSelectableItem(i, String.valueOf(i)));
		}
		ArrayAdapter<TGSelectableItem> numeratorAdapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, numeratorItems);
		numeratorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		numeratorSpinner.setAdapter(numeratorAdapter);

		// Tạo danh sách mẫu số (1,2,4,8,16,32)
		List<TGSelectableItem> denominatorItems = new ArrayList<>();
		for (int i = 1; i <= 32; i = i * 2) {
			denominatorItems.add(new TGSelectableItem(i, String.valueOf(i)));
		}
		ArrayAdapter<TGSelectableItem> denominatorAdapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, denominatorItems);
		denominatorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		denominatorSpinner.setAdapter(denominatorAdapter);

		// Đặt giá trị hiện tại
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

		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setTitle(R.string.time_signature_dlg_title);
		builder.setView(view);
		builder.setPositiveButton(R.string.global_button_ok, (dialog, which) -> {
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
		});
		builder.setNegativeButton(R.string.global_button_cancel, (dialog, which) -> activity.resetDialogState());
		builder.setOnDismissListener(dialog -> activity.resetDialogState());

		AlertDialog dialog = builder.create();
		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}
		dialog.show();
	}
}