package app.chickenguitar.android.action.impl.transport;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.transport.TGTransport;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.player.base.MidiPlayerMode;
import app.chickenguitar.util.TGContext;

/** Dat CUOI doan lap tai o nhip dang nhin - xem {@link TGTransportSetLoopSHeaderAction}. */
public class TGTransportSetLoopEHeaderAction extends TGActionBase {

	public static final String NAME = "action.transport.set-loop-end";

	public TGTransportSetLoopEHeaderAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		MidiPlayerMode pm = MidiPlayer.getInstance(getContext()).getMode();
		int focus = TGTransport.getInstance(getContext()).getFocusMeasureNumber();
		int measureNb = (pm.getLoopEHeader() != focus ? focus : -1);
		pm.setLoopEHeader(measureNb);

		// if loop start would now be behind loop end, set it to loop end
		if (pm.getLoopSHeader() != -1 && pm.getLoopEHeader() != -1 && pm.getLoopSHeader() > measureNb) {
			pm.setLoopSHeader(measureNb);
		}
		TGTransportLoopUtil.armAndReapply(getContext(), pm);
	}
}
