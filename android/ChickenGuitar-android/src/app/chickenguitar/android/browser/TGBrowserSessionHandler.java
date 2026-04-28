package app.chickenguitar.android.browser;

import app.chickenguitar.android.action.impl.browser.TGBrowserLoadSessionAction;
import app.chickenguitar.android.browser.model.TGBrowser;
import app.chickenguitar.android.browser.model.TGBrowserFactoryHandler;
import app.chickenguitar.android.browser.model.TGBrowserSession;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.error.TGErrorManager;

public class TGBrowserSessionHandler implements TGBrowserFactoryHandler {

	private TGContext context;
	private TGBrowserSession session;
	private TGBrowserCollection collection;

	public TGBrowserSessionHandler(TGContext context, TGBrowserSession session, TGBrowserCollection collection) {
		this.context = context;
		this.session = session;
		this.collection = collection;
	}

	@Override
	public void onCreateBrowser(TGBrowser browser) {
		TGActionProcessor tgActionProcessor = new TGActionProcessor(this.context, TGBrowserLoadSessionAction.NAME);
		tgActionProcessor.setAttribute(TGBrowserLoadSessionAction.ATTRIBUTE_SESSION, this.session);
		tgActionProcessor.setAttribute(TGBrowserLoadSessionAction.ATTRIBUTE_COLLECTION, this.collection);
		tgActionProcessor.setAttribute(TGBrowserLoadSessionAction.ATTRIBUTE_BROWSER, browser);
		tgActionProcessor.process();
	}

	@Override
	public void handleError(Throwable throwable) {
		TGErrorManager.getInstance(this.context).handleError(throwable);
	}
}
