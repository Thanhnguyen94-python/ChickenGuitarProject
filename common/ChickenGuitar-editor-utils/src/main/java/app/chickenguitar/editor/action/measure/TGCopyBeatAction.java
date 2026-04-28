package app.chickenguitar.editor.action.measure;

import java.util.Arrays;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.editor.clipboard.TGClipboard;
import app.chickenguitar.song.helpers.TGStoredBeatList;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;

public class TGCopyBeatAction extends TGActionBase{

	public static final String NAME = "action.beat.copy";

	public TGCopyBeatAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext actionContext){
		TGBeat beat = (TGBeat) actionContext.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT);
		TGTrack track = (TGTrack) actionContext.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK);
		if ((beat != null) && (track != null)) {
			TGClipboard.getInstance(this.getContext()).setData(
					new TGStoredBeatList(Arrays.asList(beat),
					track.getStrings(),
					track.isPercussion(),
					getSongManager(actionContext).getFactory()));
		}
	}
}
