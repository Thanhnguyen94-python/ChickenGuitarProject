
package app.chickenguitar.android.view.dialog.info;

import android.view.LayoutInflater;
import android.view.View;
import androidx.appcompat.app.AlertDialog;
import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;

public class TGShortcutsHelpDialogController implements TGDialogController {
	private AlertDialog dialog;

	@Override
	public void showDialog(TGActivity activity, TGDialogContext context) {
		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_shortcuts_help_dialog, null);

		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setTitle(R.string.shortcuts_help_title);
		builder.setView(view);
		builder.setPositiveButton("Close", (dialog, which) -> activity.resetDialogState());
		builder.setOnDismissListener(dialog -> activity.resetDialogState());


		builder.setView(view);
		this.dialog = builder.create();
		this.dialog.show();
	}
}