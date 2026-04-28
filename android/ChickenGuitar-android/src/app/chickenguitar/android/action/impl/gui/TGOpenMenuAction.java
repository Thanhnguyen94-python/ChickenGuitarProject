package app.chickenguitar.android.action.impl.gui;

import android.view.View;
import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.R;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.menu.controller.TGMenuContextualInflater;
import app.chickenguitar.android.menu.controller.TGMenuController;
import app.chickenguitar.util.TGContext;

public class TGOpenMenuAction extends TGActionBase{

	public static final String NAME = "action.gui.open-menu";

	public static final String ATTRIBUTE_MENU_ACTIVITY = TGActivity.class.getName();
	public static final String ATTRIBUTE_MENU_CONTROLLER = TGMenuController.class.getName();

	public TGOpenMenuAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(final TGActionContext context) {
		TGMenuController tgMenuController = context.getAttribute(ATTRIBUTE_MENU_CONTROLLER);
		TGMenuContextualInflater.getInstance(this.getContext()).setController(tgMenuController);

		TGActivity tgActivity = context.getAttribute(ATTRIBUTE_MENU_ACTIVITY);
		
		// Đảm bảo View gốc được đăng ký Context Menu trước khi mở
		View rootLayout = tgActivity.findViewById(R.id.root_layout);
		if (rootLayout != null) {
			tgActivity.registerForContextMenu(rootLayout);
			tgActivity.openContextMenu(rootLayout);
		}
	}
}
