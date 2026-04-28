package app.chickenguitar.editor.action.file;

import java.io.InputStream;
import java.io.OutputStream;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionException;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.io.base.TGFileFormat;
import app.chickenguitar.io.base.TGFileFormatException;
import app.chickenguitar.io.base.TGFileFormatManager;
import app.chickenguitar.io.base.TGSongWriterHandle;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.util.TGContext;

public class TGWriteSongAction extends TGSongPersistenceActionBase {

	public static final String NAME = "action.song.write";

	public static final String ATTRIBUTE_OUTPUT_STREAM = InputStream.class.getName();

	public TGWriteSongAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context){
		try{
			OutputStream stream = (OutputStream) context.getAttribute(ATTRIBUTE_OUTPUT_STREAM);
			TGFileFormat fileFormat = (TGFileFormat) context.getAttribute(ATTRIBUTE_FORMAT);
			TGSong song = (TGSong) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG);
			TGSongManager songManager = getSongManager(context);

			TGSongWriterHandle tgSongWriterHandle = new TGSongWriterHandle();
			tgSongWriterHandle.setFactory(songManager.getFactory());
			tgSongWriterHandle.setSong(song);
			tgSongWriterHandle.setFormat(fileFormat);
			tgSongWriterHandle.setOutputStream(stream);
			tgSongWriterHandle.setContext(this.findSongStreamContext(context));
			tgSongWriterHandle.getContext().setAttribute(ATTRIBUTE_MIME_TYPE, context.getAttribute(ATTRIBUTE_MIME_TYPE));
			tgSongWriterHandle.getContext().setAttribute(ATTRIBUTE_FORMAT_CODE, context.getAttribute(ATTRIBUTE_FORMAT_CODE));

			TGFileFormatManager.getInstance(getContext()).write(tgSongWriterHandle);
		} catch(TGFileFormatException e){
			throw new TGActionException(e);
		}
	}
}
