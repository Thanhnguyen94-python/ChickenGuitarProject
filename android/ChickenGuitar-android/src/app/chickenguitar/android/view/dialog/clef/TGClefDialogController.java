package app.chickenguitar.android.view.dialog.clef;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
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

		// Clef options
		TGSelectableItem[] clefValues = createClefValues(activity);
		ArrayAdapter<TGSelectableItem> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, clefValues);
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		clefSpinner.setAdapter(adapter);

		int currentClef = measure.getClef();
		for (int i = 0; i < clefValues.length; i++) {
			if ((Integer) clefValues[i].getItem() == currentClef) {
				clefSpinner.setSelection(i);
				break;
			}
		}

		applyToEndCheckbox.setChecked(true);  // default as original

		// Build dialog (no title from builder)
		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view);
		builder.setOnDismissListener(dialog -> activity.resetDialogState());
		AlertDialog dialog = builder.create();

		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		// Button handlers
//		Button cancelButton = view.findViewById(R.id.btn_cancel);
		Button okButton = view.findViewById(R.id.btn_ok);
//		cancelButton.setOnClickListener(v -> {
//			activity.resetDialogState();
//			dialog.dismiss();
//		});
		okButton.setOnClickListener(v -> {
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
			dialog.dismiss();
		});

		dialog.show();

		if (dialog.getWindow() != null) {
			WindowManager.LayoutParams params = dialog.getWindow().getAttributes();

			// 1. Lấy kích thước màn hình thực tế (pixel)
			android.view.Display display = dialog.getWindow().getWindowManager().getDefaultDisplay();
			android.graphics.Point size = new android.graphics.Point();
			display.getSize(size);
			int screenWidth = size.x;

			// 2. Thiết lập ngưỡng X = 320dp và quy đổi sang pixel
			float density = dialog.getContext().getResources().getDisplayMetrics().density;
			float thresholdX = 420 * density;

			// 3. Logic điều chỉnh Width dựa trên ngưỡng X
			if (screenWidth < thresholdX) {
				// Nếu màn hình bé hơn 320dp: Mở rộng tối đa (95%)
				params.width = (int) (screenWidth * 0.85f);
			} else {
				// Nếu màn hình lớn hơn 320dp: Chiếm 60% màn hình
				params.width = (int) (screenWidth * 0.50f);
			}

			// Giữ chiều cao tự co dãn theo nội dung
			params.height = WindowManager.LayoutParams.WRAP_CONTENT;

			// Thiết lập độ mờ cho nền phía sau
			params.dimAmount = 0.55f;

			dialog.getWindow().setAttributes(params);
		}
	}

	private TGSelectableItem[] createClefValues(TGActivity activity) {
		return new TGSelectableItem[]{
				new TGSelectableItem(TGMeasure.CLEF_TREBLE, activity.getString(R.string.clef_dlg_clef_value_treble)),
				new TGSelectableItem(TGMeasure.CLEF_BASS, activity.getString(R.string.clef_dlg_clef_value_bass)),
				new TGSelectableItem(TGMeasure.CLEF_TENOR, activity.getString(R.string.clef_dlg_clef_value_tenor)),
				new TGSelectableItem(TGMeasure.CLEF_ALTO, activity.getString(R.string.clef_dlg_clef_value_alto))
		};
	}
}