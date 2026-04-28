package app.chickenguitar.android.action.listener.thread;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionException;
import app.chickenguitar.action.TGActionManager;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.TGSynchronizer;

import android.os.Looper;

public abstract class TGSyncThreadAction {

	private TGContext context;

	public TGSyncThreadAction(TGContext context) {
		this.context = context;
	}

	public TGContext getContext() {
		return this.context;
	}

	public boolean isUiThread() {
		return (Looper.myLooper() == Looper.getMainLooper());
	}

	public void runInUiThread(final String id, final TGActionContext context) {
		TGSynchronizer.getInstance(this.context).executeLater(new Runnable() {
			public void run() {
				executeInterceptedAction(id, context);
			}
		});
	}

	public void executeInterceptedAction(String actionId, TGActionContext context) {
		try {
			TGActionManager tgActionManager = TGActionManager.getInstance(TGSyncThreadAction.this.context);
			tgActionManager.execute(actionId, context);
		} catch (TGActionException e) {
			e.printStackTrace();
		}
	}
}
