package app.chickenguitar.android.action.impl.layout;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.graphics.control.TGLayout;
import app.chickenguitar.util.TGContext;

/**
 * Bat/tat che do cuon lien tuc khi phat nhac (co TGLayout.CONTINUOUS_SCROLL).
 *
 * Co nay KHONG doi hinh dang ban nhac - khong them bot dong, khong doi be rong
 * o nhip - no chi doi cach TGSongView tinh gia tri cuon luc dang phat. Vi vay
 * action nay chi lat bit, KHONG goi updateSong(). Giong
 * TGToggleHighlightPlayedBeatAction, va khac han hai action hop am (nhung cai
 * do phai dung lai bo cuc nen moi goi updateSong()).
 *
 * Nguoi dung chon ngang/doc bang nut doi bo cuc san co tren thanh cong cu:
 *   - bo cuc ngang -> ghim truc X, ban nhac troi sang trai kieu may nhac chu
 *   - bo cuc doc   -> ghim truc Y, ca trang troi len, dong dang phat o giua
 */
public class TGSetContinuousScrollEnabledAction extends TGActionBase {

	public static final String NAME = "action.view.layout-set-continuous-scroll-enabled";

	public TGSetContinuousScrollEnabledAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context) {
		TGLayout tgLayout = TGSongViewController.getInstance(getContext()).getLayout();
		tgLayout.setStyle((tgLayout.getStyle() ^ TGLayout.CONTINUOUS_SCROLL));
	}
}
