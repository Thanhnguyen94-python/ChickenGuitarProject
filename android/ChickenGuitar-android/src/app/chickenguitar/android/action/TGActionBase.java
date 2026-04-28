package app.chickenguitar.android.action;

import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.util.TGContext;

public abstract class TGActionBase extends app.chickenguitar.editor.action.TGActionBase {

	public TGActionBase(TGContext context, String name) {
		super(context, name);
	}

	public TGSongViewController getEditor() {
		return TGSongViewController.getInstance(this.getContext());
	}
}
