package app.chickenguitar.editor.action.channel;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.util.TGContext;

public class TGAddNewChannelAction extends TGActionBase{

	public static final String NAME = "action.channel.add-new";

	public TGAddNewChannelAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		getSongManager(context).addChannel((TGSong) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG));
	}
}
