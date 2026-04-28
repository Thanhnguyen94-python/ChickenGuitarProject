package app.chickenguitar.android.action.listener.cache.controller;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.view.tablature.TGCaret;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.note.TGChangeVelocityAction;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.util.TGContext;

public class TGUpdateModifiedVelocityController extends TGUpdateItemsController {

	public TGUpdateModifiedVelocityController() {
		super();
	}

	@Override
	public void update(final TGContext context, TGActionContext actionContext) {
		if( Boolean.TRUE.equals( actionContext.getAttribute(TGChangeVelocityAction.ATTRIBUTE_SUCCESS)) ) {
			final Integer velocity = (Integer) actionContext.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_VELOCITY);
			final TGMeasureHeader header = (TGMeasureHeader) actionContext.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_HEADER);

			if( header != null ) {
				this.findUpdateBuffer(context).requestUpdateMeasure(header.getNumber());
			}

			this.findUpdateBuffer(context).doPostUpdate(new Runnable() {
				public void run() {
					TGCaret tgCaret = TGSongViewController.getInstance(context).getCaret();
					tgCaret.setVelocity(velocity.intValue());
				}
			});
		}

		// Call super update.
		super.update(context, actionContext);
	}
}
