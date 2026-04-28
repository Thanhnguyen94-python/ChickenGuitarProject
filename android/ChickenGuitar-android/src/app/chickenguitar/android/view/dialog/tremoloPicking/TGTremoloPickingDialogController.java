package app.chickenguitar.android.view.dialog.tremoloPicking;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.effect.TGChangeTremoloPickingAction;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGString;
import app.chickenguitar.song.models.effects.TGEffectTremoloPicking;

public class TGTremoloPickingDialogController implements TGDialogController {

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGMeasure measure = (TGMeasure) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE);
		if (measure == null) return;

		final TGBeat beat = (TGBeat) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT);
		if (beat == null) return;

		final TGNote note = (TGNote) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_NOTE);
		if (note == null) return;

		final TGString string = (TGString) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_STRING);
		if (string == null) return;

		final TGSongManager songManager = (TGSongManager) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG_MANAGER);
		if (songManager == null) return;

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_tremolo_picking_dialog, null);

		final RadioGroup durationGroup = view.findViewById(R.id.tremolo_picking_dlg_duration_group);

		// Gán tag cho các RadioButton
		RadioButton rb8 = view.findViewById(R.id.tremolo_picking_dlg_duration_8);
		RadioButton rb16 = view.findViewById(R.id.tremolo_picking_dlg_duration_16);
		RadioButton rb32 = view.findViewById(R.id.tremolo_picking_dlg_duration_32);
		rb8.setTag(TGDuration.EIGHTH);
		rb16.setTag(TGDuration.SIXTEENTH);
		rb32.setTag(TGDuration.THIRTY_SECOND);

		// Lấy duration hiện tại (nếu có)
		int currentDuration = TGDuration.EIGHTH;
		if (note.getEffect().isTremoloPicking()) {
			currentDuration = note.getEffect().getTremoloPicking().getDuration().getValue();
		}

		// Chọn radio tương ứng
		if (currentDuration == TGDuration.EIGHTH) {
			rb8.setChecked(true);
		} else if (currentDuration == TGDuration.SIXTEENTH) {
			rb16.setChecked(true);
		} else if (currentDuration == TGDuration.THIRTY_SECOND) {
			rb32.setChecked(true);
		} else {
			rb8.setChecked(true);
		}

		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setTitle(R.string.tremolo_picking_dlg_title);
		builder.setView(view);
		builder.setPositiveButton(R.string.global_button_ok, (dialog, which) -> {
			int selectedDuration = getSelectedDuration(durationGroup);
			TGEffectTremoloPicking effect = songManager.getFactory().newEffectTremoloPicking();
			effect.getDuration().setValue(selectedDuration);
			updateEffect(activity, measure, beat, string, effect);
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
		int id = group.getCheckedRadioButtonId();
		if (id != -1) {
			RadioButton rb = group.findViewById(id);
			if (rb != null && rb.getTag() != null) {
				return (int) rb.getTag();
			}
		}
		return TGDuration.EIGHTH;
	}

	private void updateEffect(TGActivity activity, TGMeasure measure, TGBeat beat, TGString string, TGEffectTremoloPicking effect) {
		TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGChangeTremoloPickingAction.NAME);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_STRING, string);
		processor.setAttribute(TGChangeTremoloPickingAction.ATTRIBUTE_EFFECT, effect);
		processor.processOnNewThread();
	}
}