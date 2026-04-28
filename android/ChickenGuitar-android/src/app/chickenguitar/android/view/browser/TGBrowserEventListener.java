package app.chickenguitar.android.view.browser;

import app.chickenguitar.action.TGActionErrorEvent;
import app.chickenguitar.action.TGActionEvent;
import app.chickenguitar.action.TGActionPostExecutionEvent;
import app.chickenguitar.android.action.TGActionAsyncProcessFinishEvent;
import app.chickenguitar.android.action.TGActionAsyncProcessErrorEvent;
import app.chickenguitar.android.action.impl.browser.TGBrowserAddCollectionAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserCdElementAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserCdRootAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserCdUpAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserCloseSessionAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserLoadSessionAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserRefreshAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserRemoveCollectionAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserSaveElementAction;
import app.chickenguitar.android.browser.model.TGBrowserException;
import app.chickenguitar.event.TGEvent;
import app.chickenguitar.event.TGEventListener;
import app.chickenguitar.util.TGException;
import app.chickenguitar.util.TGSynchronizer;

public class TGBrowserEventListener implements TGEventListener {

	private static final String[] REFRESHABLE_ACTIONS = {
		TGBrowserCloseSessionAction.NAME,
		TGBrowserAddCollectionAction.NAME,
		TGBrowserRemoveCollectionAction.NAME
	};

	private static final String[] REFRESHABLE_ASYNC_ACTIONS = {
		TGBrowserCdRootAction.NAME,
		TGBrowserCdUpAction.NAME,
		TGBrowserCdElementAction.NAME,
		TGBrowserSaveElementAction.NAME,
		TGBrowserLoadSessionAction.NAME,
	};

	private TGBrowserView browser;

	public TGBrowserEventListener(TGBrowserView browser) {
		this.browser = browser;
	}

	public boolean isRefreshableAction(String actionId, String[] refreshableActionIds) {
		for(String refreshableActionId : refreshableActionIds) {
			if( refreshableActionId.equals(actionId) ) {
				return true;
			}
		}
		return false;
	}

	public void processPostExecution(String id, String[] refreshableActionIds) throws TGBrowserException {
		if( TGBrowserRefreshAction.NAME.equals(id) ) {
			this.browser.refresh();
		}
		else if(this.isRefreshableAction(id, refreshableActionIds)){
			this.browser.requestRefresh();
		}
	}

	public void processError(String id, String[] refreshableActionIds) throws TGBrowserException {
		if( TGBrowserRefreshAction.NAME.equals(id) || this.isRefreshableAction(id, refreshableActionIds)){
			this.browser.refresh();
		}
	}

	public void processEvent(final TGEvent event) {
		TGSynchronizer.getInstance(this.browser.findContext()).executeLater(new Runnable() {
			public void run() throws TGException {
				try {
					String actionId = (String) event.getAttribute(TGActionEvent.ATTRIBUTE_ACTION_ID);
					if (TGActionPostExecutionEvent.EVENT_TYPE.equals(event.getEventType())) {
						processPostExecution(actionId, REFRESHABLE_ACTIONS);
					} else if (TGActionAsyncProcessFinishEvent.EVENT_TYPE.equals(event.getEventType())) {
						processPostExecution(actionId, REFRESHABLE_ASYNC_ACTIONS);
					} else if (TGActionErrorEvent.EVENT_TYPE.equals(event.getEventType())) {
						processError(actionId, REFRESHABLE_ACTIONS);
					} else if (TGActionAsyncProcessErrorEvent.EVENT_TYPE.equals(event.getEventType())) {
						processError(actionId, REFRESHABLE_ASYNC_ACTIONS);
					}
				} catch (TGBrowserException e) {
					throw new TGException(e);
				}
			}
		});
	}
}
