package app.chickenguitar.io.gtp;

import app.chickenguitar.io.plugin.TGSongWriterPlugin;

public abstract class GTPOutputStreamPlugin extends TGSongWriterPlugin{

	public GTPOutputStreamPlugin(){
		super();
	}

	public String getModuleId(){
		return GTPPlugin.MODULE_ID;
	}
}
