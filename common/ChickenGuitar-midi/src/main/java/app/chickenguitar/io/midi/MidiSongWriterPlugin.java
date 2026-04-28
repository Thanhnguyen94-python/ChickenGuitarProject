package app.chickenguitar.io.midi;

import app.chickenguitar.io.base.TGSongWriter;
import app.chickenguitar.io.plugin.TGSongWriterPlugin;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.plugin.TGPluginException;

public class MidiSongWriterPlugin extends TGSongWriterPlugin {

	public MidiSongWriterPlugin() {
		super();
	}

	public String getModuleId(){
		return MidiPlugin.MODULE_ID;
	}

	protected TGSongWriter createOutputStream(TGContext context) throws TGPluginException {
		return new MidiSongWriter();
	}
}
