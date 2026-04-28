package app.chickenguitar.android.view.dialog.track;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.track.TGSetTrackNameAction;
import app.chickenguitar.song.models.TGTrack;

public class TGTrackNameDialogController implements TGDialogController {

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGTrack track = TGSongViewController.getInstance(activity.findContext()).getCaret().getTrack();
		if (track == null) return;

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_track_name_dialog, null);

		final EditText nameEdit = view.findViewById(R.id.track_name_dlg_name_value);
		nameEdit.setText(track.getName());
		nameEdit.selectAll(); // Chọn toàn bộ để dễ sửa

		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setTitle(R.string.track_name_dlg_title);
		builder.setView(view);
		builder.setPositiveButton(R.string.global_button_ok, (dialog, which) -> {
			String newName = nameEdit.getText().toString();
			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGSetTrackNameAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
			processor.setAttribute(TGSetTrackNameAction.ATTRIBUTE_TRACK_NAME, newName);
			processor.processOnNewThread();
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
}