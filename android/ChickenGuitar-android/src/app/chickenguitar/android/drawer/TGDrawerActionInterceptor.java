package app.chickenguitar.android.drawer;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionException;
import app.chickenguitar.action.TGActionInterceptor;
import app.chickenguitar.android.action.impl.gui.TGBackAction;
import app.chickenguitar.util.TGException;
import app.chickenguitar.util.TGSynchronizer;

public class TGDrawerActionInterceptor implements TGActionInterceptor {

	private TGDrawerManager drawerManager;

	public TGDrawerActionInterceptor(TGDrawerManager drawerManager) {
		this.drawerManager = drawerManager;
	}

	@Override
	public boolean intercept(String id, TGActionContext context) throws TGActionException {
		if( TGBackAction.NAME.equals(id) ) {
			if( this.drawerManager.isOpen() ) {
				this.closeDrawerLater();

				return true;
			}
		}
		return false;
	}

	public void closeDrawerLater() {
		TGSynchronizer.getInstance(this.drawerManager.findContext()).executeLater(new Runnable() {
			public void run() throws TGException {
				TGDrawerActionInterceptor.this.drawerManager.closeDrawer();
			}
		});
	}
}
