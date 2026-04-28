package app.chickenguitar.android.action.listener.cache;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionErrorEvent;
import app.chickenguitar.action.TGActionPostExecutionEvent;
import app.chickenguitar.action.TGActionPreExecutionEvent;
import app.chickenguitar.android.action.TGActionAdapterManager;
import app.chickenguitar.android.action.TGActionMap;
import app.chickenguitar.event.TGEvent;
import app.chickenguitar.event.TGEventListener;
import app.chickenguitar.util.TGAbstractContext;

public class TGUpdateListener implements TGEventListener {

	private TGActionAdapterManager manager;
	private TGActionMap<TGUpdateController> controllers;
	private TGUpdateBuffer buffer;
	private Integer level;

	public TGUpdateListener(TGActionAdapterManager manager){
		this.manager = manager;
		this.controllers = new TGActionMap<TGUpdateController>();
		this.buffer = new TGUpdateBuffer(manager.getContext());
		this.level = 0;
	}

	public TGUpdateBuffer getBuffer() {
		return buffer;
	}

	public TGActionMap<TGUpdateController> getControllers() {
		return controllers;
	}

	public void processUpdate(String actionId, TGActionContext actionContext) {
		TGUpdateController controller = this.controllers.get(actionId);
		if( controller != null ) {
			controller.update(this.manager.getContext(), actionContext);
		}
	}

	public void processUpdate(TGEvent event) {
		String actionId = event.getAttribute(TGActionPostExecutionEvent.ATTRIBUTE_ACTION_ID);
		TGActionContext actionContext = event.getAttribute(TGActionPostExecutionEvent.ATTRIBUTE_SOURCE_CONTEXT);

		this.processUpdate(actionId, actionContext);
	}

	public void processPreExecution() {
		if( this.level == 0 ) {
			this.getBuffer().clear();
		}
		this.level ++;
	}

	public void processPostExecution(TGEvent event) {
		this.level --;
		this.processUpdate(event);
		if( this.level == 0 ) {
			this.getBuffer().apply((TGAbstractContext) event.getAttribute(TGEvent.ATTRIBUTE_SOURCE_CONTEXT));
		}
	}

	public void processError() {
		this.level = 0;
		this.getBuffer().clear();
	}

	public void processEvent(final TGEvent event) {
		if( TGActionPreExecutionEvent.EVENT_TYPE.equals(event.getEventType()) ) {
			this.processPreExecution();
		}
		else if( TGActionPostExecutionEvent.EVENT_TYPE.equals(event.getEventType()) ) {
			this.processPostExecution(event);
		}
		else if( TGActionErrorEvent.EVENT_TYPE.equals(event.getEventType()) ) {
			this.processError();
		}
	}
}
