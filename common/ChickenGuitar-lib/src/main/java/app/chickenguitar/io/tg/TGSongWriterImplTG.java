package app.chickenguitar.io.tg;

import app.chickenguitar.io.base.TGFileFormat;

public class TGSongWriterImplTG extends TGSongWriterImpl {

	@Override
	public TGFileFormat getFileFormat() {
		return TG_FORMAT_TG;
	}
}