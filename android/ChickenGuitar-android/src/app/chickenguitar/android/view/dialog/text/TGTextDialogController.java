package app.chickenguitar.android.view.dialog.text;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.note.TGInsertTextAction;
import app.chickenguitar.editor.action.note.TGRemoveTextAction;
import app.chickenguitar.song.models.TGBeat;

public class TGTextDialogController implements TGDialogController {

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGBeat beat = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedBeat();
		if (beat == null) return;

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_text_dialog, null);
		final EditText textEdit = view.findViewById(R.id.text_dlg_value);

		String currentText = (beat.getText() != null) ? beat.getText().getValue() : "";
		textEdit.setText(currentText);

		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view);
		builder.setOnDismissListener(dialog -> activity.resetDialogState());
		AlertDialog dialog = builder.create();

		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		// Xử lý nút từ layout
		Button cancelButton = view.findViewById(R.id.btn_cancel);
		Button clearButton = view.findViewById(R.id.btn_clear);
		Button saveButton = view.findViewById(R.id.btn_save);

		cancelButton.setOnClickListener(v -> {
			activity.resetDialogState();
			dialog.dismiss();
		});

		clearButton.setOnClickListener(v -> {
			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGRemoveTextAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
			processor.processOnCurrentThread();
			activity.resetDialogState();
			dialog.dismiss();
		});

		saveButton.setOnClickListener(v -> {
			String newText = textEdit.getText().toString();
			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGInsertTextAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
			processor.setAttribute(TGInsertTextAction.ATTRIBUTE_TEXT_VALUE, newText);
			processor.processOnCurrentThread();
			activity.resetDialogState();
			dialog.dismiss();
		});

		dialog.show();

		if (dialog.getWindow() != null) {
			WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
			params.dimAmount = 0.55f;
			dialog.getWindow().setAttributes(params);
		}
	}
}