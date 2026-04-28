package app.chickenguitar.io.tg.v10;

import app.chickenguitar.io.base.TGSongWriter;
import app.chickenguitar.io.tg.TGAbstractSongWriterPlugin;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.plugin.TGPluginException;

public class TGSongWriterPluginImpl extends TGAbstractSongWriterPlugin{

	protected TGSongWriter createOutputStream(TGContext context) throws TGPluginException {
		return new TGSongWriterImpl();
	}
}
