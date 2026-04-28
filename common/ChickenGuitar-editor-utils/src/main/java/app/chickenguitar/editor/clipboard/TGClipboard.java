package app.chickenguitar.editor.clipboard;

import app.chickenguitar.song.helpers.TGStoredBeatList;
import app.chickenguitar.song.helpers.TGSongSegment;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.singleton.TGSingletonFactory;
import app.chickenguitar.util.singleton.TGSingletonUtil;

public class TGClipboard {

	private TGSongSegment segment;		// if measures are copied
	private TGStoredBeatList beats;		// if selection is copied

	private TGClipboard() {
		super();
	}

	public TGSongSegment getSegment() {
		return segment;
	}

	public TGStoredBeatList getBeats() {
		return beats;
	}

	public boolean hasContents() {
		return this.segment != null || this.beats != null;
	}

	public void setData(TGSongSegment data) {
		this.segment = data;
		this.beats = null;
	}

	public void setData(TGStoredBeatList beats) {
		this.beats = beats;
		this.segment = null;
	}

	public static TGClipboard getInstance(TGContext context) {
		return TGSingletonUtil.getInstance(context, TGClipboard.class.getName(), new TGSingletonFactory<TGClipboard>() {
			public TGClipboard createInstance(TGContext context) {
				return new TGClipboard();
			}
		});
	}
}
