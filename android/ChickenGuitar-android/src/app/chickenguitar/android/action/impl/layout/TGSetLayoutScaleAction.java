package app.chickenguitar.android.action.impl.layout;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.util.TGContext;

public class TGSetLayoutScaleAction extends TGActionBase{

	public static final String NAME = "action.view.layout-set-scale";

	public static final String ATTRIBUTE_SCALE = "scale";

	public TGSetLayoutScaleAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context) {
		Float scale = ((Float) context.getAttribute(ATTRIBUTE_SCALE));

		TGSongViewController.getInstance(getContext()).scale(scale.floatValue());
	}
}
