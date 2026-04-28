package app.chickenguitar.io.plugin;

import app.chickenguitar.io.base.TGFileFormatManager;
import app.chickenguitar.io.base.TGSongExporter;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.plugin.TGPlugin;
import app.chickenguitar.util.plugin.TGPluginException;

public abstract class TGSongExporterPlugin implements TGPlugin{

	private TGSongExporter exporter;

	protected abstract TGSongExporter createExporter(TGContext context) throws TGPluginException;

	public void connect(TGContext context) throws TGPluginException {
		try {
			if( this.exporter == null ) {
				this.exporter = createExporter(context);

				TGFileFormatManager.getInstance(context).addExporter(this.exporter);
			}
		} catch (Throwable throwable) {
			throw new TGPluginException(throwable.getMessage(),throwable);
		}
	}

	public void disconnect(TGContext context) throws TGPluginException {
		try {
			if( this.exporter != null ) {
				TGFileFormatManager.getInstance(context).removeExporter(this.exporter);

				this.exporter = null;
			}
		} catch (Throwable throwable) {
			throw new TGPluginException(throwable.getMessage(),throwable);
		}
	}
}
