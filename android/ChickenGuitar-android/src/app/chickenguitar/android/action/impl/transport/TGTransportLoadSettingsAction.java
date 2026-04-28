package app.chickenguitar.android.action.impl.transport;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.transport.TGTransportAdapter;
import app.chickenguitar.util.TGContext;

public class TGTransportLoadSettingsAction extends TGActionBase{

	public static final String NAME = "action.transport.load-settings";

	public TGTransportLoadSettingsAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		TGTransportAdapter.getInstance(getContext()).loadSettings();
	}
}
