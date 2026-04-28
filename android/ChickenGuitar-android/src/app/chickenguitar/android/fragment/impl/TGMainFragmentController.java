package app.chickenguitar.android.fragment.impl;

import app.chickenguitar.android.fragment.TGCachedFragmentController;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.singleton.TGSingletonFactory;
import app.chickenguitar.util.singleton.TGSingletonUtil;

public class TGMainFragmentController extends TGCachedFragmentController<TGMainFragment> {

	public TGMainFragment createNewInstance() {
		return new TGMainFragment();
	}

	public static TGMainFragmentController getInstance(TGContext context) {
		return TGSingletonUtil.getInstance(context, TGMainFragmentController.class.getName(), new TGSingletonFactory<TGMainFragmentController>() {
			public TGMainFragmentController createInstance(TGContext context) {
				return new TGMainFragmentController();
			}
		});
	}
}
