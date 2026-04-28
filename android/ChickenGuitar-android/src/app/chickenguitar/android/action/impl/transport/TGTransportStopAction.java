package app.chickenguitar.android.action.impl.transport;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.transport.TGTransport;
import app.chickenguitar.util.TGContext;

public class TGTransportStopAction extends TGActionBase{

	public static final String NAME = "action.transport.stop";

	public TGTransportStopAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		TGTransport.getInstance(getContext()).stop();
	}
}
