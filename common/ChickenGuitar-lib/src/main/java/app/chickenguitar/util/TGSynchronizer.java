package app.chickenguitar.util;

import app.chickenguitar.util.singleton.TGSingletonFactory;
import app.chickenguitar.util.singleton.TGSingletonUtil;

public class TGSynchronizer {

	private volatile TGSynchronizerController controller;

	private TGSynchronizer(){
		super();
	}

	public void executeLater(Runnable runnable) throws TGException {
		TGSynchronizerController controller = this.controller;
		if( controller != null ) {
			controller.executeLater(runnable);
		} else {
			runnable.run();
		}
	}

	public void setController(TGSynchronizerController controller){
		this.controller = controller;
	}

	public static TGSynchronizer getInstance(TGContext context) {
		return TGSingletonUtil.getInstance(context, TGSynchronizer.class.getName(), new TGSingletonFactory<TGSynchronizer>() {
			public TGSynchronizer createInstance(TGContext context) {
				return new TGSynchronizer();
			}
		});
	}

	public static interface TGSynchronizerController {

		void executeLater(Runnable runnable);
	}
}
