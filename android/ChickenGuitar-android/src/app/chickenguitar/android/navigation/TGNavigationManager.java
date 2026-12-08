package app.chickenguitar.android.navigation;

import java.util.ArrayList;
import java.util.List;

import app.chickenguitar.action.TGActionException;
import app.chickenguitar.android.R;
import app.chickenguitar.android.action.impl.gui.TGOpenFragmentAction;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.fragment.TGFragmentController;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.event.TGEventListener;
import app.chickenguitar.event.TGEventManager;
import app.chickenguitar.util.TGContext;

import androidx.fragment.app.FragmentManager;

public class TGNavigationManager {

	private TGActivity activity;
	private List<TGNavigationFragment> navigationFragments;

	public TGNavigationManager(TGActivity activity) {
		this.activity = activity;
		this.navigationFragments = new ArrayList<TGNavigationFragment>();
	}

	public void initialize() {
		this.navigationFragments.clear();

		this.activity.syncBackPressedCallback();
	}

	public void processLoadFragment(TGFragmentController<?> controller, String tagId) {
		TGNavigationFragment tgNavigationFragment = new TGNavigationFragment();
		tgNavigationFragment.setController(controller);
		tgNavigationFragment.setTagId(tagId);

		this.processLoadFragment(tgNavigationFragment);
	}

	public void processLoadFragment(TGNavigationFragment nf) {
		FragmentManager fragmentManager = this.activity.getSupportFragmentManager();
		fragmentManager.beginTransaction().replace(R.id.content_frame, nf.getController().getFragment()).commitAllowingStateLoss();

		TGNavigationFragment backFrom = null;
		if( this.navigationFragments.contains(nf) ) {
			int index = this.navigationFragments.indexOf(nf);
			if( index >= 0 && index < this.navigationFragments.size() ) {
				while(this.navigationFragments.size() > index) {
					TGNavigationFragment removed = this.navigationFragments.remove( this.navigationFragments.size() - 1 );
					if(!removed.equals(nf)) {
						backFrom = removed;
					}
				}
			}
		}

		this.navigationFragments.add( nf );

		// Nut Quay lai cua may di qua OnBackPressedDispatcher tren Android 16, va
		// callback do chi biet co cho nao de quay ve hay khong neu duoc danh thuc
		// moi lan danh sach nay doi.
		this.activity.syncBackPressedCallback();

		this.fireNavigationEvent(nf, backFrom);
    }

	public TGNavigationFragment getCurrentFragment() {
		if( this.navigationFragments.size() > 0 ) {
			return this.navigationFragments.get(this.navigationFragments.size() - 1);
		}
		return null;
	}

	public TGNavigationFragment getPreviousFragment() {
		if( this.navigationFragments.size() > 1 ) {
			return this.navigationFragments.get(this.navigationFragments.size() - 2);
		}
		return null;
	}

	public void removeLastFragment() {
		if( this.navigationFragments.size() > 0 ) {
			this.navigationFragments.remove(this.navigationFragments.size() - 1);
		}

		this.activity.syncBackPressedCallback();
	}

	public boolean hasPreviousFragment() {
		return (this.getPreviousFragment() != null);
	}

	public TGContext findContext() {
		return this.activity.findContext();
	}

	public boolean callOpenPreviousFragment() {
		if( this.hasPreviousFragment() ) {
			this.callOpenFragment(this.getPreviousFragment());

			return true;
		}
		return false;
	}

	public void callOpenFragment(TGNavigationFragment nf) {
		this.callOpenFragment(nf.getController(), nf.getTagId());
	}

	public void callOpenFragment(TGFragmentController<?> controller) {
		this.callOpenFragment(controller, null);
	}

	public void callOpenFragment(TGFragmentController<?> controller, String tagId) {
		TGActionProcessor tgActionProcessor = new TGActionProcessor(findContext(), TGOpenFragmentAction.NAME);
		tgActionProcessor.setAttribute(TGOpenFragmentAction.ATTRIBUTE_ACTIVITY, this.activity);
		tgActionProcessor.setAttribute(TGOpenFragmentAction.ATTRIBUTE_CONTROLLER, controller);
		tgActionProcessor.setAttribute(TGOpenFragmentAction.ATTRIBUTE_TAG_ID, tagId);
		tgActionProcessor.processOnNewThread();
	}

	public void addNavigationListener(TGEventListener listener){
		TGEventManager.getInstance(findContext()).addListener(TGNavigationEvent.EVENT_TYPE, listener);
	}

	public void removeNavigationListener(TGEventListener listener){
		TGEventManager.getInstance(findContext()).removeListener(TGNavigationEvent.EVENT_TYPE, listener);
	}

	public void fireNavigationEvent(TGNavigationFragment nf, TGNavigationFragment backFrom) throws TGActionException{
		TGEventManager.getInstance(findContext()).fireEvent(new TGNavigationEvent(nf, backFrom));
	}
}
