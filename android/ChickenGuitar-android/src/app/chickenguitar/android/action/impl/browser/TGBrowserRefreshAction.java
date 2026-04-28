package app.chickenguitar.android.action.impl.browser;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.browser.model.TGBrowserElement;
import app.chickenguitar.android.browser.model.TGBrowserSession;
import app.chickenguitar.util.TGContext;

import java.util.List;

public class TGBrowserRefreshAction extends TGActionBase{

	public static final String NAME = "action.browser.refresh";

	public static final String ATTRIBUTE_SESSION = TGBrowserSession.class.getName();

	public TGBrowserRefreshAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context) {
		final TGBrowserSession tgBrowserSession = context.getAttribute(ATTRIBUTE_SESSION);
		if( tgBrowserSession.getBrowser() != null ) {
			tgBrowserSession.getBrowser().listElements(new TGBrowserActionCallBack<List<TGBrowserElement>>(this, context) {
				public void onActionSuccess(TGActionContext context, List<TGBrowserElement> elements) {
					tgBrowserSession.setCurrentElements(elements);
				}
			});
		}
	}
}
