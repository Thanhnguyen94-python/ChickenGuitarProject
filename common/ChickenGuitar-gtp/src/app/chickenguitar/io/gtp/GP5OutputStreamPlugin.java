package app.chickenguitar.io.gtp;

import app.chickenguitar.io.base.TGSongWriter;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.plugin.TGPluginException;

public class GP5OutputStreamPlugin extends GTPOutputStreamPlugin{

	public GP5OutputStreamPlugin() {
		super();
	}

	protected TGSongWriter createOutputStream(TGContext context) throws TGPluginException {
		return new GP5OutputStream(GTPSettingsManager.getInstance(context).getSettings());
	}
}
