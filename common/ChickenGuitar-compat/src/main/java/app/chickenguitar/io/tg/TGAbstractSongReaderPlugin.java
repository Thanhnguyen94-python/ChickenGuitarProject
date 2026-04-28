package app.chickenguitar.io.tg;

import app.chickenguitar.io.plugin.TGSongReaderPlugin;

public abstract class TGAbstractSongReaderPlugin extends TGSongReaderPlugin {

	public TGAbstractSongReaderPlugin() {
		super(false);
	}

	public String getModuleId(){
		return TGCompatPlugin.MODULE_ID;
	}
}
