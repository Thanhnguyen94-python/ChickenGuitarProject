package app.chickenguitar.graphics.control;

import app.chickenguitar.song.factory.TGFactory;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGChord;
import app.chickenguitar.song.models.TGLyric;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGText;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.song.models.TGVoice;

public class TGFactoryImpl extends TGFactory{

	public TGFactoryImpl(){
		super();
	}

	public TGMeasureHeader newHeader(){
		return new TGMeasureHeaderImpl(this);
	}

	public TGTrack newTrack(){
		return new TGTrackImpl(this);
	}

	public TGMeasure newMeasure(TGMeasureHeader header){
		return new TGMeasureImpl(header);
	}

	public TGNote newNote(){
		return new TGNoteImpl(this);
	}

	public TGBeat newBeat(){
		return new TGBeatImpl(this);
	}

	public TGVoice newVoice(int index){
		return new TGVoiceImpl(this, index);
	}

	public TGLyric newLyric(){
		return new TGLyricImpl();
	}

	public TGChord newChord(int length){
		return new TGChordImpl(length);
	}

	public TGText newText(){
		return new TGTextImpl();
	}
}
