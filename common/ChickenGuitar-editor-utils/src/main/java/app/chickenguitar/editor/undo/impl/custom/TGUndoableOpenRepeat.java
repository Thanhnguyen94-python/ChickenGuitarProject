package app.chickenguitar.editor.undo.impl.custom;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.composition.TGRepeatOpenAction;
import app.chickenguitar.editor.undo.TGCannotRedoException;
import app.chickenguitar.editor.undo.TGCannotUndoException;
import app.chickenguitar.editor.undo.impl.TGUndoableEditBase;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.util.TGContext;

public class TGUndoableOpenRepeat extends TGUndoableEditBase{

	private int doAction;
	private long position;

	private TGUndoableOpenRepeat(TGContext context){
		super(context);
	}

	public void redo(TGActionContext actionContext) throws TGCannotRedoException {
		if(!canRedo()){
			throw new TGCannotRedoException();
		}
		this.changeOpenRepeat(actionContext, getMeasureHeaderAt(this.position));
		this.doAction = UNDO_ACTION;
	}

	public void undo(TGActionContext actionContext) throws TGCannotUndoException {
		if(!canUndo()){
			throw new TGCannotUndoException();
		}
		this.changeOpenRepeat(actionContext, getMeasureHeaderAt(this.position));
		this.doAction = REDO_ACTION;
	}

	public boolean canRedo() {
		return (this.doAction == REDO_ACTION);
	}

	public boolean canUndo() {
		return (this.doAction == UNDO_ACTION);
	}

	public static TGUndoableOpenRepeat startUndo(TGContext context, TGMeasureHeader header){
		TGUndoableOpenRepeat undoable = new TGUndoableOpenRepeat(context);
		undoable.doAction = UNDO_ACTION;
		undoable.position = header.getStart();

		return undoable;
	}

	public TGUndoableOpenRepeat endUndo(){
		return this;
	}

	public TGMeasureHeader getMeasureHeaderAt(Long start) {
		return getSongManager().getMeasureHeaderAt(getSong(), start);
	}

	public void changeOpenRepeat(TGActionContext context, TGMeasureHeader header) {
		TGActionProcessor tgActionProcessor = this.createByPassUndoableAction(TGRepeatOpenAction.NAME);
		tgActionProcessor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_HEADER, header);
		this.processByPassUndoableAction(tgActionProcessor, context);
	}
}
