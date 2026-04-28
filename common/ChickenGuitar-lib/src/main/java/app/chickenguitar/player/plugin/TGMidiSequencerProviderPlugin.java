package app.chickenguitar.player.plugin;

import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.player.base.MidiSequencerProvider;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.plugin.TGPlugin;
import app.chickenguitar.util.plugin.TGPluginException;

public abstract class TGMidiSequencerProviderPlugin implements TGPlugin{

	private MidiSequencerProvider provider;

	protected abstract MidiSequencerProvider createProvider(TGContext context) throws TGPluginException;

	public void connect(TGContext context) throws TGPluginException {
		try {
			if( this.provider == null ) {
				this.provider = createProvider(context);

				MidiPlayer.getInstance(context).addSequencerProvider(this.provider);
			}
		} catch (Throwable throwable) {
			throw new TGPluginException(throwable.getMessage(),throwable);
		}
	}

	public void disconnect(TGContext context) throws TGPluginException {
		try {
			if( this.provider != null ) {
				MidiPlayer.getInstance(context).removeSequencerProvider(this.provider);

				this.provider.closeAll();
				this.provider = null;
			}
		} catch (Throwable throwable) {
			throw new TGPluginException(throwable.getMessage(),throwable);
		}
	}
}
