package app.chickenguitar.android.browser.plugin;

import app.chickenguitar.android.browser.TGBrowserManager;
import app.chickenguitar.android.browser.model.TGBrowserFactory;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.plugin.TGPlugin;
import app.chickenguitar.util.plugin.TGPluginException;

public abstract class TGBrowserPlugin implements TGPlugin{

	private TGBrowserFactory factory;

	protected abstract TGBrowserFactory getFactory(TGContext context) throws TGPluginException;

	public void connect(TGContext context) throws TGPluginException {
		try {
			if( this.factory == null ) {
				this.factory = getFactory(context);

				TGBrowserManager tgBrowserManager = TGBrowserManager.getInstance(context);
				tgBrowserManager.addFactory(this.factory);
			}
		} catch (Throwable throwable) {
			throw new TGPluginException(throwable.getMessage(),throwable);
		}
	}

	public void disconnect(TGContext context) throws TGPluginException {
		try {
			if( this.factory != null ) {
				TGBrowserManager tgBrowserManager = TGBrowserManager.getInstance(context);
				tgBrowserManager.removeFactory(this.factory);

				this.factory = null;
			}
		} catch (Throwable throwable) {
			throw new TGPluginException(throwable.getMessage(),throwable);
		}
	}
}
