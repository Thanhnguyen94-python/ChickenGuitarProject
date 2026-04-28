package app.chickenguitar.io.plugin;

import app.chickenguitar.io.base.TGFileFormatManager;
import app.chickenguitar.io.base.TGSongWriter;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.plugin.TGPlugin;
import app.chickenguitar.util.plugin.TGPluginException;

public abstract class TGSongWriterPlugin implements TGPlugin{

	private TGSongWriter stream;

	protected abstract TGSongWriter createOutputStream(TGContext context) throws TGPluginException ;

	public void connect(TGContext context) throws TGPluginException {
		try {
			TGFileFormatManager fileFormatManager = TGFileFormatManager.getInstance(context);

			if( this.stream == null ) {
				this.stream = createOutputStream(context);
				fileFormatManager.addWriter(this.stream);
			}
		} catch (Throwable throwable) {
			throw new TGPluginException(throwable.getMessage(),throwable);
		}
	}

	public void disconnect(TGContext context) throws TGPluginException {
		try {
			TGFileFormatManager fileFormatManager = TGFileFormatManager.getInstance(context);

			if( this.stream != null ) {
				fileFormatManager.removeWriter(this.stream);
				this.stream = null;
			}
		} catch (Throwable throwable) {
			throw new TGPluginException(throwable.getMessage(),throwable);
		}
	}
}
