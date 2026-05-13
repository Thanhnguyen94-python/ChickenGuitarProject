package app.chickenguitar.android.view.dialog.info;

import android.graphics.Color;
import android.graphics.Point;
import android.graphics.drawable.ColorDrawable;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;

import androidx.appcompat.app.AlertDialog;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.util.TGDialogUIUtils;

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

		// Handle close button
		Button closeButton = view.findViewById(R.id.btn_close);
		closeButton.setOnClickListener(v -> {
			activity.resetDialogState();
			dialog.dismiss();
		});

		dialog.show();

		// điều chỉnh kích thước dialog
		TGDialogUIUtils.applyStandardSize(activity, dialog);
	}
}