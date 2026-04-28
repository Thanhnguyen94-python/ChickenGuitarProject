package app.chickenguitar.android.action.listener.cache.controller;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.song.models.TGChannel;
import app.chickenguitar.util.TGContext;

public class TGUpdateModifiedChannelController extends TGUpdateItemsController {

	public TGUpdateModifiedChannelController() {
		super();
	}

	@Override
	public void update(TGContext context, TGActionContext actionContext) {
		MidiPlayer midiPlayer = MidiPlayer.getInstance(context);
		midiPlayer.updateChannel((TGChannel) actionContext.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_CHANNEL));

		// Call super update.
		super.update(context, actionContext);
	}
}
