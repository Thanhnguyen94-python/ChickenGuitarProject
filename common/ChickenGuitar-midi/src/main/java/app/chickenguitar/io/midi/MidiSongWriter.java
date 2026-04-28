package app.chickenguitar.io.midi;

import app.chickenguitar.gm.GMChannelRouter;
import app.chickenguitar.gm.GMChannelRouterConfigurator;
import app.chickenguitar.io.base.TGFileFormatException;
import app.chickenguitar.io.base.TGSongWriter;
import app.chickenguitar.io.base.TGSongWriterHandle;
import app.chickenguitar.player.base.MidiSequenceParser;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGSong;

public class MidiSongWriter extends MidiFileFormat implements TGSongWriter {

	public MidiSongWriter() {
		super();
	}

	public void write(TGSongWriterHandle handle) throws TGFileFormatException {
		try {
			TGSong tgSong = handle.getSong();
			TGSongManager tgSongManager = new TGSongManager();

			GMChannelRouter gmChannelRouter = new GMChannelRouter();
			GMChannelRouterConfigurator gmChannelRouterConfigurator = new GMChannelRouterConfigurator(gmChannelRouter);
			gmChannelRouterConfigurator.configureRouter(tgSong.getChannels());

			MidiSettings settings = handle.getContext().getAttribute(MidiSettings.class.getName());
			if( settings == null ) {
				settings = MidiSettings.getDefaults();
			}
			MidiSequenceParser midiSequenceParser = new MidiSequenceParser(tgSong, tgSongManager, settings.getFlags());
			midiSequenceParser.setTranspose(settings.getTranspose());
			midiSequenceParser.parse(new MidiSequenceHandlerImpl((tgSong.countTracks() + 1), gmChannelRouter, handle.getOutputStream()));
		} catch (Throwable e) {
			throw new TGFileFormatException(e);
		}
	}
}
