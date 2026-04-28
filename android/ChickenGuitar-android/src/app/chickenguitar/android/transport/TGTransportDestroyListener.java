package app.chickenguitar.android.transport;

import app.chickenguitar.editor.event.TGDestroyEvent;
import app.chickenguitar.event.TGEvent;
import app.chickenguitar.event.TGEventListener;

public class TGTransportDestroyListener implements TGEventListener{

	private TGTransportAdapter adapter;

	public TGTransportDestroyListener(TGTransportAdapter adapter){
		this.adapter = adapter;
	}

	public void processEvent(TGEvent event) {
		if( TGDestroyEvent.EVENT_TYPE.equals(event.getEventType()) ) {
			this.adapter.destroy();
		}
	}
}
