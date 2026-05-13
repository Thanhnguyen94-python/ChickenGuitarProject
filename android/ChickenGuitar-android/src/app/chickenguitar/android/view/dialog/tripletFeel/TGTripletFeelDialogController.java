package app.chickenguitar.android.view.dialog.tripletFeel;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.composition.TGChangeTripletFeelAction;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.song.models.TGSong;

public class TGTripletFeelDialogController implements TGDialogController {

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGSong song = TGSongViewController.getInstance(activity.findContext()).getSong();
		if (song == null) return;

		final TGMeasureHeader header = TGSongViewController.getInstance(activity.findContext()).getCaret().getMeasure().getHeader();
		if (header == null) return;

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_triplet_feel_dialog, null);

		final RadioGroup radioGroup = view.findViewById(R.id.triplet_feel_dlg_value);
		final RadioButton noneButton = view.findViewById(R.id.triplet_feel_dlg_none);
		final RadioButton eighthButton = view.findViewById(R.id.triplet_feel_dlg_eighth);
		final RadioButton sixteenthButton = view.findViewById(R.id.triplet_feel_dlg_sixteenth);
		final CheckBox applyToEnd = view.findViewById(R.id.triplet_feel_dlg_options_apply_to_end);

		// Assign tags for values
		noneButton.setTag(TGMeasureHeader.TRIPLET_FEEL_NONE);
		eighthButton.setTag(TGMeasureHeader.TRIPLET_FEEL_EIGHTH);
		sixteenthButton.setTag(TGMeasureHeader.TRIPLET_FEEL_SIXTEENTH);

		// Set current state
		int currentFeel = header.getTripletFeel();
		if (currentFeel == TGMeasureHeader.TRIPLET_FEEL_NONE) {
			noneButton.setChecked(true);
		} else if (currentFeel == TGMeasureHeader.TRIPLET_FEEL_EIGHTH) {
			eighthButton.setChecked(true);
		} else if (currentFeel == TGMeasureHeader.TRIPLET_FEEL_SIXTEENTH) {
			sixteenthButton.setChecked(true);
		} else {
			noneButton.setChecked(true);
		}

		applyToEnd.setChecked(true); // default as original

		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view);
		builder.setOnDismissListener(dialog -> activity.resetDialogState());
		AlertDialog dialog = builder.create();

		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		// Handle buttons from layout
//		Button cancelButton = view.findViewById(R.id.btn_cancel);
		Button okButton = view.findViewById(R.id.btn_ok);
//		cancelButton.setOnClickListener(v -> {
//			activity.resetDialogState();
//			dialog.dismiss();
//		});
		okButton.setOnClickListener(v -> {
			int selectedFeel = getSelectedTripletFeel(radioGroup);
			boolean apply = applyToEnd.isChecked();

			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGChangeTripletFeelAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG, song);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_HEADER, header);
			processor.setAttribute(TGChangeTripletFeelAction.ATTRIBUTE_TRIPLET_FEEL, selectedFeel);
			processor.setAttribute(TGChangeTripletFeelAction.ATTRIBUTE_APPLY_TO_END, apply);
			processor.processOnNewThread();

			activity.resetDialogState();
			dialog.dismiss();
		});

		dialog.show();

		// Dim background
		if (dialog.getWindow() != null) {
			WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
			params.dimAmount = 0.55f;
			dialog.getWindow().setAttributes(params);
		}
	}

	private int getSelectedTripletFeel(RadioGroup group) {
		int checkedId = group.getCheckedRadioButtonId();
		if (checkedId != -1) {
			RadioButton button = group.findViewById(checkedId);
			if (button != null && button.getTag() != null) {
				return (int) button.getTag();
			}
		}
		return TGMeasureHeader.TRIPLET_FEEL_NONE;
	}
}