package app.chickenguitar.android.menu.controller.impl.contextual;

import android.view.Menu;
import android.view.MenuInflater;

import app.chickenguitar.android.R;
import app.chickenguitar.android.action.impl.layout.TGToggleHighlightPlayedBeatAction;
import app.chickenguitar.android.action.impl.transport.TGTransportPlayAction;
import app.chickenguitar.android.action.impl.transport.TGTransportStopAction;
import app.chickenguitar.android.action.impl.transport.TGTransportSetLoopSHeaderAction;
import app.chickenguitar.android.action.impl.transport.TGTransportSetLoopEHeaderAction;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.menu.controller.TGMenuBase;
import app.chickenguitar.android.view.dialog.transport.TGTransportModeDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.editor.action.transport.TGTransportCountDownAction;
import app.chickenguitar.editor.action.transport.TGTransportMetronomeAction;
import app.chickenguitar.graphics.control.TGLayout;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.player.base.MidiPlayerMode;
import app.chickenguitar.util.TGContext;

public class TGTransportMenu extends TGMenuBase {

	public TGTransportMenu(TGActivity activity) {
		super(activity);
	}

	public void inflate(Menu menu, MenuInflater inflater) {
		inflater.inflate(R.menu.menu_transport, menu);
		initializeItems(menu);
	}

	public void initializeItems(Menu menu) {
		TGContext context = findContext();
		int measureNb = TGSongViewController.getInstance(context).getCaret().getMeasure().getNumber();
		MidiPlayer midiPlayer = MidiPlayer.getInstance(context);
		MidiPlayerMode pm = midiPlayer.getMode();
		boolean running = midiPlayer.isRunning();
		TGLayout layout = TGSongViewController.getInstance(context).getLayout();
		int style = layout.getStyle();

		this.initializeItem(menu, R.id.action_transport_play, this.createActionProcessor(TGTransportPlayAction.NAME), true);
		this.initializeItem(menu, R.id.action_transport_stop, this.createActionProcessor(TGTransportStopAction.NAME), running);
		this.initializeItem(menu, R.id.action_transport_metronome, this.createActionProcessor(TGTransportMetronomeAction.NAME), true, midiPlayer.isMetronomeEnabled());
		this.initializeItem(menu, R.id.action_transport_count_down, this.createActionProcessor(TGTransportCountDownAction.NAME), true, midiPlayer.getCountDown().isEnabled());
		this.initializeItem(menu, R.id.action_transport_mode, new TGTransportModeDialogController(), true);
		this.initializeItem(menu, R.id.action_transport_set_loop_start, this.createActionProcessor(TGTransportSetLoopSHeaderAction.NAME), pm.isLoop(), measureNb == pm.getLoopSHeader());
		this.initializeItem(menu, R.id.action_transport_set_loop_end, this.createActionProcessor(TGTransportSetLoopEHeaderAction.NAME), pm.isLoop(), measureNb == pm.getLoopEHeader());
		this.initializeItem(menu, R.id.action_transport_highlight_played_beat, this.createActionProcessor(TGToggleHighlightPlayedBeatAction.NAME), true, (style & TGLayout.HIGHLIGHT_PLAYED_BEAT) != 0 );
	}
}
