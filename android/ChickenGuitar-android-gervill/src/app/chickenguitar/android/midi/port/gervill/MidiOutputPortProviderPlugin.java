package app.chickenguitar.android.midi.port.gervill;

import javax.sound.ServiceProvider;

import app.chickenguitar.player.base.MidiOutputPortProvider;
import app.chickenguitar.player.plugin.TGMidiOutputPortProviderPlugin;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.plugin.TGPluginException;

public class MidiOutputPortProviderPlugin extends TGMidiOutputPortProviderPlugin {

	private static final String MODULE_ID = "chickenguitar-android-gervill-midi";

	public MidiOutputPortProviderPlugin() {
		super();
	}

	@Override
	public void connect(TGContext context) throws TGPluginException {
		ServiceProvider.setContext(context);

		super.connect(context);
	}

	@Override
	public void disconnect(TGContext context) throws TGPluginException {
		super.disconnect(context);

		ServiceProvider.setContext(null);
	}

	protected MidiOutputPortProvider createProvider(TGContext context) {
		return new MidiOutputPortProviderImpl(context);
	}

	public String getModuleId() {
		return MODULE_ID;
	}
}
