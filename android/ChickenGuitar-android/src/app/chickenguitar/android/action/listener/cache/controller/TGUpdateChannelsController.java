package app.chickenguitar.android.action.listener.cache.controller;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.player.base.MidiPlayerException;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.TGException;

public class TGUpdateChannelsController extends TGUpdateItemsController {

	public TGUpdateChannelsController() {
		super();
	}

	@Override
	public void update(TGContext context, TGActionContext actionContext) {
		try {
			MidiPlayer midiPlayer = MidiPlayer.getInstance(context);
			midiPlayer.updateChannels();

			// Call super update.
			super.update(context, actionContext);
		} catch (MidiPlayerException e) {
			throw new TGException(e);
		}
	}
}
