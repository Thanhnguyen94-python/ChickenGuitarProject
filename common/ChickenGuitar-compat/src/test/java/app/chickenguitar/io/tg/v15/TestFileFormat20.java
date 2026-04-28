package app.chickenguitar.io.tg.v15;


import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import static org.junit.jupiter.api.Assertions.assertTrue;

import app.chickenguitar.io.base.TGFileFormatUtils;
import app.chickenguitar.io.base.TGSongReaderHandle;
import app.chickenguitar.io.base.TGSongWriterHandle;
import app.chickenguitar.song.factory.TGFactory;
import app.chickenguitar.song.managers.TGSongManager;

import org.junit.jupiter.api.Test;

/* Objective of this class is to test file format 2.0: compressed xml
 * especially the absence of regression with binary file format (1.5)
 *
 * Formally, this class tests app.chickenguitar.io.tg package in chickenguitar-lib
 * but to proceed it requires access to both packages app.chickenguitar.io.tg and app.chickenguitar.io.tg.v15
 * so it cannot be implemented in chickenguitar-lib (this would create a circular dependency with chickenguitar-compat)
 */

public class TestFileFormat20 {
	private TGSongManager songManager;
	
	public TestFileFormat20() {
		this.songManager = new TGSongManager();
	}
	
	@Test
	/* test full backward compatibility of file format 2.0 with ChickenGuitar file format 1.5
	 * important note: to succeed, file provided to this test MUST have been written by ChickenGuitar version >= 1.6.3
	 * version 1.6.3 introduced a modification (79512b9): keySignature is NOT stored for percussion tracks (meaningless)
	 * binary comparison between .tg files written by versions before and after 1.6.3 already fails
	 */
	public void testFileFormatEquivalence() throws FileNotFoundException, Throwable {
		assertTrue(xmlFileIsEquivalent("Untitled_15.tg", false));
		assertTrue(xmlFileIsEquivalent("Untitled_15.tg", true));
		// "reference" file is a .tg file containing many (all?) different elements of a ChickenGuitar file
		// i.e. song attributes, channels, measureHeaders, tracks, measures, voices, notes, effects, ...
		assertTrue(xmlFileIsEquivalent("reference_15.tg",false));
		assertTrue(xmlFileIsEquivalent("reference_15.tg",true));
	}

	/* check file format equivalence:
	 * - import .tg v1.5 file into song
	 * - save song under .tg format 2.0
	 * - import .tg format 2.0 into song
	 * - save song as .tg format 1.5
	 * - compare with original .tg file, shall be identical
	 */
	private boolean xmlFileIsEquivalent(String resourceFileName, boolean compress) throws FileNotFoundException, Throwable {
		TGFactory factory = new TGFactory();
		// load original tg file
		File original = new File(getClass().getClassLoader().getResource(resourceFileName).getFile());
		byte[] bufferOriginal = TGFileFormatUtils.getBytes(new FileInputStream(original));
		TGSongReaderHandle handleRead = new TGSongReaderHandle();
		handleRead.setFactory(factory);
		handleRead.setInputStream(new ByteArrayInputStream(bufferOriginal));
		new app.chickenguitar.io.tg.v15.TGSongReaderImpl().read(handleRead);
		// this step is normally performed by TGReadSongAction or TGTemplateManager
		this.songManager.updatePreciseStart(handleRead.getSong());

		// save song under xml format in byte buffer
		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
		TGSongWriterHandle handleWrite = new TGSongWriterHandle();
		handleWrite.setFactory(factory);
		handleWrite.setSong(handleRead.getSong());
		handleWrite.setOutputStream(outputStream);
		app.chickenguitar.io.tg.TGSongWriterImpl writer = new app.chickenguitar.io.tg.TGSongWriterImpl();
		if (compress) {
			writer.write(handleWrite);
		} else {
			writer.writeContent(handleWrite);
		}

		// load xml format
		handleRead.setSong(null);
		byte[] bufferXml = outputStream.toByteArray();
		handleRead.setInputStream(new ByteArrayInputStream(bufferXml));
		app.chickenguitar.io.tg.TGSongReaderImpl reader = new app.chickenguitar.io.tg.TGSongReaderImpl();
		if (compress) {
			reader.read(handleRead);
		} else {
			reader.readContent(handleRead, handleRead.getInputStream());
		}
		// save under tg format in byte buffer
		outputStream = new ByteArrayOutputStream();
		handleWrite.setSong(handleRead.getSong());
		handleWrite.setOutputStream(outputStream);
		handleWrite.setFormat(app.chickenguitar.io.tg.TGStream.TG_FORMAT);
		new app.chickenguitar.io.tg.v15.TGSongWriterImpl().write(handleWrite);
		byte[] bufferFinal = outputStream.toByteArray();

		// compare
		if (bufferFinal.length != bufferOriginal.length) {
			return false;
		}
		for (int i=0; i<bufferOriginal.length; i++) {
			if (bufferFinal[i] != bufferFinal[i]) {
				return false;
			}
		}
		return true;
	}
}
