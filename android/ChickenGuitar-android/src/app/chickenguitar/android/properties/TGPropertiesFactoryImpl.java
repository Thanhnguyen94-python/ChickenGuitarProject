package app.chickenguitar.android.properties;

import app.chickenguitar.util.properties.TGProperties;
import app.chickenguitar.util.properties.TGPropertiesException;
import app.chickenguitar.util.properties.TGPropertiesFactory;

public class TGPropertiesFactoryImpl implements TGPropertiesFactory{

	public TGProperties createProperties() throws TGPropertiesException {
		return new TGPropertiesImpl();
	}
}
