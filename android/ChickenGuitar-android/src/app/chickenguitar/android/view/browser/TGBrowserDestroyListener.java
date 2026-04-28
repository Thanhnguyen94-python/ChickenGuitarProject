package app.chickenguitar.android.view.browser;

import app.chickenguitar.android.browser.model.TGBrowserException;
import app.chickenguitar.editor.event.TGDestroyEvent;
import app.chickenguitar.event.TGEvent;
import app.chickenguitar.event.TGEventException;
import app.chickenguitar.event.TGEventListener;

public class TGBrowserDestroyListener implements TGEventListener {

	private TGBrowserView browser;

	public TGBrowserDestroyListener(TGBrowserView browser) {
		this.browser = browser;
	}

	public void processEvent(TGEvent event) {
		if( TGDestroyEvent.EVENT_TYPE.equals(event.getEventType())) {
			try {
				this.browser.onDestroy();
			} catch (TGBrowserException e) {
				throw new TGEventException(e);
			}
		}
	}
}
