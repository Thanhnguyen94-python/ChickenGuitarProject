package app.chickenguitar.editor.action.transport;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.util.TGContext;

public class TGTransportCountDownAction extends TGActionBase {

	public static final String NAME = "action.transport.count-down";

	public TGTransportCountDownAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		MidiPlayer midiPlayer = MidiPlayer.getInstance(getContext());
		midiPlayer.getCountDown().setEnabled(!midiPlayer.getCountDown().isEnabled());
	}
}
