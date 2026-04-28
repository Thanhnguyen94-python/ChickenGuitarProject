package app.chickenguitar.android.action.impl.browser;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.browser.model.TGBrowserElement;
import app.chickenguitar.android.browser.model.TGBrowserSession;
import app.chickenguitar.util.TGContext;

public class TGBrowserCdElementAction extends TGActionBase{

	public static final String NAME = "action.browser.cd-element";

	public static final String ATTRIBUTE_SESSION = TGBrowserSession.class.getName();
	public static final String ATTRIBUTE_ELEMENT = TGBrowserElement.class.getName();

	public TGBrowserCdElementAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(final TGActionContext context) {
		TGBrowserSession tgBrowserSession = context.getAttribute(ATTRIBUTE_SESSION);
		if( tgBrowserSession.getBrowser() != null ) {
			TGBrowserElement tgBrowserElement = context.getAttribute(ATTRIBUTE_ELEMENT);
			tgBrowserSession.getBrowser().cdElement(new TGBrowserActionCallBack<Object>(this, context) {
				public void onActionSuccess(TGActionContext context, Object successData) {
					// nothing to do
				}
			}, tgBrowserElement);
		}
	}
}
