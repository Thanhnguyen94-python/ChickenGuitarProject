package app.chickenguitar.android.action;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionErrorEvent;

public class TGActionAsyncProcessErrorEvent extends TGActionErrorEvent {

	public static final String EVENT_TYPE = "action-async-process-error";

	public TGActionAsyncProcessErrorEvent(String actionId, TGActionContext actionContext, Throwable actionError) {
		super(EVENT_TYPE, actionId, actionContext, actionError);
	}
}
