package app.chickenguitar.android.action.impl.layout;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.graphics.control.TGLayout;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.editor.TGEditorManager;

//public class TGSetTablatureEnabledAction extends TGActionBase{
//
//	public static final String NAME = "action.view.layout-set-tablature-enabled";
//
//	public TGSetTablatureEnabledAction(TGContext context) {
//		super(context, NAME);
//	}
//
//	protected void processAction(TGActionContext context) {
//		TGLayout tgLayout = TGSongViewController.getInstance(getContext()).getLayout();
//		tgLayout.setStyle((tgLayout.getStyle() ^ TGLayout.DISPLAY_TABLATURE));
//		if((tgLayout.getStyle() & TGLayout.DISPLAY_TABLATURE) == 0 && (tgLayout.getStyle() & TGLayout.DISPLAY_SCORE) == 0 ){
//			tgLayout.setStyle( ( tgLayout.getStyle() ^ TGLayout.DISPLAY_SCORE) );
//		}
//	}
//}

public class TGSetTablatureEnabledAction extends TGActionBase{

	public static final String NAME = "action.view.layout-set-tablature-enabled";

	public TGSetTablatureEnabledAction(TGContext context) {
		super(context, NAME);
	}

	@Override
	protected void processAction(TGActionContext context) {
		TGLayout tgLayout = TGSongViewController.getInstance(getContext()).getLayout();

		// 1. Chỉ thực hiện chuyển đổi trạng thái Bật/Tắt của Tablature
		tgLayout.setStyle((tgLayout.getStyle() ^ TGLayout.DISPLAY_TABLATURE));

		// 2. ĐÃ XÓA/COMMENT đoạn IF tự động bật Score.
		// Điều này ép hệ thống tôn trọng 100% quyết định Uncheck Tablature của bạn,
		// giúp Layout lập tức thu nhỏ về 0 và redraw khít lại y hệt Text/Lyric.
        /*
        if((tgLayout.getStyle() & TGLayout.DISPLAY_TABLATURE) == 0 && (tgLayout.getStyle() & TGLayout.DISPLAY_SCORE) == 0 ){
            tgLayout.setStyle( ( tgLayout.getStyle() ^ TGLayout.DISPLAY_SCORE) );
        }
        */

		// Thông báo cho hệ thống cập nhật layout và yêu cầu redraw
//		TGEditorManager.getInstance(getContext()).updateSong();
		TGEditorManager.getInstance(getContext()).redraw();
	}
}