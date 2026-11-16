package app.chickenguitar.android.action.impl.transport;

import app.chickenguitar.android.transport.TGTransport;
import app.chickenguitar.player.base.MidiPlayerMode;
import app.chickenguitar.util.TGContext;

/**
 * Hai nua cua mot viec: dat xong dau doan lap thi phai BAT vong lap len va phai
 * ap vao chuoi MIDI dang chay. Dat o day de hai action dau/cuoi dung chung mot
 * ban, khong phai hai ban giong nhau tach doi.
 */
public final class TGTransportLoopUtil {

	private TGTransportLoopUtil() {
	}

	/**
	 * Co it nhat mot dau -> bat lap. Xoa het ca hai -> tat lap.
	 *
	 * <p>Engine hieu {@code -1} o dau cuoi la "lap toi het bai" va {@code -1} o
	 * dau dau la "lap tu dau bai", nen dat MOT dau da du de lap duoc.
	 */
	public static void armAndReapply(TGContext context, MidiPlayerMode pm) {
		pm.setLoop(pm.getLoopSHeader() > 0 || pm.getLoopEHeader() > 0);
		TGTransport.getInstance(context).reapplyPlayerMode();
	}
}
