package app.chickenguitar.android.synchronizer;

import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.TGException;
import app.chickenguitar.util.error.TGErrorManager;

public class TGRunnable implements Runnable {

	private TGContext context;
	private Runnable runnable;

	public TGRunnable(TGContext context, Runnable runnable) {
		this.context = context;
		this.runnable = runnable;
	}

	public void run() {
		try {
			this.runnable.run();
		} catch (Throwable throwable) {
			TGErrorManager.getInstance(this.context).handleError(new TGException(throwable));
		}
	}
}
