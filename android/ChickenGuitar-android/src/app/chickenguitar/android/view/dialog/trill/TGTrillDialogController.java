package app.chickenguitar.android.view.dialog.trill;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.RadioButton;
import android.widget.RadioGroup;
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
import app.chickenguitar.editor.action.effect.TGChangeTrillNoteAction;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGString;
import app.chickenguitar.song.models.effects.TGEffectTrill;

import java.util.ArrayList;
import java.util.List;

public class TGTrillDialogController implements TGDialogController {

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGMeasure measure = TGSongViewController.getInstance(activity.findContext()).getCaret().getMeasure();
		final TGBeat beat = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedBeat();
		final TGNote note = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedNote();
		final TGString string = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedString();
		final TGSongManager songManager = TGDocumentManager.getInstance(activity.findContext()).getSongManager();
		if (measure == null || beat == null || note == null || string == null || songManager == null) return;

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_trill_dialog, null);

		final Spinner fretSpinner = view.findViewById(R.id.trill_dlg_fret_value);
		final RadioGroup durationGroup = view.findViewById(R.id.trill_dlg_duration_group);

		// Tạo danh sách fret từ 0..100
		List<TGSelectableItem> fretItems = new ArrayList<>();
		for (int i = 0; i <= 100; i++) {
			fretItems.add(new TGSelectableItem(i, String.valueOf(i)));
		}
		ArrayAdapter<TGSelectableItem> fretAdapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, fretItems);
		fretAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		fretSpinner.setAdapter(fretAdapter);

		// Lấy giá trị hiện tại
		int defaultFret;
		int currentDuration;
		if (note.getEffect().isTrill()) {
			TGEffectTrill currentTrill = note.getEffect().getTrill();
			defaultFret = currentTrill.getFret();
			currentDuration = currentTrill.getDuration().getValue();
		} else {
			defaultFret = note.getValue();
			currentDuration = TGDuration.EIGHTH;
		}

		// Chọn fret
		for (int i = 0; i < fretItems.size(); i++) {
			if ((Integer) fretItems.get(i).getItem() == defaultFret) {
				fretSpinner.setSelection(i);
				break;
			}
		}

		// Gán tag cho các radio button duration
		RadioButton rb16 = view.findViewById(R.id.trill_dlg_duration_16);
		RadioButton rb32 = view.findViewById(R.id.trill_dlg_duration_32);
		RadioButton rb64 = view.findViewById(R.id.trill_dlg_duration_64);
		rb16.setTag(TGDuration.SIXTEENTH);
		rb32.setTag(TGDuration.THIRTY_SECOND);
		rb64.setTag(TGDuration.SIXTY_FOURTH);

		// Chọn duration hiện tại
		if (currentDuration == TGDuration.SIXTEENTH) rb16.setChecked(true);
		else if (currentDuration == TGDuration.THIRTY_SECOND) rb32.setChecked(true);
		else if (currentDuration == TGDuration.SIXTY_FOURTH) rb64.setChecked(true);
		else rb16.setChecked(true); // mặc định

		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setTitle(R.string.trill_dlg_title);
		builder.setView(view);
		builder.setPositiveButton(R.string.global_button_ok, (dialog, which) -> {
			int fret = (Integer) ((TGSelectableItem) fretSpinner.getSelectedItem()).getItem();
			int duration = getSelectedDuration(durationGroup);

			TGEffectTrill trill = songManager.getFactory().newEffectTrill();
			trill.setFret(fret);
			trill.getDuration().setValue(duration);

			updateEffect(activity, measure, beat, string, trill);
			activity.resetDialogState();
		});
		builder.setNeutralButton(R.string.global_button_clean, (dialog, which) -> {
			updateEffect(activity, measure, beat, string, null);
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

	private int getSelectedDuration(RadioGroup group) {
		int checkedId = group.getCheckedRadioButtonId();
		if (checkedId != -1) {
			RadioButton rb = group.findViewById(checkedId);
			if (rb != null && rb.getTag() != null) {
				return (Integer) rb.getTag();
			}
		}
		return TGDuration.SIXTEENTH;
	}

	private void updateEffect(TGActivity activity, TGMeasure measure, TGBeat beat, TGString string, TGEffectTrill effect) {
		TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGChangeTrillNoteAction.NAME);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_STRING, string);
		processor.setAttribute(TGChangeTrillNoteAction.ATTRIBUTE_EFFECT, effect);
		processor.processOnNewThread();
	}
}