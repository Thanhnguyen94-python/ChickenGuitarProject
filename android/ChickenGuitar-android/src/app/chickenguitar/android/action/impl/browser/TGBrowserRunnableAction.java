package app.chickenguitar.android.action.impl.browser;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.util.TGContext;

public class TGBrowserRunnableAction extends TGActionBase {

	public static final String NAME = "action.util.runnable";

	public static final String ATTRIBUTE_RUNNABLE = Runnable.class.getName();

	public TGBrowserRunnableAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context) {
		Runnable runnable = context.getAttribute(ATTRIBUTE_RUNNABLE);
		runnable.run();
	}
}