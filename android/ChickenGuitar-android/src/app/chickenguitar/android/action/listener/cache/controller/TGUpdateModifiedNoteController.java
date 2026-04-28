package app.chickenguitar.android.action.listener.cache.controller;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.transport.TGTransportAdapter;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.note.TGChangeNoteAction;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.util.TGContext;

public class TGUpdateModifiedNoteController extends TGUpdateMeasureController {

	public TGUpdateModifiedNoteController() {
		super();
	}

	@Override
	public void update(TGContext context, TGActionContext actionContext) {
		if( Boolean.TRUE.equals( actionContext.getAttribute(TGChangeNoteAction.ATTRIBUTE_SUCCESS)) ) {
			TGBeat beat = (TGBeat) actionContext.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT);

			//reproduzco las notas en el pulso
			TGTransportAdapter.getInstance(context).playBeat(beat);
		}

		// Call super update.
		super.update(context, actionContext);
	}
}
