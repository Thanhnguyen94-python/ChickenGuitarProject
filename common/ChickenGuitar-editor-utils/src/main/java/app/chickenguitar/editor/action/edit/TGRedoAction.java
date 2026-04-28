package app.chickenguitar.editor.action.edit;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionException;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.editor.undo.TGCannotRedoException;
import app.chickenguitar.editor.undo.TGUndoableManager;
import app.chickenguitar.util.TGContext;

public class TGRedoAction extends TGActionBase {

	public static final String NAME = "action.edit.redo";

	public TGRedoAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		try {
			TGUndoableManager tgUndoableManager = TGUndoableManager.getInstance(this.getContext());
			if( tgUndoableManager.canRedo()){
				tgUndoableManager.redo(context);
			}
		} catch (TGCannotRedoException e) {
			throw new TGActionException(e);
		}
	}
}

