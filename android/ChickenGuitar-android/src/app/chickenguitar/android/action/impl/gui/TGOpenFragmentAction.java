package app.chickenguitar.android.action.impl.gui;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.fragment.TGFragmentController;
import app.chickenguitar.util.TGContext;

public class TGOpenFragmentAction extends TGActionBase{

	public static final String NAME = "action.gui.open-fragment";

	public static final String ATTRIBUTE_ACTIVITY = TGActivity.class.getName();
	public static final String ATTRIBUTE_CONTROLLER = TGFragmentController.class.getName();
	public static final String ATTRIBUTE_TAG_ID = "tagId";

	public TGOpenFragmentAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(final TGActionContext context) {
		String tagId = context.getAttribute(ATTRIBUTE_TAG_ID);
		TGFragmentController<?> tgFragmentController = context.getAttribute(ATTRIBUTE_CONTROLLER);

		TGActivity tgActivity = (TGActivity) context.getAttribute(ATTRIBUTE_ACTIVITY);
		tgActivity.getNavigationManager().processLoadFragment(tgFragmentController, tagId);
	}
}
