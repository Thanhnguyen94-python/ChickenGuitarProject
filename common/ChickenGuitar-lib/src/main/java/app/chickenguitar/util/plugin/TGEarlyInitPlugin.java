package app.chickenguitar.util.plugin;

import app.chickenguitar.util.TGContext;

public interface TGEarlyInitPlugin extends TGPlugin {

	// called just after TGApplication creation, before UI is initialized
	void earlyInit(TGContext context) throws TGPluginException;

}
