package app.chickenguitar.editor.action.note;

import java.util.Iterator;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.graphics.control.TGBeatGroup;
import app.chickenguitar.graphics.control.TGVoiceImpl;
import app.chickenguitar.song.models.TGVoice;
import app.chickenguitar.util.TGContext;

public class TGSetVoiceDownAction extends TGActionBase {

	public static final String NAME = "action.beat.general.voice-down";

	public TGSetVoiceDownAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		TGVoiceImpl voice = (TGVoiceImpl) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_VOICE);
		if( voice != null ){
			TGBeatGroup group = voice.getBeatGroup();
			if(!voice.isEmpty() && !voice.isRestVoice() && group != null ){
				Iterator<?> it = group.getVoices().iterator();
				while( it.hasNext() ){
					TGVoice current = (TGVoice)it.next();
					getSongManager(context).getMeasureManager().changeVoiceDirection(current, TGVoice.DIRECTION_DOWN);
				}
			}
		}
	}
}
