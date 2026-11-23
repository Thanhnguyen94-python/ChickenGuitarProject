package app.chickenguitar.android.action.impl.dialog;

import java.util.Map;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.track.TGTrackStringCountSheetController;
import app.chickenguitar.util.TGContext;

/**
 * Mo hop thoai So dong cua be go (be go khong len day).
 *
 * Vi sao co lenh nay (T43): hop thoai da viet xong tu lau nhung KHONG CON
 * duong vao nao - cua cu la mot trong 10 trinh don cua Ngan keo, da thanh ma
 * chet (BAY 31). Nay cua vao la trang "Cai dat be" trong hop thoai Quan ly be.
 *
 * Vi sao KHONG dung {@code activity.openDialog(...)} nhu TGOpenTrackNameDialogAction:
 * {@code openDialog} dat {@code isDialogShowing = true} va TAT thanh cong cu,
 * roi cho {@code AlertDialog.setOnDismissListener} goi {@code resetDialogState()}
 * de bat lai. Ba hop thoai nay la TGModalFragment (mot TRANG thay cho ban nhac),
 * khong co dismiss listener nao - di duong do la thanh cong cu bi tat vinh vien
 * sau khi dong trang. Nen o day dung dung khuon cua TGOpenDialogAction: dung
 * TGDialogContext tu chinh TGActionContext roi goi showDialog.
 *
 * Loi thu hai cua cach nay: thuoc tinh ATTRIBUTE_TRACK do nguoi goi truyen vao
 * se di TOI hop thoai (cac fragment doc track tu dialog context). Neu khong
 * truyen gi thi van la be cua con tro, do TGActionContextFactoryImpl dien san.
 */
public class TGOpenTrackStringCountDialogAction extends TGActionBase {

	public static final String NAME = "action.open.trackstringcount.dialog";

	public TGOpenTrackStringCountDialogAction(TGContext context) {
		super(context, NAME);
	}

	@Override
	protected void processAction(TGActionContext context) {
		TGActivity activity = (TGActivity) getContext().getAttribute(TGActivity.class.getName());
		if( activity == null ) {
			return;
		}

		TGDialogContext dialogContext = new TGDialogContext();
		for(Map.Entry<String, Object> entry : context.getAttributes().entrySet()) {
			dialogContext.setAttribute(entry.getKey(), entry.getValue());
		}

		new TGTrackStringCountSheetController().showDialog(activity, dialogContext);
	}
}
