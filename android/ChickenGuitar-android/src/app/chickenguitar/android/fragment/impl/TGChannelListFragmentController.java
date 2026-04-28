package app.chickenguitar.android.fragment.impl;

import app.chickenguitar.android.fragment.TGCachedFragmentController;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.singleton.TGSingletonFactory;
import app.chickenguitar.util.singleton.TGSingletonUtil;

public class TGChannelListFragmentController extends TGCachedFragmentController<TGChannelListFragment> {

	public TGChannelListFragment createNewInstance() {
		return new TGChannelListFragment();
	}

	public static TGChannelListFragmentController getInstance(TGContext context) {
		return TGSingletonUtil.getInstance(context, TGChannelListFragmentController.class.getName(), new TGSingletonFactory<TGChannelListFragmentController>() {
			public TGChannelListFragmentController createInstance(TGContext context) {
				return new TGChannelListFragmentController();
			}
		});
	}
}
