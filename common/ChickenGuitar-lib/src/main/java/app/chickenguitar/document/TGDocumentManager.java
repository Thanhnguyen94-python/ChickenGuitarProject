package app.chickenguitar.document;

import app.chickenguitar.graphics.control.TGFactoryImpl;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.singleton.TGSingletonFactory;
import app.chickenguitar.util.singleton.TGSingletonUtil;

public class TGDocumentManager {

	private TGSongManager songManager;
	private TGSong song;

	private TGDocumentManager() {
		this.songManager = new TGSongManager(new TGFactoryImpl());
		this.song = this.songManager.newSong();
	}

	public TGSongManager getSongManager() {
		return songManager;
	}

	public TGSong getSong() {
		return song;
	}

	public void setSong(TGSong song) {
		if( song != null ){
			this.song = song;
			this.songManager.autoCompleteSilences(this.song);
		}
	}

	public static TGDocumentManager getInstance(TGContext context) {
		return TGSingletonUtil.getInstance(context, TGDocumentManager.class.getName(), new TGSingletonFactory<TGDocumentManager>() {
			public TGDocumentManager createInstance(TGContext context) {
				return new TGDocumentManager();
			}
		});
	}
}
