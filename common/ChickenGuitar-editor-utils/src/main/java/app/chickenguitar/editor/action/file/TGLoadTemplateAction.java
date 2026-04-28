package app.chickenguitar.editor.action.file;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionManager;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.editor.template.TGTemplate;
import app.chickenguitar.editor.template.TGTemplateManager;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.util.TGContext;

public class TGLoadTemplateAction extends TGActionBase{

	public static final String NAME = "action.song.new";

	public static final String ATTRIBUTE_TEMPLATE = TGTemplate.class.getName();

	public TGLoadTemplateAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		TGTemplateManager tgTemplateManager = TGTemplateManager.getInstance(getContext());
		TGTemplate tgTemplate = context.getAttribute(ATTRIBUTE_TEMPLATE);
		TGSong tgSong = null;
		if( tgTemplate == null ) {
			tgSong = tgTemplateManager.getDefaultTemplateAsSong();
		} else {
			tgSong = tgTemplateManager.getTemplateAsSong(tgTemplate);
		}

		if( tgSong != null ){
			context.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG, tgSong);

			TGActionManager tgActionManager = TGActionManager.getInstance(getContext());
			tgActionManager.execute(TGLoadSongAction.NAME, context);
		} else {
			TGActionManager tgActionManager = TGActionManager.getInstance(getContext());
			tgActionManager.execute(TGNewSongAction.NAME, context);
		}
	}
}
