package app.chickenguitar.android.action.listener.error;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionErrorEvent;
import app.chickenguitar.action.TGActionPostExecutionEvent;
import app.chickenguitar.action.TGActionPreExecutionEvent;
import app.chickenguitar.android.action.TGActionAsyncProcessErrorEvent;
import app.chickenguitar.android.action.TGActionAsyncProcessFinishEvent;
import app.chickenguitar.android.action.TGActionAsyncProcessStartEvent;
import app.chickenguitar.event.TGEvent;
import app.chickenguitar.event.TGEventException;
import app.chickenguitar.event.TGEventListener;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.error.TGErrorHandler;
import app.chickenguitar.util.error.TGErrorManager;

public class TGActionErrorHandler implements TGEventListener {

	public static final String ATTRIBUTE_ACTION_LEVEL = (TGActionErrorHandler.class.getName() + "-level");
	public static final String ATTRIBUTE_ERROR_HANDLER = TGErrorHandler.class.getName();
	public static final String ATTRIBUTE_ERROR_HANDLED = "errorHandled";

	private static final String[] PRE_EXEC_EVENTS = {
			TGActionPreExecutionEvent.EVENT_TYPE,
			TGActionAsyncProcessStartEvent.EVENT_TYPE
	};

	private static final String[] POST_EXEC_EVENTS = {
			TGActionPostExecutionEvent.EVENT_TYPE,
			TGActionAsyncProcessFinishEvent.EVENT_TYPE
	};

	private static final String[] ERROR_EVENTS = {
			TGActionErrorEvent.EVENT_TYPE,
			TGActionAsyncProcessErrorEvent.EVENT_TYPE
	};

	private TGContext context;

	public TGActionErrorHandler(TGContext context) {
		this.context = context;
	}

	public void incrementLevel(TGActionContext context) {
		Integer level = this.getLevel(context);
		context.setAttribute(ATTRIBUTE_ACTION_LEVEL, (level != null ? level.intValue() + 1 : 1));
	}

	public void decrementLevel(TGActionContext context) {
		Integer level = this.getLevel(context);
		context.setAttribute(ATTRIBUTE_ACTION_LEVEL, (level != null ? level.intValue() - 1 : 0));
	}

	public Integer getLevel(TGActionContext context) {
		return context.getAttribute(ATTRIBUTE_ACTION_LEVEL);
	}

	public TGActionContext findActionContext(TGEvent event) {
		return event.getAttribute(TGEvent.ATTRIBUTE_SOURCE_CONTEXT);
	}

	public boolean isEventType(TGEvent event, String[] eventTypes) {
		for(String eventType : eventTypes) {
			if( eventType.equals(event.getEventType())) {
				return true;
			}
		}
		return false;
	}

	public void processError(Throwable throwable, TGErrorHandler errorHandler) {
		if( errorHandler != null ) {
			errorHandler.handleError(throwable);
		} else {
			TGErrorManager.getInstance(this.context).handleError(throwable);
		}
	}

	public void processErrorEvent(TGEvent event) {
		TGActionContext actionContext = this.findActionContext(event);
		Integer level = this.getLevel(actionContext);
		if( level == null || level.intValue() == 0 ) {
			Throwable throwable = event.getAttribute(TGActionErrorEvent.PROPERTY_ACTION_ERROR);
			TGErrorHandler errorHandler = actionContext.getAttribute(ATTRIBUTE_ERROR_HANDLER);

			this.processError(throwable, errorHandler);

			actionContext.setAttribute(ATTRIBUTE_ERROR_HANDLED, true);
		}
	}

	public void processEvent(TGEvent event) throws TGEventException {
		if( this.isEventType(event, PRE_EXEC_EVENTS) ) {
			this.incrementLevel(this.findActionContext(event));
		}
		else if( this.isEventType(event, POST_EXEC_EVENTS) ) {
			this.decrementLevel(this.findActionContext(event));
		}
		else if( this.isEventType(event, ERROR_EVENTS) ) {
			this.decrementLevel(this.findActionContext(event));
			this.processErrorEvent(event);
		}
	}
}
