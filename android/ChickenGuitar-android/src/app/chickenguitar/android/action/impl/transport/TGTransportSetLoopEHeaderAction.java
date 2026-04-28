package app.chickenguitar.android.action.impl.transport;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.player.base.MidiPlayerMode;
import app.chickenguitar.util.TGContext;

public class TGTransportSetLoopEHeaderAction extends TGActionBase {

	public static final String NAME = "action.transport.set-loop-end";

	public TGTransportSetLoopEHeaderAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		MidiPlayerMode pm = MidiPlayer.getInstance(getContext()).getMode();
		int caretNb =  TGSongViewController.getInstance(getContext()).getCaret().getMeasure().getNumber();
		int measureNb = pm.getLoopEHeader() != caretNb ? caretNb : -1;
		pm.setLoopEHeader(measureNb);

		// if loop start would now be behind loop end, set it to loop end
		if (pm.getLoopSHeader() != -1 && pm.getLoopEHeader() != -1 && pm.getLoopSHeader() > measureNb) {
			pm.setLoopSHeader(measureNb);
		}
	}
}
