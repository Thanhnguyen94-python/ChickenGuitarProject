package app.chickenguitar.graphics.control.print;

import app.chickenguitar.graphics.control.TGController;
import app.chickenguitar.graphics.control.TGLayoutStyles;
import app.chickenguitar.graphics.control.TGResourceBuffer;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.ui.resource.UIResourceFactory;

public class TGPrintController implements TGController {

	private TGSong song;
	private TGSongManager songManager;
	private UIResourceFactory resourceFactory;
	private TGResourceBuffer resourceBuffer;
	private TGLayoutStyles styles;

	public TGPrintController(TGSong song, TGSongManager songManager, UIResourceFactory resourceFactory, TGLayoutStyles styles){
		this.song = song;
		this.songManager = songManager;
		this.styles = styles;
		this.resourceFactory = resourceFactory;
		this.resourceBuffer = new TGResourceBuffer();
	}

	public TGSong getSong() {
		return song;
	}

	public TGSongManager getSongManager() {
		return this.songManager;
	}

	public UIResourceFactory getResourceFactory(){
		return this.resourceFactory;
	}

	public TGResourceBuffer getResourceBuffer() {
		return this.resourceBuffer;
	}

	public TGLayoutStyles getStyles(){
		return this.styles;
	}

	public int getTrackSelection() {
		return -1;
	}

	public boolean isRunning(TGBeat beat) {
		return false;
	}

	public boolean isRunning(TGMeasure measure) {
		return false;
	}

	public boolean isLoopSHeader(TGMeasureHeader measureHeader) {
		return false;
	}

	public boolean isLoopEHeader(TGMeasureHeader measureHeader) {
		return false;
	}
}
