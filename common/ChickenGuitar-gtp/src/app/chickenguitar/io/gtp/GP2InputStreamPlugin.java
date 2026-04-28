package app.chickenguitar.io.gtp;

import app.chickenguitar.io.base.TGFileFormatDetector;
import app.chickenguitar.io.base.TGSongReader;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.plugin.TGPluginException;

public class GP2InputStreamPlugin extends GTPInputStreamPlugin {

	public GP2InputStreamPlugin() {
		super();
	}

	protected TGSongReader createInputStream(TGContext context) throws TGPluginException {
		return new GP2InputStream(GTPSettingsManager.getInstance(context).getSettings());
	}

	public TGFileFormatDetector createFileFormatDetector(TGContext context) throws TGPluginException {
		return new GTPFileFormatDetector(GP2InputStream.SUPPORTED_VERSIONS);
	}
}
