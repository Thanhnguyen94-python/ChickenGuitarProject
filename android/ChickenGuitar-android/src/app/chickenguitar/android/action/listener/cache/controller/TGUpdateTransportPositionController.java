package app.chickenguitar.android.action.listener.cache.controller;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.transport.TGTransport;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.util.TGContext;

public class TGUpdateTransportPositionController extends TGUpdateItemsController {

	public TGUpdateTransportPositionController() {
		super();
	}

	@Override
	public void update(TGContext context, TGActionContext actionContext) {
		MidiPlayer midiPlayer = MidiPlayer.getInstance(context);
		if( midiPlayer.isRunning()) {
			TGTransport.getInstance(context).gotoCaretPosition();
		}

		// Call super update.
		super.update(context, actionContext);
	}
}
