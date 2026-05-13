package app.chickenguitar.android.view.dialog.tremoloPicking;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.document.TGDocumentManager;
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
		final TGMeasure measure = TGSongViewController.getInstance(activity.findContext()).getCaret().getMeasure();
		final TGBeat beat = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedBeat();
		final TGNote note = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedNote();
		final TGString string = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedString();
		final TGSongManager songManager = TGDocumentManager.getInstance(activity.findContext()).getSongManager();
		if (measure == null || beat == null || note == null || string == null || songManager == null) return;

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

		// Lấy duration hiện tại
		int currentDuration = TGDuration.EIGHTH;
		if (note.getEffect().isTremoloPicking()) {
			currentDuration = note.getEffect().getTremoloPicking().getDuration().getValue();
		}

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
		builder.setView(view);
		builder.setOnDismissListener(dialog -> activity.resetDialogState());
		AlertDialog dialog = builder.create();

		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		// Xử lý nút từ layout
//		Button cancelButton = view.findViewById(R.id.btn_cancel);
		Button cleanButton = view.findViewById(R.id.btn_clean);
		Button saveButton = view.findViewById(R.id.btn_save);

//		cancelButton.setOnClickListener(v -> {
//			activity.resetDialogState();
//			dialog.dismiss();
//		});

		cleanButton.setOnClickListener(v -> {
			updateEffect(activity, measure, beat, string, null);
			activity.resetDialogState();
			dialog.dismiss();
		});

		saveButton.setOnClickListener(v -> {
			int selectedDuration = getSelectedDuration(durationGroup);
			TGEffectTremoloPicking effect = songManager.getFactory().newEffectTremoloPicking();
			effect.getDuration().setValue(selectedDuration);
			updateEffect(activity, measure, beat, string, effect);
			activity.resetDialogState();
			dialog.dismiss();
		});

		dialog.show();

		// Dim amount
		if (dialog.getWindow() != null) {
			WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
			params.dimAmount = 0.55f;
			dialog.getWindow().setAttributes(params);
		}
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