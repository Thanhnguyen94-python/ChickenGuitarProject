package app.chickenguitar.android.action.listener.cache.controller;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.util.TGContext;

public class TGUpdatePlayerTracksController extends TGUpdateItemsController {

	public TGUpdatePlayerTracksController() {
		super();
	}

	@Override
	public void update(TGContext context, TGActionContext actionContext) {
		MidiPlayer midiPlayer = MidiPlayer.getInstance(context);
		if( midiPlayer.isRunning()) {
			midiPlayer.updateTracks();
		}

		// Call super update.
		super.update(context, actionContext);
	}
}
