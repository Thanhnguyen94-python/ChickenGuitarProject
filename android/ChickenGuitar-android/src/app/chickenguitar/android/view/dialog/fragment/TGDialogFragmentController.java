package app.chickenguitar.android.view.dialog.fragment;

import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.application.TGApplicationUtil;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.util.TGContext;

public abstract class TGDialogFragmentController<T extends TGDialogFragment> implements TGDialogController {

	public abstract T createNewInstance();

	public void showDialog(TGActivity activity, TGDialogContext context) {
		TGDialogFragment dialog = this.createNewInstance();
		TGContext tgContext = TGApplicationUtil.findContext(activity);
		tgContext.setAttribute(dialog.getDialogContextKey(), context);

		dialog.show(activity.getSupportFragmentManager(), "NoticeDialogFragment");
	}
}
