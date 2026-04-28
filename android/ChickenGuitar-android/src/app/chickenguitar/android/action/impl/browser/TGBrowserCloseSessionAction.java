package app.chickenguitar.android.action.impl.browser;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionException;
import app.chickenguitar.action.TGActionManager;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.browser.TGBrowserManager;
import app.chickenguitar.android.browser.model.TGBrowserException;
import app.chickenguitar.util.TGContext;

public class TGBrowserCloseSessionAction extends TGActionBase{

	public static final String NAME = "action.browser.close-session";

	public TGBrowserCloseSessionAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(final TGActionContext context) {
		try {
			TGBrowserManager tgBrowserManager = TGBrowserManager.getInstance(getContext());

			if( tgBrowserManager.getSession().getBrowser() != null ) {
				context.setAttribute(TGBrowserCloseAction.ATTRIBUTE_SESSION, tgBrowserManager.getSession());

				TGActionManager.getInstance(getContext()).execute(TGBrowserCloseAction.NAME, context);
			}

			tgBrowserManager.closeSession();
		} catch (TGBrowserException e) {
			throw new TGActionException(e);
		}
	}
}
