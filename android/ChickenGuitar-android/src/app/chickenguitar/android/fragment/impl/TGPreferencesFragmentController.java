package app.chickenguitar.android.fragment.impl;

import app.chickenguitar.android.fragment.TGFragmentController;

public class TGPreferencesFragmentController implements TGFragmentController<TGPreferencesFragment> {

	@Override
	public TGPreferencesFragment getFragment() {
		return new TGPreferencesFragment();
	}
}
