package app.chickenguitar.android.action.listener.cache.controller;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionAdapterManager;
import app.chickenguitar.android.action.listener.cache.TGUpdateBuffer;
import app.chickenguitar.android.action.listener.cache.TGUpdateController;
import app.chickenguitar.util.TGContext;

public class TGUpdateCacheController implements TGUpdateController {

	private boolean updateItems;

	public TGUpdateCacheController(boolean updateItems) {
		this.updateItems = updateItems;
	}

	@Override
	public void update(TGContext context, TGActionContext actionContext) {
		this.findUpdateBuffer(context).requestUpdateCache( this.updateItems );
	}

	public TGUpdateBuffer findUpdateBuffer(TGContext context) {
		return TGActionAdapterManager.getInstance(context).getUpdatableActionListener().getBuffer();
	}
}
