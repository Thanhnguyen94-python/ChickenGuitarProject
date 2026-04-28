package app.chickenguitar.io.ascii;

import app.chickenguitar.io.base.TGFileFormat;
import app.chickenguitar.io.base.TGFileFormatException;
import app.chickenguitar.io.base.TGSongWriter;
import app.chickenguitar.io.base.TGSongWriterHandle;

public class ASCIISongWriter implements TGSongWriter {

	public ASCIISongWriter() {
		super();
	}

	public TGFileFormat getFileFormat() {
		return new TGFileFormat("ASCII", "text/x-tab", new String[]{"tab"});
	}

	public void write(TGSongWriterHandle handle) throws TGFileFormatException {
		try{
			new ASCIITabOutputStream(handle.getOutputStream()).writeSong(handle.getSong());
		}catch(Throwable throwable){
			throw new TGFileFormatException(throwable);
		}
	}
}