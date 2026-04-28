package app.chickenguitar.android.drawer;

import android.view.ViewGroup;

import app.chickenguitar.android.fragment.TGFragmentController;

public interface TGDrawerViewBuilder {

    void onOpenFragment(TGFragmentController<?> controller, ViewGroup drawerView);
}
