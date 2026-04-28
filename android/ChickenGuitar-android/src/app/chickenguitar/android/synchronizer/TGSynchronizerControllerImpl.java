package app.chickenguitar.android.synchronizer;

import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.TGSynchronizer;
import app.chickenguitar.util.TGSynchronizer.TGSynchronizerController;

import android.os.Handler;
import android.os.Looper;

public class TGSynchronizerControllerImpl implements TGSynchronizerController {

	private TGContext context;
	private Handler handler;

	public TGSynchronizerControllerImpl(TGContext context) {
		this.context = context;
		this.handler = new Handler(Looper.getMainLooper());
		TGSynchronizer.getInstance(context).setController(this);
	}

	@Override
	public void executeLater(Runnable target) {
		this.handler.post(new TGRunnable(this.context, target));
	}
}
