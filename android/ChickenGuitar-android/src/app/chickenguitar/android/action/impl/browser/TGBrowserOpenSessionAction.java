package app.chickenguitar.android.action.impl.browser;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionException;
import app.chickenguitar.action.TGActionManager;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.browser.TGBrowserCollection;
import app.chickenguitar.android.browser.TGBrowserManager;
import app.chickenguitar.android.browser.model.TGBrowserException;
import app.chickenguitar.util.TGContext;

public class TGBrowserOpenSessionAction extends TGActionBase{

	public static final String NAME = "action.browser.open-session";

	public static final String ATTRIBUTE_COLLECTION = TGBrowserCollection.class.getName();

	public TGBrowserOpenSessionAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(final TGActionContext context) {
		try {
			TGBrowserCollection collection = context.getAttribute(ATTRIBUTE_COLLECTION);
			TGBrowserManager tgBrowserManager = TGBrowserManager.getInstance(getContext());

			if( tgBrowserManager.getSession().getBrowser() != null ) {
				context.setAttribute(TGBrowserCloseAction.ATTRIBUTE_SESSION, tgBrowserManager.getSession());

				TGActionManager.getInstance(getContext()).execute(TGBrowserCloseAction.NAME, context);
			}

			tgBrowserManager.closeSession();
			if( collection != null ) {
				tgBrowserManager.openSession(collection);
			}
		} catch (TGBrowserException e) {
			throw new TGActionException(e);
		}
	}
}
