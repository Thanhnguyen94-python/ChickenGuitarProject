package app.chickenguitar.gm.port;

import app.chickenguitar.player.base.MidiOutputPort;
import app.chickenguitar.player.base.MidiPlayerException;
import app.chickenguitar.player.base.MidiSynthesizer;

public abstract class GMOutputPort implements MidiOutputPort{

	private GMSynthesizer midiSynthesizer;

	public GMOutputPort(){
		this.midiSynthesizer = new GMSynthesizer(this);
	}

	public abstract GMReceiver getReceiver() throws MidiPlayerException;

	public MidiSynthesizer getSynthesizer() throws MidiPlayerException{
		return this.midiSynthesizer;
	}
}
