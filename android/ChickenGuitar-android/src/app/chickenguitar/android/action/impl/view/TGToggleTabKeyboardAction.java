package app.chickenguitar.android.action.impl.view;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.view.keyboard.TGTabKeyboardController;
import app.chickenguitar.util.TGContext;

public class TGToggleTabKeyboardAction extends TGActionBase{

	public static final String NAME = "action.view.toogle-tab-keyboard";

	public TGToggleTabKeyboardAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context) {
		TGTabKeyboardController.getInstance(getContext()).toggleVisibility();
	}
}
