package app.chickenguitar.android.menu.controller.impl.fragment;

import android.view.Menu;
import android.view.MenuInflater;

import app.chickenguitar.android.R;
import app.chickenguitar.android.action.TGActionProcessorListener;
import app.chickenguitar.android.action.impl.browser.TGBrowserCdRootAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserCdUpAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserRefreshAction;
import app.chickenguitar.android.action.impl.gui.TGOpenDialogAction;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.activity.TGActivityController;
import app.chickenguitar.android.browser.TGBrowserManager;
import app.chickenguitar.android.browser.model.TGBrowserSession;
import app.chickenguitar.android.menu.controller.TGMenuController;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.dialog.browser.collection.TGBrowserCollectionsDialogController;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.singleton.TGSingletonFactory;
import app.chickenguitar.util.singleton.TGSingletonUtil;

public class TGBrowserMenu implements TGMenuController {

	private TGContext context;

	private TGBrowserMenu(TGContext context) {
		this.context = context;
	}

	public void inflate(Menu menu, MenuInflater inflater) {
		inflater.inflate(R.menu.menu_browser, menu);
		initializeItems(menu);
	}

	public void initializeItems(Menu menu) {
		menu.findItem(R.id.action_browser_settings).setOnMenuItemClickListener(createOpenDialogAction(new TGBrowserCollectionsDialogController()));
		menu.findItem(R.id.action_browser_root).setOnMenuItemClickListener(createBrowserAction(TGBrowserCdRootAction.NAME));
		menu.findItem(R.id.action_browser_back).setOnMenuItemClickListener(createBrowserAction(TGBrowserCdUpAction.NAME));
		menu.findItem(R.id.action_browser_refresh).setOnMenuItemClickListener(createBrowserAction(TGBrowserRefreshAction.NAME));
	}

	public TGActionProcessorListener createActionProcessor(String actionId) {
		return new TGActionProcessorListener(getContext(), actionId);
	}

	public TGActionProcessorListener createBrowserAction(String actionId) {
		TGBrowserSession tgBrowserSession = TGBrowserManager.getInstance(getContext()).getSession();
		TGActionProcessorListener tgActionProcessor = this.createActionProcessor(actionId);
		tgActionProcessor.setAttribute(TGBrowserSession.class.getName(), tgBrowserSession);
		return tgActionProcessor;
	}

	public TGActionProcessorListener createOpenDialogAction(TGDialogController controller) {
		TGActionProcessorListener tgActionProcessor = this.createActionProcessor(TGOpenDialogAction.NAME);
		tgActionProcessor.setAttribute(TGOpenDialogAction.ATTRIBUTE_DIALOG_ACTIVITY, this.getActivity());
		tgActionProcessor.setAttribute(TGOpenDialogAction.ATTRIBUTE_DIALOG_CONTROLLER, controller);
		return tgActionProcessor;
	}

	public TGContext getContext() {
		return context;
	}

	public TGActivity getActivity() {
		return TGActivityController.getInstance(this.context).getActivity();
	}

	public static TGBrowserMenu getInstance(TGContext context) {
		return TGSingletonUtil.getInstance(context, TGBrowserMenu.class.getName(), new TGSingletonFactory<TGBrowserMenu>() {
			public TGBrowserMenu createInstance(TGContext context) {
				return new TGBrowserMenu(context);
			}
		});
	}
}
