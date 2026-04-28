package app.chickenguitar.android.view.dialog.pickstroke;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.util.TGSelectableItem;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.note.TGChangePickStrokeDownAction;
import app.chickenguitar.editor.action.note.TGChangePickStrokeUpAction;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGPickStroke;

public class TGPickStrokeDialogController implements TGDialogController {

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		// Lấy measure và beat từ context (đã được TGOpenDialogAction truyền vào)
		final TGMeasure measure = (TGMeasure) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE);
		if (measure == null) return;

		final TGBeat beat = (TGBeat) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT);
		if (beat == null) return;

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_pickstroke_dialog, null);

		final Spinner directionSpinner = view.findViewById(R.id.pickstroke_dlg_direction_value);

		// Tạo danh sách các giá trị pick stroke
		TGSelectableItem[] directionItems = new TGSelectableItem[] {
				new TGSelectableItem(TGPickStroke.PICK_STROKE_NONE, activity.getString(R.string.pickstroke_dlg_direction_none)),
				new TGSelectableItem(TGPickStroke.PICK_STROKE_UP, activity.getString(R.string.pickstroke_dlg_direction_up)),
				new TGSelectableItem(TGPickStroke.PICK_STROKE_DOWN, activity.getString(R.string.pickstroke_dlg_direction_down))
		};
		ArrayAdapter<TGSelectableItem> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, directionItems);
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		directionSpinner.setAdapter(adapter);

		// Đặt giá trị hiện tại
		int currentDirection = (beat.getPickStroke() != null) ? beat.getPickStroke().getDirection() : TGPickStroke.PICK_STROKE_NONE;
		for (int i = 0; i < directionItems.length; i++) {
			if ((Integer) directionItems[i].getItem() == currentDirection) {
				directionSpinner.setSelection(i);
				break;
			}
		}

		AlertDialog.Builder builder = new AlertDialog.Builder(activity);
		builder.setTitle(R.string.pickstroke_dlg_title);
		builder.setView(view);
		builder.setPositiveButton(R.string.global_button_ok, (dialog, which) -> {
			int direction = (Integer) ((TGSelectableItem) directionSpinner.getSelectedItem()).getItem();

			if (direction != TGPickStroke.PICK_STROKE_NONE) {
				String actionName = (direction == TGPickStroke.PICK_STROKE_UP)
						? TGChangePickStrokeUpAction.NAME
						: TGChangePickStrokeDownAction.NAME;
				TGActionProcessor processor = new TGActionProcessor(activity.findContext(), actionName);
				processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
				processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
				processor.processOnNewThread();
			}

			activity.resetDialogState();
		});
		builder.setNegativeButton(R.string.global_button_cancel, (dialog, which) -> activity.resetDialogState());
		builder.setOnDismissListener(dialog -> activity.resetDialogState());
		builder.show();
	}
}