package app.chickenguitar.util.plugin;

import app.chickenguitar.util.TGContext;

public interface TGPlugin {

	String getModuleId();

	void connect(TGContext context) throws TGPluginException;

	void disconnect(TGContext context) throws TGPluginException;
}