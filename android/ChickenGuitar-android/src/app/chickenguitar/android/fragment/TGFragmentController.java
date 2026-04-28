package app.chickenguitar.android.fragment;

import androidx.fragment.app.Fragment;

public interface TGFragmentController<T extends Fragment> {

	T getFragment();
}
