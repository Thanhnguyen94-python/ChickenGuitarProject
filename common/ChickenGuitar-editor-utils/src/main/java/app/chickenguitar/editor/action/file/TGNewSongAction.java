package app.chickenguitar.editor.action.file;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionManager;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.util.TGContext;

public class TGNewSongAction extends TGActionBase{

	public static final String NAME = "action.song.new-default";

	public TGNewSongAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		context.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG, getSongManager(context).newSong());

		TGActionManager tgActionManager = TGActionManager.getInstance(getContext());
		tgActionManager.execute(TGLoadSongAction.NAME, context);
	}
}
