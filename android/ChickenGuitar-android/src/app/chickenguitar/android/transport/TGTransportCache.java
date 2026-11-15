package app.chickenguitar.android.transport;

import app.chickenguitar.android.util.MidiTickUtil;
import app.chickenguitar.android.view.tablature.TGCaret;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.graphics.control.TGBeatImpl;
import app.chickenguitar.graphics.control.TGMeasureImpl;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;

public class TGTransportCache {

	/** Khong suy doan qua xa khi vong lap transport bi nghen. */
	private static final double MAX_EXTRAPOLATE_MS = 120d;
	/** Chan tren/duoi toc do tick, de mot lan nhay vi tri khong lam hong uoc luong. */
	private static final double MIN_TICKS_PER_MS = 0.05d;
	private static final double MAX_TICKS_PER_MS = 30d;

	private TGContext context;

	private int playTrack;
	private long playTick;
	private long playStart;
	private long playBeatEnd;
	private boolean playChanges;
	private boolean playUpdate;
	private TGBeatImpl playBeat;
	private TGMeasureImpl playMeasure;

	/** Moc dong ho (nanoTime) cua lan cuoi {@link #playStart} duoc cap nhat. */
	private long playStartTime;
	/** Toc do troi cua ban nhac: tick tren mot mili giay, tu do bang chinh so lieu that. */
	private double ticksPerMilli;

	public TGTransportCache(TGContext context){
		this.context = context;
		this.reset();
	}

	public void reset(){
		this.playBeat = null;
		this.playMeasure = null;
		this.playUpdate = false;
		this.playChanges = false;
		this.playTrack =  0;
		this.playTick = 0;
		this.playStart = 0;
		this.playBeatEnd = 0;
		this.playStartTime = 0;
		this.ticksPerMilli = 0d;
	}

	public void updatePlayMode(){
		this.playUpdate = true;
		this.getPlayBeat();
	}

	public TGBeatImpl getPlayBeat(){
		if( this.playUpdate ){
			this.playChanges = false;

			MidiPlayer player = MidiPlayer.getInstance(this.context);
			TGSongManager manager = TGDocumentManager.getInstance(this.context).getSongManager();
			if( this.isPlaying() ){
				TGCaret caret = TGSongViewController.getInstance(this.context).getCaret();
				TGTrack track = caret.getTrack();

				long tick = player.getTickPosition();
				long start = this.playStart + (tick - this.playTick);
				if(this.playMeasure == null || start < this.playMeasure.getStart() || start > (this.playMeasure.getStart() + this.playMeasure.getLength())){
					this.playMeasure = null;
					start = MidiTickUtil.getStart(this.context, tick);
				}

				if(this.playMeasure == null || this.playBeatEnd == 0 || start > this.playBeatEnd || start < this.playStart || track.getNumber() != this.playTrack){
					this.playBeat = null;
					this.playBeatEnd = 0;
					this.playChanges = true;

					if(this.playMeasure == null || !this.playMeasure.hasTrack(track.getNumber())  || !isPlaying(this.playMeasure)){
						this.playMeasure = (TGMeasureImpl)manager.getTrackManager().getMeasureAt(track,start);
					}
					if (this.playMeasure != null && !isPlayingCountDown()) {
						this.playBeat = (TGBeatImpl)manager.getMeasureManager().getBeatIn(this.playMeasure, start);
						if(this.playBeat != null){
							TGBeat next = manager.getMeasureManager().getNextBeat(this.playMeasure.getBeats(), this.playBeat);
							if( next != null ){
								this.playBeatEnd = next.getStart();
							}else{
								TGDuration duration = manager.getMeasureManager().getMinimumDuration(this.playBeat);
								this.playBeatEnd = (this.playBeat.getStart() + duration.getTime());
							}
						}
					}
				}
				this.updateTickRate(start);

				this.playTrack = track.getNumber();
				this.playTick = tick;
				this.playStart = start;
			}
			this.playUpdate = false;
		}
		return this.playBeat;
	}

	/**
	 * Uoc luong toc do troi cua ban nhac (tick / mili giay) tu chinh hai lan
	 * cap nhat lien tiep. Tu do bang so lieu that nen dung cho moi tempo, ke ca
	 * khi bai co doi tempo giua chung, va khong phai hoi MidiPlayer (hoi se
	 * phai cho khoa cua luong phat).
	 */
	private void updateTickRate(long start){
		long now = System.nanoTime();
		if( this.playStartTime != 0 && start > this.playStart ){
			double millis = (now - this.playStartTime) / 1000000d;
			if( millis >= 5d ){
				double rate = (start - this.playStart) / millis;
				if( rate >= MIN_TICKS_PER_MS && rate <= MAX_TICKS_PER_MS ){
					// Lam min de mot lan nhay vi tri (tua bai, lap lai) khong lam lech han
					this.ticksPerMilli = (this.ticksPerMilli <= 0d ? rate : (this.ticksPerMilli * 0.7d + rate * 0.3d));
				}
			}
		}
		this.playStartTime = now;
	}

	/**
	 * Vi tri dang phat tinh THEO DONG HO, khong phai theo "not dang phat".
	 *
	 * {@link #playStart} chi nhich moi khi vong lap transport chay (25ms mot lan),
	 * con man hinh ve 60 khung/giay. Ham nay cong them phan thoi gian da troi qua
	 * ke tu lan cap nhat cuoi, nho vay moi khung hinh co mot vi tri khac nhau va
	 * ban nhac troi deu thay vi dung im roi giat theo tung not.
	 */
	public long getSmoothStart(){
		if( this.playStartTime == 0 || this.ticksPerMilli <= 0d || !this.isPlaying() ){
			return this.playStart;
		}
		double millis = (System.nanoTime() - this.playStartTime) / 1000000d;
		if( millis <= 0d ){
			return this.playStart;
		}
		if( millis > MAX_EXTRAPOLATE_MS ){
			millis = MAX_EXTRAPOLATE_MS;
		}
		return this.playStart + (long)(this.ticksPerMilli * millis);
	}

	public long getPlayTick(){
		return this.playTick;
	}

	public long getPlayStart(){
		return this.playStart;
	}

	public TGMeasureImpl getPlayMeasure(){
		return this.playMeasure;
	}

	public boolean shouldRedraw(){
		return this.playChanges;
	}

	public boolean isPlaying(){
		return MidiPlayer.getInstance(this.context).isRunning();
	}

	public boolean isPlayingCountDown(){
		return MidiPlayer.getInstance(this.context).getCountDown().isRunning();
	}

	public boolean isPlaying(TGMeasure measure){
		return (isPlaying() && this.playMeasure != null && measure.equals(this.playMeasure));
	}

	public boolean isPlaying(TGMeasure measure,TGBeat b){
		return (isPlaying(measure) && this.playBeat != null && this.playBeat.getStart() == b.getStart());
	}
}
