package app.chickenguitar.io.midi;

import app.chickenguitar.io.base.TGFileFormatDetector;
import app.chickenguitar.io.base.TGSongReader;
import app.chickenguitar.io.plugin.TGSongReaderPlugin;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.plugin.TGPluginException;

public class MidiSongReaderPlugin extends TGSongReaderPlugin {

	public MidiSongReaderPlugin() {
		super(false);
	}

	public String getModuleId(){
		return MidiPlugin.MODULE_ID;
	}

	protected TGSongReader createInputStream(TGContext context) throws TGPluginException {
		return new MidiSongReader(context);
	}

	protected TGFileFormatDetector createFileFormatDetector(TGContext context) throws TGPluginException {
		return null;
	}
}
