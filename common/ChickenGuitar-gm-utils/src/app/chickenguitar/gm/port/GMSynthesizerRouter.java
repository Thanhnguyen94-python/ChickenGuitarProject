package app.chickenguitar.gm.port;

import app.chickenguitar.gm.GMChannelRoute;
import app.chickenguitar.gm.GMChannelRouter;
import app.chickenguitar.player.base.MidiPlayerException;
import app.chickenguitar.util.TGException;

public class GMSynthesizerRouter extends GMChannelRouter {

	private GMSynthesizer synth;

	public GMSynthesizerRouter(GMSynthesizer synth){
		this.synth = synth;
	}

	public void configureRoutes(GMChannelRoute route, boolean percussionChannel) {
		try {
			super.configureRoutes(route, percussionChannel);

			for(GMChannel gmChannel : this.synth.getChannels()) {
				gmChannel.sendProgramUpdated();
			}
		} catch (MidiPlayerException e) {
			throw new TGException(e);
		}
	}
}
