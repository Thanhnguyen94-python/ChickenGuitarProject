package app.chickenguitar.editor.action.channel;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.models.TGChannel;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.util.TGContext;

public class TGAddChannelAction extends TGActionBase{

	public static final String NAME = "action.channel.add";

	public TGAddChannelAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		TGSong song = ((TGSong) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG));
		TGChannel channel = ((TGChannel) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_CHANNEL));

		getSongManager(context).addChannel(song, channel);
	}
}
