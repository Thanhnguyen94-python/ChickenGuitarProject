package app.chickenguitar.android.drawer;

import app.chickenguitar.action.TGActionPostExecutionEvent;
import app.chickenguitar.android.navigation.TGNavigationEvent;
import app.chickenguitar.android.navigation.TGNavigationFragment;
import app.chickenguitar.event.TGEvent;
import app.chickenguitar.event.TGEventListener;
import app.chickenguitar.util.TGException;
import app.chickenguitar.util.TGSynchronizer;

public class TGDrawerEventListener implements TGEventListener {

	private TGDrawerManager drawerManager;

	public TGDrawerEventListener(TGDrawerManager drawerManager) {
		this.drawerManager = drawerManager;
	}

	public void closeDrawer() {
		this.drawerManager.closeDrawer();
	}

	public void processNavigationEvent(TGEvent event) {
		this.drawerManager.onOpenFragment(((TGNavigationFragment) event.getAttribute(TGNavigationEvent.PROPERTY_LOADED_FRAGMENT)).getController());
	}

	public void processEvent(final TGEvent event) {
		TGSynchronizer.getInstance(this.drawerManager.findContext()).executeLater(new Runnable() {
			public void run() throws TGException {
				if( TGNavigationEvent.EVENT_TYPE.equals(event.getEventType()) ) {
					TGDrawerEventListener.this.processNavigationEvent(event);
				}
				if( TGActionPostExecutionEvent.EVENT_TYPE.equals(event.getEventType()) ) {
					TGDrawerEventListener.this.closeDrawer();
				}
			}
		});
	}
}
