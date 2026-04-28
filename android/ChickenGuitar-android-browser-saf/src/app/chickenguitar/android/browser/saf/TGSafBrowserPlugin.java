package app.chickenguitar.android.browser.saf;

import app.chickenguitar.android.browser.model.TGBrowserFactory;
import app.chickenguitar.android.browser.plugin.TGBrowserPlugin;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.plugin.TGPluginException;

public class TGSafBrowserPlugin extends TGBrowserPlugin {

	public static final String MODULE_ID = "chickenguitar-android-browser-saf";

	public TGSafBrowserPlugin() {
		super();
	}

	public void connect(TGContext context) throws TGPluginException {
		if( android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP ) {
			super.connect(context);
		}
	}

	public void disconnect(TGContext context) throws TGPluginException {
		if( android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP ) {
			super.disconnect(context);
		}
	}

	public TGBrowserFactory getFactory(TGContext context) {
		return new TGSafBrowserFactory(context);
	}

	public String getModuleId() {
		return MODULE_ID;
	}
}
