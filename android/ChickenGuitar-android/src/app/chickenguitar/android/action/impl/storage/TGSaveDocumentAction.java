package app.chickenguitar.android.action.impl.storage;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.storage.TGStorageManager;
import app.chickenguitar.util.TGContext;

public class TGSaveDocumentAction extends TGActionBase {

	public static final String NAME = "action.storage.save-document";

	public TGSaveDocumentAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(final TGActionContext context) {
		TGStorageManager.getInstance(this.getContext()).saveDocument();
	}
}