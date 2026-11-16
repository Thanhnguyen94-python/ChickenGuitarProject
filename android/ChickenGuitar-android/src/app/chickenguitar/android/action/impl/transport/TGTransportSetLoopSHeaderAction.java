package app.chickenguitar.android.action.impl.transport;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.transport.TGTransport;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.player.base.MidiPlayerMode;
import app.chickenguitar.util.TGContext;

/**
 * Dat DAU doan lap tai o nhip dang nhin (nut "A" cua ban dieu khien Phat).
 *
 * <p>T31 doi hai thu so voi ban cu:
 * <ul>
 * <li>Lay o nhip tu {@link TGTransport#getFocusMeasureNumber()} chu khong lay
 *     thang tu con tro. Dang phat thi con tro khong chay theo nhac, nen ban cu
 *     luon dat doan lap sai cho khi bam giua luc dang nghe.
 * <li>Dat mot dau la TU BAT vong lap, xoa het hai dau la tu tat. Truoc day phai
 *     vao hop thoai tick them o "Lap" moi an - dat dau xong ma khong lap gi la
 *     dung loai that bai cam.
 * </ul>
 */
public class TGTransportSetLoopSHeaderAction extends TGActionBase {

	public static final String NAME = "action.transport.set-loop-start";

	public TGTransportSetLoopSHeaderAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		MidiPlayerMode pm = MidiPlayer.getInstance(getContext()).getMode();
		int focus = TGTransport.getInstance(getContext()).getFocusMeasureNumber();
		int measureNb = (pm.getLoopSHeader() != focus ? focus : -1);
		pm.setLoopSHeader(measureNb);

		// if loop end would now be before loop start, set it to loop start
		if (pm.getLoopEHeader() != -1 && pm.getLoopSHeader() != -1 && pm.getLoopEHeader() < measureNb) {
			pm.setLoopEHeader(measureNb);
		}
		TGTransportLoopUtil.armAndReapply(getContext(), pm);
	}
}
