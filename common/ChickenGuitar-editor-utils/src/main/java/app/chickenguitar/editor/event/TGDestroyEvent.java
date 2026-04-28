package app.chickenguitar.editor.event;

import app.chickenguitar.event.TGEvent;
import app.chickenguitar.util.TGAbstractContext;

public class TGDestroyEvent extends TGEvent {

	public static final String EVENT_TYPE = "ui-destroy";

	public TGDestroyEvent(TGAbstractContext sourceContext) {
		super(EVENT_TYPE, sourceContext);
	}
}
