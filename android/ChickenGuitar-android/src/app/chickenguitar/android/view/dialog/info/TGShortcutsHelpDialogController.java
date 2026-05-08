package app.chickenguitar.android.view.dialog.info;

//import android.app.AlertDialog;
;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;

import androidx.appcompat.app.AlertDialog;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;

public class TGShortcutsHelpDialogController implements TGDialogController {

	@Override
	public void showDialog(TGActivity activity, TGDialogContext context) {
		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_shortcuts_help_dialog, null);

		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view);
		builder.setOnDismissListener(dialog -> activity.resetDialogState());
		AlertDialog dialog = builder.create();

		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		// Xử lý nút Close
		Button closeButton = view.findViewById(R.id.btn_close);
		closeButton.setOnClickListener(v -> {
			activity.resetDialogState();
			dialog.dismiss();
		});

		dialog.show();

		// Dim amount
		if (dialog.getWindow() != null) {
			WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
			params.dimAmount = 0.75f;
			dialog.getWindow().setAttributes(params);
		}
	}
}