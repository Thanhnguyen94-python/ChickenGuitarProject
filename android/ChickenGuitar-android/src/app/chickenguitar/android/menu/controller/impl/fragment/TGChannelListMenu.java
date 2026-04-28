package app.chickenguitar.android.menu.controller.impl.fragment;

import android.view.Menu;
import android.view.MenuInflater;

import app.chickenguitar.android.R;
import app.chickenguitar.android.action.TGActionProcessorListener;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.activity.TGActivityController;
import app.chickenguitar.android.menu.controller.TGMenuController;
import app.chickenguitar.editor.action.channel.TGAddNewChannelAction;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.singleton.TGSingletonFactory;
import app.chickenguitar.util.singleton.TGSingletonUtil;

public class TGChannelListMenu implements TGMenuController {

	private TGContext context;

	private TGChannelListMenu(TGContext context) {
		this.context = context;
	}

	public void inflate(Menu menu, MenuInflater inflater) {
		inflater.inflate(R.menu.menu_channel_list, menu);
		initializeItems(menu);
	}

	public void initializeItems(Menu menu) {
		menu.findItem(R.id.action_channel_list_add).setOnMenuItemClickListener(createActionProcessor(TGAddNewChannelAction.NAME));
	}

	public TGActionProcessorListener createActionProcessor(String actionId) {
		return new TGActionProcessorListener(getContext(), actionId);
	}

	public TGContext getContext() {
		return context;
	}

	public TGActivity getActivity() {
		return TGActivityController.getInstance(this.context).getActivity();
	}

	public static TGChannelListMenu getInstance(TGContext context) {
		return TGSingletonUtil.getInstance(context, TGChannelListMenu.class.getName(), new TGSingletonFactory<TGChannelListMenu>() {
			public TGChannelListMenu createInstance(TGContext context) {
				return new TGChannelListMenu(context);
			}
		});
	}
}
