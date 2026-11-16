package app.chickenguitar.android.action.listener.mode;

import java.util.ArrayList;
import java.util.List;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionException;
import app.chickenguitar.action.TGActionInterceptor;
import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.util.TGContext;

/**
 * Cua chan cuoi cung cho che do (T24): lenh nao SUA BAN NHAC thi chi chay duoc o
 * che do Soan.
 *
 * <p>Vi sao chan o tang lenh chu khong chan o tung cu chi: moi duong vao viec sua
 * - cu chi cham, vong chon not, ban phim so, nut tren thanh cong cu, muc trong
 * bang chon, hop thoai - deu di qua {@code TGActionManager.execute}. Chan o day
 * la chan duoc het, ke ca duong nao sau nay moi them ma nguoi viet quen hoi che
 * do. Cac cu chi VAN hoi {@link TGModeManager} truoc (de dung som, khong ve not
 * mo roi moi bi tu choi), nhung cho nay la cho khong the di vong.
 *
 * <p>Danh sach lenh bi chan khong viet tay: {@code TGActionInstaller} tu dua vao
 * day moi lenh co co "sua tai lieu" trong {@code TGActionConfigMap} - cung cai
 * co sinh ra bo hoan tac. Lenh nao sua duoc ban nhac thi phai hoan tac duoc, nen
 * hai danh sach do la mot.
 */
public class TGModeEditGateInterceptor implements TGActionInterceptor {

	private TGContext context;
	private List<String> actionIds;

	public TGModeEditGateInterceptor(TGContext context) {
		this.context = context;
		this.actionIds = new ArrayList<String>();
	}

	public boolean containsActionId(String id) {
		return this.actionIds.contains(id);
	}

	public void addActionId(String id) {
		if(!this.actionIds.contains(id) ) {
			this.actionIds.add(id);
		}
	}

	public void removeActionId(String id) {
		this.actionIds.remove(id);
	}

	public boolean intercept(String id, TGActionContext context) throws TGActionException {
		if(!this.containsActionId(id) ) {
			return false;
		}
		TGModeManager manager = TGModeManager.getInstance(this.context);
		if( manager.canEdit() ) {
			return false;
		}
		// Khong chan im lang: chip che do nhap nhay len de nguoi dung thay ngay
		// thu dang chan ho.
		manager.notifyEditBlocked();
		return true;
	}
}
