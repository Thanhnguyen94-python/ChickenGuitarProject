package app.chickenguitar.android.view.dialog.tempo;

import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;

import androidx.appcompat.app.AlertDialog;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.composition.TGChangeTempoRangeAction;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.song.models.TGTempo;
import app.chickenguitar.song.models.TGTempoBase;


public class TGTempoDialogController implements TGDialogController {

	private static final TGTempoBase[] tempoBase = TGTempoBase.getTempoBases();
	private AlertDialog dialog;

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGSong song = TGDocumentManager.getInstance(activity.findContext()).getSong();
		if (song == null) return;

		final TGMeasureHeader header = TGSongViewController.getInstance(activity.findContext()).getCaret().getMeasure().getHeader();
		if (header == null) return;

		final TGTempo currentTempo = header.getTempo();

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_tempo_dialog, null);

		// Tạo RadioGroup cho tempo base (động)
		final RadioGroup tempoBaseGroup = view.findViewById(R.id.tempo_dlg_tempo_base);
		final RadioButton[] tempoBaseButtons = new RadioButton[tempoBase.length];
		for (int i = 0; i < tempoBase.length; i++) {
			tempoBaseButtons[i] = new RadioButton(activity);
			tempoBaseGroup.addView(tempoBaseButtons[i]);
			tempoBaseButtons[i].setId(i);
			String iconName = "duration_" + tempoBase[i].getBase();
			if (tempoBase[i].isDotted()) iconName += "dotted";
			int iconId = activity.getResources().getIdentifier(iconName, "drawable", activity.getPackageName());
			tempoBaseButtons[i].setCompoundDrawablesWithIntrinsicBounds(activity.getResources().getDrawable(iconId, null), null, null, null);
			String buttonText = " 1/" + tempoBase[i].getBase();
			if (tempoBase[i].isDotted()) buttonText += "•";
			tempoBaseButtons[i].setText(buttonText);
			if (currentTempo.getBase() == tempoBase[i].getBase() && currentTempo.isDotted() == tempoBase[i].isDotted()) {
				tempoBaseButtons[i].setChecked(true);
			}
		}

		// Spinner tempo value
		Spinner tempoSpinner = view.findViewById(R.id.tempo_dlg_tempo_value);
		Integer[] tempoValues = createTempoValues();
		ArrayAdapter<Integer> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, tempoValues);
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		tempoSpinner.setAdapter(adapter);
		tempoSpinner.setSelection(getPosition(tempoValues, currentTempo.getRawValue()));

		// RadioGroup cho apply to
		final RadioGroup applyGroup = view.findViewById(R.id.tempo_dlg_options_group);
		// Mặc định chọn "Apply to whole song"
		RadioButton applyToSong = view.findViewById(R.id.tempo_dlg_options_apply_to_song);
		applyToSong.setChecked(true);

		androidx.appcompat.app.AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setTitle(R.string.tempo_dlg_title);
		builder.setView(view);
		builder.setPositiveButton(R.string.global_button_ok, (dialog, which) -> {
			int selectedTempoValue = (Integer) tempoSpinner.getSelectedItem();
			int selectedBaseIndex = tempoBaseGroup.getCheckedRadioButtonId();
			int selectedBase = tempoBase[selectedBaseIndex].getBase();
			boolean isDotted = tempoBase[selectedBaseIndex].isDotted();
			int applyTo = getApplyToValue(applyGroup);

			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGChangeTempoRangeAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG, song);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_HEADER, header);
			processor.setAttribute(TGChangeTempoRangeAction.ATTRIBUTE_TEMPO, selectedTempoValue);
			processor.setAttribute(TGChangeTempoRangeAction.ATTRIBUTE_TEMPO_BASE, selectedBase);
			processor.setAttribute(TGChangeTempoRangeAction.ATTRIBUTE_TEMPO_BASE_DOTTED, isDotted);
			processor.setAttribute(TGChangeTempoRangeAction.ATTRIBUTE_APPLY_TO, applyTo);
			processor.processOnNewThread();

			activity.resetDialogState();
		});
		builder.setNegativeButton(R.string.global_button_cancel, (dialog, which) -> activity.resetDialogState());
		builder.setOnDismissListener(dialog -> activity.resetDialogState());
		builder.setView(view);
		this.dialog = builder.create();
		this.dialog.show();
	}

	private Integer[] createTempoValues() {
		int length = TGChangeTempoRangeAction.MAX_TEMPO - TGChangeTempoRangeAction.MIN_TEMPO + 1;
		Integer[] items = new Integer[length];
		for (int i = 0; i < length; i++) {
			items[i] = TGChangeTempoRangeAction.MIN_TEMPO + i;
		}
		return items;
	}

	private int getPosition(Integer[] array, int value) {
		for (int i = 0; i < array.length; i++) {
			if (array[i] == value) return i;
		}
		return 0;
	}

	private int getApplyToValue(RadioGroup group) {
		int checkedId = group.getCheckedRadioButtonId();
		if (checkedId == R.id.tempo_dlg_options_apply_to_song) {
			return TGChangeTempoRangeAction.APPLY_TO_ALL;
		} else if (checkedId == R.id.tempo_dlg_options_apply_to_end) {
			return TGChangeTempoRangeAction.APPLY_TO_END;
		} else if (checkedId == R.id.tempo_dlg_options_apply_to_next_marker) {
			return TGChangeTempoRangeAction.APPLY_TO_NEXT;
		}
		return TGChangeTempoRangeAction.APPLY_TO_ALL;
	}
}