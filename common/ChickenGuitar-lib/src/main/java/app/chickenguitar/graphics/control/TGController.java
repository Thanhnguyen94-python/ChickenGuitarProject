package app.chickenguitar.graphics.control;

import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.ui.resource.UIResourceFactory;

public interface TGController {

	public UIResourceFactory getResourceFactory();

	public TGResourceBuffer getResourceBuffer();

	public TGSongManager getSongManager();

	public TGSong getSong();

	public TGLayoutStyles getStyles();

	public int getTrackSelection();

	public boolean isRunning(TGBeat beat);

	public boolean isRunning(TGMeasure measure);

	public boolean isLoopSHeader(TGMeasureHeader measureHeader);

	public boolean isLoopEHeader(TGMeasureHeader measureHeader);
}
