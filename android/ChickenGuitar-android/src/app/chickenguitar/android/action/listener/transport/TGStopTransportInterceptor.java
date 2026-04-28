package app.chickenguitar.android.action.listener.transport;

import java.util.ArrayList;
import java.util.List;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionException;
import app.chickenguitar.action.TGActionInterceptor;
import app.chickenguitar.action.TGActionManager;
import app.chickenguitar.android.action.impl.transport.TGTransportStopAction;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.util.TGContext;

public class TGStopTransportInterceptor implements TGActionInterceptor {

	private TGContext context;
	private List<String> actionIds;

	public TGStopTransportInterceptor(TGContext context){
		this.context = context;
		this.actionIds = new ArrayList<String>();
	}

	public boolean containsActionId(String id) {
		return this.actionIds.contains(id);
	}

	public void addActionId(String id) {
		this.actionIds.add(id);
	}

	public void removeActionId(String id) {
		this.actionIds.remove(id);
	}

	public boolean intercept(String id, TGActionContext context) throws TGActionException {
		if( this.containsActionId(id) && MidiPlayer.getInstance(this.context).isRunning() ) {
			TGActionProcessor tgActionProcessor = new TGActionProcessor(this.context, TGTransportStopAction.NAME);
			tgActionProcessor.setOnFinish(executeInterceptedActionThread(id, context));
			tgActionProcessor.process();

			return true;
		}
		return false;
	}

	public Runnable executeInterceptedActionThread(final String actionId, final TGActionContext context) {
		return new Runnable() {
			public void run() {
				new Thread(new Runnable() {
					public void run() {
						executeInterceptedAction(actionId, context);
					}
				}).start();
			}
		};
	}

	public void executeInterceptedAction(String actionId, TGActionContext context) {
		try {
			TGActionManager tgActionManager = TGActionManager.getInstance(this.context);
			tgActionManager.execute(actionId, context);
		} catch (TGActionException e) {
			e.printStackTrace();
		}
	}
}
