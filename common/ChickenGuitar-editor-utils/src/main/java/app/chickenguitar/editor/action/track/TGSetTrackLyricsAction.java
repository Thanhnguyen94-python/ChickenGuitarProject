package app.chickenguitar.editor.action.track;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.models.TGLyric;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;

public class TGSetTrackLyricsAction extends TGActionBase {

	public static final String NAME = "action.track.set-lyric";

	public TGSetTrackLyricsAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		TGLyric lyric = context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_LYRIC);
		TGTrack track = context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK);

		track.getLyrics().copyFrom(lyric);
	}
}
