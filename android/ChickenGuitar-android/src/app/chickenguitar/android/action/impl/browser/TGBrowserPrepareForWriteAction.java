package app.chickenguitar.android.action.impl.browser;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.browser.model.TGBrowserSession;
import app.chickenguitar.util.TGContext;

public class TGBrowserPrepareForWriteAction extends TGActionBase{

	public static final String NAME = "action.browser.prepare-for-write";

	public static final String ATTRIBUTE_SESSION = TGBrowserSession.class.getName();

	public TGBrowserPrepareForWriteAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(final TGActionContext tgActionContext) {
		TGBrowserSession tgBrowserSession = tgActionContext.getAttribute(ATTRIBUTE_SESSION);
		tgBrowserSession.setSessionType(TGBrowserSession.WRITE_MODE);
	}
}
