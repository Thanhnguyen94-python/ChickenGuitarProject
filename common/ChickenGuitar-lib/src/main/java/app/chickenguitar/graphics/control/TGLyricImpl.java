package app.chickenguitar.graphics.control;

import app.chickenguitar.song.models.TGLyric;
import app.chickenguitar.ui.resource.UIPainter;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.graphics.control.TGNoteImpl;

public class TGLyricImpl extends TGLyric{

	private int height;
	private int nextIndex = 0;
	private String[] lyricBeats;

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
		this.lyricBeats = null;
	}

	/**
	 * Cat loi bai hat thanh tung tu, NHO LAI ket qua.
	 *
	 * Ban o lop mo hinh chay hai `replaceAll` + mot `split` tren ca bai loi.
	 * Ham nay bi goi cho TUNG o nhip - ca luc tinh be rong lan luc VE - nen o
	 * mot bai loi dai do la mot dong rac va mot dong phep regex moi khung hinh.
	 * Danh sach chi doi khi loi doi, ma luc do `update()` da xoa cache nay.
	 */
	@Override
	public String[] getLyricBeats(){
		if( this.lyricBeats == null ){
			this.lyricBeats = super.getLyricBeats();
		}
		return this.lyricBeats;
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
			this.nextIndex += countMeaningfulBeats(measure);
		} else {
			measure.setLyricBeatIndex(-1);
			this.start();
		}
	}

	/**
	 * Gan truoc chi so tu-dau-tien cho TUNG o nhip cua mot be.
	 *
	 * Vi sao can: `setCurrentMeasure` chi chay LUC VE, trong khi be rong o nhip
	 * duoc tinh som hon han (TGMeasureImpl.create). Muon o nhip no ra du cho
	 * chua chu thi luc tinh be rong da phai biet o nhip nay mang tu nao, nen
	 * phai co mot luot gan chi so chay TRUOC - va luot do phai dung CUNG MOT
	 * phep dem voi luc ve, neu khong chu se duoc chua cho o mot noi va ve ra o
	 * noi khac.
	 */
	public void assignBeatIndexes(TGTrackImpl track) {
		int index = 0;
		int measureCount = track.countMeasures();
		for (int i = 0; i < measureCount; i++) {
			TGMeasureImpl measure = (TGMeasureImpl) track.getMeasure(i);
			if (measure.getNumber() >= getFrom()) {
				measure.setLyricBeatIndex(index);
				index += countMeaningfulBeats(measure);
			} else {
				measure.setLyricBeatIndex(-1);
			}
		}
	}

	/** Số beat mang được một từ: không phải dấu lặng và không phải nốt nối. */
	public int countMeaningfulBeats(TGMeasureImpl measure) {
		int meaningfulBeats = 0;
		for (int i = 0; i < measure.countBeats(); i++) {
			TGBeatImpl beat = (TGBeatImpl) measure.getBeat(i);
			if (!beat.isRestBeat() && !isTiedBeat(beat)) {
				meaningfulBeats++;
			}
		}
		return meaningfulBeats;
	}

	public boolean isTiedBeat(TGBeatImpl beat) {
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
