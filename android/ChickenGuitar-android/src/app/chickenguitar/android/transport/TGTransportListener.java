package app.chickenguitar.android.transport;

import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.activity.TGActivityController;
import app.chickenguitar.editor.TGEditorManager;
import app.chickenguitar.event.TGEvent;
import app.chickenguitar.event.TGEventListener;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.player.base.MidiPlayerEvent;
import app.chickenguitar.thread.TGThreadLoop;
import app.chickenguitar.thread.TGThreadManager;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.error.TGErrorManager;

public class TGTransportListener implements TGEventListener{

	private TGContext context;

	public TGTransportListener(TGContext context){
		this.context = context;
	}

	public void startLoop() {
		TGThreadManager.getInstance(this.context).loop(new TGThreadLoop() {
			public Long process() {
				return (processLoop() ? 25 : BREAK);
			}
		});
	}

	public boolean processLoop() {
		try {
			TGEditorManager tgEditorManager = TGEditorManager.getInstance(TGTransportListener.this.context);
			TGTransport tgTransport = TGTransport.getInstance(TGTransportListener.this.context);
			MidiPlayer midiPlayer = MidiPlayer.getInstance(TGTransportListener.this.context);
			if( midiPlayer.isRunning() ) {
				tgEditorManager.lock();
				try {
					tgTransport.getCache().updatePlayMode();
				} finally {
					tgEditorManager.unlock();
				}

				if( tgTransport.getCache().shouldRedraw() ) {
					tgEditorManager.redrawPlayingNewBeat();
				}
				return true;
			} else {
				TGTransportListener.this.notifyStopped();
			}
		} catch (Throwable throwable) {
			TGErrorManager.getInstance(TGTransportListener.this.context).handleError(throwable);
		}
		return false;
	}

	public void notifyStarted() {
		TGEditorManager tgEditorManager = TGEditorManager.getInstance(TGTransportListener.this.context);
		tgEditorManager.asyncRunLocked(new Runnable() {
			public void run() {
				try {
					TGTransport tgTransport = TGTransport.getInstance(TGTransportListener.this.context);
					tgTransport.getCache().reset();

					TGActivity activity = TGActivityController.getInstance(TGTransportListener.this.context).getActivity();
					if( activity != null ) {
						activity.updateCache(true);
						activity.setDisplayOn(true);
					}

					TGTransportListener.this.startLoop();
				} catch (Throwable throwable) {
					TGErrorManager.getInstance(TGTransportListener.this.context).handleError(throwable);
				}
			}
		});
	}

	public void notifyStopped() {
		TGEditorManager tgEditorManager = TGEditorManager.getInstance(TGTransportListener.this.context);
		tgEditorManager.asyncRunLocked(new Runnable() {
			public void run() {
				try {
					TGTransport tgTransport = TGTransport.getInstance(TGTransportListener.this.context);
					tgTransport.gotoPlayerPosition();
					tgTransport.getCache().reset();
					TGActivity activity = TGActivityController.getInstance(TGTransportListener.this.context).getActivity();
					if( activity != null ) {
						activity.setDisplayOn(false);
					}
				} catch (Throwable throwable) {
					TGErrorManager.getInstance(TGTransportListener.this.context).handleError(throwable);
				}
			}
		});
	}

	public void processEvent(TGEvent event) {
		if( MidiPlayerEvent.EVENT_TYPE.equals(event.getEventType()) ) {
			int type = ((Integer)event.getAttribute(MidiPlayerEvent.PROPERTY_NOTIFICATION_TYPE)).intValue();
			if( type == MidiPlayerEvent.NOTIFY_STARTED ){
				this.notifyStarted();
			} else if( type == MidiPlayerEvent.NOTIFY_STOPPED ){
				this.notifyStopped();
			}
		}
	}
}
