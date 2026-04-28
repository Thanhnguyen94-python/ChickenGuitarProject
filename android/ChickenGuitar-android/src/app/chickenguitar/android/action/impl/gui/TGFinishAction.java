package app.chickenguitar.android.action.impl.gui;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.util.TGContext;

public class TGFinishAction extends TGActionBase{

	public static final String NAME = "action.gui.finish";

	public static final String ATTRIBUTE_ACTIVITY = TGActivity.class.getName();

	public TGFinishAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(final TGActionContext context) {
		TGActivity tgActivity = (TGActivity) context.getAttribute(ATTRIBUTE_ACTIVITY);
		tgActivity.finish();
	}
}
