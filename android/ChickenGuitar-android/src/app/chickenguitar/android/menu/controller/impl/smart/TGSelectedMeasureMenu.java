package app.chickenguitar.android.menu.controller.impl.smart;

import android.view.Menu;
import android.view.MenuInflater;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.menu.controller.TGMenuBase;
import app.chickenguitar.android.view.dialog.clef.TGClefDialogController;
import app.chickenguitar.android.view.dialog.keySignature.TGKeySignatureDialogController;
import app.chickenguitar.android.view.dialog.repeat.TGRepeatAlternativeDialogController;
import app.chickenguitar.android.view.dialog.repeat.TGRepeatCloseDialogController;
import app.chickenguitar.android.view.dialog.tempo.TGTempoDialogController;
import app.chickenguitar.android.view.dialog.timeSignature.TGTimeSignatureDialogController;
import app.chickenguitar.android.view.dialog.tripletFeel.TGTripletFeelDialogController;
import app.chickenguitar.editor.action.composition.TGRepeatOpenAction;

public class TGSelectedMeasureMenu extends TGMenuBase {

	public TGSelectedMeasureMenu(TGActivity activity) {
		super(activity);
	}

	public void inflate(Menu menu, MenuInflater inflater) {
		inflater.inflate(R.menu.menu_selected_measure, menu);
		initializeItems(menu);
	}

	public void initializeItems(Menu menu) {
		this.initializeItem(menu, R.id.action_change_tempo, new TGTempoDialogController(), true);
		this.initializeItem(menu, R.id.action_change_clef, new TGClefDialogController(), true);
		this.initializeItem(menu, R.id.action_change_key_signature, new TGKeySignatureDialogController(), true);
		this.initializeItem(menu, R.id.action_change_time_signature, new TGTimeSignatureDialogController(), true);
		this.initializeItem(menu, R.id.action_change_triplet_feel, new TGTripletFeelDialogController(), true);
		this.initializeItem(menu, R.id.action_change_repeat_alternative, new TGRepeatAlternativeDialogController(), true);
		this.initializeItem(menu, R.id.action_change_repeat_close, new TGRepeatCloseDialogController(), true);
		this.initializeItem(menu, R.id.action_change_repeat_open, this.createActionProcessor(TGRepeatOpenAction.NAME), true);
	}
}
