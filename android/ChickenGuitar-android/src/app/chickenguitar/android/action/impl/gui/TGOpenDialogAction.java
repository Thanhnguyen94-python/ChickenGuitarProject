package app.chickenguitar.android.action.impl.gui;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.util.TGContext;

import java.util.Iterator;
import java.util.Map;

public class TGOpenDialogAction extends TGActionBase{

	public static final String NAME = "action.gui.open-dialog";

	public static final String ATTRIBUTE_DIALOG_ACTIVITY = TGActivity.class.getName();
	public static final String ATTRIBUTE_DIALOG_CONTROLLER = TGDialogController.class.getName();

	public TGOpenDialogAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(final TGActionContext context) {
		TGActivity activity = context.getAttribute(ATTRIBUTE_DIALOG_ACTIVITY);
		TGDialogController tgDialogController = (TGDialogController)context.getAttribute(ATTRIBUTE_DIALOG_CONTROLLER);
		tgDialogController.showDialog(activity, createDialogContext(context));
	}

	protected TGDialogContext createDialogContext(TGActionContext context) {
		TGDialogContext tgDialogContext = new TGDialogContext();

		Iterator<Map.Entry<String, Object>> it = context.getAttributes().entrySet().iterator();
		while( it.hasNext() ) {
			Map.Entry<String, Object> entry = it.next();
			tgDialogContext.setAttribute(entry.getKey(), entry.getValue());
		}

		return tgDialogContext;
	}
}
