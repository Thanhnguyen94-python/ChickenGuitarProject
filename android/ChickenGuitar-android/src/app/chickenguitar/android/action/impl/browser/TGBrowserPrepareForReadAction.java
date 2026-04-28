package app.chickenguitar.android.action.impl.browser;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.browser.model.TGBrowserSession;
import app.chickenguitar.util.TGContext;

public class TGBrowserPrepareForReadAction extends TGActionBase{

	public static final String NAME = "action.browser.prepare-for-read";

	public static final String ATTRIBUTE_SESSION = TGBrowserSession.class.getName();

	public TGBrowserPrepareForReadAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(final TGActionContext tgActionContext) {
		TGBrowserSession tgBrowserSession = tgActionContext.getAttribute(ATTRIBUTE_SESSION);
		tgBrowserSession.setSessionType(TGBrowserSession.READ_MODE);
	}
}
