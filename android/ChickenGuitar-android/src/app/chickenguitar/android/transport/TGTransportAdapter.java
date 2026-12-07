package app.chickenguitar.android.transport;

import app.chickenguitar.android.action.impl.transport.TGTransportLoadSettingsAction;
import app.chickenguitar.editor.TGEditorManager;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.player.base.MidiPlayerException;
import app.chickenguitar.player.impl.sequencer.MidiSequencerProviderImpl;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.TGException;
import app.chickenguitar.util.error.TGErrorManager;
import app.chickenguitar.util.singleton.TGSingletonFactory;
import app.chickenguitar.util.singleton.TGSingletonUtil;

public class TGTransportAdapter {

	private TGContext context;

	private TGTransportAdapter(TGContext context) {
		this.context = context;
	}

	public static void initialize(TGContext context) {
		getInstance(context).initialize();
	}

	public void initialize() {
		try {
			MidiPlayer midiPlayer = MidiPlayer.getInstance(this.context);
			midiPlayer.addListener(new TGTransportListener(this.context));
			midiPlayer.addSequencerProvider(new MidiSequencerProviderImpl(this.context), true);

			this.appendListeners();
			this.callLoadSettings();
		} catch (MidiPlayerException e) {
			TGErrorManager.getInstance(this.context).handleError(e);
		}
	}

	public void callLoadSettings() {
		TGActionProcessor tgActionProcessor = new TGActionProcessor(this.context, TGTransportLoadSettingsAction.NAME);
		tgActionProcessor.process();
	}

	public void appendListeners() {
		TGEditorManager.getInstance(this.context).addDestroyListener(new TGTransportDestroyListener(this));
	}

	public void destroy() {
		MidiPlayer.getInstance(this.context).close();
	}

	public void playBeat( final TGBeat beat ) {
		TGEditorManager.getInstance(this.context).asyncRunLocked(new Runnable() {
			public void run() throws TGException {
				MidiPlayer midiPlayer = MidiPlayer.getInstance(TGTransportAdapter.this.context);
				if(!midiPlayer.isRunning() ){
					midiPlayer.playBeat(beat);
				}
			}
		});
	}

	public void loadSettings() {
		TGTransportProperties tgTransportProperties = new TGTransportProperties(this.context);
		tgTransportProperties.load();

		String outputPortKey = tgTransportProperties.getMidiOutputPort();
		MidiPlayer.getInstance(this.context).openOutputPort(outputPortKey, (outputPortKey == null));
		// TAM THOI (T100) - go sau khi do xong
		try { MidiPlayer cgP = MidiPlayer.getInstance(this.context); android.util.Log.i("CGMETRO", "loadSettings xong | outputPort=" + (cgP.getOutputPort() != null) + " | routerIds=" + cgP.getChannelRouter().getMidiChannelIds()); } catch (Throwable cgT) { android.util.Log.i("CGMETRO", "loadSettings xong | unknown"); }
	}

	public static TGTransportAdapter getInstance(TGContext context) {
		return TGSingletonUtil.getInstance(context, TGTransportAdapter.class.getName(), new TGSingletonFactory<TGTransportAdapter>() {
			public TGTransportAdapter createInstance(TGContext context) {
				return new TGTransportAdapter(context);
			}
		});
	}
}
