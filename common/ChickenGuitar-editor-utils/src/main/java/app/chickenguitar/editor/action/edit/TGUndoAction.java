package app.chickenguitar.editor.action.edit;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionException;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.editor.undo.TGCannotUndoException;
import app.chickenguitar.editor.undo.TGUndoableManager;
import app.chickenguitar.util.TGContext;

public class TGUndoAction extends TGActionBase {

	public static final String NAME = "action.edit.undo";

	public TGUndoAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		try {
			TGUndoableManager tgUndoableManager = TGUndoableManager.getInstance(this.getContext());
			if( tgUndoableManager.canUndo()){
				tgUndoableManager.undo(context);
			}
		} catch (TGCannotUndoException e) {
			throw new TGActionException(e);
		}
	}
}

