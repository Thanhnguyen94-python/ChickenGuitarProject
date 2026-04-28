package app.chickenguitar.event;

public interface TGEventListener {

	public void processEvent(TGEvent event) throws TGEventException;
}
