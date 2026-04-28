package app.chickenguitar.io.base;

import app.chickenguitar.event.TGEvent;

public class TGFileFormatAvailabilityEvent extends TGEvent {

	public static final String EVENT_TYPE = "file-format-availability";

	public TGFileFormatAvailabilityEvent() {
		super(EVENT_TYPE);
	}
}
