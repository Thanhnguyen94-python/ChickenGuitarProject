package app.chickenguitar.android.transport;

import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.properties.TGProperties;
import app.chickenguitar.util.properties.TGPropertiesManager;
import app.chickenguitar.util.properties.TGPropertiesUtil;

public class TGTransportProperties {

	public static final String MODULE = "chickenguitar";
	public static final String RESOURCE = "settings";

	public static final String PROPERTY_MIDI_OUTPUT_PORT = "midi.output.port";

	private TGContext context;
	private TGProperties properties;

	public TGTransportProperties(TGContext context){
		this.context = context;
		this.properties = TGPropertiesManager.getInstance(this.context).createProperties();
		this.load();
	}

	public void load(){
		TGPropertiesManager.getInstance(this.context).readProperties(this.properties, RESOURCE, MODULE);
	}

	public String getMidiOutputPort() {
		return TGPropertiesUtil.getStringValue(this.properties, PROPERTY_MIDI_OUTPUT_PORT);
	}
}