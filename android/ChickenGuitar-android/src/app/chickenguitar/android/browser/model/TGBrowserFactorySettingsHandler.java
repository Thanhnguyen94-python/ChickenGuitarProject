package app.chickenguitar.android.browser.model;

import app.chickenguitar.util.error.TGErrorHandler;

public interface TGBrowserFactorySettingsHandler extends TGErrorHandler {

	void onCreateSettings(TGBrowserSettings settings);
}
