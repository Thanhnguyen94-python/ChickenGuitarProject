package app.chickenguitar.android.action.listener.cache.controller;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.undo.TGUndoableManager;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.util.TGContext;

public class TGUpdateLoadedSongController extends TGUpdateItemsController {

	public TGUpdateLoadedSongController() {
		super();
	}

	@Override
	public void update(TGContext context, TGActionContext actionContext) {
		MidiPlayer midiPlayer = MidiPlayer.getInstance(context);
		midiPlayer.reset();
		midiPlayer.getMode().clear();
		// TAM THOI (T100) - go sau khi do xong
		try { MidiPlayer cgP = MidiPlayer.getInstance(context); android.util.Log.i("CGMETRO", "loadedSong truoc resetChannels | outputPort=" + (cgP.getOutputPort() != null) + " | routerIds=" + cgP.getChannelRouter().getMidiChannelIds()); } catch (Throwable cgT) { android.util.Log.i("CGMETRO", "loadedSong truoc resetChannels | unknown"); }
		midiPlayer.resetChannels();

		TGUndoableManager.getInstance(context).discardAllEdits();

		// Ensure percussion channel, required for features like metronome and count down
		TGSongManager mgr = actionContext.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG_MANAGER);
		if (mgr != null) {
			TGSong song = actionContext.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG);
			if (song != null) {
				mgr.ensurePercussionChannel(song);
				// TAM THOI (T100) - go sau khi do xong
				try { MidiPlayer cgP = MidiPlayer.getInstance(context); android.util.Log.i("CGMETRO", "loadedSong sau ensurePercussion | outputPort=" + (cgP.getOutputPort() != null) + " | routerIds=" + cgP.getChannelRouter().getMidiChannelIds() + " | songChannels=" + song.countChannels()); } catch (Throwable cgT) { android.util.Log.i("CGMETRO", "loadedSong sau ensurePercussion | unknown"); }
			}
		}


		this.findUpdateBuffer(context).requestUpdateLoadedSong();

		super.update(context, actionContext);
	}
}
