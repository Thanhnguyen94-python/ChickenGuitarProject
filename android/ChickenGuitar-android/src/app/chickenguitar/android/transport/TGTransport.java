package app.chickenguitar.android.transport;

import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.activity.TGActivityController;
import app.chickenguitar.android.mode.TGAppMode;
import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.android.util.MidiTickUtil;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.player.base.MidiPlayerException;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.error.TGErrorManager;
import app.chickenguitar.util.singleton.TGSingletonFactory;
import app.chickenguitar.util.singleton.TGSingletonUtil;

public class TGTransport {

	private TGContext context;
	private TGTransportCache cache;

	public TGTransport(TGContext context) {
		this.context = context;
		this.cache = new TGTransportCache(context);
	}

	public TGTransportCache getCache() {
		return this.cache;
	}

	public TGSongManager getSongManager(){
		return TGDocumentManager.getInstance(this.context).getSongManager();
	}

	public TGSong getSong(){
		return TGDocumentManager.getInstance(this.context).getSong();
	}

	public void gotoFirst(){
		gotoMeasure(getSongManager().getFirstMeasureHeader(getSong()), true);
	}

	public void gotoLast(){
		gotoMeasure(getSongManager().getLastMeasureHeader(getSong()), true) ;
	}

	public void gotoNext(){
		MidiPlayer player = MidiPlayer.getInstance(this.context);
		TGMeasureHeader header = getSongManager().getMeasureHeaderAt(getSong(), MidiTickUtil.getStart(this.context, player.getTickPosition()));
		if(header != null){
			gotoMeasure(getSongManager().getNextMeasureHeader(getSong(), header),true);
		}
	}

	public void gotoPrevious(){
		MidiPlayer player = MidiPlayer.getInstance(this.context);
		TGMeasureHeader header = getSongManager().getMeasureHeaderAt(getSong(), MidiTickUtil.getStart(this.context, player.getTickPosition()));
		if(header != null){
			gotoMeasure(getSongManager().getPrevMeasureHeader(getSong(), header),true);
		}
	}

	public void gotoMeasure(TGMeasureHeader header){
		gotoMeasure(header, false);
	}

	public void gotoCaretPosition() {
		gotoMeasure(TGSongViewController.getInstance(this.context).getCaret().getMeasure().getHeader(), false);
	}

	public void gotoMeasure(TGMeasureHeader header, boolean moveCaret){
		if(header != null){
			TGMeasure playingMeasure = null;
			MidiPlayer player = MidiPlayer.getInstance(this.context);
			if( player.isRunning() ){
				getCache().updatePlayMode();
				playingMeasure = getCache().getPlayMeasure();
			}
			if( playingMeasure == null || playingMeasure.getHeader().getNumber() != header.getNumber() ){
				player.setTickPosition(MidiTickUtil.getTick(this.context, header.getStart()));
				if( moveCaret ){
					this.goToTickPosition();
				}
			}
		}
	}

	public void gotoPlayerPosition() {
		MidiPlayer player = MidiPlayer.getInstance(this.context);
		TGMeasureHeader header = getSongManager().getMeasureHeaderAt(getSong(), MidiTickUtil.getStart(this.context, player.getTickPosition()));
		if( header != null ){
			player.setTickPosition(MidiTickUtil.getTick(this.context, header.getStart()));
		}

		this.goToTickPosition();
	}

	public void goToTickPosition() {
		TGSongViewController.getInstance(this.context).getCaret().goToTickPosition();

		TGActivity activity = TGActivityController.getInstance(this.context).getActivity();
		if( activity != null ) {
			activity.updateCache(true);
		}
	}

	/**
	 * Bat dau phat.
	 *
	 * <p>T24b: bat phat tu che do XEM thi tu chuyen sang che do PHAT. Ly do: phat
	 * nhac la mot TRANG THAI chu khong phai mot thao tac thoang qua - luc do nguoi
	 * dung dang cam dan, ban nhac tu cuon, va man hinh khong nen phan ung voi long
	 * ban tay. Neu khong lam vay thi Xem va Phat nhin y het nhau khi dang phat, va
	 * che do Phat khong con ly do ton tai.
	 *
	 * <p>Tu che do SOAN thi KHONG tu chuyen: nguoi soan nhac bam phat de nghe thu
	 * doan vua viet roi sua tiep - keo ho ra khoi che do Soan la pha viec cua ho.
	 */
	public void play(){
		MidiPlayer player = MidiPlayer.getInstance(this.context);
		if(!player.isRunning()){
			try{
				TGModeManager modeManager = TGModeManager.getInstance(this.context);
				if( modeManager.getMode() == TGAppMode.VIEW ) {
					modeManager.setMode(TGAppMode.PLAY);
				}
				this.gotoCaretPosition();

				player.getMode().reset();
				player.play();
			}catch(MidiPlayerException exception){
				TGErrorManager.getInstance(this.context).handleError(exception);
			}
		}else{
			player.pause();
		}
	}

	public void stop(){
		MidiPlayer player = MidiPlayer.getInstance(this.context);
		if(!player.isRunning()){
			player.reset();
			this.gotoPlayerPosition();
		}else{
			player.reset();
		}
	}

	public static TGTransport getInstance(TGContext context) {
		return TGSingletonUtil.getInstance(context, TGTransport.class.getName(), new TGSingletonFactory<TGTransport>() {
			public TGTransport createInstance(TGContext context) {
				return new TGTransport(context);
			}
		});
	}
}
