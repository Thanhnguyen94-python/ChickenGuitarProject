package app.chickenguitar.android.browser.model;

import app.chickenguitar.util.error.TGErrorHandler;

public interface TGBrowserFactoryHandler extends TGErrorHandler {

	void onCreateBrowser(TGBrowser browser);
}
