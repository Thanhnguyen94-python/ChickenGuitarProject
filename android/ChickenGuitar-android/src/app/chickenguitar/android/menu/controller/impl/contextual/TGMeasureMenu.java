package app.chickenguitar.android.menu.controller.impl.contextual;

import android.view.Menu;
import android.view.MenuInflater;


import app.chickenguitar.android.R;
import app.chickenguitar.android.action.impl.measure.TGGoFirstMeasureAction;
import app.chickenguitar.android.action.impl.measure.TGGoPreviousMeasureAction;
import app.chickenguitar.android.action.impl.measure.TGGoNextMeasureAction;
import app.chickenguitar.android.action.impl.measure.TGGoLastMeasureAction;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.menu.controller.TGMenuBase;
import app.chickenguitar.android.view.dialog.measure.TGMeasureAddDialogController;
import app.chickenguitar.android.view.dialog.measure.TGMeasureCleanDialogController;
import app.chickenguitar.android.view.dialog.measure.TGMeasureRemoveDialogController;
import app.chickenguitar.android.view.tablature.TGCaret;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.editor.action.measure.TGRemoveUnusedVoiceAction;
import app.chickenguitar.player.base.MidiPlayer;

public class TGMeasureMenu extends TGMenuBase {

	public TGMeasureMenu(TGActivity activity) {
		super(activity);
	}

	public void inflate(Menu menu, MenuInflater inflater) {
		inflater.inflate(R.menu.menu_measure, menu);
		initializeItems(menu);
	}

	public void initializeItems(Menu menu) {
		boolean running = MidiPlayer.getInstance(this.findContext()).isRunning();
		TGCaret caret = TGSongViewController.getInstance(this.findContext()).getCaret();
		boolean isFirst = (caret.getMeasure().getNumber() == 1);
		boolean isLast = (caret.getMeasure().getNumber() == caret.getMeasure().getTrack().countMeasures());
		this.initializeItem(menu, R.id.action_measure_first, this.createActionProcessor(TGGoFirstMeasureAction.NAME), !isFirst);
		this.initializeItem(menu, R.id.action_measure_previous, this.createActionProcessor(TGGoPreviousMeasureAction.NAME), !isFirst);
		this.initializeItem(menu, R.id.action_measure_next, this.createActionProcessor(TGGoNextMeasureAction.NAME), !isLast);
		this.initializeItem(menu, R.id.action_measure_last, this.createActionProcessor(TGGoLastMeasureAction.NAME), !isLast);
		this.initializeItem(menu, R.id.action_measure_add, new TGMeasureAddDialogController(), !running);
		this.initializeItem(menu, R.id.action_measure_clean, new TGMeasureCleanDialogController(), !running);
		this.initializeItem(menu, R.id.action_measure_remove, new TGMeasureRemoveDialogController(), !running);
		this.initializeItem(menu, R.id.action_remove_unused_voice, this.createActionProcessor(TGRemoveUnusedVoiceAction.NAME), !running);
		// T85 - "Sua be" (fix voice) DA BO DUONG VAO theo quyet dinh cua chu
		// du an. Bo DUONG VAO thoi: TGFixMeasureVoiceAction va TGMeasureError
		// nam o common/ (TGMeasureManager / TGSongManager / TGTrackManager va
		// ca MidiSongReader dung chung), nen khong duoc dung toi - viec do lai
		// do o nhip van chay nguyen, chi la khong con nut de chay phep sua.
	}
}
