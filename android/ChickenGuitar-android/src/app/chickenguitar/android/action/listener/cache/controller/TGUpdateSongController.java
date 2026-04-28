package app.chickenguitar.android.action.listener.cache.controller;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.util.TGContext;

public class TGUpdateSongController extends TGUpdateItemsController {

	public TGUpdateSongController() {
		super();
	}

	@Override
	public void update(TGContext context, TGActionContext actionContext) {
		this.findUpdateBuffer(context).requestUpdateSong();

		super.update(context, actionContext);
	}
}
