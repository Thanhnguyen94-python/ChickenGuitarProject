package app.chickenguitar.android.view.dialog.message;

import android.annotation.SuppressLint;
import androidx.appcompat.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;

import app.chickenguitar.android.R;
import app.chickenguitar.android.view.dialog.fragment.TGDialogFragment;

public class TGMessageDialog extends TGDialogFragment {

	public TGMessageDialog() {
		super();
	}
	@SuppressLint("InflateParams")
	public Dialog onCreateDialog() {
		String title = this.getAttribute(TGMessageDialogController.ATTRIBUTE_TITLE);
		String message = this.getAttribute(TGMessageDialogController.ATTRIBUTE_MESSAGE);
		androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(getActivity(), R.style.MyCustomAlertDialogTheme);
		builder.setTitle(title);
		builder.setMessage(message);
		builder.setPositiveButton(R.string.global_button_ok, new DialogInterface.OnClickListener() {
			public void onClick(DialogInterface dialog, int id) {
				dialog.dismiss();
			}
		});
		androidx.appcompat.app.AlertDialog dialog = builder.create();
		// 3. Thiết lập nền trong suốt để bo góc (như bạn mong muốn)
//		if (dialog.getWindow() != null) {
//			dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
//		}
		// 4. QUAN TRỌNG: Phải return dialog này
		return dialog;
	}

}
