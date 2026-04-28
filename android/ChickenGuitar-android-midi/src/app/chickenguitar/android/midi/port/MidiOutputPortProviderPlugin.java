package app.chickenguitar.android.midi.port;

import app.chickenguitar.player.base.MidiOutputPortProvider;
import app.chickenguitar.player.plugin.TGMidiOutputPortProviderPlugin;
import app.chickenguitar.util.TGContext;

public class MidiOutputPortProviderPlugin extends TGMidiOutputPortProviderPlugin{

	private static final String MODULE_ID = "chickenguitar-android-midi";

	protected MidiOutputPortProvider createProvider(TGContext context) {
		return new MidiOutputPortProviderImpl(context);
	}

	public String getModuleId() {
		return MODULE_ID;
	}
}
