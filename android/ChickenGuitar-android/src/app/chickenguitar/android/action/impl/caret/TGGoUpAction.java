package app.chickenguitar.android.action.impl.caret;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.util.TGContext;

public class TGGoUpAction extends TGActionBase {

	public static final String NAME = "action.caret.go-up";

	public TGGoUpAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		getEditor().getCaret().moveUp();
	}
}