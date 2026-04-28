package app.chickenguitar.android.action;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionEvent;

public class TGActionAsyncProcessStartEvent extends TGActionEvent {

	public static final String EVENT_TYPE = "action-async-process-start";

	public TGActionAsyncProcessStartEvent(String actionId, TGActionContext actionContext) {
		super(EVENT_TYPE, actionId, actionContext);
	}
}
