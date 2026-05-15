package app.chickenguitar.android.transport;

import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.properties.TGProperties;
import app.chickenguitar.util.properties.TGPropertiesManager;
import app.chickenguitar.util.properties.TGPropertiesUtil;

public class TGTransportProperties {

	public static final String MODULE = "chickenguitar";
	public static final String RESOURCE = "settings";

	public static final String PROPERTY_MIDI_OUTPUT_PORT = "midi.output.port";
	public static final String PROPERTY_METRONOME_KEY = "metronome.note.key";

	private TGContext context;
	private TGProperties properties;
	private int metronomeKey;
	public static final String PROPERTY_METRONOME_VOLUME = "metronome.volume";

	private int metronomeVolume;

	public TGTransportProperties(TGContext context){
		this.context = context;
		this.properties = TGPropertiesManager.getInstance(this.context).createProperties();
		this.load();
	}

	public void load(){
		TGPropertiesManager.getInstance(this.context).readProperties(this.properties, RESOURCE, MODULE);
		this.metronomeKey = TGPropertiesUtil.getIntegerValue(this.properties, PROPERTY_METRONOME_KEY, 37);
		this.metronomeVolume = TGPropertiesUtil.getIntegerValue(this.properties, PROPERTY_METRONOME_VOLUME, 100);
	}

	public String getMidiOutputPort() {
		return TGPropertiesUtil.getStringValue(this.properties, PROPERTY_MIDI_OUTPUT_PORT);
	}

	public int getMetronomeKey() {
		return metronomeKey;
	}

	public void setMetronomeKey(int metronomeKey) {
		this.metronomeKey = metronomeKey;
		TGPropertiesUtil.setValue(this.properties, PROPERTY_METRONOME_KEY, metronomeKey);
	}
	public int getMetronomeVolume() {
		return metronomeVolume;
	}

	public void setMetronomeVolume(int volume) {
		this.metronomeVolume = Math.max(0, Math.min(100, volume));
		TGPropertiesUtil.setValue(this.properties, PROPERTY_METRONOME_VOLUME, this.metronomeVolume);
	}
}