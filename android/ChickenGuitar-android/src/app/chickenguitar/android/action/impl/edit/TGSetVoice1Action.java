package app.chickenguitar.android.action.impl.edit;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.util.TGContext;

public class TGSetVoice1Action extends TGActionBase{

	public static final String NAME = "action.edit.voice-1";

	public TGSetVoice1Action(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		getEditor().getCaret().setVoice(0);
	}
}
