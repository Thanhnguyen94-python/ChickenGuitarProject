package app.chickenguitar.io.tg;

import app.chickenguitar.io.plugin.TGSongWriterPlugin;

public abstract class TGAbstractSongWriterPlugin extends TGSongWriterPlugin {

	public TGAbstractSongWriterPlugin(){
		super();
	}

	public String getModuleId(){
		return TGCompatPlugin.MODULE_ID;
	}
}
