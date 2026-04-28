package app.chickenguitar.android.action.impl.browser;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionException;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.browser.TGBrowserCollection;
import app.chickenguitar.android.browser.TGBrowserManager;
import app.chickenguitar.android.browser.model.TGBrowserException;
import app.chickenguitar.util.TGContext;

public class TGBrowserRemoveCollectionAction extends TGActionBase{

	public static final String NAME = "action.browser.remove-collection";

	public static final String ATTRIBUTE_COLLECTION = TGBrowserCollection.class.getName();

	public TGBrowserRemoveCollectionAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(final TGActionContext context) {
		try {
			TGBrowserCollection collection = context.getAttribute(ATTRIBUTE_COLLECTION);
			TGBrowserManager browserManager = TGBrowserManager.getInstance(getContext());

			browserManager.removeCollection(collection);
			browserManager.storeCollections();
		} catch (TGBrowserException e) {
			throw new TGActionException(e);
		}
	}
}
