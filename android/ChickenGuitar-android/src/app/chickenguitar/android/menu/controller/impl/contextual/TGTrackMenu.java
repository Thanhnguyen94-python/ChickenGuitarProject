package app.chickenguitar.android.menu.controller.impl.contextual;

import android.view.Menu;
import android.view.MenuInflater;

import app.chickenguitar.android.R;
import app.chickenguitar.android.action.impl.track.TGGoFirstTrackAction;
import app.chickenguitar.android.action.impl.track.TGGoPreviousTrackAction;
import app.chickenguitar.android.action.impl.track.TGGoNextTrackAction;
import app.chickenguitar.android.action.impl.track.TGGoLastTrackAction;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.menu.controller.TGMenuBase;
import app.chickenguitar.android.view.dialog.track.TGLyricsDialogController;
import app.chickenguitar.android.view.dialog.track.TGTrackChannelDialogController;
import app.chickenguitar.android.view.dialog.track.TGTrackNameDialogController;
import app.chickenguitar.android.view.dialog.track.TGTrackStringCountDialogController;
import app.chickenguitar.android.view.dialog.track.TGTrackTuningDialogController;
import app.chickenguitar.android.view.tablature.TGCaret;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.editor.action.track.TGAddNewTrackAction;
import app.chickenguitar.editor.action.track.TGChangeTrackMuteAction;
import app.chickenguitar.editor.action.track.TGChangeTrackSoloAction;
import app.chickenguitar.editor.action.track.TGCloneTrackAction;
import app.chickenguitar.editor.action.track.TGMoveTrackDownAction;
import app.chickenguitar.editor.action.track.TGMoveTrackUpAction;
import app.chickenguitar.editor.action.track.TGRemoveTrackAction;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;

public class TGTrackMenu extends TGMenuBase {

	public TGTrackMenu(TGActivity activity) {
		super(activity);
	}

	public void inflate(Menu menu, MenuInflater inflater) {
		inflater.inflate(R.menu.menu_track, menu);
		initializeItems(menu);
	}

	public void initializeItems(Menu menu) {
		TGContext context = findContext();
		TGCaret caret = TGSongViewController.getInstance(context).getCaret();
		TGTrack track = caret.getTrack();
		int tracks = track.getSong().countTracks();
		boolean isFirst = (track.getNumber() == 1);
		boolean isLast = (track.getNumber() == tracks);
		boolean running = MidiPlayer.getInstance(context).isRunning();
		boolean percussion = caret.getSongManager().isPercussionChannel(caret.getSong(), track.getChannelId());

		this.initializeItem(menu, R.id.action_track_first, this.createActionProcessor(TGGoFirstTrackAction.NAME), !isFirst);
		this.initializeItem(menu, R.id.action_track_previous, this.createActionProcessor(TGGoPreviousTrackAction.NAME), !isFirst);
		this.initializeItem(menu, R.id.action_track_next, this.createActionProcessor(TGGoNextTrackAction.NAME), !isLast);
		this.initializeItem(menu, R.id.action_track_last, this.createActionProcessor(TGGoLastTrackAction.NAME), !isLast);
		this.initializeItem(menu, R.id.action_track_add, this.createActionProcessor(TGAddNewTrackAction.NAME), !running);
		this.initializeItem(menu, R.id.action_track_clone, this.createActionProcessor(TGCloneTrackAction.NAME), !running);
		this.initializeItem(menu, R.id.action_track_remove, this.createActionProcessor(TGRemoveTrackAction.NAME), !running);
		this.initializeItem(menu, R.id.action_track_move_up, this.createActionProcessor(TGMoveTrackUpAction.NAME), !running);
		this.initializeItem(menu, R.id.action_track_move_down, this.createActionProcessor(TGMoveTrackDownAction.NAME), !running);
		this.initializeItem(menu, R.id.action_track_change_solo, this.createActionProcessor(TGChangeTrackSoloAction.NAME), !running, track.isSolo());
		this.initializeItem(menu, R.id.action_track_change_mute, this.createActionProcessor(TGChangeTrackMuteAction.NAME), !running, track.isMute());
		this.initializeItem(menu, R.id.action_track_set_name, new TGTrackNameDialogController(), !running);
		this.initializeItem(menu, R.id.action_track_lyrics, new TGLyricsDialogController(), !running);
		this.initializeItem(menu, R.id.action_track_set_channel, new TGTrackChannelDialogController(), !running);

		if( percussion ) {
			this.initializeItem(menu, R.id.action_track_change_string_count, new TGTrackStringCountDialogController(), !running);
		} else {
			this.initializeItem(menu, R.id.action_track_change_tuning, new TGTrackTuningDialogController(), !running);
		}
	}
}
