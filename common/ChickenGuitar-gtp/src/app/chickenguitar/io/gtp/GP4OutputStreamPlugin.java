package app.chickenguitar.io.gtp;

import app.chickenguitar.io.base.TGSongWriter;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.plugin.TGPluginException;

public class GP4OutputStreamPlugin extends GTPOutputStreamPlugin{

	public GP4OutputStreamPlugin() {
		super();
	}

	protected TGSongWriter createOutputStream(TGContext context) throws TGPluginException {
		return new GP4OutputStream(GTPSettingsManager.getInstance(context).getSettings());
	}
}
