package app.chickenguitar.editor.action.transport;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.player.base.MidiPlayerMode;
import app.chickenguitar.util.TGContext;

public class TGTransportModeAction extends TGActionBase {

	public static final String NAME = "action.transport.mode";

	public static final String ATTRIBUTE_PLAYER_MODE = "midiPlayerMode";

	public TGTransportModeAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		MidiPlayerMode mode = MidiPlayer.getInstance(getContext()).getMode();
		mode.copyFrom((MidiPlayerMode)context.getAttribute(ATTRIBUTE_PLAYER_MODE));
		mode.reset();
	}
}
