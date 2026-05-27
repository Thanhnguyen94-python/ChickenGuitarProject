package app.chickenguitar.player.base;

import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.song.models.TGVelocities;
import app.chickenguitar.util.properties.TGProperties;
import app.chickenguitar.util.properties.TGPropertiesManager;
import app.chickenguitar.util.properties.TGPropertiesUtil;

public class MidiPlayerCountDown {

	public static final int DEFAULT_TEMPO_PERCENT = 100;

	private MidiPlayer player;
	private boolean enabled;
	private boolean running;
	private int tempoPercent;

	private int tickCount;

	public MidiPlayerCountDown(MidiPlayer player){
		this.player = player;
		this.enabled = false;
		this.tempoPercent = DEFAULT_TEMPO_PERCENT;
		this.tickCount = 0;
	}

	public void start(){
		try {
			this.running = true;
			int channelId = this.player.getPercussionChannelId();
			if( channelId >= 0 ){
				TGMeasureHeader header = this.findMeasureHeader();
				if( header != null ){
					Object timerLock = new Object();
					int tgTempo = ((header.getTempo().getQuarterValue() * this.getTempoPercent()) / DEFAULT_TEMPO_PERCENT);
					long tgLength = header.getTimeSignature().getDenominator().getTime();
					long tickLength = (long)(1000.00 * (60.00 / tgTempo * tgLength) / TGDuration.QUARTER_TIME);
					long tickStart = System.currentTimeMillis();
					int tickIndex = 0;

					// Load Metronome Key from properties
					int metronomeKey = 37;
					int volumePercent = 100;
					try {
						TGProperties properties = TGPropertiesManager.getInstance(this.player.getContext()).createProperties();
						TGPropertiesManager.getInstance(this.player.getContext()).readProperties(properties, "settings", "chickenguitar");
						metronomeKey = TGPropertiesUtil.getIntegerValue(properties, "metronome.note.key", 37);
						volumePercent = TGPropertiesUtil.getIntegerValue(properties, "metronome.volume", 100);
					} catch (Throwable e) { }

					int localTickCount = (this.tickCount != 0) ? this.tickCount : header.getTimeSignature().getNumerator();
					while( this.isRunning() && tickIndex < localTickCount ){  // sửa < thay vì <=
						long currentTime = System.currentTimeMillis();
						if( tickStart <= currentTime ){
							tickStart += tickLength;
							tickIndex ++;  // tăng trước để tickIndex từ 1 đến localTickCount
							if( tickIndex <= localTickCount ){
								// Phách mạnh (tickIndex == 1) dùng metronomeKey, phách nhẹ dùng metronomeKey - 1
								int noteKey = (tickIndex == 1) ? metronomeKey : Math.max(0, metronomeKey - 1);///TODO làm âm thanh phách nhẹ khác đi.
								int baseVelocity = (tickIndex == 1) ? 120 : 70;
								int velocity = baseVelocity * volumePercent / 100;
								velocity = Math.max(1, Math.min(127, velocity));
								this.player.getOutputTransmitter().sendNoteOn(channelId, noteKey, velocity, -1, false);
								synchronized (timerLock) {
									timerLock.wait( 1 );
								}
								this.player.getOutputTransmitter().sendNoteOff(channelId, noteKey, velocity, -1, false);
							}
						}
						synchronized (timerLock) {
							timerLock.wait( 10 );
						}
					}
				}
			}
			this.running = false;
		} catch (Throwable throwable) {
			throwable.printStackTrace();
		}
	}

	public TGMeasureHeader findMeasureHeader(){
		long tick = this.player.getTickPosition();
		long startPoint = this.player.getLoopSPosition();
		long start = startPoint;
		long length = 0;

		TGSong song = this.player.getSong();
		MidiRepeatController controller = new MidiRepeatController(song, this.player.getLoopSHeader() , this.player.getLoopEHeader() );
		while(!controller.finished()){
			TGMeasureHeader header = song.getMeasureHeader(controller.getIndex());
			controller.process();
			if(controller.shouldPlay()){

				start += length;
				length = header.getLength();

				//verifico si es el compas correcto
				if(tick >= start && tick < (start + length )){
					return header;
				}
			}
		}
		return null;
	}

	public boolean isRunning() {
		return (this.enabled && this.running && this.player.isRunning() && !this.player.isChangeTickPosition());
	}

	public boolean isEnabled() {
		return this.enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public int getTempoPercent() {
		return tempoPercent;
	}

	public void setTickCount(int ticks) {
		this.tickCount = ticks;
	}
	
	public int getTickCount() {
		return this.tickCount;
	}
	
	public void setTempoPercent(int tempoPercent) {
		this.tempoPercent = tempoPercent;
	}
}