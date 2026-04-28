package app.chickenguitar.android.action.impl.intent;

import android.content.Intent;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionException;
import app.chickenguitar.action.TGActionManager;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.action.impl.storage.uri.TGUriReadAction;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.util.TGContext;

public class TGProcessIntentAction extends TGActionBase{

	public static final String NAME = "action.intent.process";

	public static final String ATTRIBUTE_ACTIVITY = TGActivity.class.getName();

	public TGProcessIntentAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(final TGActionContext context) {
		try{
			TGActivity activity = context.getAttribute(ATTRIBUTE_ACTIVITY);

			Intent intent = activity.getIntent();
			if( intent != null && Intent.ACTION_VIEW.equals(intent.getAction())) {
				context.setAttribute(TGUriReadAction.ATTRIBUTE_URI, intent.getData());

				TGActionManager.getInstance(getContext()).execute(TGUriReadAction.NAME, context);
			}
		} catch(Throwable throwable){
			throw new TGActionException(throwable);
		}
	}
}