package app.chickenguitar.graphics.control;

import app.chickenguitar.song.models.TGLyric;
import app.chickenguitar.ui.resource.UIPainter;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.graphics.control.TGNoteImpl;

public class TGLyricImpl extends TGLyric{

	private int height;
	private int nextIndex = 0;

	public TGLyricImpl(){
		this.height = 0;
	}

	public void setFrom(int from) {
		super.setFrom(from);
		this.update();
	}

	public void setLyrics(String lyrics) {
		super.setLyrics(lyrics);
		this.update();
	}

	private void update(){
		this.height = (this.isEmpty()?0:25);
	}

	public void start(){
		this.start(0);
	}

	public void start(int index){
		this.nextIndex = index;
	}

	public void setCurrentMeasure(TGMeasureImpl measure) {
		if (measure.getNumber() >= getFrom()) {
			measure.setLyricBeatIndex(this.nextIndex);
			// Đếm số beat có lyric (không phải rest và không phải tied beat)
			int meaningfulBeats = 0;
			for (int i = 0; i < measure.countBeats(); i++) {
				TGBeatImpl beat = (TGBeatImpl) measure.getBeat(i);
				if (!beat.isRestBeat() && !isTiedBeat(beat)) {
					meaningfulBeats++;
				}
			}
			this.nextIndex += meaningfulBeats;
		} else {
			measure.setLyricBeatIndex(-1);
			this.start();
		}
	}
	private boolean isTiedBeat(TGBeatImpl beat) {
		for (int v = 0; v < beat.countVoices(); v++) {
			TGVoiceImpl voice = beat.getVoiceImpl(v);
			if (voice != null && !voice.isRestVoice()) {
				for (int n = 0; n < voice.countNotes(); n++) {
					TGNote note = voice.getNote(n);
					if (note instanceof TGNoteImpl) {
						TGNoteImpl noteImpl = (TGNoteImpl) note;
						if (noteImpl.isTiedNote()) {
							return true; // Có ít nhất một note tied -> bỏ qua beat này
						}
					}
				}
			}
		}
		return false; // Không có note tied nào -> không bỏ qua
	}

	public void paintCurrentNoteBeats(UIPainter painter, TGLayout layout, TGMeasureImpl currentMeasure, float fromX, float fromY) {
		int from = currentMeasure.getLyricBeatIndex();
		String[] beats = getLyricBeats();
		if (beats != null && from >= 0 && from < beats.length) {
			int beatIndex = 0;
			for (int i = 0; i < currentMeasure.countBeats(); i++) {
				TGBeatImpl beat = (TGBeatImpl) currentMeasure.getBeat(i);
				// Chỉ xử lý beat không rest và không tied
				if (!beat.isRestBeat() && !isTiedBeat(beat)) {
					if ((from + beatIndex) < beats.length) {
						String str = beats[from + beatIndex].trim();
						if (str.length() > 0) {
							float x = (fromX + beat.getPosX() + beat.getSpacing(layout));
							layout.setLyricStyle(painter, (layout.isPlayModeEnabled() && beat.isPlaying(layout)));
							float lyricY = fromY + currentMeasure.getTs().getPosition(TGTrackSpacing.POSITION_LYRIC);
							float centeredY = lyricY + (this.getHeight() / 2f) + (painter.getFMBaseLine() / 2f);
							painter.drawString(str, x, centeredY);
						}
					}
					beatIndex++;
				}
				// Nếu beat rest hoặc tied -> không tăng beatIndex
			}
		}
	}

	public int getHeight(){
		return this.height;
	}

	@Override
	public void copyFrom(TGLyric lyric) {
		super.copyFrom(lyric);
		this.update();
	}
}
