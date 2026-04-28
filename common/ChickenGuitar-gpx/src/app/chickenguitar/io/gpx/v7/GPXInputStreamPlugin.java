package app.chickenguitar.io.gpx.v7;

import app.chickenguitar.io.base.TGFileFormatDetector;
import app.chickenguitar.io.base.TGSongReader;
import app.chickenguitar.io.gpx.GPXPlugin;
import app.chickenguitar.io.plugin.TGSongReaderPlugin;
import app.chickenguitar.util.TGContext;

public class GPXInputStreamPlugin extends TGSongReaderPlugin{

	public GPXInputStreamPlugin() {
		super(true);
	}

	protected TGSongReader createInputStream(TGContext context) {
		return new GPXInputStream();
	}

	protected TGFileFormatDetector createFileFormatDetector(TGContext context) {
		return new GPXFileFormatDetector();
	}

	public String getModuleId() {
		return GPXPlugin.MODULE_ID;
	}
}
