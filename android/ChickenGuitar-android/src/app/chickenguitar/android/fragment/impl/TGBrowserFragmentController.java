package app.chickenguitar.android.fragment.impl;

import app.chickenguitar.android.fragment.TGCachedFragmentController;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.singleton.TGSingletonFactory;
import app.chickenguitar.util.singleton.TGSingletonUtil;

public class TGBrowserFragmentController extends TGCachedFragmentController<TGBrowserFragment> {

	public TGBrowserFragment createNewInstance() {
		return new TGBrowserFragment();
	}

	public static TGBrowserFragmentController getInstance(TGContext context) {
		return TGSingletonUtil.getInstance(context, TGBrowserFragmentController.class.getName(), new TGSingletonFactory<TGBrowserFragmentController>() {
			public TGBrowserFragmentController createInstance(TGContext context) {
				return new TGBrowserFragmentController();
			}
		});
	}
}
