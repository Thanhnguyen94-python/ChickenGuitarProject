package app.chickenguitar.android.action.impl.gui;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionManager;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.util.TGContext;

public class TGBackAction extends TGActionBase{

	public static final String NAME = "action.gui.go-back";

	public static final String ATTRIBUTE_ACTIVITY = TGActivity.class.getName();

	public TGBackAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(final TGActionContext context) {
		TGActivity tgActivity = (TGActivity) context.getAttribute(ATTRIBUTE_ACTIVITY);
		if(!tgActivity.getNavigationManager().callOpenPreviousFragment()) {
			new Thread(new Runnable() {
				public void run() {
					TGActionManager tgActionManager = TGActionManager.getInstance(getContext());
					tgActionManager.execute(TGExitAction.NAME, context);
				}
			}).start();
		}
	}
}
