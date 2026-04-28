package app.chickenguitar.editor.undo.impl.song;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.song.TGCopySongFromAction;
import app.chickenguitar.editor.undo.TGCannotRedoException;
import app.chickenguitar.editor.undo.TGCannotUndoException;
import app.chickenguitar.editor.undo.impl.TGUndoableEditBase;
import app.chickenguitar.song.factory.TGFactory;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.util.TGContext;

public class TGUndoableSongGeneric extends TGUndoableEditBase {

	private int doAction;
	private TGSong undoSong;
	private TGSong redoSong;

	private TGUndoableSongGeneric(TGContext context){
		super(context);
	}

	public void redo(TGActionContext actionContext) throws TGCannotRedoException {
		if(!canRedo()){
			throw new TGCannotRedoException();
		}
		this.copySongFrom(actionContext, getSong(), this.redoSong);
		this.doAction = UNDO_ACTION;
	}

	public void undo(TGActionContext actionContext) throws TGCannotUndoException {
		if(!canUndo()){
			throw new TGCannotUndoException();
		}
		this.copySongFrom(actionContext, getSong(), this.undoSong);
		this.doAction = REDO_ACTION;
	}

	public boolean canRedo() {
		return (this.doAction == REDO_ACTION);
	}

	public boolean canUndo() {
		return (this.doAction == UNDO_ACTION);
	}

	public static TGUndoableSongGeneric startUndo(TGContext context){
		TGUndoableSongGeneric undoable = new TGUndoableSongGeneric(context);
		undoable.doAction = UNDO_ACTION;
		undoable.undoSong = getSong(context).clone(new TGFactory());
		return undoable;
	}

	public TGUndoableSongGeneric endUndo(){
		this.redoSong = getSong(getContext()).clone(new TGFactory());
		return this;
	}

	public void copySongFrom(TGActionContext context, TGSong song, TGSong from) {
		TGActionProcessor tgActionProcessor = this.createByPassUndoableAction(TGCopySongFromAction.NAME);
		tgActionProcessor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG, song);
		tgActionProcessor.setAttribute(TGCopySongFromAction.ATTRIBUTE_FROM, from);
		this.processByPassUndoableAction(tgActionProcessor, context);
	}
}
