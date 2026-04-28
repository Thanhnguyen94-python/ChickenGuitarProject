package app.chickenguitar.android.view.dialog.browser.collection;

import app.chickenguitar.action.TGActionPostExecutionEvent;
import app.chickenguitar.android.action.impl.browser.TGBrowserAddCollectionAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserRemoveCollectionAction;
import app.chickenguitar.event.TGEvent;
import app.chickenguitar.event.TGEventListener;
import app.chickenguitar.util.TGException;
import app.chickenguitar.util.TGSynchronizer;

public class TGBrowserCollectionsEventListener implements TGEventListener {

	private static final String[] REFRESHABLE_ACTIONS = {
		TGBrowserAddCollectionAction.NAME,
		TGBrowserRemoveCollectionAction.NAME
	};

	private TGBrowserCollectionsDialog dialog;

	public TGBrowserCollectionsEventListener(TGBrowserCollectionsDialog dialog) {
		this.dialog = dialog;
	}

	public boolean isRefreshableAction(String actionId) {
		for(String refreshableActionId : REFRESHABLE_ACTIONS) {
			if( refreshableActionId.equals(actionId) ) {
				return true;
			}
		}
		return false;
	}

	public void processPostExecution(String id) {
		if( this.isRefreshableAction(id) ){
			this.dialog.refreshListView();
		}
	}

	public void processEvent(TGEvent event) {
		if (TGActionPostExecutionEvent.EVENT_TYPE.equals(event.getEventType())) {
			final String id = (String) event.getAttribute(TGActionPostExecutionEvent.ATTRIBUTE_ACTION_ID);
			TGSynchronizer.getInstance(this.dialog.findContext()).executeLater(new Runnable() {
				public void run() throws TGException {
					processPostExecution(id);
				}
			});
		}
	}
}
