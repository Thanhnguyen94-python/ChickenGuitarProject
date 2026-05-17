package app.chickenguitar.android.view.dialog.timeSignature;

import androidx.appcompat.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Spinner;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.android.view.util.TGDialogUIUtils;
import app.chickenguitar.android.view.util.TGSelectableItem;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.composition.TGChangeTimeSignatureAction;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.song.models.TGTimeSignature;

public class TGTimeSignatureDialogController implements TGDialogController {
	private AlertDialog dialog;
	private static class OriginalTimeSignatures {
		final List<Integer> numerators = new ArrayList<>();
		final List<Integer> denominators = new ArrayList<>();
	}

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGSong song = TGDocumentManager.getInstance(activity.findContext()).getSong();
		if (song == null) return;

		final TGMeasureHeader currentHeader = TGSongViewController.getInstance(activity.findContext())
				.getCaret().getMeasure().getHeader();
		if (currentHeader == null) return;

		final TGSongManager songManager = TGDocumentManager.getInstance(activity.findContext()).getSongManager();
		if (songManager == null) return;

		// Convert Iterator to List for easy indexing
		final List<TGMeasureHeader> allHeaders = new ArrayList<>();
		Iterator<TGMeasureHeader> headerIt = song.getMeasureHeaders();
		while (headerIt.hasNext()) {
			allHeaders.add(headerIt.next());
		}

		final int currentHeaderIndex = allHeaders.indexOf(currentHeader);
		if (currentHeaderIndex == -1) return;

		// Save original time signatures from current header to the end
		final OriginalTimeSignatures originalSignatures = new OriginalTimeSignatures();
		for (int i = currentHeaderIndex; i < allHeaders.size(); i++) {
			TGTimeSignature ts = allHeaders.get(i).getTimeSignature();
			originalSignatures.numerators.add(ts.getNumerator());
			originalSignatures.denominators.add(ts.getDenominator().getValue());
		}

		final boolean[] isConfirmed = {false};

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
		ArrayAdapter<TGSelectableItem> numeratorAdapter = new ArrayAdapter<>(activity,
				android.R.layout.simple_spinner_item, numeratorItems);
		numeratorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		numeratorSpinner.setAdapter(numeratorAdapter);

		// Denominator values 1,2,4,8,16,32
		List<TGSelectableItem> denominatorItems = new ArrayList<>();
		for (int i = 1; i <= 32; i = i * 2) {
			denominatorItems.add(new TGSelectableItem(i, String.valueOf(i)));
		}
		ArrayAdapter<TGSelectableItem> denominatorAdapter = new ArrayAdapter<>(activity,
				android.R.layout.simple_spinner_item, denominatorItems);
		denominatorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		denominatorSpinner.setAdapter(denominatorAdapter);

		// Set current values from the real song
		TGTimeSignature currentTs = currentHeader.getTimeSignature();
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

		// Live Preview listeners
		AdapterView.OnItemSelectedListener spinnerListener = new AdapterView.OnItemSelectedListener() {
			@Override
			public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
				updateLivePreview(activity, allHeaders, currentHeaderIndex,
						originalSignatures, numeratorSpinner, denominatorSpinner, applyToEndCheckbox);
			}

			@Override
			public void onNothingSelected(AdapterView<?> parent) { }
		};
		numeratorSpinner.setOnItemSelectedListener(spinnerListener);
		denominatorSpinner.setOnItemSelectedListener(spinnerListener);

		applyToEndCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
			updateLivePreview(activity, allHeaders, currentHeaderIndex,
					originalSignatures, numeratorSpinner, denominatorSpinner, applyToEndCheckbox);
		});

		// Build dialog
		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view);
		builder.setOnDismissListener(d -> {
			activity.resetDialogState();
			if (!isConfirmed[0]) {
				restoreOriginalSignatures(allHeaders, currentHeaderIndex, originalSignatures);
				TGSongViewController controller = TGSongViewController.getInstance(activity.findContext());
				controller.resetLayout();
				controller.redraw();
			}
		});
//		AlertDialog dialog = builder.create();
		this.dialog = builder.create();
		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		Button okButton = view.findViewById(R.id.btn_ok);
		okButton.setOnClickListener(v -> {
			isConfirmed[0] = true;

			int numerator = (int) ((TGSelectableItem) numeratorSpinner.getSelectedItem()).getItem();
			int denominator = (int) ((TGSelectableItem) denominatorSpinner.getSelectedItem()).getItem();
			boolean applyToEnd = applyToEndCheckbox.isChecked();

			// Restore original state before sending action (for clean Undo)
			restoreOriginalSignatures(allHeaders, currentHeaderIndex, originalSignatures);

			TGTimeSignature timeSignature = songManager.getFactory().newTimeSignature();
			timeSignature.setNumerator(numerator);
			timeSignature.getDenominator().setValue(denominator);

			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGChangeTimeSignatureAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG, song);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_HEADER, currentHeader);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TIME_SIGNATURE, timeSignature);
			processor.setAttribute(TGChangeTimeSignatureAction.ATTRIBUTE_APPLY_TO_END, applyToEnd);
			processor.processOnNewThread();

			activity.resetDialogState();
			dialog.dismiss();
		});

		dialog.show();

		// điều chỉnh kích thước dialog
		TGDialogUIUtils.applyStandardSize(activity, dialog);
	}

	private void updateLivePreview(TGActivity activity,
								   List<TGMeasureHeader> allHeaders,
								   int currentHeaderIndex,
								   OriginalTimeSignatures originalSignatures,
								   Spinner numeratorSpinner,
								   Spinner denominatorSpinner,
								   CheckBox applyToEndCheckbox) {
		if (numeratorSpinner.getSelectedItem() == null ||
				denominatorSpinner.getSelectedItem() == null) {
			return;
		}

		// Reset to original values first
		restoreOriginalSignatures(allHeaders, currentHeaderIndex, originalSignatures);

		int numerator = (int) ((TGSelectableItem) numeratorSpinner.getSelectedItem()).getItem();
		int denominator = (int) ((TGSelectableItem) denominatorSpinner.getSelectedItem()).getItem();
		boolean applyToEnd = applyToEndCheckbox.isChecked();

		if (applyToEnd) {
			for (int i = currentHeaderIndex; i < allHeaders.size(); i++) {
				TGMeasureHeader header = allHeaders.get(i);
				TGTimeSignature ts = header.getTimeSignature();
				ts.setNumerator(numerator);
				ts.getDenominator().setValue(denominator);
			}
		} else {
			TGMeasureHeader header = allHeaders.get(currentHeaderIndex);
			TGTimeSignature ts = header.getTimeSignature();
			ts.setNumerator(numerator);
			ts.getDenominator().setValue(denominator);
		}

		TGSongViewController controller = TGSongViewController.getInstance(activity.findContext());
		controller.resetLayout();
		controller.redraw();
	}

	private void restoreOriginalSignatures(List<TGMeasureHeader> allHeaders,
										   int startIndex,
										   OriginalTimeSignatures originalSignatures) {
		int size = Math.min(allHeaders.size() - startIndex, originalSignatures.numerators.size());
		for (int i = 0; i < size; i++) {
			TGMeasureHeader header = allHeaders.get(startIndex + i);
			TGTimeSignature ts = header.getTimeSignature();
			ts.setNumerator(originalSignatures.numerators.get(i));
			ts.getDenominator().setValue(originalSignatures.denominators.get(i));
		}
	}
}