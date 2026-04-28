package app.chickenguitar.android.view.channel;

import app.chickenguitar.editor.event.TGUpdateEvent;
import app.chickenguitar.event.TGEvent;
import app.chickenguitar.event.TGEventListener;

public class TGChannelEventListener implements TGEventListener {

	private TGChannelListView channelList;

	public TGChannelEventListener(TGChannelListView channelList) {
		this.channelList = channelList;
	}

	public void processEvent(TGEvent event) {
		if( TGUpdateEvent.EVENT_TYPE.equals(event.getEventType()) ) {
			int type = ((Integer)event.getAttribute(TGUpdateEvent.PROPERTY_UPDATE_MODE)).intValue();
			if( type == TGUpdateEvent.SELECTION ){
				this.channelList.fireUpdateProcess();
			}
		}
	}
}
