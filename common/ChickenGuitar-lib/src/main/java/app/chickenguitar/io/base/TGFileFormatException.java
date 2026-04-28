package app.chickenguitar.io.base;

import app.chickenguitar.util.TGException;
import app.chickenguitar.util.TGMessagesManager;

public class TGFileFormatException extends TGException{

	public static final String UNSUPPORTED_VERSION = "error.unsupported-version";
	public static final String UNSUPPORTED_FORMAT = "error.unsupported-format";

	private static final long serialVersionUID = 1L;

	public TGFileFormatException() {
		super();
	}

	public TGFileFormatException(String message, Throwable cause) {
		super(TGMessagesManager.getProperty(message), cause);
	}

	public TGFileFormatException(String message) {
		super(TGMessagesManager.getProperty(message));
	}

	public TGFileFormatException(Throwable cause) {
		super(cause);
	}
}
