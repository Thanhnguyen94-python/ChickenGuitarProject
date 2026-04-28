package app.chickenguitar.editor.action.duration;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionManager;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGDivisionType;
import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.util.TGContext;

public class TGChangeDivisionTypeDurationAction extends TGActionBase {

	public static final String NAME = "action.note.duration.change-division-type";

	public TGChangeDivisionTypeDurationAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context) {
		TGDuration duration = ((TGDuration) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_DURATION));

		TGSongManager songManager = this.getSongManager(context);
		TGDivisionType divisionType = songManager.getFactory().newDivisionType();
		if( duration.getDivision().isEqual(TGDivisionType.NORMAL)){
			divisionType.copyFrom(TGDivisionType.DIVISION_TYPES[1]);
		}else{
			divisionType.copyFrom(TGDivisionType.NORMAL);
		}

		context.setAttribute(TGSetDivisionTypeDurationAction.PROPERTY_DIVISION_TYPE, divisionType);

		TGActionManager tgActionManager = TGActionManager.getInstance(getContext());
		tgActionManager.execute(TGSetDivisionTypeDurationAction.NAME, context);
	}
}
