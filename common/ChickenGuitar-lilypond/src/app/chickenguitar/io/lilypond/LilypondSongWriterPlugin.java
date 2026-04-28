package app.chickenguitar.io.lilypond;

import app.chickenguitar.io.base.TGSongWriter;
import app.chickenguitar.io.plugin.TGSongWriterPlugin;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.plugin.TGPluginException;

public class LilypondSongWriterPlugin extends TGSongWriterPlugin {

	public static final String MODULE_ID = "chickenguitar-lilypond";

	public LilypondSongWriterPlugin() {
		super();
	}

	public String getModuleId(){
		return MODULE_ID;
	}

	protected TGSongWriter createOutputStream(TGContext context) throws TGPluginException {
		return new LilypondSongWriter();
	}
}
