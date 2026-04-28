package app.chickenguitar.editor.action.composition;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.song.models.TGTempo;
import app.chickenguitar.util.TGContext;

public class TGChangeTempoAction extends TGActionBase {

	public static final String NAME = "action.composition.change-tempo";

	public TGChangeTempoAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		TGSongManager tgSongManager = getSongManager(context);
		TGMeasureHeader tgHeader = (TGMeasureHeader) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_HEADER);
		TGTempo tgTempo = (TGTempo) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_TEMPO);

		tgSongManager.changeTempo(tgHeader, tgTempo);
	}
}
