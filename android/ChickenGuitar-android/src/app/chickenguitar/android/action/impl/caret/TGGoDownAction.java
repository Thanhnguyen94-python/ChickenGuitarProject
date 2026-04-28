package app.chickenguitar.android.action.impl.caret;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.util.TGContext;

public class TGGoDownAction extends TGActionBase{

	public static final String NAME = "action.caret.go-down";

	public TGGoDownAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		getEditor().getCaret().moveDown();
	}
}
