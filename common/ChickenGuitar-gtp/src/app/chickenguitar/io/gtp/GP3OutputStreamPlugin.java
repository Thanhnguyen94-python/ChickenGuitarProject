package app.chickenguitar.io.gtp;

import app.chickenguitar.io.base.TGSongWriter;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.plugin.TGPluginException;

public class GP3OutputStreamPlugin extends GTPOutputStreamPlugin{

	public GP3OutputStreamPlugin() {
		super();
	}

	protected TGSongWriter createOutputStream(TGContext context) throws TGPluginException {
		return new GP3OutputStream(GTPSettingsManager.getInstance(context).getSettings());
	}
}
