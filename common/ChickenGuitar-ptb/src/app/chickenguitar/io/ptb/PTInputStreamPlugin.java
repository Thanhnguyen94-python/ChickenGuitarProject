package app.chickenguitar.io.ptb;

import app.chickenguitar.io.base.TGFileFormatDetector;
import app.chickenguitar.io.base.TGSongReader;
import app.chickenguitar.io.plugin.TGSongReaderPlugin;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.plugin.TGPluginException;

public class PTInputStreamPlugin extends TGSongReaderPlugin{

	public static final String MODULE_ID = "chickenguitar-ptb";

	public PTInputStreamPlugin() {
		super(true);
	}

	protected TGSongReader createInputStream(TGContext context) {
		return new PTInputStream();
	}

	protected TGFileFormatDetector createFileFormatDetector(TGContext context) throws TGPluginException {
		return new PTFileFormatDetector();
	}

	public String getModuleId(){
		return MODULE_ID;
	}
}
