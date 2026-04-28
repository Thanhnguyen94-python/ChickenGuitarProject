package app.chickenguitar.android.menu.controller.impl.smart;

import android.view.Menu;
import android.view.MenuInflater;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.menu.controller.TGMenuBase;
import app.chickenguitar.android.view.dialog.track.TGTrackChannelDialogController;
import app.chickenguitar.android.view.dialog.track.TGTrackNameDialogController;
import app.chickenguitar.android.view.dialog.track.TGTrackStringCountDialogController;
import app.chickenguitar.android.view.dialog.track.TGTrackTuningDialogController;
import app.chickenguitar.android.view.tablature.TGCaret;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.editor.action.track.TGChangeTrackMuteAction;
import app.chickenguitar.editor.action.track.TGChangeTrackSoloAction;
import app.chickenguitar.editor.action.track.TGCloneTrackAction;
import app.chickenguitar.editor.action.track.TGMoveTrackDownAction;
import app.chickenguitar.editor.action.track.TGMoveTrackUpAction;
import app.chickenguitar.editor.action.track.TGRemoveTrackAction;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;

public class TGSelectedTrackMenu extends TGMenuBase {

	public TGSelectedTrackMenu(TGActivity activity) {
		super(activity);
	}

	public void inflate(Menu menu, MenuInflater inflater) {
		inflater.inflate(R.menu.menu_selected_track, menu);
		initializeItems(menu);
	}

	public void initializeItems(Menu menu) {
		TGContext context = findContext();
		TGCaret caret = TGSongViewController.getInstance(context).getCaret();
		TGSong song = caret.getSong();
		TGTrack track = caret.getTrack();

		this.initializeItem(menu, R.id.action_track_clone, this.createActionProcessor(TGCloneTrackAction.NAME), true);
		this.initializeItem(menu, R.id.action_track_change_solo, this.createActionProcessor(TGChangeTrackSoloAction.NAME), true, track.isSolo());
		this.initializeItem(menu, R.id.action_track_change_mute, this.createActionProcessor(TGChangeTrackMuteAction.NAME), true, track.isMute());
		this.initializeItem(menu, R.id.action_track_set_name, new TGTrackNameDialogController(), true);
		this.initializeItem(menu, R.id.action_track_set_channel, new TGTrackChannelDialogController(), true);

		if( song.countTracks() > 1 ) {
			this.initializeItem(menu, R.id.action_track_remove, this.createActionProcessor(TGRemoveTrackAction.NAME), true);
			this.initializeItem(menu, R.id.action_track_move_up, this.createActionProcessor(TGMoveTrackUpAction.NAME), true);
			this.initializeItem(menu, R.id.action_track_move_down, this.createActionProcessor(TGMoveTrackDownAction.NAME), true);
		}
		if( caret.getSongManager().isPercussionChannel(song, track.getChannelId()) ) {
			this.initializeItem(menu, R.id.action_track_change_string_count, new TGTrackStringCountDialogController(), true);
		} else {
			this.initializeItem(menu, R.id.action_track_change_tuning, new TGTrackTuningDialogController(), true);
		}
	}
}
