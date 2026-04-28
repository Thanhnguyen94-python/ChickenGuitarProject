package app.chickenguitar.editor.action.file;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.util.TGContext;

public class TGLoadSongAction extends TGActionBase{

	public static final String NAME = "action.song.load";

	public TGLoadSongAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		TGSong song = context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG);
		TGDocumentManager tgDocumentManager = TGDocumentManager.getInstance(getContext());
		tgDocumentManager.setSong(song);
	}
}
