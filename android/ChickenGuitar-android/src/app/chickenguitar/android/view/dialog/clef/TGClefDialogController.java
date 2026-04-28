package app.chickenguitar.android.view.dialog.clef;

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
import app.chickenguitar.editor.action.composition.TGChangeClefAction;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.song.models.TGTrack;

public class TGClefDialogController implements TGDialogController {

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGSong song = TGDocumentManager.getInstance(activity.findContext()).getSong();
		if (song == null) return;

		final TGTrack track = TGSongViewController.getInstance(activity.findContext()).getCaret().getTrack();
		if (track == null) return;

		final TGMeasure measure = TGSongViewController.getInstance(activity.findContext()).getCaret().getMeasure();
		if (measure == null) return;

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_clef_dialog, null);

		final Spinner clefSpinner = view.findViewById(R.id.clef_dlg_clef_value);
		final CheckBox applyToEndCheckbox = view.findViewById(R.id.clef_dlg_options_apply_to_end);

		// Tạo danh sách các loại khóa nhạc
		TGSelectableItem[] clefValues = createClefValues(activity);
		ArrayAdapter<TGSelectableItem> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, clefValues);
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		clefSpinner.setAdapter(adapter);

		// Đặt giá trị mặc định là khóa hiện tại
		int currentClef = measure.getClef();
		for (int i = 0; i < clefValues.length; i++) {
			if ((Integer) clefValues[i].getItem() == currentClef) {
				clefSpinner.setSelection(i);
				break;
			}
		}

		applyToEndCheckbox.setChecked(true);

		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setTitle(R.string.clef_dlg_title);
		builder.setView(view);
		builder.setPositiveButton(R.string.global_button_ok, (dialog, which) -> {
			int selectedClef = (Integer) ((TGSelectableItem) clefSpinner.getSelectedItem()).getItem();
			boolean applyToEnd = applyToEndCheckbox.isChecked();

			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGChangeClefAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG, song);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
			processor.setAttribute(TGChangeClefAction.ATTRIBUTE_CLEF, selectedClef);
			processor.setAttribute(TGChangeClefAction.ATTRIBUTE_APPLY_TO_END, applyToEnd);
			processor.processOnCurrentThread();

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

	private TGSelectableItem[] createClefValues(TGActivity activity) {
		return new TGSelectableItem[] {
				new TGSelectableItem(TGMeasure.CLEF_TREBLE, activity.getString(R.string.clef_dlg_clef_value_treble)),
				new TGSelectableItem(TGMeasure.CLEF_BASS, activity.getString(R.string.clef_dlg_clef_value_bass)),
				new TGSelectableItem(TGMeasure.CLEF_TENOR, activity.getString(R.string.clef_dlg_clef_value_tenor)),
				new TGSelectableItem(TGMeasure.CLEF_ALTO, activity.getString(R.string.clef_dlg_clef_value_alto))
		};
	}
}